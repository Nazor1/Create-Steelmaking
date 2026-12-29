/*
 * Create: Steelmaking
 * Copyright (c) 2026 Nazor. MIT License, see LICENSE.md
 */

package com.nazor.create_steelmaking

import com.nazor.create_steelmaking.content.flat_patch.FlatPatchFeature
import com.tterrag.registrate.util.entry.RegistryEntry
import net.minecraft.core.registries.Registries
import net.minecraft.world.level.levelgen.feature.Feature

object SteelmakingFeatures {
    val FLAT_PATCH: RegistryEntry<Feature<*>, FlatPatchFeature> = CreateSteelmakingInit.REGISTRATE
        .simple<Feature<*>, FlatPatchFeature>("flat_patch", Registries.FEATURE) { FlatPatchFeature() }

    // Load this class
    fun register() {}
}
