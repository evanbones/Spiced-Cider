package com.evandev.spicedcider.mixin.inline;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import org.spongepowered.asm.mixin.Mixin;

import java.util.ArrayList;
import java.util.List;

@IfModLoaded("inline")
@Mixin(ItemStack.class)
public class ItemNameModIconMixin {

    @WrapMethod(method = "getTooltipLines")
    private List<Component> spicedcider$dropIconFromName(Item.TooltipContext context, Player player, TooltipFlag flag, Operation<List<Component>> original) {
        List<Component> lines = original.call(context, player, flag);
        if (lines.isEmpty()) return lines;
        Component title = lines.getFirst();
        List<Component> siblings = title.getSiblings();
        int size = siblings.size();
        if (size < 2 || !siblings.get(size - 2).getString().isBlank()) return lines;
        MutableComponent restored = title.plainCopy().setStyle(title.getStyle());
        for (int i = 0; i < size - 2; i++) restored.append(siblings.get(i));
        String name = restored.getString();
        if (name.isEmpty() || !name.equals(((ItemStack) (Object) this).getHoverName().getString())) return lines;
        List<Component> fixed = lines instanceof ArrayList<Component> ? lines : new ArrayList<>(lines);
        fixed.set(0, restored);
        return fixed;
    }
}
