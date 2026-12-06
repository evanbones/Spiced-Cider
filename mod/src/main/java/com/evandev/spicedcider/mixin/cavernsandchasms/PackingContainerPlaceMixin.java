package com.evandev.spicedcider.mixin.cavernsandchasms;

import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import com.teamabnormals.caverns_and_chasms.common.item.PackingContainerItem;
import com.teamabnormals.caverns_and_chasms.common.item.component.PackingContainerContents;
import com.teamabnormals.caverns_and_chasms.core.registry.CCDataComponents;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;

@IfModLoaded("caverns_and_chasms")
@Mixin(PackingContainerItem.class)
public abstract class PackingContainerPlaceMixin extends Item {

    protected PackingContainerPlaceMixin(Properties properties) {
        super(properties);
    }

    @Override
    public @NotNull InteractionResult useOn(@NotNull UseOnContext context) {
        ItemStack container = context.getItemInHand();
        PackingContainerContents contents = container.get(CCDataComponents.PACKING_CONTAINER_CONTENTS.get());
        if (container.getCount() != 1 || contents == null || contents.isEmpty() || !(contents.items().getItem() instanceof BlockItem blockItem)) {
            return super.useOn(context);
        }
        ItemStack placing = contents.items().copyWithCount(1);
        BlockHitResult hit = new BlockHitResult(context.getClickLocation(), context.getClickedFace(), context.getClickedPos(), context.isInside());
        InteractionResult result = blockItem.place(new BlockPlaceContext(context.getLevel(), context.getPlayer(), context.getHand(), placing, hit));
        if (result.consumesAction() && placing.isEmpty()) {
            int left = contents.count() - 1;
            container.set(CCDataComponents.PACKING_CONTAINER_CONTENTS.get(),
                    left > 0 ? new PackingContainerContents(contents.items(), left) : PackingContainerContents.EMPTY);
        }
        return result.consumesAction() ? result : InteractionResult.FAIL;
    }
}
