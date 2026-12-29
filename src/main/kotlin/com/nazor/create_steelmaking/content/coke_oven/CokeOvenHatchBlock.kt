/*
 * Create: Steelmaking
 * Copyright (c) 2026 Nazor. MIT License, see LICENSE.md
 */

package com.nazor.create_steelmaking.content.coke_oven

import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.server.level.ServerLevel
import net.minecraft.util.RandomSource
import net.minecraft.world.InteractionHand
import net.minecraft.world.ItemInteractionResult
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.BlockItem
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.RenderShape
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.shapes.CollisionContext
import net.minecraft.world.phys.shapes.EntityCollisionContext
import net.minecraft.world.phys.shapes.Shapes
import net.minecraft.world.phys.shapes.VoxelShape
import net.neoforged.neoforge.items.IItemHandler

/** Invisible block in the top hole of a built oven, takes items from chutes and funnels */
class CokeOvenHatchBlock(properties: Properties) : Block(properties) {

    override fun getRenderShape(state: BlockState): RenderShape = RenderShape.INVISIBLE

    override fun propagatesSkylightDown(state: BlockState, level: BlockGetter, pos: BlockPos): Boolean = true

    override fun getShadeBrightness(state: BlockState, level: BlockGetter, pos: BlockPos): Float = 1f

    // Aim passes through unless holding something that goes there
    override fun getShape(state: BlockState, level: BlockGetter, pos: BlockPos, context: CollisionContext): VoxelShape {
        val holder = (context as? EntityCollisionContext)?.entity as? LivingEntity ?: return Shapes.empty()
        val usable = goesThere(level, pos, holder.mainHandItem) || goesThere(level, pos, holder.offhandItem)
        return if (usable) Shapes.block() else Shapes.empty()
    }

    private fun goesThere(level: BlockGetter, pos: BlockPos, stack: ItemStack): Boolean =
        stack.item is BlockItem || !stack.isEmpty && level is Level && findOven(level, pos)?.canCoke(stack) == true

    override fun useItemOn(
        stack: ItemStack, state: BlockState, level: Level, pos: BlockPos, player: Player,
        hand: InteractionHand, hit: BlockHitResult
    ): ItemInteractionResult =
        if (findOven(level, pos)?.insertByHand(player, stack) == true) ItemInteractionResult.sidedSuccess(level.isClientSide)
        else ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION

    // Punching does nothing
    override fun getDestroyProgress(state: BlockState, player: Player, level: BlockGetter, pos: BlockPos): Float = 0f

    // Dropped items go straight in
    override fun entityInside(state: BlockState, level: Level, pos: BlockPos, entity: Entity) {
        if (!level.isClientSide && entity is ItemEntity) findOven(level, pos)?.takeItem(entity)
    }

    override fun neighborChanged(
        state: BlockState, level: Level, pos: BlockPos, block: Block, fromPos: BlockPos, moved: Boolean
    ) {
        level.scheduleTick(pos, this, 1)
    }

    // Leftover without an oven
    override fun tick(state: BlockState, level: ServerLevel, pos: BlockPos, random: RandomSource) {
        if (findOven(level, pos) == null) level.removeBlock(pos, false)
    }

    override fun onPlace(state: BlockState, level: Level, pos: BlockPos, oldState: BlockState, moved: Boolean) {
        level.invalidateCapabilities(pos)
    }

    override fun onRemove(state: BlockState, level: Level, pos: BlockPos, newState: BlockState, moved: Boolean) {
        level.invalidateCapabilities(pos)
        super.onRemove(state, level, pos, newState, moved)
    }

    /** Looks the oven up on every use, it can move or turn while a chute keeps this */
    class HatchItemHandler(private val level: Level, private val pos: BlockPos) : IItemHandler {
        private var oven: CokeOvenBlockEntity? = null

        private fun target(): IItemHandler? {
            val kept = oven?.takeIf {
                !it.isRemoved && it.hasHatch && CokeOvenStructure.hatch(it.blockPos, it.facing) == pos
            }
            oven = kept ?: findOven(level, pos)
            return oven?.hatchHandler
        }

        // Two slots even without an oven, so chutes wait instead of dropping
        override fun getSlots(): Int = 2
        override fun getStackInSlot(slot: Int): ItemStack = target()?.getStackInSlot(slot) ?: ItemStack.EMPTY
        override fun getSlotLimit(slot: Int): Int = target()?.getSlotLimit(slot) ?: 64
        override fun isItemValid(slot: Int, stack: ItemStack): Boolean = target()?.isItemValid(slot, stack) == true

        override fun insertItem(slot: Int, stack: ItemStack, simulate: Boolean): ItemStack =
            target()?.insertItem(slot, stack, simulate) ?: stack

        override fun extractItem(slot: Int, amount: Int, simulate: Boolean): ItemStack = ItemStack.EMPTY
    }

    companion object {
        /** Coke Oven that placed the hatch at [pos] */
        fun findOven(level: Level, pos: BlockPos): CokeOvenBlockEntity? {
            val center = pos.below()
            return Direction.Plane.HORIZONTAL.firstNotNullOfOrNull { side ->
                (level.getBlockEntity(center.relative(side)) as? CokeOvenBlockEntity)
                    ?.takeIf { it.hasHatch && it.facing == side }
            }
        }
    }
}
