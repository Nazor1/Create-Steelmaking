/*
 * Create: Steelmaking
 * Copyright (c) 2026 Nazor. MIT License, see LICENSE.md
 */

package com.nazor.create_steelmaking.content.flat_patch

import com.mojang.serialization.Codec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.core.BlockPos
import net.minecraft.util.valueproviders.IntProvider
import net.minecraft.world.level.levelgen.feature.Feature
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration

/** One flat round layer replacing the target blocks */
class FlatPatchFeature : Feature<FlatPatchConfiguration>(FlatPatchConfiguration.CODEC) {
    override fun place(context: FeaturePlaceContext<FlatPatchConfiguration>): Boolean {
        val level = context.level()
        val random = context.random()
        val config = context.config()
        val radius = config.radius.sample(random)
        val pos = BlockPos.MutableBlockPos()
        var placed = false
        for (x in -radius..radius) {
            for (z in -radius..radius) {
                if (x * x + z * z > radius * radius) continue
                pos.setWithOffset(context.origin(), x, 0, z)
                val state = level.getBlockState(pos)
                val target = config.targetStates.firstOrNull { it.target.test(state, random) } ?: continue
                level.setBlock(pos, target.state, 2)
                placed = true
            }
        }
        return placed
    }
}

/** Ore settings plus a radius, so EMI Ores lists the patch */
class FlatPatchConfiguration(targets: List<TargetBlockState>, val radius: IntProvider) :
    OreConfiguration(targets, blocksInCircle(radius.maxValue)) {
    companion object {
        val CODEC: Codec<FlatPatchConfiguration> = RecordCodecBuilder.create { instance ->
            instance.group(
                OreConfiguration.TargetBlockState.CODEC.listOf().fieldOf("targets").forGetter { it.targetStates },
                IntProvider.codec(0, 8).fieldOf("radius").forGetter { it.radius }
            ).apply(instance, ::FlatPatchConfiguration)
        }

        // Ore size shown by recipe viewers
        private fun blocksInCircle(radius: Int): Int =
            (-radius..radius).sumOf { x -> (-radius..radius).count { z -> x * x + z * z <= radius * radius } }
    }
}
