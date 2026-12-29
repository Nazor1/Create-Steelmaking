/*
 * Create: Steelmaking
 * Copyright (c) 2026 Nazor. MIT License, see LICENSE.md
 */

package com.nazor.create_steelmaking

import dev.engine_room.flywheel.lib.model.baked.PartialModel

object SteelmakingPartialModels {
    val AIR_SEPARATOR_FAN: PartialModel = PartialModel.of(CreateSteelmakingInit.id("block/air_separator_fan"))

    val COKE_OVEN_DOOR: PartialModel = PartialModel.of(CreateSteelmakingInit.id("block/coke_oven_door"))

    // Load this class
    fun register() {}
}
