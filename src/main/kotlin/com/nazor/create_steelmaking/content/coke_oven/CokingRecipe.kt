/*
 * Create: Steelmaking
 * Copyright (c) 2026 Nazor. MIT License, see LICENSE.md
 */

package com.nazor.create_steelmaking.content.coke_oven

import com.nazor.create_steelmaking.SteelmakingRecipes
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.crafting.AbstractCookingRecipe
import net.minecraft.world.item.crafting.CookingBookCategory
import net.minecraft.world.item.crafting.Ingredient
import net.minecraft.world.item.crafting.RecipeSerializer
import java.math.BigDecimal

class CokingRecipe(
    group: String,
    category: CookingBookCategory,
    ingredient: Ingredient,
    result: ItemStack,
    experience: Float,
    cookingTime: Int
) : AbstractCookingRecipe(
    SteelmakingRecipes.COKING_TYPE.get(), group, category, ingredient, result, experience, cookingTime
) {
    override fun getSerializer(): RecipeSerializer<*> = SteelmakingRecipes.COKING_SERIALIZER.get()

    // Cooking time for recipe viewers, like "180" or "1.5"
    fun timeInSeconds(): String = BigDecimal.valueOf(cookingTime * 5L, 2).stripTrailingZeros().toPlainString()

    // Stays out of the recipe book
    override fun isSpecial(): Boolean = true
}
