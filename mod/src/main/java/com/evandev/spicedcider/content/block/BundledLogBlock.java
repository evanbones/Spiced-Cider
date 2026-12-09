package com.evandev.spicedcider.content.block;

import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.ItemAbility;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

public class BundledLogBlock extends RotatedPillarBlock {
    private final Supplier<? extends Block> stripped;

    public BundledLogBlock(Supplier<? extends Block> stripped, Properties properties) {
        super(properties);
        this.stripped = stripped;
    }

    @Override
    public @Nullable BlockState getToolModifiedState(@NotNull BlockState state, @NotNull UseOnContext context, @NotNull ItemAbility ability, boolean simulate) {
        Block strippedBlock = this.stripped == null ? null : this.stripped.get();
        if (ability == ItemAbilities.AXE_STRIP && strippedBlock != null) return strippedBlock.withPropertiesOf(state);
        return super.getToolModifiedState(state, context, ability, simulate);
    }
}
