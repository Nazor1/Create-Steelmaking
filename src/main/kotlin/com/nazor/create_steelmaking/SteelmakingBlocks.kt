/*
 * Create: Steelmaking
 * Copyright (c) 2026 Nazor. MIT License, see LICENSE.md
 */

package com.nazor.create_steelmaking

import com.nazor.create_steelmaking.content.air_separator.AirSeparatorBalance
import com.nazor.create_steelmaking.content.air_separator.AirSeparatorBlock
import com.nazor.create_steelmaking.content.coke_oven.CokeOvenBlock
import com.nazor.create_steelmaking.content.coke_oven.CokeOvenFloorBlock
import com.nazor.create_steelmaking.content.coke_oven.CokeOvenHatchBlock
import com.nazor.create_steelmaking.content.coke_oven.CokeOvenModel
import com.simibubi.create.AllBlocks
import com.simibubi.create.AllItems
import com.simibubi.create.api.stress.BlockStressValues
import com.simibubi.create.foundation.data.CreateRegistrate
import com.simibubi.create.foundation.data.SharedProperties
import com.simibubi.create.foundation.item.ItemDescription
import com.tterrag.registrate.providers.RegistrateRecipeProvider
import com.tterrag.registrate.util.entry.BlockEntry
import com.tterrag.registrate.util.nullness.NonNullFunction
import net.minecraft.core.registries.Registries
import net.minecraft.data.recipes.RecipeCategory
import net.minecraft.data.recipes.ShapedRecipeBuilder
import net.minecraft.resources.ResourceLocation
import net.minecraft.tags.BlockTags
import net.minecraft.tags.TagKey
import net.minecraft.world.item.Items
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.material.MapColor
import net.minecraft.world.level.material.PushReaction
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue
import net.neoforged.neoforge.client.model.generators.ConfiguredModel

