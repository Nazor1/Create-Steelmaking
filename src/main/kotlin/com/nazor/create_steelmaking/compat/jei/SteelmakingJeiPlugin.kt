/*
 * Create: Steelmaking
 * Copyright (c) 2026 Nazor. MIT License, see LICENSE.md
 */

package com.nazor.create_steelmaking.compat.jei

import com.nazor.create_steelmaking.CreateSteelmakingInit
import com.nazor.create_steelmaking.HiddenContent
import com.nazor.create_steelmaking.SteelmakingBlocks
import com.nazor.create_steelmaking.SteelmakingRecipes
import com.nazor.create_steelmaking.SteelmakingFluids
import mezz.jei.api.IModPlugin
import mezz.jei.api.JeiPlugin
import mezz.jei.api.neoforge.NeoForgeTypes
import mezz.jei.api.registration.IRecipeCatalystRegistration
import mezz.jei.api.registration.IRecipeCategoryRegistration
import mezz.jei.api.registration.IRecipeRegistration
import mezz.jei.api.runtime.IJeiRuntime
import net.minecraft.client.Minecraft
import net.minecraft.resources.ResourceLocation

@JeiPlugin
class SteelmakingJeiPlugin : IModPlugin {
    override fun getPluginUid(): ResourceLocation = CreateSteelmakingInit.id("jei_plugin")

    override fun registerCategories(registration: IRecipeCategoryRegistration) {
        registration.addRecipeCategories(CokingCategory(registration.jeiHelpers.guiHelper))
    }

    override fun registerRecipes(registration: IRecipeRegistration) {
        val level = Minecraft.getInstance().level ?: return
        registration.addRecipes(
            CokingCategory.TYPE, level.recipeManager.getAllRecipesFor(SteelmakingRecipes.COKING_TYPE.get())
        )
    }

    override fun registerRecipeCatalysts(registration: IRecipeCatalystRegistration) {
        registration.addRecipeCatalyst(SteelmakingBlocks.COKE_OVEN.asStack(), CokingCategory.TYPE)
    }

    // JEI lists every registered fluid
    override fun onRuntimeAvailable(jeiRuntime: IJeiRuntime) {
        if (HiddenContent.isNitrogenVisible) return
        val nitrogen = SteelmakingFluids.NITROGEN.get().source

        val ingredients = jeiRuntime.ingredientManager
        val hidden = ingredients.getAllIngredients(NeoForgeTypes.FLUID_STACK).filter { it.fluid.isSame(nitrogen) }
        if (hidden.isNotEmpty()) ingredients.removeIngredientsAtRuntime(NeoForgeTypes.FLUID_STACK, hidden)
    }
}
