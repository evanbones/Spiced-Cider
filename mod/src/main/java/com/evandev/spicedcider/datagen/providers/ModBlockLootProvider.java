package com.evandev.spicedcider.datagen.providers;

import com.evandev.spicedcider.content.block.CacaoPodBlock;
import com.evandev.spicedcider.content.block.RichGravelBlock;
import com.evandev.spicedcider.registry.ModBlocks;
import com.evandev.spicedcider.registry.ModDataComponents;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.level.storage.loot.functions.CopyComponentsFunction;
import com.evandev.spicedcider.registry.ModFireBlocks;
import com.evandev.spicedcider.registry.ModPaleGardenBlocks;
import com.evandev.spicedcider.registry.ModItems;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.ApplyBonusCount;
import net.minecraft.world.level.storage.loot.functions.ApplyExplosionDecay;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.ExplosionCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemBlockStatePropertyCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;
import net.minecraft.advancements.critereon.StatePropertiesPredicate;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

public class ModBlockLootProvider extends BlockLootSubProvider {

    protected ModBlockLootProvider(HolderLookup.Provider provider) {
        super(Set.of(), FeatureFlags.REGISTRY.allFlags(), provider);
    }

    @Override
    protected void generate() {
        this.dropSelf(ModBlocks.CAST_IRON_BLOCK.get());
        com.evandev.spicedcider.registry.ModLeadBlocks.blocks().forEach(block -> this.dropSelf(block.get()));
        this.dropSelf(ModBlocks.TALLOW_BLOCK.get());
        this.dropSelf(ModBlocks.WORM_CRATE.get());
        this.dropSelf(ModBlocks.GOLDEN_WORM_CRATE.get());
        this.add(ModBlocks.WORMY_DIRT.get(), this::createWormyDirtTable);
        this.add(ModBlocks.RICH_GRAVEL.get(), this::createRichGravelTable);
        this.add(ModBlocks.DEPOSIT.get(), block -> this.createDepositTable(block, ModItems.GEODE.get()));
        this.add(ModBlocks.DEEPSLATE_DEPOSIT.get(), block -> this.createDepositTable(block, ModItems.DEEPSLATE_GEODE.get()));
        this.add(ModBlocks.BLACKSTONE_DEPOSIT.get(), block -> this.createDepositTable(block, ModItems.BLACKSTONE_GEODE.get()));
        this.dropSelf(ModBlocks.GLOAMWOOD_SAPLING.get());
        this.dropPottedContents(ModBlocks.POTTED_GLOAMWOOD_SAPLING.get());
        this.dropSelf(ModBlocks.CACAO_SAPLING.get());
        this.dropPottedContents(ModBlocks.POTTED_CACAO_SAPLING.get());
        this.add(ModBlocks.CACAO_LEAVES.get(), block -> this.createLeavesDrops(block, ModBlocks.CACAO_SAPLING.get(), NORMAL_LEAVES_SAPLING_CHANCES));
        this.add(ModBlocks.FLOWERING_CACAO_LEAVES.get(), block -> this.createLeavesDrops(block, ModBlocks.CACAO_SAPLING.get(), NORMAL_LEAVES_SAPLING_CHANCES));
        this.dropSelf(ModBlocks.PEAR_SAPLING.get());
        this.dropPottedContents(ModBlocks.POTTED_PEAR_SAPLING.get());
        this.add(ModBlocks.PEAR_LEAVES.get(), block -> this.createLeavesDrops(block, ModBlocks.PEAR_SAPLING.get(), NORMAL_LEAVES_SAPLING_CHANCES));
        this.add(ModBlocks.FLOWERING_PEAR_LEAVES.get(), block -> this.createLeavesDrops(block, ModBlocks.PEAR_SAPLING.get(), NORMAL_LEAVES_SAPLING_CHANCES));
        this.dropSelf(ModBlocks.BANANA_SAPLING.get());
        this.dropPottedContents(ModBlocks.POTTED_BANANA_SAPLING.get());
        this.dropSelf(ModBlocks.BANANA_CROWN.get());
        this.add(ModBlocks.CACAO_POD.get(), block -> LootTable.lootTable().withPool(LootPool.lootPool()
                .add(this.applyExplosionDecay(block, LootItem.lootTableItem(ModItems.CACAO_POD.get())))
                .when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(block)
                        .setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(CacaoPodBlock.AGE, CacaoPodBlock.MAX_AGE)))));
        Stream.of(ModBlocks.CACAO_LOG, ModBlocks.CACAO_WOOD, ModBlocks.STRIPPED_CACAO_LOG, ModBlocks.STRIPPED_CACAO_WOOD, ModBlocks.PEAR_LOG, ModBlocks.PEAR_WOOD,
                ModBlocks.STRIPPED_PEAR_LOG, ModBlocks.STRIPPED_PEAR_WOOD, ModBlocks.AVOCADO_LOG, ModBlocks.AVOCADO_WOOD, ModBlocks.STRIPPED_AVOCADO_LOG,
                ModBlocks.STRIPPED_AVOCADO_WOOD, ModBlocks.BANANA_LOG, ModBlocks.BANANA_WOOD, ModBlocks.STRIPPED_BANANA_LOG, ModBlocks.STRIPPED_BANANA_WOOD, ModBlocks.DEEPSILT, ModBlocks.DRIED_DEEPSILT, ModBlocks.CUT_DRIED_DEEPSILT, ModBlocks.POLISHED_DRIED_DEEPSILT,
                ModBlocks.CHISELED_DRIED_DEEPSILT).forEach(block -> this.dropSelf(block.get()));
        this.dropSelf(ModBlocks.ALGAE.get());
        this.dropSelf(ModPaleGardenBlocks.PALE_PUMPKIN.get());
        this.dropSelf(ModPaleGardenBlocks.CARVED_PALE_PUMPKIN.get());
        ModPaleGardenBlocks.JACK_O_LANTERNS.forEach(block -> this.dropSelf(block.get()));
        this.dropSelf(ModPaleGardenBlocks.PALE_ROSE.get());
        this.dropSelf(ModPaleGardenBlocks.PALE_BUSH.get());
        this.add(ModPaleGardenBlocks.TALL_PALE_BUSH.get(), block -> this.createSinglePropConditionTable(block, DoublePlantBlock.HALF, DoubleBlockHalf.LOWER));
        ModPaleGardenBlocks.POTS.forEach(pot -> this.dropPottedContents(pot.get()));
        this.dropSelf(ModFireBlocks.SULFUR_TORCH.get());
        this.dropSelf(ModFireBlocks.SULFUR_LANTERN.get());
        this.dropSelf(ModBlocks.TIN_LANTERN.get());
        this.dropSelf(ModBlocks.BRONZE_LADDER.get());
        this.add(ModFireBlocks.SULFUR_CAMPFIRE.get(), block -> this.createSilkTouchDispatchTable(block,
                this.applyExplosionCondition(block, LootItem.lootTableItem(Items.CHARCOAL).apply(SetItemCountFunction.setCount(ConstantValue.exactly(2.0F))))));
        this.dropSelf(ModBlocks.ALGAL_SAND.get());
        this.dropSelf(ModBlocks.ALGAL_GRAVEL.get());
        this.dropSelf(ModBlocks.ACHROMARINE.get());
        this.dropSelf(ModBlocks.CHROMARINE.get());
        this.dropSelf(ModBlocks.BUDDING_PRISMARINE.get());
        this.dropWhenSilkTouch(ModBlocks.SMALL_PRISMARINE_BUD.get());
        this.dropWhenSilkTouch(ModBlocks.MEDIUM_PRISMARINE_BUD.get());
        this.dropWhenSilkTouch(ModBlocks.LARGE_PRISMARINE_BUD.get());
        this.add(ModBlocks.PRISMARINE_CLUSTER.get(), block -> this.createSilkTouchDispatchTable(block,
                this.applyExplosionDecay(block, LootItem.lootTableItem(Items.PRISMARINE_SHARD).apply(SetItemCountFunction.setCount(ConstantValue.exactly(4.0F))))));
        this.dropSelf(ModBlocks.SULFIDE.get());
        this.dropSelf(ModBlocks.SULFIDE_VENT.get());
        this.dropSelf(ModBlocks.CALCITE_VENT.get());
        this.dropSelf(ModBlocks.THERMAL_CALCITE.get());
        this.dropSelf(ModBlocks.SMOLDERING_BASALT.get());
        this.dropSelf(ModBlocks.TUBEWORM.get());
        this.dropSelf(ModBlocks.CHROMATIC_BRAMBLE.get());
        this.dropSelf(ModBlocks.ACHROMATIC_BRAMBLE.get());
        this.add(ModBlocks.TALL_CHROMATIC_BRAMBLE.get(), block -> this.createSinglePropConditionTable(block, DoublePlantBlock.HALF, DoubleBlockHalf.LOWER));
        this.add(ModBlocks.TALL_ACHROMATIC_BRAMBLE.get(), block -> this.createSinglePropConditionTable(block, DoublePlantBlock.HALF, DoubleBlockHalf.LOWER));
        this.dropSelf(ModBlocks.GLOWSTONE_BRICKS.get());
        this.dropSelf(ModBlocks.GLOWSTONE_BRICK_STAIRS.get());
        this.add(ModBlocks.GLOWSTONE_BRICK_SLAB.get(), this::createSlabItemTable);
        this.dropSelf(ModBlocks.GLOWSTONE_BRICK_WALL.get());
        this.dropSelf(ModBlocks.CHISELED_GLOWSTONE_BRICKS.get());
        this.dropSelf(ModBlocks.POLISHED_GLOWSTONE_PILLAR.get());
        if (ModBlocks.POLISHED_GLOWSTONE_STAIRS != null) {
            this.dropSelf(ModBlocks.POLISHED_GLOWSTONE_STAIRS.get());
            this.add(ModBlocks.POLISHED_GLOWSTONE_SLAB.get(), this::createSlabItemTable);
            this.dropSelf(ModBlocks.POLISHED_GLOWSTONE_WALL.get());
        }
        this.add(ModBlocks.ITEM_DRAWER.get(), block -> LootTable.lootTable().withPool(this.applyExplosionCondition(block, LootPool.lootPool()
                .setRolls(ConstantValue.exactly(1.0F))
                .add(LootItem.lootTableItem(block).apply(CopyComponentsFunction.copyComponents(CopyComponentsFunction.Source.BLOCK_ENTITY)
                        .include(ModDataComponents.DRAWER_CONTENTS.get())
                        .include(DataComponents.MAX_STACK_SIZE))))));
        this.dropSelf(ModBlocks.ITEM_DRAWER_DISTRIBUTOR.get());
        if (ModBlocks.TWISTED_SIGN != null) {
            this.dropSelf(ModBlocks.TWISTED_SIGN.get());
            this.dropSelf(ModBlocks.TWISTED_HANGING_SIGN.get());
        }
    }

    private LootTable.Builder createDepositTable(Block block, Item geode) {
        HolderLookup.RegistryLookup<Enchantment> enchantments = this.registries.lookupOrThrow(Registries.ENCHANTMENT);
        return this.createSilkTouchDispatchTable(block, this.applyExplosionDecay(block, LootItem.lootTableItem(geode)
                .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 3.0F)))
                .apply(ApplyBonusCount.addUniformBonusCount(enchantments.getOrThrow(Enchantments.FORTUNE)))));
    }

    private LootTable.Builder createRichGravelTable(Block block) {
        HolderLookup.RegistryLookup<Enchantment> enchantments = this.registries.lookupOrThrow(Registries.ENCHANTMENT);
        return this.createSelfDropDispatchTable(block, this.hasSilkTouch().or(LootItemBlockStatePropertyCondition.hasBlockStateProperties(block)
                .setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(RichGravelBlock.PLACED, true))),
                this.applyExplosionDecay(block, LootItem.lootTableItem(Items.FLINT)
                .apply(SetItemCountFunction.setCount(UniformGenerator.between(2.0F, 3.0F)))
                .apply(ApplyBonusCount.addOreBonusCount(enchantments.getOrThrow(Enchantments.FORTUNE)))));
    }

    private LootTable.Builder createWormyDirtTable(Block block) {
        HolderLookup.RegistryLookup<Enchantment> enchantments = this.registries.lookupOrThrow(Registries.ENCHANTMENT);
        return LootTable.lootTable()
                .withPool(LootPool.lootPool().when(this.doesNotHaveSilkTouch())
                        .add(LootItem.lootTableItem(ModItems.WORM.get())
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(3.0F, 6.0F)))
                                .apply(ApplyBonusCount.addOreBonusCount(enchantments.getOrThrow(Enchantments.FORTUNE)))
                                .apply(ApplyExplosionDecay.explosionDecay())))
                .withPool(LootPool.lootPool().when(this.doesNotHaveSilkTouch()).when(LootItemRandomChanceCondition.randomChance(0.35F))
                        .add(LootItem.lootTableItem(ModItems.GOLDEN_WORM.get())
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 2.0F)))
                                .apply(ApplyExplosionDecay.explosionDecay())))
                .withPool(LootPool.lootPool()
                        .add(LootItem.lootTableItem(block).when(this.hasSilkTouch())
                                .otherwise(LootItem.lootTableItem(Blocks.DIRT).when(ExplosionCondition.survivesExplosion()))));
    }

    @Override
    protected @NotNull Iterable<Block> getKnownBlocks() {
        List<Block> blocks = new ArrayList<>(List.of(ModBlocks.CAST_IRON_BLOCK.get(), ModBlocks.TALLOW_BLOCK.get()));
        com.evandev.spicedcider.registry.ModLeadBlocks.blocks().forEach(block -> blocks.add(block.get()));
        blocks.add(ModBlocks.WORMY_DIRT.get());
        blocks.add(ModBlocks.RICH_GRAVEL.get());
        blocks.add(ModBlocks.DEPOSIT.get());
        blocks.add(ModBlocks.DEEPSLATE_DEPOSIT.get());
        blocks.add(ModBlocks.BLACKSTONE_DEPOSIT.get());
        blocks.add(ModBlocks.WORM_CRATE.get());
        blocks.add(ModBlocks.GOLDEN_WORM_CRATE.get());
        blocks.add(ModBlocks.GLOAMWOOD_SAPLING.get());
        blocks.add(ModBlocks.POTTED_GLOAMWOOD_SAPLING.get());
        Stream.of(ModBlocks.CACAO_LOG, ModBlocks.CACAO_WOOD, ModBlocks.STRIPPED_CACAO_LOG, ModBlocks.STRIPPED_CACAO_WOOD, ModBlocks.PEAR_LOG, ModBlocks.PEAR_WOOD,
                ModBlocks.STRIPPED_PEAR_LOG, ModBlocks.STRIPPED_PEAR_WOOD, ModBlocks.AVOCADO_LOG, ModBlocks.AVOCADO_WOOD, ModBlocks.STRIPPED_AVOCADO_LOG,
                ModBlocks.STRIPPED_AVOCADO_WOOD, ModBlocks.BANANA_LOG, ModBlocks.BANANA_WOOD, ModBlocks.STRIPPED_BANANA_LOG, ModBlocks.STRIPPED_BANANA_WOOD, ModBlocks.DEEPSILT, ModBlocks.DRIED_DEEPSILT, ModBlocks.CUT_DRIED_DEEPSILT, ModBlocks.POLISHED_DRIED_DEEPSILT,
                ModBlocks.CHISELED_DRIED_DEEPSILT).forEach(block -> blocks.add(block.get()));
        Stream.of(ModBlocks.CACAO_LEAVES, ModBlocks.FLOWERING_CACAO_LEAVES, ModBlocks.CACAO_POD, ModBlocks.CACAO_SAPLING, ModBlocks.POTTED_CACAO_SAPLING,
                ModBlocks.PEAR_LEAVES, ModBlocks.FLOWERING_PEAR_LEAVES, ModBlocks.PEAR_SAPLING, ModBlocks.POTTED_PEAR_SAPLING, ModBlocks.BANANA_CROWN,
                ModBlocks.BANANA_SAPLING, ModBlocks.POTTED_BANANA_SAPLING).forEach(block -> blocks.add(block.get()));
        Stream.of(ModBlocks.ALGAE, ModBlocks.ALGAL_SAND, ModBlocks.ALGAL_GRAVEL, ModBlocks.ACHROMARINE, ModBlocks.CHROMARINE, ModBlocks.BUDDING_PRISMARINE,
                ModBlocks.SMALL_PRISMARINE_BUD, ModBlocks.MEDIUM_PRISMARINE_BUD, ModBlocks.LARGE_PRISMARINE_BUD, ModBlocks.PRISMARINE_CLUSTER, ModBlocks.SULFIDE,
                ModBlocks.SULFIDE_VENT, ModBlocks.CALCITE_VENT, ModBlocks.THERMAL_CALCITE, ModBlocks.SMOLDERING_BASALT, ModBlocks.TUBEWORM, ModBlocks.CHROMATIC_BRAMBLE, ModBlocks.ACHROMATIC_BRAMBLE,
                ModBlocks.TALL_CHROMATIC_BRAMBLE, ModBlocks.TALL_ACHROMATIC_BRAMBLE).forEach(block -> blocks.add(block.get()));
        blocks.add(ModBlocks.GLOWSTONE_BRICKS.get());
        blocks.add(ModBlocks.GLOWSTONE_BRICK_STAIRS.get());
        blocks.add(ModBlocks.GLOWSTONE_BRICK_SLAB.get());
        blocks.add(ModBlocks.GLOWSTONE_BRICK_WALL.get());
        blocks.add(ModBlocks.CHISELED_GLOWSTONE_BRICKS.get());
        blocks.add(ModBlocks.POLISHED_GLOWSTONE_PILLAR.get());
        if (ModBlocks.POLISHED_GLOWSTONE_STAIRS != null) {
            blocks.add(ModBlocks.POLISHED_GLOWSTONE_STAIRS.get());
            blocks.add(ModBlocks.POLISHED_GLOWSTONE_SLAB.get());
            blocks.add(ModBlocks.POLISHED_GLOWSTONE_WALL.get());
        }
        if (ModBlocks.TWISTED_SIGN != null) {
            blocks.add(ModBlocks.TWISTED_SIGN.get());
            blocks.add(ModBlocks.TWISTED_WALL_SIGN.get());
            blocks.add(ModBlocks.TWISTED_HANGING_SIGN.get());
            blocks.add(ModBlocks.TWISTED_WALL_HANGING_SIGN.get());
        }
        blocks.add(ModBlocks.ITEM_DRAWER.get());
        blocks.add(ModBlocks.ITEM_DRAWER_DISTRIBUTOR.get());
        blocks.add(ModPaleGardenBlocks.PALE_PUMPKIN.get());
        blocks.add(ModPaleGardenBlocks.CARVED_PALE_PUMPKIN.get());
        ModPaleGardenBlocks.JACK_O_LANTERNS.forEach(block -> blocks.add(block.get()));
        Stream.of(ModPaleGardenBlocks.PALE_ROSE, ModPaleGardenBlocks.PALE_BUSH, ModPaleGardenBlocks.TALL_PALE_BUSH).forEach(block -> blocks.add(block.get()));
        ModPaleGardenBlocks.POTS.forEach(pot -> blocks.add(pot.get()));
        Stream.of(ModFireBlocks.SULFUR_TORCH, ModFireBlocks.SULFUR_LANTERN, ModFireBlocks.SULFUR_CAMPFIRE).forEach(block -> blocks.add(block.get()));
        blocks.add(ModBlocks.TIN_LANTERN.get());
        blocks.add(ModBlocks.BRONZE_LADDER.get());
        return blocks;
    }
}