/*
 * Create: Steelmaking
 * Copyright (c) 2026 Nazor. MIT License, see LICENSE.md
 */

package com.nazor.create_steelmaking

import com.nazor.create_steelmaking.content.air_separator.AirSeparatorBlockEntity
import com.nazor.create_steelmaking.content.air_separator.AirSeparatorRenderer
import com.nazor.create_steelmaking.content.coke_oven.CokeOvenBlockEntity
import com.nazor.create_steelmaking.content.coke_oven.CokeOvenRenderer
import com.nazor.create_steelmaking.content.coke_oven.CokeOvenVisual
import com.nazor.create_steelmaking.content.air_separator.AirSeparatorVisual
import com.tterrag.registrate.util.entry.BlockEntityEntry
import com.tterrag.registrate.util.nullness.NonNullFunction
import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer

object SteelmakingBlockEntities {
    val AIR_SEPARATOR: BlockEntityEntry<AirSeparatorBlockEntity> = CreateSteelmakingInit.REGISTRATE
        .blockEntity("air_separator", ::AirSeparatorBlockEntity)
        // Renderer is the fallback without Flywheel
        .visual({ SimpleBlockEntityVisualizer.Factory(::AirSeparatorVisual) }, false)
        .validBlocks(SteelmakingBlocks.AIR_SEPARATOR)
        .renderer { NonNullFunction(::AirSeparatorRenderer) }
        .register()

    val COKE_OVEN: BlockEntityEntry<CokeOvenBlockEntity> = CreateSteelmakingInit.REGISTRATE
        .blockEntity("coke_oven", ::CokeOvenBlockEntity)
        // Renderer is the fallback without Flywheel
        .visual({ SimpleBlockEntityVisualizer.Factory(::CokeOvenVisual) }, false)
        .validBlocks(SteelmakingBlocks.COKE_OVEN)
        .renderer { NonNullFunction(::CokeOvenRenderer) }
        .register()

    // Load this class
    fun register() {}
}
