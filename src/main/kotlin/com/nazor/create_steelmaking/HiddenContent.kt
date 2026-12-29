/*
 * Create: Steelmaking
 * Copyright (c) 2026 Nazor. MIT License, see LICENSE.md
 */

package com.nazor.create_steelmaking

import net.minecraft.core.registries.Registries
import net.minecraft.tags.TagKey
import net.minecraft.world.level.material.Fluid

/**
 * Hidden until a mod or datapack ships `data/create_steelmaking/tags/fluid/requested/nitrogen.json`:
 * `{ "values": [{ "id": "create_steelmaking:nitrogen", "required": false }] }`
 */
object HiddenContent {
    val REQUESTED_NITROGEN: TagKey<Fluid> =
        TagKey.create(Registries.FLUID, CreateSteelmakingInit.id("requested/nitrogen"))

    @Suppress("DEPRECATION")
    val isNitrogenVisible: Boolean
        get() = SteelmakingConfig.showHiddenContent || SteelmakingFluids.NITROGEN.get().source.`is`(REQUESTED_NITROGEN)
}
