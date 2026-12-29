/*
 * Create: Steelmaking
 * Copyright (c) 2026 Nazor. MIT License, see LICENSE.md
 */

package com.nazor.create_steelmaking.content.air_separator

import com.mojang.blaze3d.vertex.PoseStack
import com.nazor.create_steelmaking.SteelmakingPartialModels
import com.simibubi.create.AllPartialModels
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer
import com.simibubi.create.content.kinetics.base.KineticBlockEntityVisual
import com.simibubi.create.content.kinetics.base.RotatingInstance
import com.simibubi.create.foundation.render.AllInstanceTypes
import dev.engine_room.flywheel.api.instance.Instance
import dev.engine_room.flywheel.api.visualization.VisualizationContext
import dev.engine_room.flywheel.api.visualization.VisualizationManager
import dev.engine_room.flywheel.lib.model.Models
import net.createmod.catnip.animation.AnimationTickHolder
import net.createmod.catnip.render.CachedBuffers
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.RenderType
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider
import net.minecraft.core.Direction
import java.util.function.Consumer

/** Half shaft in the bottom opening and the fan on top. */
class AirSeparatorRenderer(context: BlockEntityRendererProvider.Context) :
    KineticBlockEntityRenderer<AirSeparatorBlockEntity>(context) {

    override fun renderSafe(
        be: AirSeparatorBlockEntity, partialTicks: Float, ms: PoseStack, buffer: MultiBufferSource,
        light: Int, overlay: Int
    ) {
        val level = be.level ?: return
        if (VisualizationManager.supportsVisualization(level)) return

        val vertices = buffer.getBuffer(RenderType.cutoutMipped())
        val shaft = CachedBuffers.partialFacing(AllPartialModels.SHAFT_HALF, be.blockState, Direction.DOWN)
        standardKineticRotationTransform(shaft, be, light).renderInto(ms, vertices)

        val degrees = AnimationTickHolder.getRenderTime(level) * be.getFanSpeed() * 3f / 10f % 360f
        val fan = CachedBuffers.partial(SteelmakingPartialModels.AIR_SEPARATOR_FAN, be.blockState)
        kineticRotationTransform(fan, be, Direction.Axis.Y, Math.toRadians(degrees.toDouble()).toFloat(), light)
            .renderInto(ms, vertices)
    }
}

/** Flywheel version of [AirSeparatorRenderer]. */
class AirSeparatorVisual(context: VisualizationContext, blockEntity: AirSeparatorBlockEntity, partialTick: Float) :
    KineticBlockEntityVisual<AirSeparatorBlockEntity>(context, blockEntity, partialTick) {

    private val shaft: RotatingInstance = instancerProvider()
        .instancer(AllInstanceTypes.ROTATING, Models.partial(AllPartialModels.SHAFT_HALF))
        .createInstance()
    private val fan: RotatingInstance = instancerProvider()
        .instancer(AllInstanceTypes.ROTATING, Models.partial(SteelmakingPartialModels.AIR_SEPARATOR_FAN))
        .createInstance()

    init {
        shaft.setup(blockEntity).setPosition(visualPosition).rotateToFace(Direction.SOUTH, Direction.DOWN).setChanged()
        fan.setup(blockEntity, blockEntity.getFanSpeed()).setPosition(visualPosition).setChanged()
    }

    override fun update(partialTick: Float) {
        shaft.setup(blockEntity).setChanged()
        fan.setup(blockEntity, blockEntity.getFanSpeed()).setChanged()
    }

    override fun updateLight(partialTick: Float) = relight(shaft, fan)

    override fun _delete() {
        shaft.delete()
        fan.delete()
    }

    override fun collectCrumblingInstances(consumer: Consumer<Instance?>) {
        consumer.accept(shaft)
        consumer.accept(fan)
    }
}
