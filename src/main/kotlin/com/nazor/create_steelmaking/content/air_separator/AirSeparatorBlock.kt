/*
 * Create: Steelmaking
 * Copyright (c) 2026 Nazor. MIT License, see LICENSE.md
 */

package com.nazor.create_steelmaking.content.air_separator

import com.nazor.create_steelmaking.SteelmakingBlockEntities
import com.simibubi.create.content.kinetics.base.HorizontalKineticBlock
import com.simibubi.create.foundation.block.IBE
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.LevelReader
import net.minecraft.world.level.block.Mirror
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.phys.shapes.CollisionContext
import net.minecraft.world.phys.shapes.Shapes
import net.minecraft.world.phys.shapes.VoxelShape

/** Shaft on the bottom, oxygen on the left, nitrogen on the right. */
class AirSeparatorBlock(properties: Properties) : HorizontalKineticBlock(properties), IBE<AirSeparatorBlockEntity> {

    override fun hasShaftTowards(world: LevelReader, pos: BlockPos, state: BlockState, face: Direction): Boolean =
        face == Direction.DOWN

    override fun getShape(state: BlockState, level: BlockGetter, pos: BlockPos, context: CollisionContext): VoxelShape =
        if (oxygenSide(state).axis == Direction.Axis.X) SHAPE_X else SHAPE_Z

    override fun getRotationAxis(state: BlockState): Direction.Axis = Direction.Axis.Y

    // Keeps the oxygen side on the oxygen pipe
    override fun mirror(state: BlockState, mirror: Mirror): BlockState =
        state.setValue(HORIZONTAL_FACING, mirror.mirror(oxygenSide(state)).counterClockWise)

    override fun getBlockEntityClass(): Class<AirSeparatorBlockEntity> = AirSeparatorBlockEntity::class.java

    override fun getBlockEntityType(): BlockEntityType<out AirSeparatorBlockEntity> =
        SteelmakingBlockEntities.AIR_SEPARATOR.get()

    companion object {
        private val BODY: VoxelShape = Shapes.or(box(0.0, 0.0, 0.0, 16.0, 4.0, 16.0), box(2.0, 4.0, 2.0, 14.0, 16.0, 14.0))

        // Ports reach the block edge
        private val SHAPE_X: VoxelShape = Shapes.or(BODY, box(0.0, 4.0, 3.0, 16.0, 13.0, 13.0))
        private val SHAPE_Z: VoxelShape = Shapes.or(BODY, box(3.0, 4.0, 0.0, 13.0, 13.0, 16.0))

        // Left and right as seen from the front
        fun oxygenSide(state: BlockState): Direction = state.getValue(HORIZONTAL_FACING).clockWise
        fun nitrogenSide(state: BlockState): Direction = state.getValue(HORIZONTAL_FACING).counterClockWise
    }
}
