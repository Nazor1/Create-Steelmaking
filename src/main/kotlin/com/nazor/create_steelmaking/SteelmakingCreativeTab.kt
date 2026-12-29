/*
 * Create: Steelmaking
 * Copyright (c) 2026 Nazor. MIT License, see LICENSE.md
 */

package com.nazor.create_steelmaking

import com.simibubi.create.AllCreativeModeTabs
import net.minecraft.core.registries.Registries
import net.minecraft.resources.ResourceKey
import net.minecraft.world.item.CreativeModeTab

object SteelmakingCreativeTab {
    private val KEY: ResourceKey<CreativeModeTab> =
        ResourceKey.create(Registries.CREATIVE_MODE_TAB, CreateSteelmakingInit.id("main"))

    // Before any items, Registrate puts them in the current default tab
    fun register() {
        val title = CreateSteelmakingInit.REGISTRATE.addRawLang("itemGroup.create_steelmaking", "Create: Steelmaking")
        CreateSteelmakingInit.REGISTRATE.defaultCreativeTab(KEY)
        CreateSteelmakingInit.REGISTRATE.generic(KEY.location().path, Registries.CREATIVE_MODE_TAB) {
            CreativeModeTab.builder()
                .title(title)
                .icon { SteelmakingBlocks.AIR_SEPARATOR.asStack() }
                .withTabsBefore(AllCreativeModeTabs.PALETTES_CREATIVE_TAB.key)
                .build()
        }.register()
    }
}
