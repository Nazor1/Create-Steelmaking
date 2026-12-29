/*
 * Create: Steelmaking
 * Copyright (c) 2026 Nazor. MIT License, see LICENSE.md
 */

package com.nazor.create_steelmaking.compat.jei

import com.mojang.math.Axis
import com.nazor.create_steelmaking.SteelmakingBlocks
import com.nazor.create_steelmaking.SteelmakingPartialModels
import com.nazor.create_steelmaking.content.coke_oven.CokeOvenBlock
import com.nazor.create_steelmaking.content.coke_oven.DOOR_HINGE
import com.nazor.create_steelmaking.content.coke_oven.DOOR_OPEN_ANGLE
import com.simibubi.create.compat.jei.category.animations.AnimatedKinetics
import com.simibubi.create.foundation.gui.AllGuiTextures
import mezz.jei.api.gui.ITickTimer
import net.createmod.catnip.animation.AnimationTickHolder
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.core.Direction
import net.minecraft.util.Mth
import net.minecraft.world.level.block.HorizontalDirectionalBlock

/** A lit 3x3x3 oven */
class AnimatedCokeOven : AnimatedKinetics() {
    // A new one is made each time the page opens
    private val openedAt = AnimationTickHolder.getRenderTime()

    override fun draw(graphics: GuiGraphics, xOffset: Int, yOffset: Int) {
        val pose = graphics.pose()
        // Create's shadow, centered on the base
        AllGuiTextures.JEI_SHADOW.render(graphics, xOffset + width / 2 - 26, yOffset + 37)

        pose.pushPose()
        // Same viewing angle as Create's recipe pages
        pose.translate(xOffset + width / 2f, yOffset + height / 2f, 200f)
        pose.mulPose(Axis.XP.rotationDegrees(-15.5f))
        pose.mulPose(Axis.YP.rotationDegrees(22.5f))
        pose.scale(BLOCK_SIZE, BLOCK_SIZE, BLOCK_SIZE)
        // Middle of the oven on that point, screen y points down
        pose.translate(-1.5f, 1.5f, -1.5f)

        val bricks = SteelmakingBlocks.FIREBRICKS.defaultState
        val front = SteelmakingBlocks.COKE_OVEN.defaultState
            .setValue(HorizontalDirectionalBlock.FACING, Direction.SOUTH)
            .setValue(CokeOvenBlock.LIT, true)
        for (x in 0..2) for (y in 0..2) for (z in 0..2) {
            // Empty center and top center
            if (x == 1 && z == 1 && y > 0) continue
            val state = if (x == 1 && y == 1 && z == 2) front else bricks
            blockElement(state).atLocal(x.toDouble(), -y.toDouble(), z.toDouble()).render(graphics)
        }

        // Door, turned to the front and swung on its hinge
        pose.translate(1f, -1f, 2f)
        pose.translate(0.5f, 0f, 0.5f)
        pose.mulPose(Axis.YP.rotationDegrees(180f))
        pose.translate(-0.5f, 0f, -0.5f)
        pose.translate(DOOR_HINGE, 0f, 0f)
        pose.mulPose(Axis.YP.rotationDegrees(doorSwing() * DOOR_OPEN_ANGLE))
        pose.translate(-DOOR_HINGE, 0f, 0f)
        blockElement(SteelmakingPartialModels.COKE_OVEN_DOOR).render(graphics)
        pose.popPose()
    }

    /** 0 closed to 1 open */
    private fun doorSwing(): Float {
        val time = loopTime()
        return Mth.clamp((time - OPENS_AT) / SWING, 0f, 1f) - Mth.clamp((time - CLOSES_AT) / SWING, 0f, 1f)
    }

    /** Fills the arrow, full as the door opens */
    val arrowTimer = object : ITickTimer {
        // JEI hides this many pixels from the right
        override fun getValue(): Int =
            ARROW_WIDTH - (loopTime().coerceAtMost(OPENS_AT) / OPENS_AT * ARROW_WIDTH).toInt()

        override fun getMaxValue(): Int = ARROW_WIDTH
    }

    private fun loopTime(): Float = (AnimationTickHolder.getRenderTime() - openedAt).mod(LOOP)

    private companion object {
        const val BLOCK_SIZE = 12f
        const val ARROW_WIDTH = 24

        // Door timing in ticks
        const val LOOP = 140f
        const val OPENS_AT = 100f
        const val CLOSES_AT = 128f
        const val SWING = 8f
    }
}
