package com.evandev.spicedcider.compat.iteminteractions;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import fuzs.iteminteractions.api.v1.DyeBackedColor;
import fuzs.iteminteractions.api.v1.provider.ItemContentsProvider;
import fuzs.iteminteractions.api.v1.provider.impl.ContainerProvider;
import net.mehvahdjukaar.supplementaries.common.items.components.SafeOwner;
import net.mehvahdjukaar.supplementaries.reg.ModComponents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public class SafeProvider extends ContainerProvider {
    public static final MapCodec<SafeProvider> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            inventoryWidthCodec(),
            inventoryHeightCodec(),
            backgroundColorCodec()
    ).apply(instance, (width, height, color) -> new SafeProvider(width, height, color.orElse(null))));

    public SafeProvider(int inventoryWidth, int inventoryHeight, @Nullable DyeBackedColor color) {
        super(inventoryWidth, inventoryHeight, color);
        this.filterContainerItems(true);
    }

    private static boolean canOpen(ItemStack stack, Player player) {
        SafeOwner owner = stack.get(ModComponents.SAFE_OWNER.get());
        return owner == null || (owner.owner() == null && owner.password() == null) || owner.canPlayerOpen(player);
    }

    @Override
    public boolean allowsPlayerInteractions(ItemStack containerStack, Player player) {
        return super.allowsPlayerInteractions(containerStack, player) && canOpen(containerStack, player);
    }

    @Override
    public boolean canProvideTooltipImage(ItemStack containerStack, Player player) {
        return super.canProvideTooltipImage(containerStack, player) && canOpen(containerStack, player);
    }

    @Override
    public ItemContentsProvider.Type getType() {
        return ItemInteractionsCompat.SAFE.get();
    }
}
