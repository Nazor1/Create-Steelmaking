/*
 * Create: Steelmaking
 * Copyright (c) 2026 Nazor. MIT License, see LICENSE.md
 */

package com.nazor.create_steelmaking.content.coke_oven

import net.minecraft.client.Minecraft
import net.neoforged.neoforge.client.event.RenderHighlightEvent
import net.neoforged.neoforge.common.NeoForge

/** No outline on the oven's top hole block */
object HiddenHatchOutline {
    fun register() {
        NeoForge.EVENT_BUS.addListener(RenderHighlightEvent.Block::class.java) { event ->
            val level = Minecraft.getInstance().level
            if (level?.getBlockState(event.target.blockPos)?.block is CokeOvenHatchBlock) event.isCanceled = true
        }
    }
}
