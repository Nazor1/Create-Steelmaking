/*
 * Create: Steelmaking
 * Copyright (c) 2026 Nazor. MIT License, see LICENSE.md
 */

package com.nazor.create_steelmaking.content.coke_oven

import com.nazor.create_steelmaking.CreateSteelmakingInit
import com.nazor.create_steelmaking.SteelmakingBlocks
import com.nazor.create_steelmaking.SteelmakingRecipes
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation
import com.simibubi.create.content.kinetics.belt.behaviour.DirectBeltInputBehaviour
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour
import com.simibubi.create.foundation.item.ItemHelper
import com.simibubi.create.foundation.utility.CreateLang
import net.createmod.catnip.animation.LerpedFloat
import net.minecraft.ChatFormatting
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.HolderLookup
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.core.registries.Registries
import net.minecraft.tags.TagKey
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.server.level.ServerLevel
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.util.Mth
import net.minecraft.world.Clearable
import net.minecraft.world.InteractionHand
import net.minecraft.world.entity.ExperienceOrb
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.crafting.RecipeManager
import net.minecraft.world.item.crafting.SingleRecipeInput
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.properties.BlockStateProperties
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec3
import net.neoforged.neoforge.capabilities.Capabilities
import net.neoforged.neoforge.items.IItemHandler
import net.neoforged.neoforge.items.ItemHandlerHelper
import net.neoforged.neoforge.items.ItemStackHandler

