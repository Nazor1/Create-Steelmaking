/*
 * Create: Steelmaking
 * Copyright (c) 2026 Nazor. MIT License, see LICENSE.md
 */

package com.nazor.create_steelmaking

import com.tterrag.registrate.providers.RegistrateRecipeProvider
import com.tterrag.registrate.util.entry.ItemEntry
import net.minecraft.data.recipes.RecipeCategory
import net.minecraft.data.recipes.SimpleCookingRecipeBuilder
import net.minecraft.resources.ResourceLocation
import net.minecraft.tags.ItemTags
import net.minecraft.world.item.Item
import net.minecraft.world.item.crafting.Ingredient

object SteelmakingItems {
    private val COAL_COKE_TAG = ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "coal_coke"))

    val FIRECLAY_BALL: ItemEntry<Item> = CreateSteelmakingInit.REGISTRATE
        .item("fireclay_ball", ::Item)
        .register()

    val FIREBRICK: ItemEntry<Item> = CreateSteelmakingInit.REGISTRATE
        .item("firebrick", ::Item)
        .recipe { context, provider ->
            SimpleCookingRecipeBuilder
                .smelting(Ingredient.of(FIRECLAY_BALL.get()), RecipeCategory.MISC, context.get(), 0.3f, 200)
                .unlockedBy("has_fireclay_ball", RegistrateRecipeProvider.has(FIRECLAY_BALL.get()))
                .save(provider)
        }
        .register()

    // Burn time: neoforge furnace_fuels data map
    val COAL_COKE: ItemEntry<Item> = CreateSteelmakingInit.REGISTRATE
        .item("coal_coke", ::Item)
        .tag(COAL_COKE_TAG)
        .register()

    // Load this class
    fun register() {
        // Tag name for recipe viewers
        CreateSteelmakingInit.REGISTRATE.addRawLang("tag.item.c.coal_coke", "Coal Coke")
    }
}
