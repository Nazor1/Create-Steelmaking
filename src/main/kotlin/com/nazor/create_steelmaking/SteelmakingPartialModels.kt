package com.nazor.create_steelmaking

import dev.engine_room.flywheel.lib.model.baked.PartialModel

object SteelmakingPartialModels {
    val AIR_SEPARATOR_FAN: PartialModel = PartialModel.of(CreateSteelmakingInit.id("block/air_separator_fan"))

    // Load this class
    fun register() {}
}
