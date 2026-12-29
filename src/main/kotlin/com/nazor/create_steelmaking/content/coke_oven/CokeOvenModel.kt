/*
 * Create: Steelmaking
 * Copyright (c) 2026 Nazor. MIT License, see LICENSE.md
 */

package com.nazor.create_steelmaking.content.coke_oven

import net.minecraft.client.renderer.RenderType
import net.minecraft.client.resources.model.BakedModel
import net.minecraft.world.level.block.state.BlockState
import net.neoforged.neoforge.client.model.BakedModelWrapper
import net.neoforged.neoforge.client.model.data.ModelData
import net.neoforged.neoforge.common.util.TriState

/** Keeps smooth lighting while lit, glowing blocks lose it otherwise */
class CokeOvenModel(model: BakedModel) : BakedModelWrapper<BakedModel>(model) {
    override fun useAmbientOcclusion(state: BlockState, data: ModelData, renderType: RenderType?): TriState =
        TriState.TRUE
}
