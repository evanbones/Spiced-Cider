package com.evandev.spicedcider.registry;

import com.evandev.spicedcider.SpicedCider;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.SoundType;
import net.neoforged.neoforge.common.util.DeferredSoundType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(BuiltInRegistries.SOUND_EVENT, SpicedCider.MOD_ID);

    public static final DeferredHolder<SoundEvent, SoundEvent> HAND_LANTERN_TOGGLE = SOUNDS.register("item.hand_lantern.toggle",
            () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "item.hand_lantern.toggle")));

    public static final DeferredHolder<SoundEvent, SoundEvent> PAN_SIFT = SOUNDS.register("item.pan.sift",
            () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "item.pan.sift")));

    public static final DeferredHolder<SoundEvent, SoundEvent> PANNING_SPOT_SHIMMER = SOUNDS.register("entity.panning_spot.shimmer",
            () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "entity.panning_spot.shimmer")));

    public static final DeferredHolder<SoundEvent, SoundEvent> ITEM_VAULT_OPEN = SOUNDS.register("block.item_vault.open",
            () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "block.item_vault.open")));

    public static final DeferredHolder<SoundEvent, SoundEvent> METEOR_INCOMING = SOUNDS.register("entity.meteor.incoming",
            () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "entity.meteor.incoming")));

    public static final DeferredHolder<SoundEvent, SoundEvent> METEOR_IMPACT = SOUNDS.register("entity.meteor.impact",
            () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "entity.meteor.impact")));

    public static final DeferredHolder<SoundEvent, SoundEvent> SHIELD_PARRY = SOUNDS.register("item.shield.parry",
            () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "item.shield.parry")));

    public static final DeferredHolder<SoundEvent, SoundEvent> MUSKET_LOAD_0 = SOUNDS.register("item.musket.load0",
            () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "item.musket.load0")));

    public static final DeferredHolder<SoundEvent, SoundEvent> MUSKET_LOAD_1 = SOUNDS.register("item.musket.load1",
            () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "item.musket.load1")));

    public static final DeferredHolder<SoundEvent, SoundEvent> MUSKET_LOAD_2 = SOUNDS.register("item.musket.load2",
            () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "item.musket.load2")));

    public static final DeferredHolder<SoundEvent, SoundEvent> MUSKET_READY = SOUNDS.register("item.musket.ready",
            () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "item.musket.ready")));

    public static final DeferredHolder<SoundEvent, SoundEvent> MUSKET_FIRE = SOUNDS.register("item.musket.fire",
            () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "item.musket.fire")));

    public static final DeferredHolder<SoundEvent, SoundEvent> BULLET_FLY_BY = SOUNDS.register("entity.musket_ball.fly_by",
            () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "entity.musket_ball.fly_by")));

    public static final DeferredHolder<SoundEvent, SoundEvent> BULLET_WATER_HIT = SOUNDS.register("entity.musket_ball.water_hit",
            () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "entity.musket_ball.water_hit")));

    public static final DeferredHolder<SoundEvent, SoundEvent> RUBBER_BALL_HIT = SOUNDS.register("entity.musket_ball.rubber_hit",
            () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "entity.musket_ball.rubber_hit")));

    public static final DeferredHolder<SoundEvent, SoundEvent> HUD_BUBBLE_POP = SOUNDS.register("ui.hud.bubble_pop",
            () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "ui.hud.bubble_pop")));

    public static final DeferredHolder<SoundEvent, SoundEvent> PLAYER_DEATH = SOUNDS.register("music.death.death1",
            () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "music.death.death1")));

    public static final DeferredHolder<SoundEvent, SoundEvent> MUSIC_DISC_JYNWEYTHEK = SOUNDS.register("music_disc.jynweythek",
            () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "music_disc.jynweythek")));

    public static final DeferredHolder<SoundEvent, SoundEvent> SPIDER_PREPARE_SHOOT = SOUNDS.register("entity.spider.prepare_shoot",
            () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "entity.spider.prepare_shoot")));

    public static final DeferredHolder<SoundEvent, SoundEvent> SPIDER_SHOOT = SOUNDS.register("entity.spider.shoot",
            () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "entity.spider.shoot")));

    public static final DeferredHolder<SoundEvent, SoundEvent> SPIDER_WEB_IMPACT = SOUNDS.register("entity.spider.web_impact",
            () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "entity.spider.web_impact")));

    public static final DeferredHolder<SoundEvent, SoundEvent> GRAPPLING_HOOK_TIGHTEN = SOUNDS.register("entity.player.grappling_hook.tighten",
            () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "entity.player.grappling_hook.tighten")));

    public static final DeferredHolder<SoundEvent, SoundEvent> CRUDE_BOW_SHOOT = SOUNDS.register("item.crude_bow.shoot",
            () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "item.crude_bow.shoot")));

    public static final DeferredHolder<SoundEvent, SoundEvent> BALLOON_TIE = SOUNDS.register("entity.balloon.tie",
            () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "entity.balloon.tie")));

    public static final DeferredHolder<SoundEvent, SoundEvent> BALLOON_POP = SOUNDS.register("entity.balloon.pop",
            () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "entity.balloon.pop")));

    public static final DeferredHolder<SoundEvent, SoundEvent> LUMBERJACK_DWARF_AMBIENT = entity("lumberjack_dwarf.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> LUMBERJACK_DWARF_HURT = entity("lumberjack_dwarf.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> LUMBERJACK_DWARF_DEATH = entity("lumberjack_dwarf.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> LUMBERJACK_DWARF_HAPPY = entity("lumberjack_dwarf.happy");
    public static final DeferredHolder<SoundEvent, SoundEvent> STRAW_GOLEM_AMBIENT = entity("straw_golem.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> STRAW_GOLEM_HURT = entity("straw_golem.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> STRAW_GOLEM_DEATH = entity("straw_golem.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> STRAW_GOLEM_HAPPY = entity("straw_golem.happy");
    public static final DeferredHolder<SoundEvent, SoundEvent> STRAW_GOLEM_INTERESTED = entity("straw_golem.interested");
    public static final DeferredHolder<SoundEvent, SoundEvent> STRAW_GOLEM_SCARED = entity("straw_golem.scared");
    public static final DeferredHolder<SoundEvent, SoundEvent> WRAITH_IDLE = entity("wraith.idle");
    public static final DeferredHolder<SoundEvent, SoundEvent> WRAITH_HURT = entity("wraith.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> WRAITH_DEATH = entity("wraith.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> WRAITH_ATTACK = entity("wraith.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> WRAITH_FLY = entity("wraith.fly");
    public static final DeferredHolder<SoundEvent, SoundEvent> WRAITH_TELEPORT = entity("wraith.teleport");
    public static final DeferredHolder<SoundEvent, SoundEvent> WILDFIRE_IDLE = entity("wildfire.idle");
    public static final DeferredHolder<SoundEvent, SoundEvent> WILDFIRE_IDLE_LOOP = entity("wildfire.idle_loop");
    public static final DeferredHolder<SoundEvent, SoundEvent> WILDFIRE_HURT = entity("wildfire.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> WILDFIRE_DEATH = entity("wildfire.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> WILDFIRE_MOVE = entity("wildfire.move");
    public static final DeferredHolder<SoundEvent, SoundEvent> WILDFIRE_SHOOT = entity("wildfire.shoot");
    public static final DeferredHolder<SoundEvent, SoundEvent> WILDFIRE_SHOCKWAVE = entity("wildfire.shockwave");
    public static final DeferredHolder<SoundEvent, SoundEvent> WILDFIRE_SHIELD_BREAK = entity("wildfire.shield_break");

    public static final DeferredHolder<SoundEvent, SoundEvent> ALGAE_BREAK = block("algae.break");
    public static final DeferredHolder<SoundEvent, SoundEvent> ALGAE_STEP = block("algae.step");
    public static final DeferredHolder<SoundEvent, SoundEvent> ALGAL_GRAVEL_BREAK = block("algal_gravel.break");
    public static final DeferredHolder<SoundEvent, SoundEvent> ALGAL_GRAVEL_STEP = block("algal_gravel.step");
    public static final DeferredHolder<SoundEvent, SoundEvent> ALGAL_SAND_BREAK = block("algal_sand.break");
    public static final DeferredHolder<SoundEvent, SoundEvent> ALGAL_SAND_STEP = block("algal_sand.step");
    public static final DeferredHolder<SoundEvent, SoundEvent> CHROMARINE_BREAK = block("chromarine.break");
    public static final DeferredHolder<SoundEvent, SoundEvent> CHROMARINE_STEP = block("chromarine.step");
    public static final DeferredHolder<SoundEvent, SoundEvent> PRISMARINE_CLUSTER_BREAK = block("prismarine_cluster.break");
    public static final DeferredHolder<SoundEvent, SoundEvent> SILT_BREAK = block("silt.break");
    public static final DeferredHolder<SoundEvent, SoundEvent> SILT_STEP = block("silt.step");
    public static final DeferredHolder<SoundEvent, SoundEvent> DRIED_SILT_BREAK = block("dried_silt.break");
    public static final DeferredHolder<SoundEvent, SoundEvent> DRIED_SILT_STEP = block("dried_silt.step");
    public static final DeferredHolder<SoundEvent, SoundEvent> TUBEWORM_HIDE = block("tubeworm.hide");
    public static final DeferredHolder<SoundEvent, SoundEvent> TUBEWORM_EMERGE = block("tubeworm.emerge");

    public static final SoundType ALGAE = new DeferredSoundType(1.0F, 1.0F, ALGAE_BREAK, ALGAE_STEP, ALGAE_BREAK, ALGAE_BREAK, ALGAE_STEP);
    public static final SoundType ALGAL_GRAVEL = new DeferredSoundType(1.0F, 1.0F, ALGAL_GRAVEL_BREAK, ALGAL_GRAVEL_STEP, ALGAL_GRAVEL_BREAK, ALGAL_GRAVEL_BREAK, ALGAL_GRAVEL_STEP);
    public static final SoundType ALGAL_SAND = new DeferredSoundType(1.0F, 1.0F, ALGAL_SAND_BREAK, ALGAL_SAND_STEP, ALGAL_SAND_BREAK, ALGAL_SAND_BREAK, ALGAL_SAND_STEP);
    public static final SoundType CHROMARINE = new DeferredSoundType(1.0F, 1.0F, CHROMARINE_BREAK, CHROMARINE_STEP, CHROMARINE_BREAK, CHROMARINE_BREAK, CHROMARINE_STEP);
    public static final DeferredHolder<SoundEvent, SoundEvent> WALLPAPER_BREAK = block("wallpaper.break");
    public static final DeferredHolder<SoundEvent, SoundEvent> WALLPAPER_STEP = block("wallpaper.step");
    public static final DeferredHolder<SoundEvent, SoundEvent> WALLPAPER_ROLL_APPLY = SOUNDS.register("item.wallpaper_roll.apply",
            () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "item.wallpaper_roll.apply")));
    public static final DeferredHolder<SoundEvent, SoundEvent> SKIRTING_BOARD_PLACE = SOUNDS.register("item.skirting_board.place",
            () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "item.skirting_board.place")));
    public static final SoundType FIREFLIES = new SoundType(0.4F, 1.6F, SoundEvents.GRASS_BREAK, SoundEvents.EMPTY, SoundEvents.GRASS_PLACE, SoundEvents.GRASS_HIT, SoundEvents.EMPTY);
    public static final SoundType WALLPAPER = new DeferredSoundType(1.0F, 1.0F, WALLPAPER_BREAK, WALLPAPER_STEP, WALLPAPER_BREAK, WALLPAPER_STEP, WALLPAPER_STEP);
    public static final SoundType SILT = new DeferredSoundType(1.0F, 1.0F, SILT_BREAK, SILT_STEP, SILT_BREAK, SILT_BREAK, SILT_STEP);
    public static final SoundType DRIED_SILT = new DeferredSoundType(1.0F, 1.0F, DRIED_SILT_BREAK, DRIED_SILT_STEP, DRIED_SILT_BREAK, DRIED_SILT_BREAK, DRIED_SILT_STEP);
    public static final SoundType PRISMARINE_CLUSTER = new DeferredSoundType(1.0F, 1.0F, PRISMARINE_CLUSTER_BREAK, SoundType.GLASS::getStepSound, SoundType.GLASS::getPlaceSound, SoundType.GLASS::getHitSound, SoundType.GLASS::getFallSound);

    private static DeferredHolder<SoundEvent, SoundEvent> entity(String name) {
        String id = "entity." + name;
        return SOUNDS.register(id, () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, id)));
    }

    private static DeferredHolder<SoundEvent, SoundEvent> block(String name) {
        String id = "block." + SpicedCider.MOD_ID + "." + name;
        return SOUNDS.register(id, () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, id)));
    }
}
