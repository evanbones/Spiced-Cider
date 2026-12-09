package com.evandev.spicedcider.compat.ponder.scenes;

import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.element.ElementLink;
import net.createmod.ponder.api.element.EntityElement;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class ChannelScenes {
    private static double surface(int level) {
        return 1 + (17.0 + 0.4375 * level) / 16.0 + 0.03;
    }

    public static void channels(SceneBuilder scene, SceneBuildingUtil util) {
        scene.title("channels", "Moving Fluids and Items with Channels");
        scene.configureBasePlate(0, 0, 5);
        scene.showBasePlate();
        scene.idle(10);

        for (int x = 4; x >= 0; x--) {
            scene.world().showSection(util.select().position(x, 1, 2), Direction.DOWN);
            scene.idle(4);
        }
        scene.idle(6);
        scene.overlay().showText(70)
                .attachKeyFrame()
                .text("Channels placed next to each other connect on their own")
                .pointAt(util.vector().topOf(2, 1, 2))
                .placeNearTarget();
        scene.idle(80);

        BlockPos source = util.grid().at(4, 1, 2);
        scene.overlay().showControls(util.vector().topOf(source), Pointing.DOWN, 30).rightClick().withItem(new ItemStack(Items.WATER_BUCKET));
        scene.idle(10);
        scene.world().modifyBlock(source, state -> SceneHelper.with(state, "fluid", "8"), false);
        scene.idle(10);
        scene.overlay().showText(80)
                .attachKeyFrame()
                .colored(PonderPalette.BLUE)
                .text("Fluid poured into a channel stays inside it, and spreads along it like water, getting shallower further from the source")
                .pointAt(util.vector().topOf(source))
                .placeNearTarget();
        for (int x = 3; x >= 0; x--) {
            String level = String.valueOf(8 - (4 - x));
            scene.idle(5);
            scene.world().modifyBlock(util.grid().at(x, 1, 2), state -> SceneHelper.with(state, "fluid", level), false);
        }
        scene.idle(70);

        Vec3 end = util.vector().of(0.5, surface(4), 2.5);
        scene.overlay().showText(100)
                .attachKeyFrame()
                .text("Items dropped in drift downstream and stop at the end")
                .pointAt(util.vector().blockSurface(new BlockPos(0, 1, 2), Direction.WEST))
                .placeNearTarget();
        ElementLink<EntityElement> item = SceneHelper.floatItem(scene, new ItemStack(Items.GRAVEL), util.vector().of(4.5, surface(8), 2.5), end, 80);
        SceneHelper.hold(scene, item, end, 30);
        scene.world().modifyEntity(item, Entity::discard);
        scene.idle(10);

        int[] lava = {0, 10, 12, 14, 16};
        for (int x = 0; x <= 4; x++) {
            BlockPos pos = util.grid().at(x, 1, 2);
            BlockState stone = SceneHelper.with(SceneHelper.block("spelunkery:stone_channel"),
                    "north", "true", "south", "true", "east", String.valueOf(x == 4), "west", String.valueOf(x == 0),
                    "supported", "true", "fluid", String.valueOf(lava[x]));
            scene.world().setBlock(pos, stone, false);
            scene.idle(3);
        }
        scene.idle(10);
        scene.overlay().showText(80)
                .attachKeyFrame()
                .colored(PonderPalette.RED)
                .text("Stone Channels can carry lava as well; Wooden Channels can't")
                .pointAt(util.vector().topOf(3, 1, 2))
                .placeNearTarget();
        scene.idle(90);
        scene.markAsFinished();
    }

    public static void sluice(SceneBuilder scene, SceneBuildingUtil util) {
        scene.title("sluice", "Sifting with a Sluice");
        scene.configureBasePlate(0, 0, 5);
        scene.showBasePlate();
        scene.idle(10);

        BlockPos sluice = util.grid().at(1, 1, 2);
        BlockPos hopper = util.grid().at(1, 0, 2);
        BlockPos chest = util.grid().at(0, 0, 2);
        scene.world().showSection(util.select().fromTo(1, 1, 2, 4, 1, 2), Direction.DOWN);
        scene.idle(20);

        scene.overlay().showControls(util.vector().blockSurface(sluice, Direction.WEST), Pointing.RIGHT, 30)
                .rightClick()
                .withItem(SceneHelper.item("spelunkery:sluice_grate"));
        scene.idle(10);
        scene.world().setBlock(sluice, SceneHelper.with(SceneHelper.block("spelunkery:wooden_sluice"),
                "north", "true", "south", "true", "east", "false", "west", "false", "grate_west", "true",
                "supported", "true", "fluid", "5"), false);
        scene.idle(10);
        scene.overlay().showText(70)
                .attachKeyFrame()
                .text("Use a Sluice Grate on a channel's side wall to turn it into a Sluice")
                .pointAt(util.vector().blockSurface(sluice, Direction.WEST))
                .placeNearTarget();
        scene.idle(80);

        scene.overlay().showText(80)
                .attachKeyFrame()
                .colored(PonderPalette.BLUE)
                .text("Fluid flowing through a Sluice slowly sifts out finds; still fluid does nothing")
                .pointAt(util.vector().topOf(sluice))
                .placeNearTarget();
        scene.idle(90);

        Vec3 caught = util.vector().of(1.5, surface(5), 2.5);
        scene.overlay().showText(120)
                .attachKeyFrame()
                .text("Sand, Gravel and other loose blocks drift down the channel into the Sluice, which sifts them for better finds")
                .pointAt(util.vector().blockSurface(sluice, Direction.WEST))
                .placeNearTarget();
        ElementLink<EntityElement> sand = SceneHelper.floatItem(scene, new ItemStack(Items.SAND), util.vector().of(4.5, surface(8), 2.5), caught, 60);
        SceneHelper.hold(scene, sand, caught, 70);

        scene.world().setBlock(hopper, SceneHelper.with(SceneHelper.block("minecraft:hopper"), "facing", "west"), true);
        scene.world().setBlock(chest, SceneHelper.with(SceneHelper.block("minecraft:chest"), "facing", "east"), true);
        SceneHelper.hold(scene, sand, caught, 10);
        scene.world().modifyEntity(sand, Entity::discard);
        scene.overlay().showControls(util.vector().topOf(chest), Pointing.DOWN, 50).withItem(new ItemStack(Items.GOLD_NUGGET));
        scene.overlay().showText(80)
                .attachKeyFrame()
                .text("Finds stay in the Sluice until a Hopper underneath pulls them out")
                .pointAt(util.vector().topOf(hopper))
                .placeNearTarget();
        scene.idle(90);

        scene.overlay().showText(80)
                .colored(PonderPalette.RED)
                .text("Spring water and lava turn up their own finds")
                .pointAt(util.vector().topOf(4, 1, 2))
                .placeNearTarget();
        scene.idle(90);
        scene.markAsFinished();
    }
}
