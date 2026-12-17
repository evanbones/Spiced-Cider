package com.evandev.spicedcider.compat.supplementaries;

import com.evandev.spicedcider.compat.create.VaultLockParts;
import com.evandev.spicedcider.config.SpicedCiderConfig;
import com.evandev.spicedcider.registry.ModAttachments;
import net.mehvahdjukaar.supplementaries.common.block.IKeyLockable;
import net.mehvahdjukaar.supplementaries.common.utils.ItemsUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class KeyLocks {

    public static void register() {
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGH, KeyLocks::onRightClickBlock);
    }

    private static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (!SpicedCiderConfig.commonOr(SpicedCiderConfig.COMMON.keyLockContainers, false)) return;
        Level level = event.getLevel();
        BlockPos pos = event.getPos();
        List<BlockEntity> parts = parts(level, level.getBlockEntity(pos));
        if (parts == null) return;
        Player player = event.getEntity();
        String key = IKeyLockable.getKeyPassword(event.getItemStack());
        String password = password(parts);
        if (level.isClientSide) {
            if (key != null) cancel(event, level);
            return;
        }
        if (password == null) {
            if (key == null) return;
            parts.forEach(part -> setPassword(part, key));
            player.displayClientMessage(Component.translatable("message.supplementaries.safe.assigned_key", key), true);
            level.playSound(null, pos, SoundEvents.IRON_TRAPDOOR_CLOSE, SoundSource.BLOCKS, 0.5F, 1.5F);
            cancel(event, level);
            return;
        }
        if (key != null && player.isSecondaryUseActive() && IKeyLockable.getKeyStatus(event.getItemStack(), password).isCorrect()) {
            parts.forEach(part -> setPassword(part, null));
            player.displayClientMessage(Component.translatable("message.spicedcider.key_lock.cleared"), true);
            level.playSound(null, pos, SoundEvents.IRON_TRAPDOOR_OPEN, SoundSource.BLOCKS, 0.5F, 1.5F);
            cancel(event, level);
            return;
        }
        if (player.isCreative() || ItemsUtil.getPlayerKeyStatus(player, password).isCorrect()) return;
        player.displayClientMessage(Component.translatable("message.spicedcider.key_lock.locked"), true);
        level.playSound(null, pos, SoundEvents.CHEST_LOCKED, SoundSource.BLOCKS, 1.0F, 1.0F);
        cancel(event, level);
    }

    private static void cancel(PlayerInteractEvent.RightClickBlock event, Level level) {
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
    }

    @Nullable
    private static List<BlockEntity> parts(Level level, @Nullable BlockEntity clicked) {
        if (clicked instanceof ChestBlockEntity chest) {
            List<BlockEntity> parts = new ArrayList<>(2);
            parts.add(chest);
            BlockState state = chest.getBlockState();
            if (state.hasProperty(ChestBlock.TYPE) && state.getValue(ChestBlock.TYPE) != ChestType.SINGLE
                    && level.getBlockEntity(chest.getBlockPos().relative(ChestBlock.getConnectedDirection(state))) instanceof ChestBlockEntity other) {
                parts.add(other);
            }
            return parts;
        }
        if (clicked != null && ModList.get().isLoaded("create")) return VaultLockParts.parts(level, clicked);
        return null;
    }

    @Nullable
    private static String password(List<BlockEntity> parts) {
        for (BlockEntity part : parts) {
            String password = part.getExistingDataOrNull(ModAttachments.KEY_LOCK);
            if (password != null && !password.isEmpty()) return password;
        }
        return null;
    }

    private static void setPassword(BlockEntity part, @Nullable String password) {
        if (password == null) part.removeData(ModAttachments.KEY_LOCK);
        else part.setData(ModAttachments.KEY_LOCK, password);
        part.setChanged();
    }
}
