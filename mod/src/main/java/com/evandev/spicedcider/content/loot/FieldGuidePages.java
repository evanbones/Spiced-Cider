package com.evandev.spicedcider.content.loot;

import com.evandev.fieldguide.ModDataComponents;
import com.evandev.fieldguide.config.ServerConfig;
import com.evandev.fieldguide.entry.EntryResolutionHelper;
import com.evandev.fieldguide.server.ServerFieldGuideManager;
import com.evandev.fieldguide.server.progress.FieldGuideProgressManager;
import com.evandev.fieldguide.server.progress.PlayerFieldGuideProgress;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public class FieldGuidePages {
    private static final ResourceLocation INTRO = ResourceLocation.fromNamespaceAndPath("fieldguide", "intro");

    static ItemStack fill(ItemStack stack, LootContext context, List<ResourceLocation> categories, List<ResourceLocation> excludeCategories) {
        ServerFieldGuideManager manager = ServerFieldGuideManager.getInstance();
        List<ResourceLocation> pool = new ArrayList<>();
        Set<ResourceLocation> sourceCategories = categories.isEmpty() ? manager.getCategories().keySet() : Set.copyOf(categories);
        for (ResourceLocation category : sourceCategories) {
            if (category.equals(INTRO) || excludeCategories.contains(category)) continue;
            for (ResourceLocation id : manager.getEntryIdsForCategory(category)) {
                if (ServerConfig.getLocal().canCopyEntry(id, category) && !pool.contains(id)) pool.add(id);
            }
        }
        if (pool.isEmpty()) return stack;

        PlayerFieldGuideProgress progress = progressOf(context);
        if (progress != null) {
            List<ResourceLocation> locked = pool.stream().filter(id -> !progress.isUnlocked(id.toString())).toList();
            if (!locked.isEmpty()) pool = new ArrayList<>(locked);
        }

        ResourceLocation entryId = pool.get(context.getRandom().nextInt(pool.size()));
        ModDataComponents.set(stack, ModDataComponents.ENTRY_ID, entryId);
        ModDataComponents.set(stack, ModDataComponents.ENTRY_NAME, nameOf(entryId));
        return stack;
    }

    private static PlayerFieldGuideProgress progressOf(LootContext context) {
        Entity entity = context.getParamOrNull(LootContextParams.THIS_ENTITY);
        if (!(entity instanceof ServerPlayer)) entity = context.getParamOrNull(LootContextParams.ATTACKING_ENTITY);
        return entity instanceof ServerPlayer player ? FieldGuideProgressManager.getInstance().getProgress(player) : null;
    }

    private static Component nameOf(ResourceLocation entryId) {
        Optional<Object> entry = EntryResolutionHelper.resolveSingleEntry(entryId, null, null);
        if (entry.isPresent()) {
            Object obj = entry.get();
            if (obj instanceof EntityType<?> type) return type.getDescription();
            if (obj instanceof Block block) return block.getName();
            if (obj instanceof Item item) return item.getDescription();
        }
        return Component.translatable("entity." + entryId.getNamespace() + "." + entryId.getPath());
    }
}