class CokeOvenBlockEntity(type: BlockEntityType<*>, pos: BlockPos, state: BlockState) :
    SmartBlockEntity(type, pos, state), IHaveGoggleInformation, Clearable {

    private val inventory = object : ItemStackHandler(2) {
        override fun isItemValid(slot: Int, stack: ItemStack): Boolean = slot == INPUT && canCoke(stack)

        override fun onContentsChanged(slot: Int) = onInventoryChanged()
    }

    /** Coal in, coke out */
    val itemHandler: IItemHandler = OvenItemHandler(inventory, extractable = true)

    /** Coal in only, for the top hole */
    val hatchHandler: IItemHandler = OvenItemHandler(inventory, extractable = false)

    private var recipeCheck = RecipeManager.createCheck(SteelmakingRecipes.COKING_TYPE.get())

    var isFormed = false
        private set
    var hasHatch = false
        private set
    private var isLit = false
    private var missing = 0
    private var blocked = false

    private var progress = 0
    private var cookTime = 1
    private var xpPerItem = 0f

    var isDoorOpen = false
        private set
    private var openTicks = 0
    private var holdTicks = 0

    /** Client only, 0 closed to 1 open */
    val door: LerpedFloat = LerpedFloat.linear().startWithValue(0.0)

    private var needsSync = false

    val facing: Direction get() = blockState.getValue(BlockStateProperties.HORIZONTAL_FACING)

    init {
        setLazyTickRate(10)
    }

    override fun addBehaviours(behaviours: MutableList<BlockEntityBehaviour>) {}

    override fun initialize() {
        super.initialize()
        if (level?.isClientSide == false) checkStructure()
    }

    override fun tick() {
        super.tick()
        val level = level ?: return
        if (level.isClientSide) {
            tickClient(level)
            return
        }
        if (isFormed && isLit) cook(level)
        tickDoor(level)
        if (needsSync) {
            needsSync = false
            sendData()
        }
    }

    override fun lazyTick() {
        super.lazyTick()
        val level = level ?: return
        if (level.isClientSide) return
        checkStructure()
        // Backup for items that fell past the hatch
        if (isFormed) collectItems(level)
    }

    // Structure

    fun checkStructure() {
        val level = level ?: return
        if (!CokeOvenStructure.isLoaded(level, blockPos, facing)) return
        val check = CokeOvenStructure.check(level, blockPos, facing)

        // One missing block pauses, more put the oven out
        if (check.missing >= 2 && (isLit || progress > 0)) {
            isLit = false
            progress = 0
            markChanged()
        }
        updateHatch(level, check)
        updateFloor(level, check)

        if (check.formed != isFormed || check.missing != missing || check.blocked != blocked) {
            isFormed = check.formed
            missing = check.missing
            blocked = check.blocked
            markChanged()
        }
        updateLitState(level)
    }

    private fun updateHatch(level: Level, check: CokeOvenStructure.Check) {
        val pos = CokeOvenStructure.hatch(blockPos, facing)
        val keep = check.missing < 2 && (check.formed || hasHatch)
        if (keep) {
            val state = level.getBlockState(pos)
            // Pasted schematics bring the hatch without the flag
            val pasted = !hasHatch && state.`is`(SteelmakingBlocks.COKE_OVEN_HATCH.get())
            if (!pasted && !state.isAir) return
            hasHatch = true
            if (!pasted) level.setBlockAndUpdate(pos, SteelmakingBlocks.COKE_OVEN_HATCH.defaultState)
            markChanged()
        } else {
            removeHatch(level)
        }
    }

    fun removeHatch(level: Level, side: Direction = facing) {
        if (!hasHatch) return
        val pos = CokeOvenStructure.hatch(blockPos, side)
        hasHatch = false
        if (level.getBlockState(pos).`is`(SteelmakingBlocks.COKE_OVEN_HATCH.get())) level.removeBlock(pos, false)
        markChanged()
    }

    // Floor only in a complete oven
    private fun updateFloor(level: Level, check: CokeOvenStructure.Check) {
        val pos = CokeOvenStructure.center(blockPos, facing)
        if (!check.formed) removeFloor(level)
        else if (level.getBlockState(pos).isAir) level.setBlockAndUpdate(pos, SteelmakingBlocks.COKE_OVEN_FLOOR.defaultState)
    }

    private fun removeFloor(level: Level) {
        val pos = CokeOvenStructure.center(blockPos, facing)
        if (level.getBlockState(pos).`is`(SteelmakingBlocks.COKE_OVEN_FLOOR.get())) level.removeBlock(pos, false)
    }

    private fun updateLitState(level: Level) {
        val lit = isFormed && isLit
        if (blockState.getValue(CokeOvenBlock.LIT) == lit) return
        level.setBlockAndUpdate(blockPos, blockState.setValue(CokeOvenBlock.LIT, lit))
    }

    // Player

    fun light(player: Player, hand: InteractionHand, stack: ItemStack) {
        val level = level ?: return
        checkStructure()
        if (!isFormed) {
            player.displayClientMessage(structureProblem().withStyle(ChatFormatting.RED), true)
            return
        }
        if (isLit) return
        isLit = true
        markChanged()
        updateLitState(level)
        playSound(SoundEvents.FLINTANDSTEEL_USE, 1f)
        if (stack.isDamageableItem) stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand))
        else stack.consume(1, player)
    }

    /** False if nothing in [stack] fits */
    fun insertByHand(player: Player, stack: ItemStack): Boolean {
        val level = level ?: return false
        if (stack.isEmpty) return false
        val rest = inventory.insertItem(INPUT, stack, true)
        val inserted = stack.count - rest.count
        if (inserted == 0) return false
        if (!level.isClientSide) {
            inventory.insertItem(INPUT, stack.copyWithCount(inserted), false)
            stack.consume(inserted, player)
            playSound(SoundEvents.ITEM_FRAME_ADD_ITEM, 0.8f)
        }
        return true
    }

    fun takeOutput(player: Player): Boolean = take(player, OUTPUT)

    fun takeInput(player: Player): Boolean = take(player, INPUT)

    private fun take(player: Player, slot: Int): Boolean {
        val level = level ?: return false
        if (inventory.getStackInSlot(slot).isEmpty) return false
        if (!level.isClientSide) {
            val taken = inventory.extractItem(slot, Int.MAX_VALUE, false)
            if (slot == OUTPUT && !player.isFakePlayer) awardExperience(player.position(), taken.count)
            player.inventory.placeItemBackInInventory(taken)
            playSound(SoundEvents.ITEM_PICKUP, 0.3f)
        }
        return true
    }

    // For coke taken by hand or left in a broken oven
    private fun awardExperience(at: Vec3, count: Int) {
        val level = level as? ServerLevel ?: return
        val total = count * xpPerItem
        var points = Mth.floor(total)
        if (level.random.nextFloat() < Mth.frac(total)) points++
        if (points > 0) ExperienceOrb.award(level, at, points)
    }

    // Processing

    private fun recipeFor(stack: ItemStack) =
        level?.let { recipeCheck.getRecipeFor(SingleRecipeInput(stack), it).orElse(null)?.value() }

    fun canCoke(stack: ItemStack): Boolean = !stack.isEmpty && recipeFor(stack) != null

    private fun outputFits(result: ItemStack): Boolean {
        val output = inventory.getStackInSlot(OUTPUT)
        return output.isEmpty ||
            ItemStack.isSameItemSameComponents(output, result) && output.count + result.count <= output.maxStackSize
    }

    private fun cook(level: Level) {
        val input = inventory.getStackInSlot(INPUT)
        val recipe = if (input.isEmpty) null else recipeFor(input)
        if (recipe == null) {
            progress = 0
            return
        }
        val result = recipe.getResultItem(level.registryAccess())
        if (!outputFits(result)) return

        cookTime = recipe.cookingTime
        progress++
        // Saved, without alerting comparators every tick
        level.blockEntityChanged(blockPos)
        // Goggle percentage
        if (progress % 20 == 0) needsSync = true
        if (progress < cookTime) return

        progress = 0
        xpPerItem = recipe.experience / result.count
        val output = inventory.getStackInSlot(OUTPUT)
        inventory.setStackInSlot(OUTPUT, result.copyWithCount(output.count + result.count))
        inventory.extractItem(INPUT, 1, false)
    }

    private fun collectItems(level: Level) {
        val hole = AABB(CokeOvenStructure.center(blockPos, facing)).expandTowards(0.0, 1.0, 0.0)
        for (entity in level.getEntitiesOfClass(ItemEntity::class.java, hole) { it.isAlive }) takeItem(entity)
    }

    fun takeItem(entity: ItemEntity) {
        if (!isFormed || !entity.isAlive) return
        val stack = entity.item
        val rest = inventory.insertItem(INPUT, stack, false)
        if (rest.count == stack.count) return
        if (rest.isEmpty) entity.discard() else entity.item = rest
    }

    // Output through the door, to whatever would catch a thrown item in front and one below

    private fun tickDoor(level: Level) {
        // A shut door only looks below five times a second
        if (!isDoorOpen && level.gameTime % 4 != 0L) return

        val output = inventory.getStackInSlot(OUTPUT)
        val ready = isFormed && !output.isEmpty && accepts(level, output)
        if (holdTicks > 0) holdTicks--

        val open = ready || holdTicks > 0 || cokeDueSoon(level)
        if (open != isDoorOpen) setDoor(open)
        openTicks = if (open) openTicks + 1 else 0

        // Thrown once the door has swung open
        if (!ready || openTicks <= DOOR_SWING) return
        inventory.setStackInSlot(OUTPUT, insertInFront(level, output.copy(), false))
        holdTicks = DOOR_HOLD
    }

    private fun cokeDueSoon(level: Level): Boolean {
        if (!isFormed || !isLit || progress == 0 || cookTime - progress > DOOR_HOLD) return false
        val recipe = recipeFor(inventory.getStackInSlot(INPUT)) ?: return false
        return accepts(level, recipe.getResultItem(level.registryAccess()))
    }

    private fun accepts(level: Level, stack: ItemStack): Boolean = insertInFront(level, stack, true).count < stack.count

    private fun setDoor(open: Boolean) {
        isDoorOpen = open
        needsSync = true
        setChanged()
        playSound(if (open) SoundEvents.IRON_TRAPDOOR_OPEN else SoundEvents.IRON_TRAPDOOR_CLOSE, 0.4f)
    }

    /** Returns the remainder */
    private fun insertInFront(level: Level, stack: ItemStack, simulate: Boolean): ItemStack {
        if (isDoorBlocked(level)) return stack
        val target = blockPos.relative(facing).below()
        // Anything a belt can feed
        val input = BlockEntityBehaviour.get(level, target, DirectBeltInputBehaviour.TYPE)
        if (input != null) {
            if (!input.canInsertFromSide(facing)) return stack
            return input.handleInsertion(stack.copy(), facing, simulate)
        }
        // Other blocks that catch items, listed in the tag
        if (!level.getBlockState(target).`is`(OUTPUTS)) return stack
        val items = level.getCapability(Capabilities.ItemHandler.BLOCK, target, Direction.UP) ?: return stack
        return ItemHandlerHelper.insertItemStacked(items, stack.copy(), simulate)
    }

    // Anything solid in front of the door keeps the coke in
    private fun isDoorBlocked(level: Level): Boolean {
        val front = blockPos.relative(facing)
        return !level.getBlockState(front).getCollisionShape(level, front).isEmpty
    }

    // Client

    private fun tickClient(level: Level) {
        door.chase(if (isDoorOpen) 1.0 else 0.0, 0.2, LerpedFloat.Chaser.LINEAR)
        door.tickChaser()
        if (!blockState.getValue(CokeOvenBlock.LIT)) return

        val random = level.random
        val top = CokeOvenStructure.hatch(blockPos, facing)
        if (random.nextInt(4) == 0 && showsSmoke(level, top, random) && !isCovered(level, top)) {
            level.addParticle(
                ParticleTypes.CAMPFIRE_COSY_SMOKE,
                top.x + 0.3 + random.nextDouble() * 0.4, top.y + 0.9, top.z + 0.3 + random.nextDouble() * 0.4,
                0.0, 0.05, 0.0
            )
        }
        if (random.nextInt(40) == 0) {
            level.playLocalSound(blockPos, SoundEvents.CAMPFIRE_CRACKLE, SoundSource.BLOCKS, 0.4f, 1f, false)
        }
    }

    /** A chute or funnel on the hatch stops the smoke */
    private fun isCovered(level: Level, top: BlockPos): Boolean =
        !level.getBlockState(top.above()).getCollisionShape(level, top.above()).isEmpty

    // Goggles info

    override fun addToGoggleTooltip(tooltip: MutableList<Component>, isPlayerSneaking: Boolean): Boolean {
        CreateLang.builder().add(Component.translatable("$LANG.goggles")).forGoggles(tooltip)
        val result = level?.let { recipeFor(inventory.getStackInSlot(INPUT))?.getResultItem(it.registryAccess()) }
        val status = when {
            !isFormed -> structureProblem().withStyle(ChatFormatting.RED)
            !isLit -> status("unlit").withStyle(ChatFormatting.GRAY)
            result == null -> status("waiting").withStyle(ChatFormatting.GRAY)
            !outputFits(result) -> outputProblem(result).withStyle(ChatFormatting.GOLD)
            else -> status("coking", progress * 100 / cookTime).withStyle(ChatFormatting.GOLD)
        }
        CreateLang.builder().add(status).forGoggles(tooltip, 1)
        // Only once coke is waiting, a funnel taking it out leaves none
        val waiting = isFormed && !inventory.getStackInSlot(OUTPUT).isEmpty
        if (waiting && level?.let(::isDoorBlocked) == true)
            CreateLang.builder().add(status("door_blocked").withStyle(ChatFormatting.RED)).forGoggles(tooltip, 1)
        for (slot in 0 until inventory.slots) {
            val stack = inventory.getStackInSlot(slot)
            if (stack.isEmpty) continue
            CreateLang.builder()
                .add(stack.hoverName.copy().withStyle(ChatFormatting.GRAY))
                .add(Component.literal(" x${stack.count}").withStyle(ChatFormatting.GREEN))
                .forGoggles(tooltip, 1)
        }
        return true
    }

    // Another recipe's result can be in the way
    private fun outputProblem(result: ItemStack): MutableComponent =
        if (ItemStack.isSameItemSameComponents(inventory.getStackInSlot(OUTPUT), result)) status("full")
        else status("other_output")

    private fun status(name: String, vararg args: Any): MutableComponent = Component.translatable("$LANG.$name", *args)

    private fun structureProblem(): MutableComponent =
        if (missing > 0) status("missing", missing) else status("blocked")

    // Data

    private fun markChanged() {
        needsSync = true
        setChanged()
    }

    private fun onInventoryChanged() {
        val level = level ?: return
        if (level.isClientSide) return
        markChanged()
    }

    // Emptied before being moved
    override fun clearContent() {
        inventory.setStackInSlot(INPUT, ItemStack.EMPTY)
        inventory.setStackInSlot(OUTPUT, ItemStack.EMPTY)
    }

    override fun destroy() {
        super.destroy()
        val level = level ?: return
        awardExperience(Vec3.atCenterOf(blockPos), inventory.getStackInSlot(OUTPUT).count)
        ItemHelper.dropContents(level, blockPos, inventory)
        removeHatch(level)
        removeFloor(level)
    }

    override fun createRenderBoundingBox(): AABB = AABB(blockPos).inflate(1.0)

    override fun write(compound: CompoundTag, registries: HolderLookup.Provider, clientPacket: Boolean) {
        super.write(compound, registries, clientPacket)
        compound.put("Inventory", inventory.serializeNBT(registries))
        compound.putBoolean("Lit", isLit)
        compound.putBoolean("Formed", isFormed)
        compound.putBoolean("Hatch", hasHatch)
        compound.putBoolean("DoorOpen", isDoorOpen)
        compound.putBoolean("Blocked", blocked)
        compound.putInt("Missing", missing)
        compound.putInt("Progress", progress)
        compound.putInt("CookTime", cookTime)
        compound.putFloat("XpPerItem", xpPerItem)
    }

    override fun read(compound: CompoundTag, registries: HolderLookup.Provider, clientPacket: Boolean) {
        super.read(compound, registries, clientPacket)
        inventory.deserializeNBT(registries, compound.getCompound("Inventory"))
        isLit = compound.getBoolean("Lit")
        isFormed = compound.getBoolean("Formed")
        hasHatch = compound.getBoolean("Hatch")
        isDoorOpen = compound.getBoolean("DoorOpen")
        blocked = compound.getBoolean("Blocked")
        missing = compound.getInt("Missing")
        progress = compound.getInt("Progress")
        cookTime = compound.getInt("CookTime").coerceAtLeast(1)
        xpPerItem = compound.getFloat("XpPerItem")
    }

    private fun playSound(sound: SoundEvent, volume: Float) {
        level?.playSound(null, blockPos, sound, SoundSource.BLOCKS, volume, 1f)
    }

    /** Inventory as seen by pipes, funnels and chutes */
    private class OvenItemHandler(private val inventory: ItemStackHandler, private val extractable: Boolean) : IItemHandler {
        override fun getSlots(): Int = inventory.slots
        override fun getStackInSlot(slot: Int): ItemStack = inventory.getStackInSlot(slot)
        override fun getSlotLimit(slot: Int): Int = inventory.getSlotLimit(slot)
        override fun isItemValid(slot: Int, stack: ItemStack): Boolean = inventory.isItemValid(slot, stack)

        override fun insertItem(slot: Int, stack: ItemStack, simulate: Boolean): ItemStack =
            if (slot == INPUT) inventory.insertItem(slot, stack, simulate) else stack

        override fun extractItem(slot: Int, amount: Int, simulate: Boolean): ItemStack =
            if (extractable && slot == OUTPUT) inventory.extractItem(slot, amount, simulate) else ItemStack.EMPTY
    }

    companion object {
        private const val INPUT = 0
        private const val OUTPUT = 1

        /** Ticks the door takes to open */
        private const val DOOR_SWING = 8

        /** Ticks the door stays open before and after a throw */
        private const val DOOR_HOLD = 100

        private const val LANG = "${CreateSteelmakingInit.MOD_ID}.coke_oven"

        /** Extra blocks the door throws onto */
        private val OUTPUTS = TagKey.create(Registries.BLOCK, CreateSteelmakingInit.id("coke_oven_outputs"))

        fun registerLang() {
            val registrate = CreateSteelmakingInit.REGISTRATE
            registrate.addRawLang("$LANG.goggles", "Coke Oven:")
            registrate.addRawLang("$LANG.missing", "Missing Firebricks: %s")
            registrate.addRawLang("$LANG.blocked", "Center and top must be empty")
            registrate.addRawLang("$LANG.unlit", "Not lit")
            registrate.addRawLang("$LANG.waiting", "Waiting for Coal")
            registrate.addRawLang("$LANG.full", "Output full")
            registrate.addRawLang("$LANG.other_output", "Output holds another item")
            registrate.addRawLang("$LANG.door_blocked", "Door blocked")
            registrate.addRawLang("$LANG.coking", "Progress: %s%%")

            // Recipe viewers
            registrate.addRawLang("create_steelmaking.coking.title", "Coking")
            registrate.addRawLang("create_steelmaking.coking.seconds", "%ss")
            registrate.addRawLang("create_steelmaking.coking.experience", "%s XP")
        }
    }
}
