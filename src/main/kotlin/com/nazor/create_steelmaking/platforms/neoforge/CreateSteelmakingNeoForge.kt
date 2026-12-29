/*
 * Create: Steelmaking
 * Copyright (c) 2026 Nazor. MIT License, see LICENSE.md
 */

//? if neoforge {
package com.nazor.create_steelmaking.platforms.neoforge

import com.nazor.create_steelmaking.ModPlatform
import com.nazor.create_steelmaking.CreateSteelmakingInit
import com.nazor.create_steelmaking.SteelmakingBlockEntities
import com.nazor.create_steelmaking.SteelmakingBlocks
import com.nazor.create_steelmaking.SteelmakingConfig
import com.nazor.create_steelmaking.SteelmakingPartialModels
import com.nazor.create_steelmaking.ponder.SteelmakingPonderPlugin
import com.nazor.create_steelmaking.content.coke_oven.CokeOvenBlock
import com.nazor.create_steelmaking.content.coke_oven.CokeOvenHatchBlock
import com.nazor.create_steelmaking.content.coke_oven.HiddenHatchOutline
import dev.nyon.klf.KotlinModContainer
import net.neoforged.api.distmarker.Dist
import net.neoforged.bus.api.IEventBus
import net.neoforged.fml.ModContainer
import net.neoforged.fml.ModList
import net.neoforged.fml.common.Mod
import net.neoforged.fml.config.ModConfig
import net.neoforged.neoforge.capabilities.Capabilities
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent
import net.neoforged.neoforge.common.NeoForge
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent

@Mod(/*$ annotation_id*/"create_steelmaking")
class CreateSteelmakingNeoForge(bus: IEventBus, container: ModContainer, kotlinModContainer: KotlinModContainer, dist: Dist) {
    init {
        CreateSteelmakingInit.REGISTRATE.registerEventListeners(bus)
        container.registerConfig(ModConfig.Type.SERVER, SteelmakingConfig.SPEC)
        bus.addListener(RegisterCapabilitiesEvent::class.java, ::registerCapabilities)
        CreateSteelmakingInit.entrypoint(NeoForgePlatform())
        NeoForge.EVENT_BUS.addListener(PlayerInteractEvent.RightClickBlock::class.java, CokeOvenBlock::allowSneakUse)
        if (dist.isClient) SteelmakingPartialModels.register()
        if (dist.isClient) HiddenHatchOutline.register()
        if (dist.isClient) SteelmakingPonderPlugin.register(bus)
    }

    private fun registerCapabilities(event: RegisterCapabilitiesEvent) {
        event.registerBlockEntity(
            Capabilities.FluidHandler.BLOCK, SteelmakingBlockEntities.AIR_SEPARATOR.get()
        ) { separator, side -> separator.getFluidHandler(side) }
        event.registerBlockEntity(
            Capabilities.ItemHandler.BLOCK, SteelmakingBlockEntities.COKE_OVEN.get()
        ) { oven, _ -> oven.itemHandler }
        event.registerBlock(
            Capabilities.ItemHandler.BLOCK,
            { level, pos, _, _, _ -> CokeOvenHatchBlock.HatchItemHandler(level, pos.immutable()) },
            SteelmakingBlocks.COKE_OVEN_HATCH.get()
        )
    }

    class NeoForgePlatform : ModPlatform {
        override fun getModLoader(): String {
            return "NeoForge"
        }

        override fun isModLoaded(id: String): Boolean {
            return ModList.get().isLoaded(id)
        }
    }
} //?}
