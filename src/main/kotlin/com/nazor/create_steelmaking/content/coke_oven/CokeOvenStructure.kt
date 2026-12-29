/*
 * Create: Steelmaking
 * Copyright (c) 2026 Nazor. MIT License, see LICENSE.md
 */

package com.nazor.create_steelmaking.content.coke_oven

import com.nazor.create_steelmaking.SteelmakingBlocks
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.world.level.Level

/** 3x3x3 of Firebricks, empty center and top center, Coke Oven in the middle of one side */
object CokeOvenStructure {
    data class Check(val missing: Int, val blocked: Boolean) {
        val formed: Boolean get() = missing == 0 && !blocked
    }

    fun center(oven: BlockPos, facing: Direction): BlockPos = oven.relative(facing.opposite)

    fun hatch(oven: BlockPos, facing: Direction): BlockPos = center(oven, facing).above()

    fun isLoaded(level: Level, oven: BlockPos, facing: Direction): Boolean {
        val center = center(oven, facing)
        return level.isLoaded(center.offset(-1, 0, -1)) && level.isLoaded(center.offset(1, 0, 1)) &&
            level.isLoaded(center.offset(-1, 0, 1)) && level.isLoaded(center.offset(1, 0, -1))
    }

    fun check(level: Level, oven: BlockPos, facing: Direction): Check {
        val center = center(oven, facing)
        val hatch = center.above()
        var missing = 0
        var blocked = false
        for (pos in BlockPos.betweenClosed(center.offset(-1, -1, -1), center.offset(1, 1, 1))) {
            if (pos == oven) continue
            val state = level.getBlockState(pos)
            if (pos == center || pos == hatch) {
                val own = if (pos == hatch) SteelmakingBlocks.COKE_OVEN_HATCH else SteelmakingBlocks.COKE_OVEN_FLOOR
                if (!state.isAir && !state.`is`(own.get())) blocked = true
            } else if (!state.`is`(SteelmakingBlocks.FIREBRICKS.get())) {
                missing++
            }
        }
        return Check(missing, blocked)
    }
}
