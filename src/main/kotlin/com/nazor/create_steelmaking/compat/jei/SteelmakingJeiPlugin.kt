package com.nazor.create_steelmaking.compat.jei

import com.nazor.create_steelmaking.CreateSteelmakingInit
import com.nazor.create_steelmaking.HiddenContent
import com.nazor.create_steelmaking.SteelmakingFluids
import mezz.jei.api.IModPlugin
import mezz.jei.api.JeiPlugin
import mezz.jei.api.neoforge.NeoForgeTypes
import mezz.jei.api.runtime.IJeiRuntime
import net.minecraft.resources.ResourceLocation

@JeiPlugin
class SteelmakingJeiPlugin : IModPlugin {
    override fun getPluginUid(): ResourceLocation = CreateSteelmakingInit.id("jei_plugin")

    // JEI lists every registered fluid
    override fun onRuntimeAvailable(jeiRuntime: IJeiRuntime) {
        if (HiddenContent.isNitrogenVisible) return
        val nitrogen = SteelmakingFluids.NITROGEN.get().source

        val ingredients = jeiRuntime.ingredientManager
        val hidden = ingredients.getAllIngredients(NeoForgeTypes.FLUID_STACK).filter { it.fluid.isSame(nitrogen) }
        if (hidden.isNotEmpty()) ingredients.removeIngredientsAtRuntime(NeoForgeTypes.FLUID_STACK, hidden)
    }
}
