/*
 * Create: Steelmaking
 * Copyright (c) 2026 Nazor. MIT License, see LICENSE.md
 */

package com.nazor.create_steelmaking

import net.neoforged.neoforge.common.ModConfigSpec

/** Server config, synced to clients. */
object SteelmakingConfig {
    private val builder = ModConfigSpec.Builder()

    private val showHiddenContentValue: ModConfigSpec.BooleanValue = builder
        .comment("Development switch: show all content that is normally hidden until another mod requests it.")
        .define("showHiddenContent", false)

    val SPEC: ModConfigSpec = builder.build()

    // Not loaded outside a world
    val showHiddenContent: Boolean
        get() = SPEC.isLoaded && showHiddenContentValue.get()
}
