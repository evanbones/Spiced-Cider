package com.evandev.spicedcider.compat.ponder.scenes;

import com.evandev.spicedcider.content.block.geyser.GeyserBlock;
import com.evandev.spicedcider.content.block.geyser.GeyserState;
import com.evandev.spicedcider.content.block.lead.LeadWeightBlock;
import com.evandev.spicedcider.content.fishtrap.FishTrapBlock;
import com.evandev.spicedcider.entities.leadweight.LeadWeightEntity;
import com.evandev.spicedcider.registry.ModParticleTypes;
import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.element.ElementLink;
import net.createmod.ponder.api.element.EntityElement;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class HazardScenes {
    private static final double FALL_ACCELERATION = 0.04;
    private static final double LAUNCH_SPEED = 0.6;

    public static void leadWeight(SceneBuilder scene, SceneBuildingUtil util) {
        scene.title("lead_weight", "Dropping Lead Weights");
        scene.configureBasePlate(0, 0, 5);
        scene.scaleSceneView(0.7F);
        scene.setSceneOffsetY(-2);
        scene.showBasePlate();
        scene.idle(10);

        BlockState weight = SceneHelper.block("spicedcider:lead_weight");
        BlockPos hung = util.grid().at(2, 4, 2);
        BlockPos landing = util.grid().at(2, 1, 2);
        scene.world().showSection(util.select().fromTo(4, 1, 2, 4, 6, 2).add(util.select().fromTo(2, 5, 2, 3, 6, 2))
                .add(util.select().position(landing)).add(util.select().position(4, 1, 1)), Direction.DOWN);
        scene.idle(10);
        scene.world().showSection(util.select().position(hung), Direction.UP);
        scene.idle(10);
        scene.overlay().showText(60)
                .attachKeyFrame()
                .text("A Lead Weight hangs when placed under a block or chain")
                .pointAt(util.vector().centerOf(hung))
                .placeNearTarget();
        scene.idle(70);

        ElementLink<EntityElement> zombie = SceneHelper.spawn(scene, EntityType.ZOMBIE, util.vector().topOf(2, 0, 2), 180, entity -> ((Mob) entity).setNoAi(true));
        scene.idle(10);
        scene.overlay().showControls(util.vector().topOf(hung), Pointing.DOWN, 40).rightClick();
        scene.overlay().showText(60)
                .attachKeyFrame()
                .text("Use an empty hand on it, shoot it or break its support to drop it")
                .pointAt(util.vector().centerOf(hung))
                .placeNearTarget();
        scene.idle(40);
        drop(scene, hung, landing, weight, zombie);
        scene.world().setBlock(util.grid().at(2, 0, 2), Blocks.COBBLESTONE.defaultBlockState(), true);
        scene.idle(30);
        scene.overlay().showText(60)
                .text("It hits harder the further it falls")
                .pointAt(util.vector().centerOf(landing))
                .placeNearTarget();
        scene.idle(70);
        scene.overlay().showText(70)
                .attachKeyFrame()
                .text("A fall of three blocks or more also cracks stone and flattens grass and paths into dirt")
                .pointAt(util.vector().blockSurface(util.grid().at(2, 0, 2), Direction.UP))
                .placeNearTarget();
        scene.idle(80);

        BlockPos dispenser = util.grid().at(4, 6, 1);
        scene.world().showSection(util.select().position(dispenser), Direction.SOUTH);
        scene.idle(15);
        scene.overlay().showText(70)
                .attachKeyFrame()
                .text("A Dispenser facing open air drops them as a trap")
                .pointAt(util.vector().blockSurface(dispenser, Direction.WEST))
                .placeNearTarget();
        scene.idle(20);
        drop(scene, util.grid().at(4, 5, 1), util.grid().at(4, 1, 1), weight, null);
        scene.idle(60);
        scene.markAsFinished();
    }

    public static void fishTrap(SceneBuilder scene, SceneBuildingUtil util) {
        scene.title("fish_trap", "Catching Fish with a Fish Trap");
        scene.configureBasePlate(0, 0, 5);
        scene.scaleSceneView(0.9F);
        scene.setSceneOffsetY(-1);
        scene.showBasePlate();
        scene.idle(10);

        BlockPos trap = util.grid().at(2, 1, 2);
        scene.world().showSection(util.select().position(trap), Direction.DOWN);
        scene.idle(10);
        scene.world().showSection(util.select().fromTo(0, 1, 0, 4, 3, 4).substract(util.select().position(trap)), Direction.DOWN);
        scene.idle(5);
        scene.world().modifyBlock(trap, state -> state.setValue(FishTrapBlock.WATERLOGGED, true), false);
        scene.idle(10);
        scene.overlay().showText(60)
                .attachKeyFrame()
                .text("A Fish Trap catches fish on its own while it's underwater")
                .pointAt(util.vector().centerOf(trap))
                .placeNearTarget();
        scene.idle(70);

        scene.overlay().showControls(util.vector().topOf(trap), Pointing.DOWN, 40).rightClick().withItem(SceneHelper.item("spicedcider:worm"));
        scene.overlay().showText(60)
                .attachKeyFrame()
                .text("Put bait inside, and each catch uses up one")
                .pointAt(util.vector().centerOf(trap))
                .placeNearTarget();
        scene.idle(70);

        Vec3 far = util.vector().of(0.6, 1.4, 0.6);
        Vec3 near = util.vector().of(2.2, 1.2, 2.2);
        ElementLink<EntityElement> fish = SceneHelper.spawn(scene, EntityType.SALMON, far, -45, entity -> {
            ((Mob) entity).setNoAi(true);
            entity.setNoGravity(true);
        });
        scene.overlay().showText(70)
                .text("After a few minutes, the fish of that biome start to swim in")
                .pointAt(util.vector().centerOf(trap))
                .placeNearTarget();
        scene.idle(20);
        SceneHelper.walk(scene, fish, far, near, 30);
        scene.world().modifyEntity(fish, Entity::discard);
        scene.effects().indicateSuccess(trap);
        scene.idle(30);

        scene.overlay().showOutlineWithText(util.select().fromTo(0, 1, 0, 4, 3, 4), 70)
                .attachKeyFrame()
                .text("It catches most often with water filling the space around and above it")
                .pointAt(util.vector().topOf(1, 3, 1))
                .placeNearTarget();
        scene.idle(80);
        scene.overlay().showText(60)
                .text("Better bait can bring in several fish at once")
                .pointAt(util.vector().centerOf(trap))
                .placeNearTarget();
        scene.idle(70);
        scene.overlay().showText(70)
                .attachKeyFrame()
                .text("Hoppers can add bait from above and take the catch from below")
                .pointAt(util.vector().centerOf(trap))
                .placeNearTarget();
        scene.idle(80);
        scene.markAsFinished();
    }

    public static void thermalCalcite(SceneBuilder scene, SceneBuildingUtil util) {
        scene.title("thermal_calcite", "Geysers from Thermal Calcite");
        BlockPos geyser = beginGeyser(scene, util);
        scene.world().showSection(util.select().fromTo(1, 3, 2, 3, 3, 3), Direction.DOWN);
        scene.idle(10);
        steam(scene, util, 310);
        scene.overlay().showText(60)
                .attachKeyFrame()
                .text("Thermal Calcite under water lets off steam, and bathing there gives Comfort")
                .pointAt(util.vector().blockSurface(geyser, Direction.NORTH))
                .placeNearTarget();
        scene.idle(70);

        heat(scene, geyser, Blocks.MAGMA_BLOCK.defaultBlockState());
        scene.overlay().showText(60)
                .attachKeyFrame()
                .text("With a Magma Block beneath it, it erupts now and then")
                .pointAt(util.vector().blockSurface(geyser.below(), Direction.NORTH))
                .placeNearTarget();
        scene.idle(30);
        erupt(scene, geyser, GeyserState.ERUPTING);
        spray(scene, geyser.above(2), 0.35, 40);
        scene.idle(40);
        erupt(scene, geyser, GeyserState.DORMANT);
        scene.idle(20);

        heat(scene, geyser, Blocks.LAVA.defaultBlockState());
        erupt(scene, geyser, GeyserState.CONTINUOUS);
        spray(scene, geyser.above(2), 0.35, 135);
        scene.overlay().showText(60)
                .attachKeyFrame()
                .text("Lava keeps it erupting without a break")
                .pointAt(util.vector().blockSurface(geyser.below(), Direction.NORTH))
                .placeNearTarget();
        scene.idle(70);

        scene.overlay().showText(60)
                .text("Anything caught above it is launched upward")
                .pointAt(util.vector().topOf(geyser.above()))
                .placeNearTarget();
        launch(scene, util.vector().of(2.5, 3.6, 2.5));
        scene.idle(20);

        scene.world().setBlocks(util.select().fromTo(1, 4, 2, 3, 4, 3), Blocks.WATER.defaultBlockState(), false);
        scene.world().showSection(util.select().fromTo(1, 4, 2, 3, 4, 3), Direction.DOWN);
        spray(scene, geyser.above(3), 0.6, 90);
        scene.idle(10);
        scene.overlay().showText(70)
                .attachKeyFrame()
                .text("The deeper the water, the higher it reaches")
                .pointAt(util.vector().topOf(geyser.above(2)))
                .placeNearTarget();
        scene.idle(80);
        scene.markAsFinished();
    }

    public static void smolderingBasalt(SceneBuilder scene, SceneBuildingUtil util) {
        scene.title("smoldering_basalt", "Eruptions from Smoldering Basalt");
        BlockPos geyser = beginGeyser(scene, util);
        smoke(scene, geyser, 60);
        scene.overlay().showText(60)
                .attachKeyFrame()
                .text("Smoldering Basalt always gives off a little smoke")
                .pointAt(util.vector().blockSurface(geyser, Direction.NORTH))
                .placeNearTarget();
        scene.idle(70);

        heat(scene, geyser, Blocks.MAGMA_BLOCK.defaultBlockState());
        scene.overlay().showText(60)
                .attachKeyFrame()
                .text("With a Magma Block beneath it, it erupts now and then")
                .pointAt(util.vector().blockSurface(geyser.below(), Direction.NORTH))
                .placeNearTarget();
        scene.idle(30);
        erupt(scene, geyser, GeyserState.ERUPTING);
        scene.idle(40);
        erupt(scene, geyser, GeyserState.DORMANT);
        scene.idle(20);

        heat(scene, geyser, Blocks.LAVA.defaultBlockState());
        erupt(scene, geyser, GeyserState.CONTINUOUS);
        scene.overlay().showText(60)
                .attachKeyFrame()
                .text("Lava keeps it erupting without a break")
                .pointAt(util.vector().blockSurface(geyser.below(), Direction.NORTH))
                .placeNearTarget();
        scene.idle(70);

        scene.overlay().showText(60)
                .attachKeyFrame()
                .text("The fire launches and burns anything above it")
                .pointAt(util.vector().topOf(geyser.above()))
                .placeNearTarget();
        launch(scene, util.vector().of(2.5, 3.0, 2.5));
        scene.idle(20);

        scene.world().setBlocks(util.select().fromTo(1, 3, 2, 3, 5, 3), Blocks.WATER.defaultBlockState(), false);
        scene.world().showSection(util.select().fromTo(1, 3, 2, 3, 5, 3), Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(70)
                .attachKeyFrame()
                .text("Underwater, it spews black smoke that launches and blinds instead")
                .pointAt(util.vector().topOf(geyser.above()))
                .placeNearTarget();
        scene.idle(80);
        scene.markAsFinished();
    }

    private static BlockPos beginGeyser(SceneBuilder scene, SceneBuildingUtil util) {
        scene.configureBasePlate(0, 0, 5);
        scene.scaleSceneView(0.8F);
        scene.setSceneOffsetY(-1);
        scene.showBasePlate();
        scene.idle(10);
        scene.world().showSection(util.select().fromTo(1, 1, 2, 3, 2, 3), Direction.DOWN);
        scene.idle(10);
        return util.grid().at(2, 2, 2);
    }

    private static void heat(SceneBuilder scene, BlockPos geyser, BlockState source) {
        scene.world().setBlock(geyser.below(), source, true);
        scene.idle(10);
    }

    private static void erupt(SceneBuilder scene, BlockPos geyser, GeyserState geyserState) {
        scene.world().modifyBlock(geyser, state -> state.setValue(GeyserBlock.GEYSER, geyserState), false);
    }

    private static void steam(SceneBuilder scene, SceneBuildingUtil util, int ticks) {
        SimpleParticleType steam = ModParticleTypes.THERMAL_STEAM.get();
        for (int x = 1; x <= 3; x++) {
            for (int z = 2; z <= 3; z++) {
                scene.effects().emitParticles(util.vector().of(x, 3.95, z), scene.effects().particleEmitterWithinBlockSpace(steam, Vec3.ZERO), 0.4F, ticks);
            }
        }
    }

    private static void smoke(SceneBuilder scene, BlockPos geyser, int ticks) {
        Vec3 top = Vec3.atBottomCenterOf(geyser.above());
        scene.effects().emitParticles(top, scene.effects().simpleParticleEmitter(ParticleTypes.SMOKE, new Vec3(0, 0.03, 0)), 2, ticks);
    }

    private static void spray(SceneBuilder scene, BlockPos surface, double lift, int ticks) {
        Vec3 origin = Vec3.atBottomCenterOf(surface);
        scene.effects().emitParticles(origin, (level, x, y, z) -> level.addParticle(ParticleTypes.CLOUD,
                x + (level.random.nextDouble() - 0.5) * 0.3, y, z + (level.random.nextDouble() - 0.5) * 0.3,
                (level.random.nextDouble() - 0.5) * 0.05, lift * (0.8 + level.random.nextDouble() * 0.4), (level.random.nextDouble() - 0.5) * 0.05), 4, ticks);
    }

    private static void launch(SceneBuilder scene, Vec3 from) {
        ElementLink<EntityElement> pig = SceneHelper.spawn(scene, EntityType.PIG, from, 180, entity -> {
            ((Mob) entity).setNoAi(true);
            entity.setNoGravity(true);
        });
        for (int i = 1; i <= 45; i++) {
            int tick = i % 15;
            double height = LAUNCH_SPEED * tick - FALL_ACCELERATION * tick * tick;
            scene.world().modifyEntity(pig, entity -> entity.setPos(from.x, from.y + height, from.z));
            scene.idle(1);
        }
        scene.world().modifyEntity(pig, Entity::discard);
    }

    private static void drop(SceneBuilder scene, BlockPos from, BlockPos to, BlockState weight, ElementLink<EntityElement> victim) {
        Vec3 start = Vec3.atBottomCenterOf(from);
        int distance = from.getY() - to.getY();
        scene.world().setBlock(from, Blocks.AIR.defaultBlockState(), false);
        ElementLink<EntityElement> falling = scene.world().createEntity(level -> {
            Entity entity = LeadWeightEntity.create(level, start.x, start.y, start.z, weight.setValue(LeadWeightBlock.HANGING, false), null);
            entity.setNoGravity(true);
            return entity;
        });
        int ticks = (int) Math.ceil(Math.sqrt(distance / FALL_ACCELERATION));
        for (int i = 1; i <= ticks; i++) {
            double fallen = Math.min(distance, FALL_ACCELERATION * i * i);
            scene.world().modifyEntity(falling, entity -> entity.setPos(start.x, start.y - fallen, start.z));
            if (victim != null && i == ticks - 2) {
                scene.world().modifyEntity(victim, entity -> entity.animateHurt(0));
            }
            scene.idle(1);
        }
        scene.world().modifyEntity(falling, Entity::discard);
        scene.world().setBlock(to, weight.setValue(LeadWeightBlock.HANGING, false), true);
        if (victim != null) {
            scene.effects().emitParticles(Vec3.atCenterOf(to), scene.effects().simpleParticleEmitter(ParticleTypes.POOF, Vec3.ZERO), 6, 2);
            scene.world().modifyEntity(victim, Entity::discard);
        }
    }
}
