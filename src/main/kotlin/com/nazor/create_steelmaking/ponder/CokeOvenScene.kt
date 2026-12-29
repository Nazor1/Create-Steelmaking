/*
 * Create: Steelmaking
 * Copyright (c) 2026 Nazor. MIT License, see LICENSE.md
 */

package com.nazor.create_steelmaking.ponder

import com.nazor.create_steelmaking.SteelmakingItems
import com.nazor.create_steelmaking.content.coke_oven.CokeOvenBlock
import com.nazor.create_steelmaking.content.coke_oven.CokeOvenBlockEntity
import com.simibubi.create.foundation.ponder.CreateSceneBuilder
import net.createmod.catnip.math.Pointing
import net.createmod.ponder.api.scene.SceneBuilder
import net.createmod.ponder.api.scene.SceneBuildingUtil
import net.minecraft.core.Direction
import net.minecraft.world.entity.Entity
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items

/** Stage: assets/create_steelmaking/ponder/coke_oven.nbt */
fun cokeOvenScene(builder: SceneBuilder, util: SceneBuildingUtil) {
    val scene = CreateSceneBuilder(builder)
    scene.title("coke_oven", "Making Coal Coke")
    scene.configureBasePlate(0, 0, 5)
    scene.showBasePlate()
    scene.idle(10)

    // Positions on the stage
    val oven = util.select().fromTo(1, 1, 1, 3, 3, 3)
    val controller = util.grid().at(2, 2, 1)
    val depot = util.grid().at(2, 1, 0)
    val door = util.vector().blockSurface(controller, Direction.NORTH)

    val coal = ItemStack(Items.COAL)
    val coke = ItemStack(SteelmakingItems.COAL_COKE.get())
    val still = util.vector().of(0.0, 0.0, 0.0)

    // Building
    scene.world().showSection(oven, Direction.DOWN)
    scene.idle(20)
    scene.overlay().showText(70)
        .attachKeyFrame()
        .text("Build a 3x3x3 of Firebricks with the Coke Oven in the middle of one side")
        .pointAt(door)
        .placeNearTarget()
    scene.idle(80)
    scene.overlay().showText(60)
        .text("Leave the center and the top center empty")
        .pointAt(util.vector().centerOf(2, 3, 2))
        .placeNearTarget()
    scene.idle(70)

    // Input
    scene.overlay().showText(75)
        .attachKeyFrame()
        .text("Coal goes in through the top, or right-click the Coke Oven with it")
        .pointAt(util.vector().topOf(2, 3, 2))
        .placeNearTarget()
    // Time to read before the Coal drops
    scene.idle(30)
    val falling = scene.world().createItemEntity(util.vector().centerOf(2, 5, 2), still, coal)
    scene.idle(14)
    scene.world().modifyEntity(falling, Entity::discard)
    // Or by hand
    scene.overlay().showControls(door, Pointing.RIGHT, 30)
        .rightClick()
        .withItem(coal)
    scene.idle(36)

    // Lighting
    scene.overlay().showControls(door, Pointing.RIGHT, 30)
        .rightClick()
        .withItem(ItemStack(Items.FLINT_AND_STEEL))
    scene.idle(7)
    scene.world().modifyBlock(controller, { it.setValue(CokeOvenBlock.LIT, true) }, false)
    scene.overlay().showText(70)
        .attachKeyFrame()
        .text("Light it, and each Coal slowly turns into Coal Coke")
        .pointAt(door)
        .placeNearTarget()
    scene.idle(100)

    // Taking by hand
    scene.overlay().showText(75)
        .attachKeyFrame()
        .text("Right-click with an empty hand to take the Coal Coke")
        .pointAt(door)
        .placeNearTarget()
    scene.idle(30)
    scene.overlay().showControls(door, Pointing.RIGHT, 30)
        .rightClick()
    scene.idle(55)

    // Optional automation
    scene.world().showSection(util.select().position(depot), Direction.SOUTH)
    scene.idle(15)
    scene.overlay().showText(70)
        .attachKeyFrame()
        .text("To automate it, put a Depot, Belt or Chute in front, one block down")
        .pointAt(util.vector().topOf(depot))
        .placeNearTarget()
    scene.idle(80)

    // Door opens, coke slides out
    scene.overlay().showText(70)
        .attachKeyFrame()
        .text("The door opens and passes the Coal Coke out")
        .pointAt(door)
        .placeNearTarget()
    scene.idle(20)
    scene.world().modifyBlockEntityNBT(
        util.select().position(controller), CokeOvenBlockEntity::class.java
    ) { it.putBoolean("DoorOpen", true) }
    scene.idle(8)
    scene.world().createItemOnBeltLike(depot, Direction.SOUTH, coke)
    scene.idle(40)
    scene.world().modifyBlockEntityNBT(
        util.select().position(controller), CokeOvenBlockEntity::class.java
    ) { it.putBoolean("DoorOpen", false) }
    scene.idle(20)
    scene.markAsFinished()
}
