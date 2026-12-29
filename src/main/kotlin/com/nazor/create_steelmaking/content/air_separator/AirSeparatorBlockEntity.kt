/*
 * Create: Steelmaking
 * Copyright (c) 2026 Nazor. MIT License, see LICENSE.md
 */

package com.nazor.create_steelmaking.content.air_separator

import com.nazor.create_steelmaking.HiddenContent
import com.nazor.create_steelmaking.SteelmakingFluids
import com.simibubi.create.content.kinetics.base.KineticBlockEntity
import com.simibubi.create.content.kinetics.fan.AirCurrent
import com.simibubi.create.content.kinetics.fan.AirFlowParticleData
import com.simibubi.create.content.kinetics.fan.IAirCurrentSource
import com.simibubi.create.foundation.blockEntity.behaviour.BehaviourType
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour
import com.simibubi.create.foundation.blockEntity.behaviour.fluid.SmartFluidTankBehaviour
import com.simibubi.create.foundation.fluid.CombinedTankWrapper
import com.simibubi.create.infrastructure.config.AllConfigs
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.HolderLookup
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.chat.Component
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.material.Fluid
import net.minecraft.world.phys.AABB
import net.neoforged.neoforge.fluids.FluidStack
import net.neoforged.neoforge.fluids.capability.IFluidHandler
import kotlin.math.abs
import kotlin.math.withSign

