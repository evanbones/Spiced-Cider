package com.evandev.spicedcider.compat.structurify;

import com.faboslav.structurify.common.Structurify;
import com.faboslav.structurify.common.config.StructurifyConfig;
import com.faboslav.structurify.common.config.data.StructureData;
import com.faboslav.structurify.common.config.data.StructureNamespaceData;
import net.minecraft.resources.ResourceLocation;

public class StructurifyDisabled {
    public static boolean isDisabled(ResourceLocation id) {
        StructurifyConfig config = Structurify.getConfig();
        if (config.disableAllStructures) return true;
        StructureData structure = config.getStructureData().get(id.toString());
        if (structure != null && structure.isDisabled()) return true;
        StructureNamespaceData namespace = config.getStructureNamespaceData().get(id.getNamespace());
        return namespace != null && namespace.isDisabled();
    }
}
