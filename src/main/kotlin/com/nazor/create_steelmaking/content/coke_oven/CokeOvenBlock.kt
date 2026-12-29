/*
 * Create: Steelmaking
 * Copyright (c) 2026 Nazor. MIT License, see LICENSE.md
 */

package com.nazor.create_steelmaking.content.coke_oven

import com.mojang.serialization.MapCodec
import com.nazor.create_steelmaking.SteelmakingBlockEntities
import com.simibubi.create.content.equipment.wrench.IWrenchable
import com.simibubi.create.foundation.block.IBE
import com.simibubi.create.foundation.item.ItemHelper
import net.minecraft.core.BlockPos
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.ItemInteractionResult
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.context.BlockPlaceContext
import net.minecraft.world.item.context.UseOnContext
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.HorizontalDirectionalBlock
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.StateDefinition
import net.minecraft.world.level.block.state.properties.BlockStateProperties
import net.minecraft.world.level.block.state.properties.BooleanProperty
import net.minecraft.world.phys.BlockHitResult
import net.neoforged.neoforge.common.ItemAbilities
import net.neoforged.neoforge.common.util.TriState
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent

class CokeOvenBlock(properties: Properties) : HorizontalDirectionalBlock(properties), IBE<CokeOvenBlockEntity>, IWrenchable {

    init {
        registerDefaultState(defaultBlockState().setValue(LIT, false))
    }

    override fun codec(): MapCodec<out HorizontalDirectionalBlock> = CODEC

    override fun createBlockStateDefinition(builder: StateDefinition.Builder<Block, BlockState>) {
        builder.add(FACING, LIT)
    }

    override fun getStateForPlacement(context: BlockPlaceContext): BlockState =
        defaultBlockState().setValue(FACING, context.horizontalDirection.opposite)

    override fun useItemOn(
        stack: ItemStack, state: BlockState, level: Level, pos: BlockPos, player: Player,
        hand: InteractionHand, hit: BlockHitResult
    ): ItemInteractionResult {
        val oven = getBlockEntity(level, pos) ?: return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION
        if (stack.canPerformAction(ItemAbilities.FIRESTARTER_LIGHT)) {
            if (!level.isClientSide) oven.light(player, hand, stack)
            return ItemInteractionResult.sidedSuccess(level.isClientSide)
        }
        return if (oven.insertByHand(player, stack)) ItemInteractionResult.sidedSuccess(level.isClientSide)
        else ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION
    }

    override fun useWithoutItem(
        state: BlockState, level: Level, pos: BlockPos, player: Player, hit: BlockHitResult
    ): InteractionResult {
        if (!player.mainHandItem.isEmpty) return InteractionResult.PASS
        val oven = getBlockEntity(level, pos) ?: return InteractionResult.PASS
        // Sneaking takes the coal back
        val taken = if (player.isShiftKeyDown) oven.takeInput(player) else oven.takeOutput(player)
        return if (taken) InteractionResult.sidedSuccess(level.isClientSide) else InteractionResult.PASS
    }

    // Turning would break up a built oven
    override fun onWrenched(state: BlockState, context: UseOnContext): InteractionResult {
        val level = context.level
        val oven = getBlockEntity(level, context.clickedPos)
        if (oven?.isFormed == true) return InteractionResult.FAIL
        val result = super<IWrenchable>.onWrenched(state, context)
        // A turned oven has its top hole elsewhere
        val facing = state.getValue(FACING)
        if (!level.isClientSide && level.getBlockState(context.clickedPos).getValue(FACING) != facing)
            oven?.removeHatch(level, facing)
        return result
    }

    override fun onRemove(state: BlockState, level: Level, pos: BlockPos, newState: BlockState, moved: Boolean) =
        IBE.onRemove(state, level, pos, newState)

    override fun hasAnalogOutputSignal(state: BlockState): Boolean = true

    override fun getAnalogOutputSignal(state: BlockState, level: Level, pos: BlockPos): Int =
        getBlockEntity(level, pos)?.let { ItemHelper.calcRedstoneFromInventory(it.itemHandler) } ?: 0

    override fun getBlockEntityClass(): Class<CokeOvenBlockEntity> = CokeOvenBlockEntity::class.java

    override fun getBlockEntityType(): BlockEntityType<out CokeOvenBlockEntity> = SteelmakingBlockEntities.COKE_OVEN.get()

    companion object {
        val LIT: BooleanProperty = BlockStateProperties.LIT
        private val CODEC: MapCodec<CokeOvenBlock> = simpleCodec(::CokeOvenBlock)

        // Sneak-use reaches the oven with an item in the off hand
        fun allowSneakUse(event: PlayerInteractEvent.RightClickBlock) {
            val player = event.entity
            if (event.hand != InteractionHand.MAIN_HAND || !player.isShiftKeyDown) return
            if (!player.mainHandItem.isEmpty || event.level.getBlockState(event.pos).block !is CokeOvenBlock) return
            // Another mod's refusal stays
            if (event.useBlock.isDefault) event.useBlock = TriState.TRUE
        }
    }
}
