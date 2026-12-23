package com.nazor.create_steelmaking

import com.nazor.create_steelmaking.content.air_separator.AirSeparatorBalance
import com.nazor.create_steelmaking.content.air_separator.AirSeparatorBlock
import com.simibubi.create.AllBlocks
import com.simibubi.create.AllItems
import com.simibubi.create.api.stress.BlockStressValues
import com.simibubi.create.foundation.data.SharedProperties
import com.simibubi.create.foundation.item.ItemDescription
import com.tterrag.registrate.providers.RegistrateRecipeProvider
import com.tterrag.registrate.util.entry.BlockEntry
import net.minecraft.data.recipes.RecipeCategory
import net.minecraft.data.recipes.ShapedRecipeBuilder
import net.minecraft.tags.BlockTags
import net.minecraft.world.level.material.MapColor

object SteelmakingBlocks {
    private const val TOOLTIP = "block.create_steelmaking.air_separator"
    private const val TOOLTIP_WITH_NITROGEN = "$TOOLTIP.with_nitrogen"

    val AIR_SEPARATOR: BlockEntry<AirSeparatorBlock> = CreateSteelmakingInit.REGISTRATE
        .block("air_separator", ::AirSeparatorBlock)
        .initialProperties(SharedProperties::stone)
        // noOcclusion: light for the shaft inside
        .properties { it.mapColor(MapColor.PODZOL).noOcclusion() }
        .tag(BlockTags.MINEABLE_WITH_PICKAXE)
        .blockstate { context, provider ->
            provider.horizontalBlock(
                context.get(),
                provider.models().getExistingFile(provider.modLoc("block/air_separator_body"))
            )
        }
        .onRegister { block -> BlockStressValues.IMPACTS.register(block) { AirSeparatorBalance.STRESS_IMPACT } }
        .recipe { context, provider ->
            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, context.get())
                .pattern(" P ")
                .pattern("TET")
                .pattern(" C ")
                .define('P', AllItems.PROPELLER)
                .define('T', AllBlocks.FLUID_TANK)
                .define('E', AllItems.ELECTRON_TUBE)
                .define('C', AllBlocks.BRASS_CASING)
                .unlockedBy("has_brass_casing", RegistrateRecipeProvider.has(AllBlocks.BRASS_CASING))
                .save(provider)
        }
        .item()
        .onRegister { item ->
            ItemDescription.useKey(item) { if (HiddenContent.isNitrogenVisible) TOOLTIP_WITH_NITROGEN else TOOLTIP }
        }
        .build()
        .register()

    init {
        addTooltip(TOOLTIP, "_Oxygen_")
        addTooltip(TOOLTIP_WITH_NITROGEN, "_Oxygen_ and _Nitrogen_")
    }

    private fun addTooltip(key: String, gases: String) {
        val registrate = CreateSteelmakingInit.REGISTRATE
        registrate.addRawLang("$key.tooltip.summary", "Separates $gases from the _air_.")
        registrate.addRawLang("$key.tooltip.condition1", "When Powered by Kinetics")
        registrate.addRawLang(
            "$key.tooltip.behaviour1",
            "Produces $gases, ready to be _piped out_. Production scales with _Speed_."
        )
    }

    // Load this class
    fun register() {}
}
