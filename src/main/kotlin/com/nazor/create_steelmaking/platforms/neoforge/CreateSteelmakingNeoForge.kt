//? if neoforge {
package com.nazor.create_steelmaking.platforms.neoforge

import com.nazor.create_steelmaking.ModPlatform
import com.nazor.create_steelmaking.CreateSteelmakingInit
import com.nazor.create_steelmaking.platforms.neoforge.data.NeoForgeDatagen
import dev.nyon.klf.KotlinModContainer
import net.neoforged.api.distmarker.Dist
import net.neoforged.bus.api.IEventBus
import net.neoforged.fml.ModContainer
import net.neoforged.fml.ModList
import net.neoforged.fml.common.Mod

@Mod(/*$ annotation_id*/"create_steelmaking")
class CreateSteelmakingNeoForge(bus: IEventBus, container: ModContainer, kotlinModContainer: KotlinModContainer, dist: Dist) {
    init {
        CreateSteelmakingInit.REGISTRATE.registerEventListeners(bus)
        // Uncomment for datagen
//        bus.addListener(NeoForgeDatagen::onGatherData)
        CreateSteelmakingInit.entrypoint(NeoForgePlatform())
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