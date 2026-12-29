/*
 * Create: Steelmaking
 * Copyright (c) 2026 Nazor. MIT License, see LICENSE.md
 */

package com.nazor.create_steelmaking

import com.nazor.create_steelmaking.content.coke_oven.CokeOvenBlockEntity
import com.simibubi.create.foundation.data.CreateRegistrate
import com.simibubi.create.foundation.item.ItemDescription
import com.simibubi.create.foundation.item.KineticStats
import com.simibubi.create.foundation.item.TooltipModifier
import net.createmod.catnip.lang.FontHelper
import net.minecraft.resources.ResourceLocation
import org.slf4j.Logger
import org.slf4j.LoggerFactory

object CreateSteelmakingInit {
    const val MOD_ID: String = /*$ mod_id*/"create_steelmaking"
    @JvmField
    val LOGGER: Logger = LoggerFactory.getLogger("CreateSteelmaking")
    lateinit var PLATFORM: ModPlatform
    @JvmField
    var REGISTRATE: CreateRegistrate = CreateRegistrate.create(MOD_ID)

    @JvmStatic
    fun entrypoint(platform: ModPlatform) {
        PLATFORM = platform
        LOGGER.info("Started mod in ${PLATFORM.getModLoader()} loader")

        // Hold Shift description, stress info
        REGISTRATE.setTooltipModifierFactory { item ->
            // Uncached, hidden content can change
            TooltipModifier { context ->
                ItemDescription.create(item, FontHelper.Palette.STANDARD_CREATE)
                    ?.let { context.toolTip.addAll(1, it.currentLines) }
            }.andThen(TooltipModifier.mapNull(KineticStats.create(item)))
        }
        SteelmakingCreativeTab.register()
        SteelmakingFluids.register()
        SteelmakingItems.register()
        SteelmakingRecipes.register()
        SteelmakingFeatures.register()
        CokeOvenBlockEntity.registerLang()
        SteelmakingBlocks.register()
        SteelmakingBlockEntities.register()
        //? if fabric
        //REGISTRATE.register();
    }

    fun id(path: String): ResourceLocation = ResourceLocation.fromNamespaceAndPath(MOD_ID, path)
}
