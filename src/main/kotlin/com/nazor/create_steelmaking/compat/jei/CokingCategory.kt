/*
 * Create: Steelmaking
 * Copyright (c) 2026 Nazor. MIT License, see LICENSE.md
 */

package com.nazor.create_steelmaking.compat.jei

import com.nazor.create_steelmaking.CreateSteelmakingInit
import com.nazor.create_steelmaking.SteelmakingBlocks
import com.nazor.create_steelmaking.content.coke_oven.CokingRecipe
import com.simibubi.create.compat.jei.category.CreateRecipeCategory
import com.simibubi.create.foundation.gui.AllGuiTextures
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder
import mezz.jei.api.gui.ingredient.IRecipeSlotsView
import mezz.jei.api.gui.drawable.IDrawable
import mezz.jei.api.gui.drawable.IDrawableAnimated
import mezz.jei.api.gui.placement.HorizontalAlignment
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder
import mezz.jei.api.helpers.IGuiHelper
import mezz.jei.api.recipe.IFocusGroup
import mezz.jei.api.recipe.RecipeType
import mezz.jei.api.recipe.category.IRecipeCategory
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.core.RegistryAccess
import net.minecraft.network.chat.Component
import net.minecraft.world.item.crafting.RecipeHolder

class CokingCategory(private val guiHelper: IGuiHelper) : IRecipeCategory<RecipeHolder<CokingRecipe>> {
    private val icon = guiHelper.createDrawableItemStack(SteelmakingBlocks.COKE_OVEN.asStack())

    override fun getRecipeType(): RecipeType<RecipeHolder<CokingRecipe>> = TYPE

    override fun getTitle(): Component = Component.translatable("create_steelmaking.coking.title")

    override fun getWidth(): Int = 158

    override fun getHeight(): Int = 80

    override fun getIcon(): IDrawable = icon

    override fun setRecipe(builder: IRecipeLayoutBuilder, recipe: RecipeHolder<CokingRecipe>, focuses: IFocusGroup) {
        // Coal drops in from above, Coke leaves to the side, like the millstone page
        builder.addInputSlot(20, 5).setBackground(CreateRecipeCategory.getRenderedSlot(), -1, -1)
            .addIngredients(recipe.value().ingredients[0])
        builder.addOutputSlot(122, 32).setBackground(CreateRecipeCategory.getRenderedSlot(), -1, -1)
            .addItemStack(recipe.value().getResultItem(RegistryAccess.EMPTY))
    }

    override fun draw(
        recipe: RecipeHolder<CokingRecipe>, recipeSlotsView: IRecipeSlotsView, graphics: GuiGraphics,
        mouseX: Double, mouseY: Double
    ) {
        AllGuiTextures.JEI_DOWN_ARROW.render(graphics, 49, 3)
    }

    override fun createRecipeExtras(
        builder: IRecipeExtrasBuilder, recipe: RecipeHolder<CokingRecipe>, focuses: IFocusGroup
    ) {
        val oven = AnimatedCokeOven()
        val progress = guiHelper.createAnimatedDrawable(
            guiHelper.recipeArrowFilled, oven.arrowTimer, IDrawableAnimated.StartDirection.LEFT
        )
        builder.addDrawable(oven, 37, 15)
        builder.addRecipeArrow(92, 32)
        builder.addDrawable(progress, 92, 32)
        val time = Component.translatable("create_steelmaking.coking.seconds", recipe.value().timeInSeconds())
        // Time under the oven, XP under the output, level with each other
        addLabel(builder, time, 32, 70, 60)
        val experience = recipe.value().experience
        if (experience <= 0) return
        val points = Component.translatable("create_steelmaking.coking.experience", experience.toString())
        addLabel(builder, points, 110, 70, 40)
    }

    private fun addLabel(builder: IRecipeExtrasBuilder, text: Component, x: Int, y: Int, boxWidth: Int) {
        builder.addText(text, boxWidth, 10)
            .setPosition(x, y)
            .setTextAlignment(HorizontalAlignment.CENTER)
            .setColor(0xFF808080.toInt())
    }

    companion object {
        val TYPE: RecipeType<RecipeHolder<CokingRecipe>> =
            RecipeType.createRecipeHolderType(CreateSteelmakingInit.id("coking"))
    }
}
