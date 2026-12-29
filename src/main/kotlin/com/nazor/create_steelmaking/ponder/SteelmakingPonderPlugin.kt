/*
 * Create: Steelmaking
 * Copyright (c) 2026 Nazor. MIT License, see LICENSE.md
 */

package com.nazor.create_steelmaking.ponder

import com.nazor.create_steelmaking.CreateSteelmakingInit
import com.nazor.create_steelmaking.SteelmakingBlocks
import com.tterrag.registrate.providers.ProviderType
import net.createmod.ponder.api.registration.PonderPlugin
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper
import net.createmod.ponder.foundation.PonderIndex
import net.minecraft.resources.ResourceLocation
import net.neoforged.bus.api.IEventBus
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent

/** Client only */
object SteelmakingPonderPlugin : PonderPlugin {
    override fun getModId(): String = CreateSteelmakingInit.MOD_ID

    override fun registerScenes(helper: PonderSceneRegistrationHelper<ResourceLocation>) {
        helper.addStoryBoard(SteelmakingBlocks.COKE_OVEN.id, "coke_oven", ::cokeOvenScene)
    }

    fun register(bus: IEventBus) {
        bus.addListener(FMLClientSetupEvent::class.java) { PonderIndex.addPlugin(this) }
        // Scene text for the lang file
        CreateSteelmakingInit.REGISTRATE.addDataGenerator(ProviderType.LANG) { provider ->
            PonderIndex.addPlugin(this)
            PonderIndex.getLangAccess().provideLang(CreateSteelmakingInit.MOD_ID) { key, text ->
                provider.add(key, text)
            }
        }
    }
}