class AirSeparatorBlockEntity(type: BlockEntityType<*>, pos: BlockPos, state: BlockState) :
    KineticBlockEntity(type, pos, state), IAirCurrentSource {

    private lateinit var oxygenTank: SmartFluidTankBehaviour
    private lateinit var nitrogenTank: SmartFluidTankBehaviour

    // Fractions of a mB, carried to the next tick
    private var oxygenProgress = 0f
    private var nitrogenProgress = 0f

    // Particles only, never ticked, so it pulls no entities
    private val intakeAir = AirCurrent(this).also {
        it.direction = Direction.UP
        it.maxDistance = 1f
        it.bounds = AABB(pos.above())
    }

    // Null until the first check
    private var nitrogenPortWasOpen: Boolean? = null

    // Called from the super constructor
    override fun addBehaviours(behaviours: MutableList<BlockEntityBehaviour>) {
        super.addBehaviours(behaviours)
        oxygenTank = outputTank(OXYGEN_TANK)
        nitrogenTank = outputTank(NITROGEN_TANK)
        behaviours.add(oxygenTank)
        behaviours.add(nitrogenTank)
    }

    private fun outputTank(type: BehaviourType<SmartFluidTankBehaviour>) =
        SmartFluidTankBehaviour(type, this, 1, AirSeparatorBalance.TANK_CAPACITY, false).forbidInsertion()

    /** Null if [side] has no port. */
    fun getFluidHandler(side: Direction?): IFluidHandler? = when (side) {
        AirSeparatorBlock.oxygenSide(blockState) -> oxygenTank.capability
        AirSeparatorBlock.nitrogenSide(blockState) -> if (HiddenContent.isNitrogenVisible) nitrogenTank.capability else null
        else -> null
    }

    override fun tick() {
        super.tick()
        val level = level ?: return
        if (level.isClientSide) {
            if (getSpeed() != 0f) {
                spawnIntakeParticle()
                ventWhenFull(oxygenTank, AirSeparatorBlock.oxygenSide(blockState))
                if (HiddenContent.isNitrogenVisible) ventWhenFull(nitrogenTank, AirSeparatorBlock.nitrogenSide(blockState))
            }
            return
        }

        // 0 when unpowered or overstressed
        val oxygenPerTick = abs(getSpeed()) * AirSeparatorBalance.OXYGEN_PER_RPM
        if (oxygenPerTick == 0f) return

        // Excess is vented
        oxygenProgress = produce(oxygenTank, SteelmakingFluids.OXYGEN.get().source, oxygenProgress + oxygenPerTick)
        if (HiddenContent.isNitrogenVisible) {
            val nitrogenPerTick = oxygenPerTick * AirSeparatorBalance.NITROGEN_PER_OXYGEN
            nitrogenProgress =
                produce(nitrogenTank, SteelmakingFluids.NITROGEN.get().source, nitrogenProgress + nitrogenPerTick)
        }
    }

    /** Fills whole mB and returns the leftover fraction. */
    private fun produce(tank: SmartFluidTankBehaviour, gas: Fluid, amount: Float): Float {
        val whole = amount.toInt()
        if (whole > 0) tank.primaryHandler.fill(FluidStack(gas, whole), IFluidHandler.FluidAction.EXECUTE)
        return amount - whole
    }

    override fun lazyTick() {
        super.lazyTick()
        val level = level ?: return
        if (level.isClientSide) return

        val open = HiddenContent.isNitrogenVisible
        if (open == nitrogenPortWasOpen) return
        val changed = nitrogenPortWasOpen != null
        nitrogenPortWasOpen = open
        setChanged()
        if (changed) onNitrogenPortChanged(open)
    }

    /** Reconnects neighbouring pipes. */
    private fun onNitrogenPortChanged(open: Boolean) {
        val level = level ?: return
        if (!open) nitrogenTank.primaryHandler.fluid = FluidStack.EMPTY
        invalidateCapabilities()
        blockState.updateNeighbourShapes(level, blockPos, Block.UPDATE_ALL)
        level.updateNeighborsAt(blockPos, blockState.block)
    }

    private fun spawnIntakeParticle() {
        val level = level ?: return
        if (level.random.nextFloat() >= AllConfigs.client().fanParticleDensity.getF() / 2) return
        val above = blockPos.above()
        if (!isOpen(above)) return
        val start = above.center.relative(Direction.UP, 0.5)
        level.addParticle(AirFlowParticleData(blockPos), start.x, start.y, start.z, 0.0, 0.0, 0.0)
    }

    /** Same as the Encased Fan */
    fun getFanSpeed(): Float {
        val speed = getSpeed()
        return if (speed == 0f) 0f else (abs(speed) * 5).coerceIn(80f, 1280f).withSign(speed)
    }

    override fun getAirCurrent(): AirCurrent = intakeAir
    override fun getAirCurrentWorld(): Level? = level
    override fun getAirCurrentPos(): BlockPos = blockPos
    override fun getAirflowOriginSide(): Direction = Direction.UP
    override fun getAirFlowDirection(): Direction = Direction.DOWN
    override fun isSourceRemoved(): Boolean = isRemoved

    private fun ventWhenFull(tank: SmartFluidTankBehaviour, side: Direction) {
        val level = level ?: return
        if (tank.primaryHandler.space > 0 || level.random.nextInt(8) != 0) return
        if (!isOpen(blockPos.relative(side))) return
        val start = blockPos.center.relative(side, 0.6)
        level.addParticle(
            ParticleTypes.CLOUD, start.x, start.y, start.z,
            side.stepX * 0.05, 0.01, side.stepZ * 0.05
        )
    }

    // No particles into anything solid
    private fun isOpen(pos: BlockPos): Boolean {
        val level = level ?: return false
        return level.getBlockState(pos).getCollisionShape(level, pos).isEmpty
    }

    // Goggles info
    override fun addToGoggleTooltip(tooltip: MutableList<Component>, isPlayerSneaking: Boolean): Boolean {
        val stressAdded = super.addToGoggleTooltip(tooltip, isPlayerSneaking)
        val tanks = if (HiddenContent.isNitrogenVisible) {
            CombinedTankWrapper(oxygenTank.capability, nitrogenTank.capability)
        } else {
            oxygenTank.capability
        }
        val tanksAdded = containedFluidTooltip(tooltip, isPlayerSneaking, tanks)
        return stressAdded || tanksAdded
    }

    // Ports move when wrenched
    @Suppress("OVERRIDE_DEPRECATION", "DEPRECATION")
    override fun setBlockState(state: BlockState) {
        super.setBlockState(state)
        if (level != null) invalidateCapabilities()
    }

    override fun invalidate() {
        super.invalidate()
        invalidateCapabilities()
    }

    override fun write(compound: CompoundTag, registries: HolderLookup.Provider, clientPacket: Boolean) {
        super.write(compound, registries, clientPacket)
        if (!clientPacket) nitrogenPortWasOpen?.let { compound.putBoolean(PORT_KEY, it) }
    }

    override fun read(compound: CompoundTag, registries: HolderLookup.Provider, clientPacket: Boolean) {
        super.read(compound, registries, clientPacket)
        if (!clientPacket && compound.contains(PORT_KEY)) nitrogenPortWasOpen = compound.getBoolean(PORT_KEY)
    }

    companion object {
        // Names are NBT keys
        private val OXYGEN_TANK = BehaviourType<SmartFluidTankBehaviour>("Oxygen")
        private val NITROGEN_TANK = BehaviourType<SmartFluidTankBehaviour>("Nitrogen")
        private const val PORT_KEY = "NitrogenPortOpen"
    }
}
