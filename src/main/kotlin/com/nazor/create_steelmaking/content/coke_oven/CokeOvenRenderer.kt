/*
 * Create: Steelmaking
 * Copyright (c) 2026 Nazor. MIT License, see LICENSE.md
 */

package com.nazor.create_steelmaking.content.coke_oven

import com.mojang.blaze3d.vertex.PoseStack
import com.nazor.create_steelmaking.SteelmakingPartialModels
import com.simibubi.create.foundation.blockEntity.renderer.SafeBlockEntityRenderer
import dev.engine_room.flywheel.api.instance.Instance
import dev.engine_room.flywheel.api.visual.DynamicVisual
import dev.engine_room.flywheel.api.visualization.VisualizationContext
import dev.engine_room.flywheel.api.visualization.VisualizationManager
import dev.engine_room.flywheel.lib.instance.InstanceTypes
import dev.engine_room.flywheel.lib.instance.TransformedInstance
import dev.engine_room.flywheel.lib.model.Models
import dev.engine_room.flywheel.lib.transform.Affine
import dev.engine_room.flywheel.lib.visual.AbstractBlockEntityVisual
import dev.engine_room.flywheel.lib.visual.SimpleDynamicVisual
import net.createmod.catnip.render.CachedBuffers
import net.createmod.ponder.api.level.PonderLevel
import net.minecraft.client.Minecraft
import net.minecraft.client.ParticleStatus
import net.minecraft.client.renderer.LevelRenderer
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.RenderType
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider
import net.minecraft.core.BlockPos
import net.minecraft.util.RandomSource
import net.minecraft.world.level.Level
import net.minecraft.world.phys.Vec3
import java.util.function.Consumer
import kotlin.math.PI

internal const val DOOR_HINGE = 13f / 16f
internal const val DOOR_OPEN_ANGLE = -100f

private const val SMOKE_RANGE = 32.0

/** Campfire smoke ignores distance and the Particles setting on its own */
fun showsSmoke(level: Level, pos: BlockPos, random: RandomSource): Boolean {
    val client = Minecraft.getInstance()
    val particles = client.options.particles().get()
    if (particles == ParticleStatus.MINIMAL) return false
    if (particles == ParticleStatus.DECREASED && random.nextInt(3) == 0) return false
    // Ponder has its own coordinates, far from the player
    if (level is PonderLevel) return true
    // Sable corrects entity distances for ships, not camera ones
    val viewer = client.cameraEntity ?: return false
    return viewer.distanceToSqr(Vec3.atCenterOf(pos)) < SMOKE_RANGE * SMOKE_RANGE
}

/** Turns the north facing door model to the front and swings it on its hinge */
private fun <T : Affine<T>> T.swingDoor(oven: CokeOvenBlockEntity, partialTicks: Float): T {
    val yaw = (180f - oven.facing.toYRot()) * PI.toFloat() / 180f
    val swing = oven.door.getValue(partialTicks) * DOOR_OPEN_ANGLE * PI.toFloat() / 180f
    rotateYCentered(yaw)
    translate(DOOR_HINGE, 0f, 0f)
    rotateY(swing)
    translate(-DOOR_HINGE, 0f, 0f)
    return this
}

class CokeOvenRenderer(context: BlockEntityRendererProvider.Context) : SafeBlockEntityRenderer<CokeOvenBlockEntity>() {

    override fun renderSafe(
        be: CokeOvenBlockEntity, partialTicks: Float, ms: PoseStack, buffer: MultiBufferSource,
        light: Int, overlay: Int
    ) {
        val level = be.level ?: return
        if (VisualizationManager.supportsVisualization(level)) return

        // The oven itself is opaque, light comes from in front
        CachedBuffers.partial(SteelmakingPartialModels.COKE_OVEN_DOOR, be.blockState)
            .swingDoor(be, partialTicks)
            .light<net.createmod.catnip.render.SuperByteBuffer>(
                LevelRenderer.getLightColor(level, be.blockPos.relative(be.facing))
            )
            .renderInto(ms, buffer.getBuffer(RenderType.cutoutMipped()))
    }
}

/** Flywheel version of [CokeOvenRenderer] */
class CokeOvenVisual(context: VisualizationContext, blockEntity: CokeOvenBlockEntity, partialTick: Float) :
    AbstractBlockEntityVisual<CokeOvenBlockEntity>(context, blockEntity, partialTick), SimpleDynamicVisual {

    private val door: TransformedInstance = instancerProvider()
        .instancer(InstanceTypes.TRANSFORMED, Models.partial(SteelmakingPartialModels.COKE_OVEN_DOOR))
        .createInstance()

    private var posedSwing = Float.NaN
    private var posedFacing = blockEntity.facing

    init {
        pose(partialTick)
    }

    override fun beginFrame(context: DynamicVisual.Context) = pose(context.partialTick())

    private fun pose(partialTicks: Float) {
        // Still doors are left alone
        val swing = blockEntity.door.getValue(partialTicks)
        if (swing == posedSwing && blockEntity.facing == posedFacing) return
        posedSwing = swing
        posedFacing = blockEntity.facing
        door.setIdentityTransform()
            .translate(visualPosition)
            .swingDoor(blockEntity, partialTicks)
            .setChanged()
    }

    override fun updateLight(partialTick: Float) = relight(pos.relative(blockEntity.facing), door)

    override fun _delete() = door.delete()

    override fun collectCrumblingInstances(consumer: Consumer<Instance?>) = consumer.accept(door)
}
