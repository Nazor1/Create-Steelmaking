//? if fabric {
/*package com.nazor.create_steelmaking.platforms.fabric

import com.nazor.create_steelmaking.ModPlatform
import com.nazor.create_steelmaking.CreateSteelmakingInit
import net.fabricmc.api.ModInitializer
import net.fabricmc.loader.api.FabricLoader

class CreateSteelmakingFabric : ModInitializer {
    override fun onInitialize() {
        CreateSteelmakingInit.entrypoint(FabricPlatform())
    }

    class FabricPlatform : ModPlatform {
        override fun getModLoader(): String {
            return "Fabric"
        }

        override fun isModLoaded(id: String): Boolean {
            return FabricLoader.getInstance().isModLoaded(id)
        }
    }
}
*///?}