package com.evandev.spicedcider.content.roe;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.config.SpicedCiderConfig;
import com.evandev.spicedcider.content.fishtrap.FishTrapBlockEntity;
import com.evandev.spicedcider.registry.ModAttachments;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.animal.Bucketable;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import org.jetbrains.annotations.Nullable;

import java.util.List;

@EventBusSubscriber(modid = SpicedCider.MOD_ID)
public final class FishBreedingHelper {
    private static final int LOVE_TICKS = 600;
    private static final int COOLDOWN_TICKS = 6000;
    private static final List<String> BUCKET_DEFAULT_KEYS = List.of("NoAI", "Silent", "NoGravity", "Glowing", "Invulnerable", "Health");

    public static boolean isFood(ItemStack stack) {
        return FishTrapBlockEntity.isBait(stack);
    }

    public static FishBreeding data(Entity fish) {
        return fish.getData(ModAttachments.FISH_BREEDING);
    }

    public static boolean inLove(Entity fish) {
        return fish.hasData(ModAttachments.FISH_BREEDING) && data(fish).inLove(fish.level().getGameTime());
    }

    @SubscribeEvent
    public static void onInteract(PlayerInteractEvent.EntityInteract event) {
        if (!(event.getTarget() instanceof PathfinderMob fish) || FishRoes.forFish(fish.getType()) == null) return;
        ItemStack stack = event.getItemStack();
        if (!isFood(stack) || !SpicedCiderConfig.feature("fishBreeding")) return;
        Player player = event.getEntity();
        Level level = event.getLevel();
        event.setCanceled(true);
        if (level.isClientSide) {
            event.setCancellationResult(InteractionResult.SUCCESS);
            return;
        }
        FishBreeding data = data(fish);
        long now = level.getGameTime();
        if (!data.canFallInLove(now)) {
            event.setCancellationResult(InteractionResult.CONSUME);
            return;
        }
        data.loveUntil = now + LOVE_TICKS;
        data.loveCause = player.getUUID();
        fish.setData(ModAttachments.FISH_BREEDING, data);
        fish.setPersistenceRequired();
        stack.consume(1, player);
        fish.gameEvent(GameEvent.ENTITY_INTERACT, player);
        hearts((ServerLevel) level, fish, 7);
        event.setCancellationResult(InteractionResult.CONSUME);
    }

    @SubscribeEvent
    public static void onJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide || !(event.getEntity() instanceof PathfinderMob fish)) return;
        FishRoes.Roe roe = FishRoes.forFish(fish.getType());
        if (roe == null) return;
        fish.goalSelector.addGoal(1, new FishBreedGoal(fish, 1.0));
        fish.goalSelector.addGoal(1, new FishLayRoeGoal(fish, roe));
        fish.goalSelector.addGoal(2, new TemptGoal(fish, 1.2, stack -> SpicedCiderConfig.feature("fishBreeding") && isFood(stack), false));
    }

    static void breed(PathfinderMob fish, Mob partner) {
        if (!(fish.level() instanceof ServerLevel level)) return;
        long now = level.getGameTime();
        FishBreeding mother = data(fish);
        FishBreeding father = data(partner);
        Player cause = player(level, mother);
        if (cause == null) cause = player(level, father);
        if (cause != null) cause.awardStat(Stats.ANIMALS_BRED);
        mother.loveUntil = 0L;
        father.loveUntil = 0L;
        mother.loveCause = null;
        father.loveCause = null;
        mother.cooldownUntil = now + COOLDOWN_TICKS;
        father.cooldownUntil = now + COOLDOWN_TICKS;
        mother.pregnant = true;
        fish.setData(ModAttachments.FISH_BREEDING, mother);
        partner.setData(ModAttachments.FISH_BREEDING, father);
        hearts(level, fish, 7);
    }

    static void layRoe(PathfinderMob fish, FishRoes.Roe roe, BlockPos pos) {
        Level level = fish.level();
        FishBreeding data = data(fish);
        data.pregnant = false;
        fish.setData(ModAttachments.FISH_BREEDING, data);
        level.setBlockAndUpdate(pos, roe.block().get().defaultBlockState());
        if (level.getBlockEntity(pos) instanceof RoeBlockEntity entity) {
            entity.setParent(parentData(fish));
        }
        level.playSound(null, pos, SoundEvents.FROGSPAWN_PLACE, SoundSource.BLOCKS, 1.0F, 1.0F);
        level.gameEvent(fish, GameEvent.BLOCK_PLACE, pos);
    }

    @Nullable
    private static CompoundTag parentData(Mob fish) {
        if (!(fish instanceof Bucketable bucketable)) return null;
        ItemStack bucket = new ItemStack(Items.WATER_BUCKET);
        bucketable.saveToBucketTag(bucket);
        CompoundTag tag = bucket.getOrDefault(DataComponents.BUCKET_ENTITY_DATA, CustomData.EMPTY).copyTag();
        BUCKET_DEFAULT_KEYS.forEach(tag::remove);
        return tag.isEmpty() ? null : tag;
    }

    @Nullable
    private static Player player(ServerLevel level, FishBreeding data) {
        return data.loveCause == null ? null : level.getPlayerByUUID(data.loveCause);
    }

    private static void hearts(ServerLevel level, Entity fish, int count) {
        level.sendParticles(ParticleTypes.HEART, fish.getX(), fish.getY() + fish.getBbHeight() + 0.3, fish.getZ(),
                count, fish.getBbWidth() * 0.5, 0.2, fish.getBbWidth() * 0.5, 0.02);
    }
}
