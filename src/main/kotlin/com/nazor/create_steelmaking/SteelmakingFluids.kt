/*
 * Create: Steelmaking
 * Copyright (c) 2026 Nazor. MIT License, see LICENSE.md
 */

package com.nazor.create_steelmaking

import com.simibubi.create.AllFluids
import com.simibubi.create.content.fluids.VirtualFluid
import com.tterrag.registrate.providers.ProviderType
import com.tterrag.registrate.providers.RegistrateTagsProvider
import com.tterrag.registrate.util.entry.FluidEntry
import net.minecraft.core.BlockPos
import net.minecraft.core.registries.Registries
import net.minecraft.resources.ResourceLocation
import net.minecraft.tags.TagKey
import net.minecraft.world.level.BlockAndTintGetter
import net.minecraft.world.level.material.Fluid
import net.minecraft.world.level.material.FluidState
import net.neoforged.neoforge.common.Tags
import net.neoforged.neoforge.fluids.FluidStack
import net.neoforged.neoforge.fluids.FluidType

/** Pipes and tanks only, no bucket or fluid block. */
object SteelmakingFluids {
    private val STILL = ResourceLocation.withDefaultNamespace("block/water_still")
    private val FLOWING = ResourceLocation.withDefaultNamespace("block/water_flow")

    // Placeholder ARGB colors
    val OXYGEN: FluidEntry<VirtualFluid> = gas("oxygen", "Oxygen", 0xFF9FDCFF.toInt())
        .tag(commonTag("oxygen"), Tags.Fluids.GASEOUS)
        .register()
    val NITROGEN: FluidEntry<VirtualFluid> = gas("nitrogen", "Nitrogen", 0xFFD0B3FF.toInt())
        .register()

    private fun gas(name: String, displayName: String, color: Int) = CreateSteelmakingInit.REGISTRATE
        .virtualFluid(
            name, STILL, FLOWING,
            { properties, still, flowing -> GasFluidType(properties, still, flowing, color) },
            VirtualFluid::createSource, VirtualFluid::createFlowing
        )
        .lang(displayName)

    private fun commonTag(name: String): TagKey<Fluid> =
        TagKey.create(Registries.FLUID, ResourceLocation.fromNamespaceAndPath("c", name))

    fun register() {
        // Tag names for recipe viewers
        CreateSteelmakingInit.REGISTRATE.addRawLang("tag.fluid.c.oxygen", "Oxygen")
        CreateSteelmakingInit.REGISTRATE.addRawLang("tag.fluid.c.nitrogen", "Nitrogen")

        // Hidden nitrogen stays out of the common tags, JEI lists their contents
        CreateSteelmakingInit.REGISTRATE.addDataGenerator<RegistrateTagsProvider<Fluid>>(ProviderType.FLUID_TAGS) { provider ->
            for (tag in listOf(commonTag("nitrogen"), Tags.Fluids.GASEOUS))
                provider.addTag(tag).addOptionalTag(HiddenContent.REQUESTED_NITROGEN.location())
        }
    }

    private class GasFluidType(
        properties: Properties, still: ResourceLocation, flowing: ResourceLocation, private val color: Int
    ) : AllFluids.TintedFluidType(properties, still, flowing) {
        override fun getTintColor(stack: FluidStack): Int = color
        override fun getTintColor(state: FluidState, getter: BlockAndTintGetter, pos: BlockPos): Int = color

        // Lighter than air, tanks fill from the top
        override fun getDensity(): Int = -1
    }
}
