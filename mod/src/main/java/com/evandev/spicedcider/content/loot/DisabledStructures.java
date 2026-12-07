package com.evandev.spicedcider.content.loot;

import com.evandev.spicedcider.compat.structurify.StructurifyDisabled;
import com.evandev.spicedcider.registry.ModTags;
import net.minecraft.core.Holder;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.neoforged.fml.ModList;

public class DisabledStructures {
    private static final boolean STRUCTURIFY = ModList.get().isLoaded("structurify");

    public static boolean isDisabled(Holder<Structure> structure) {
        if (structure.is(ModTags.Structures.DISABLED)) return true;
        return STRUCTURIFY && structure.unwrapKey().map(key -> StructurifyDisabled.isDisabled(key.location())).orElse(false);
    }
}
