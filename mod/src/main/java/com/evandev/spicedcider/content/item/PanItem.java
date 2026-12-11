package com.evandev.spicedcider.content.item;

import com.evandev.spicedcider.entities.panning.PanningSpot;
import com.evandev.spicedcider.registry.ModSounds;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

public class PanItem extends Item {
    public static final int USE_DURATION = 40;
    private static final int SIFT_INTERVAL = 8;
    private static final int SPLASH_INTERVAL = 3;
    private static final Map<Player, UUID> PANNING = new WeakHashMap<>();

    public PanItem(Properties properties) {
        super(properties);
    }

    public static void startPanning(Player player, PanningSpot spot) {
        if (!player.level().isClientSide()) PANNING.put(player, spot.getUUID());
    }

    public static boolean isPanning(Player player, PanningSpot spot) {
        return player.isUsingItem() && spot.getUUID().equals(PANNING.get(player));
    }

    @Override
    public int getUseDuration(@NotNull ItemStack stack, @NotNull LivingEntity entity) {
        return USE_DURATION;
    }

    @Override
    public @NotNull UseAnim getUseAnimation(@NotNull ItemStack stack) {
        return UseAnim.NONE;
    }

    @Override
    public @NotNull InteractionResultHolder<ItemStack> use(@NotNull Level level, @NotNull Player player, @NotNull InteractionHand hand) {
        return InteractionResultHolder.pass(player.getItemInHand(hand));
    }

    @Override
    public boolean isValidRepairItem(@NotNull ItemStack stack, ItemStack repairCandidate) {
        return repairCandidate.is(Items.COPPER_INGOT);
    }

    @Override
    public void onUseTick(@NotNull Level level, @NotNull LivingEntity entity, @NotNull ItemStack stack, int remaining) {
        if (!(entity instanceof Player player)) return;
        int elapsed = USE_DURATION - remaining;
        if (level.isClientSide()) {
            Vec3 origin = player.getEyePosition().add(player.getLookAngle().scale(1.2)).subtract(0.0, 0.6, 0.0);
            if (remaining <= 1) {
                for (int i = 0; i < 8; i++) {
                    level.addParticle(ParticleTypes.FALLING_WATER, origin.x + (level.random.nextDouble() - 0.5) * 0.6, origin.y - 0.05,
                            origin.z + (level.random.nextDouble() - 0.5) * 0.6, 0.0, 0.0, 0.0);
                }
            } else if (elapsed % SPLASH_INTERVAL == 0) {
                for (int i = 0; i < 5; i++) {
                    level.addParticle(ParticleTypes.SPLASH, origin.x + (level.random.nextDouble() - 0.5) * 0.5, origin.y + level.random.nextDouble() * 0.15,
                            origin.z + (level.random.nextDouble() - 0.5) * 0.5, (level.random.nextDouble() - 0.5) * 0.1,
                            0.08 + level.random.nextDouble() * 0.08, (level.random.nextDouble() - 0.5) * 0.1);
                }
            }
            return;
        }
        if (elapsed % SIFT_INTERVAL == 0 && PANNING.containsKey(player)) {
            level.playSound(null, player.getX(), player.getY(), player.getZ(), ModSounds.PAN_SIFT.get(), SoundSource.PLAYERS, 0.7F, 0.9F + level.random.nextFloat() * 0.2F);
        }
    }

    @Override
    public @NotNull ItemStack finishUsingItem(@NotNull ItemStack stack, @NotNull Level level, @NotNull LivingEntity entity) {
        if (entity instanceof Player player && !level.isClientSide()) {
            UUID id = PANNING.remove(player);
            if (id != null && level instanceof ServerLevel server
                    && server.getEntity(id) instanceof PanningSpot spot && spot.isAlive()
                    && player.distanceToSqr(spot) <= PanningSpot.REACH * PanningSpot.REACH) {
                spot.pan(player, stack, player.getUsedItemHand());
            }
        }
        return stack;
    }

    @Override
    public void releaseUsing(@NotNull ItemStack stack, @NotNull Level level, @NotNull LivingEntity entity, int timeLeft) {
        if (entity instanceof Player player) PANNING.remove(player);
    }
}