object SteelmakingBlocks {
    private const val TOOLTIP = "block.create_steelmaking.air_separator"
    private const val TOOLTIP_WITH_NITROGEN = "$TOOLTIP.with_nitrogen"
    private const val COKE_OVEN_TOOLTIP = "block.create_steelmaking.coke_oven"
    private val IRON_SHEETS =
        TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "plates/iron"))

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

    val FIRECLAY: BlockEntry<Block> = CreateSteelmakingInit.REGISTRATE
        .block("fireclay", ::Block)
        .initialProperties { Blocks.CLAY }
        .tag(BlockTags.MINEABLE_WITH_SHOVEL)
        .loot { tables, block ->
            tables.add(
                block,
                tables.createSingleItemTableWithSilkTouch(
                    block, SteelmakingItems.FIRECLAY_BALL.get(), ConstantValue.exactly(4f)
                )
            )
        }
        .simpleItem()
        .register()

    val FIREBRICKS: BlockEntry<Block> = CreateSteelmakingInit.REGISTRATE
        .block("firebricks", ::Block)
        .initialProperties { Blocks.BRICKS }
        .properties { it.mapColor(MapColor.SAND) }
        .tag(BlockTags.MINEABLE_WITH_PICKAXE)
        // Three brick mixes, picked at random per block
        .blockstate { context, provider ->
            val models = listOf("", "_1", "_2").map { suffix ->
                val name = "block/${context.name}$suffix"
                ConfiguredModel(provider.models().cubeAll(name, provider.modLoc(name)))
            }
            provider.simpleBlock(context.get(), *models.toTypedArray())
        }
        .recipe { context, provider ->
            ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, context.get())
                .pattern("BB")
                .pattern("BB")
                .define('B', SteelmakingItems.FIREBRICK)
                .unlockedBy("has_firebrick", RegistrateRecipeProvider.has(SteelmakingItems.FIREBRICK))
                .save(provider)
        }
        .simpleItem()
        .register()

    val COKE_OVEN: BlockEntry<CokeOvenBlock> = CreateSteelmakingInit.REGISTRATE
        .block("coke_oven", ::CokeOvenBlock)
        .initialProperties { Blocks.BRICKS }
        .properties { properties ->
            properties.mapColor(MapColor.SAND)
                .lightLevel { if (it.getValue(CokeOvenBlock.LIT)) 13 else 0 }
        }
        .tag(BlockTags.MINEABLE_WITH_PICKAXE)
        .onRegister(CreateRegistrate.blockModel { NonNullFunction { model -> CokeOvenModel(model) } })
        .blockstate { context, provider ->
            provider.horizontalBlock(context.get()) { state ->
                val suffix = if (state.getValue(CokeOvenBlock.LIT)) "_lit" else ""
                // Cube with a lip under the door
                provider.models()
                    .withExistingParent("block/${context.name}$suffix", provider.modLoc("block/coke_oven_body"))
                    .texture("side", provider.modLoc("block/firebricks"))
                    .texture("front", provider.modLoc("block/coke_oven_front$suffix"))
                    .texture("top", provider.modLoc("block/firebricks"))
            }
        }
        .recipe { context, provider ->
            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, context.get())
                .pattern("BSB")
                .pattern("SFS")
                .pattern("BSB")
                .define('B', FIREBRICKS)
                .define('S', IRON_SHEETS)
                .define('F', Items.FURNACE)
                .unlockedBy("has_firebricks", RegistrateRecipeProvider.has(FIREBRICKS))
                .save(provider)
        }
        .item()
        // Door included, unlike the block model
        .model { context, provider ->
            provider.withExistingParent(context.name, provider.modLoc("block/coke_oven_item"))
        }
        .onRegister { item -> ItemDescription.useKey(item, COKE_OVEN_TOOLTIP) }
        .build()
        .register()

    val COKE_OVEN_HATCH: BlockEntry<CokeOvenHatchBlock> = CreateSteelmakingInit.REGISTRATE
        .block("coke_oven_hatch", ::CokeOvenHatchBlock)
        .properties {
            it.instabreak().noCollission().noOcclusion().noLootTable().pushReaction(PushReaction.BLOCK)
        }
        .blockstate { context, provider ->
            val model = provider.models().getBuilder(context.name)
                .texture("particle", provider.modLoc("block/firebricks"))
            provider.simpleBlock(context.get(), model)
        }
        .loot { _, _ -> }
        .register()

    // Movable, so contraptions can carry a whole oven
    val COKE_OVEN_FLOOR: BlockEntry<CokeOvenFloorBlock> = CreateSteelmakingInit.REGISTRATE
        .block("coke_oven_floor", ::CokeOvenFloorBlock)
        .properties { it.instabreak().noOcclusion().noLootTable().pushReaction(PushReaction.DESTROY) }
        .blockstate { context, provider ->
            val model = provider.models().getBuilder(context.name)
                .texture("particle", provider.modLoc("block/firebricks"))
            provider.simpleBlock(context.get(), model)
        }
        .loot { _, _ -> }
        .register()

    init {
        addCokeOvenTooltip()
        addTooltip(TOOLTIP, "_Oxygen_")
        addTooltip(TOOLTIP_WITH_NITROGEN, "_Oxygen_ and _Nitrogen_")
    }

    private fun addCokeOvenTooltip() {
        val registrate = CreateSteelmakingInit.REGISTRATE
        registrate.addRawLang("$COKE_OVEN_TOOLTIP.tooltip.summary", "Turns _Coal_ into _Coal Coke_.")
        registrate.addRawLang("$COKE_OVEN_TOOLTIP.tooltip.condition1", "When Built into a 3x3x3 of Firebricks")
        registrate.addRawLang(
            "$COKE_OVEN_TOOLTIP.tooltip.behaviour1",
            "Goes in the _middle of one side_. Leave the _center_ and _top center_ empty, then light it. _Sneak_ and use to take the _Coal_ back."
        )
        registrate.addRawLang("$COKE_OVEN_TOOLTIP.tooltip.condition2", "When Coke is Ready")
        registrate.addRawLang(
            "$COKE_OVEN_TOOLTIP.tooltip.behaviour2",
            "Puts it onto a _depot_, _belt_ or _chute_ in front and _one block down_. Keep the space in front of the _door_ empty."
        )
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
