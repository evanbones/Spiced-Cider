package com.evandev.spicedcider.content.block.geyser;

import com.evandev.spicedcider.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public class GeyserBlockEntity extends BlockEntity {
    private int countdown = -1;

    public GeyserBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.GEYSER.get(), pos, state);
    }

    public void resetCountdown() {
        this.countdown = -1;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, GeyserBlockEntity geyser) {
        if (!(state.getBlock() instanceof GeyserBlock block)) return;
        long time = level.getGameTime() + Math.floorMod(pos.asLong(), 20L);
        if (time % 40L == 0L) {
            BlockState fixed = block.withGeyserState(state, level, pos);
            if (fixed != state) {
                level.setBlock(pos, fixed, Block.UPDATE_ALL);
                return;
            }
        }
        if (time % 20L == 0L) block.ambientTick(level, pos, state);
        GeyserState current = state.getValue(GeyserBlock.GEYSER);
        if (!current.periodic() && !current.active()) return;
        GeyserBlock.Plume plume = block.plume(level, pos);
        if (plume == null) return;
        if (current.periodic() && time % 20L == 0L && geyser.countDown(level, pos, state, block, plume)) return;
        if (!current.active()) return;
        AABB box = new AABB(pos.above()).expandTowards(0.0, plume.height() - 1, 0.0);
        launch(level, box, plume);
        if (time % 10L == 0L) {
            List<LivingEntity> living = new ArrayList<>(level.getEntitiesOfClass(LivingEntity.class, box, EntitySelector.NO_SPECTATORS.and(EntitySelector.ENTITY_STILL_ALIVE)));
            if (!living.isEmpty()) block.affect(level, pos, plume, living);
        }
    }

    private boolean countDown(Level level, BlockPos pos, BlockState state, GeyserBlock block, GeyserBlock.Plume plume) {
        GeyserState current = state.getValue(GeyserBlock.GEYSER);
        if (this.countdown <= 0) {
            this.countdown = current == GeyserState.DORMANT ? block.dormantSeconds(plume, level.random) : block.eruptingSeconds(plume, level.random);
            this.setChanged();
        }
        this.countdown--;
        if (this.countdown > 0) return false;
        GeyserState next = current == GeyserState.DORMANT ? GeyserState.ERUPTING : GeyserState.DORMANT;
        level.setBlock(pos, state.setValue(GeyserBlock.GEYSER, next), Block.UPDATE_ALL);
        if (next == GeyserState.DORMANT) level.gameEvent(GameEvent.BLOCK_DEACTIVATE, pos, GameEvent.Context.of(state));
        return true;
    }

    private static void launch(Level level, AABB box, GeyserBlock.Plume plume) {
        double cap = 0.3 + Math.min(plume.height(), 8) * 0.1;
        double push = plume.medium() == GeyserBlock.Medium.FIRE ? 0.25 : 0.2;
        for (Entity target : level.getEntitiesOfClass(Entity.class, box, EntitySelector.NO_SPECTATORS.and(EntitySelector.ENTITY_STILL_ALIVE))) {
            Entity launched = target.isPassenger() ? target.getRootVehicle() : target;
            if (launched instanceof Player player && player.getAbilities().flying) continue;
            Vec3 velocity = launched.getDeltaMovement();
            launched.resetFallDistance();
            if (velocity.y < cap) {
                launched.addDeltaMovement(new Vec3(0.0, push, 0.0));
                launched.hurtMarked = true;
            }
        }
    }

    public static void clientTick(Level level, BlockPos pos, BlockState state, GeyserBlockEntity geyser) {
        if (!(state.getBlock() instanceof GeyserBlock block)) return;
        GeyserBlock.Plume plume = block.plume(level, pos);
        if (plume != null) block.eruptionParticles(level, pos, state, plume, level.getGameTime());
    }

    @Override
    protected void saveAdditional(@NotNull CompoundTag tag, HolderLookup.@NotNull Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("countdown", this.countdown);
    }

    @Override
    protected void loadAdditional(@NotNull CompoundTag tag, HolderLookup.@NotNull Provider registries) {
        super.loadAdditional(tag, registries);
        this.countdown = tag.contains("countdown") ? tag.getInt("countdown") : -1;
    }
}
