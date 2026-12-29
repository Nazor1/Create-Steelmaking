/*
 * Create: Steelmaking
 * Copyright (c) 2026 Nazor. MIT License, see LICENSE.md
 */

package com.nazor.create_steelmaking

import com.mojang.serialization.DataResult
import com.mojang.serialization.MapCodec
import com.nazor.create_steelmaking.content.coke_oven.CokingRecipe
import com.tterrag.registrate.util.entry.RegistryEntry
import net.minecraft.core.registries.Registries
import net.minecraft.world.item.crafting.RecipeSerializer
import net.minecraft.world.item.crafting.RecipeType
import net.minecraft.world.item.crafting.SimpleCookingSerializer

object SteelmakingRecipes {
    val COKING_TYPE: RegistryEntry<RecipeType<*>, RecipeType<CokingRecipe>> = CreateSteelmakingInit.REGISTRATE
        .simple<RecipeType<*>, RecipeType<CokingRecipe>>("coking", Registries.RECIPE_TYPE) {
            RecipeType.simple(CreateSteelmakingInit.id("coking"))
        }

    val COKING_SERIALIZER: RegistryEntry<RecipeSerializer<*>, SimpleCookingSerializer<CokingRecipe>> =
        CreateSteelmakingInit.REGISTRATE
            .simple<RecipeSerializer<*>, SimpleCookingSerializer<CokingRecipe>>("coking", Registries.RECIPE_SERIALIZER) {
                cokingSerializer()
            }

    // Load this class
    fun register() {}

    // No default time, "cookingtime" is required
    private fun cokingSerializer() = object : SimpleCookingSerializer<CokingRecipe>(::CokingRecipe, 0) {
        private val timed = super.codec().validate { recipe ->
            if (recipe.cookingTime > 0) DataResult.success(recipe)
            else DataResult.error { "Coking recipe needs a cookingtime above 0" }
        }

        override fun codec(): MapCodec<CokingRecipe> = timed
    }
}
