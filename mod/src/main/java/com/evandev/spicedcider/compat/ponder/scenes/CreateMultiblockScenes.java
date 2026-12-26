package com.evandev.spicedcider.compat.ponder.scenes;

import com.evandev.spicedcider.compat.create.oven.BrickOvenBlock;
import com.evandev.spicedcider.compat.create.oven.BrickOvenBlockEntity;
import com.evandev.spicedcider.content.multiblock.Cuboid;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringBehaviour;
import com.simibubi.create.foundation.ponder.CreateSceneBuilder;
import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.scene.Selection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

public class CreateMultiblockScenes {
    public static void brickOven(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("brick_oven", "Baking in bulk with a Brick Oven");
        scene.configureBasePlate(0, 0, 6);
        scene.scaleSceneView(0.85F);
        scene.showBasePlate();
        scene.idle(10);

        BlockPos oven = util.grid().at(2, 2, 2);
        BlockPos fire = util.grid().at(2, 1, 2);
        BlockPos hopper = util.grid().at(4, 3, 3);
        BlockPos sideHatch = util.grid().at(2, 2, 3);
        BlockPos funnel = util.grid().at(1, 2, 3);
        Selection whole = util.select().fromTo(2, 2, 2, 3, 3, 3);
        Selection fires = util.select().fromTo(2, 1, 2, 3, 1, 3);
        Vec3 front = util.vector().blockSurface(util.grid().at(2, 3, 2), Direction.NORTH);

        SceneHelper.cuboid(scene, util, oven, 1);
        scene.world().showSection(util.select().position(fire), Direction.DOWN);
        scene.idle(5);
        scene.world().showSection(util.select().position(oven), Direction.DOWN);
        scene.idle(15);
        scene.overlay().showText(80)
                .attachKeyFrame()
                .text("The Brick Oven bakes Oven and Kiln recipes over heat")
                .pointAt(util.vector().blockSurface(oven, Direction.WEST))
                .placeNearTarget();
        scene.idle(90);

        scene.world().showSection(whole.copy().substract(util.select().position(oven)), Direction.DOWN);
        scene.idle(12);
        SceneHelper.cuboid(scene, util, oven, 2);
        scene.overlay().showOutline(PonderPalette.GREEN, "oven", whole, 80);
        scene.overlay().showText(80)
                .attachKeyFrame()
                .text("Place more together and they join into one, up to three blocks wide and tall")
                .pointAt(front)
                .placeNearTarget();
        scene.idle(90);

        scene.overlay().showText(80)
                .text("Each block bakes one more recipe at once, and wider ovens bake faster")
                .pointAt(front)
                .placeNearTarget();
        scene.idle(90);

        scene.world().showSection(fires.copy().substract(util.select().position(fire)), Direction.UP);
        scene.idle(10);
        scene.overlay().showOutline(PonderPalette.RED, "heat", fires, 70);
        scene.overlay().showText(80)
                .attachKeyFrame()
                .text("Heat the whole bottom layer for full speed")
                .pointAt(util.vector().blockSurface(fire, Direction.WEST))
                .placeNearTarget();
        scene.idle(90);

        ItemStack bread = new ItemStack(Items.BREAD);
        scene.overlay().showControls(util.vector().blockSurface(util.grid().at(3, 3, 2), Direction.NORTH), Pointing.RIGHT, 60).rightClick().withItem(bread);
        scene.idle(10);
        scene.world().modifyBlockEntity(util.grid().at(3, 3, 2), BrickOvenBlockEntity.class, be -> be.getBehaviour(FilteringBehaviour.TYPE).setFilter(bread));
        scene.overlay().showText(80)
                .attachKeyFrame()
                .text("Set the filter to choose what it bakes")
                .pointAt(util.vector().blockSurface(util.grid().at(3, 3, 2), Direction.NORTH))
                .placeNearTarget();
        scene.idle(90);

        scene.world().showSection(util.select().position(hopper), Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(60)
                .attachKeyFrame()
                .text("Hoppers and Funnels connect to the sides, back and bottom...")
                .colored(PonderPalette.GREEN)
                .pointAt(util.vector().centerOf(hopper))
                .placeNearTarget();
        ItemStack dough = SceneHelper.item("farmersdelight:wheat_dough");
        for (int i = 0; i < 3; i++) {
            scene.world().createItemEntity(util.vector().topOf(hopper).add(0, 1.2, 0), Vec3.ZERO, dough.isEmpty() ? new ItemStack(Items.WHEAT) : dough);
            scene.idle(14);
            scene.world().modifyEntities(ItemEntity.class, ItemEntity::discard);
        }
        scene.idle(28);

        scene.world().showSection(util.select().position(1, 1, 3), Direction.EAST);
        scene.idle(5);
        scene.world().showSection(util.select().position(funnel), Direction.EAST);
        scene.idle(10);
        scene.overlay().showText(60)
                .text("...to move items in and out")
                .colored(PonderPalette.GREEN)
                .pointAt(util.vector().centerOf(funnel))
                .placeNearTarget();
        scene.world().flapFunnel(funnel, true);
        scene.idle(70);

        scene.world().hideSection(util.select().position(funnel).add(util.select().position(1, 1, 3)), Direction.WEST);
        scene.idle(20);
        scene.overlay().showControls(util.vector().blockSurface(sideHatch, Direction.WEST), Pointing.DOWN, 60).rightClick().withItem(SceneHelper.item("create:wrench"));
        scene.idle(10);
        SceneHelper.port(scene, util, sideHatch, Direction.WEST, Cuboid.INPUT);
        scene.overlay().showText(80)
                .attachKeyFrame()
                .text("Use a Wrench on a side to limit it to input or output, or to close it")
                .pointAt(util.vector().blockSurface(sideHatch, Direction.WEST))
                .placeNearTarget();
        scene.idle(30);
        SceneHelper.port(scene, util, sideHatch, Direction.WEST, Cuboid.OUTPUT);
        scene.idle(30);
        SceneHelper.port(scene, util, sideHatch, Direction.WEST, Cuboid.CLOSED);
        scene.idle(30);

        scene.overlay().showControls(util.vector().blockSurface(oven, Direction.NORTH), Pointing.RIGHT, 50).rightClick();
        scene.idle(10);
        door(scene, oven, true);
        scene.overlay().showText(80)
                .attachKeyFrame()
                .text("Use the oven to open the door and look inside")
                .pointAt(front)
                .placeNearTarget();
        scene.idle(90);
        door(scene, oven, false);
        scene.idle(20);
    }

    private static void door(SceneBuilder scene, BlockPos oven, boolean open) {
        if (open) {
            for (BlockPos pos : Cuboid.positions(oven, 2, 2)) scene.world().modifyBlock(pos, state -> state.setValue(BrickOvenBlock.OPEN, true), false);
        }
        scene.world().modifyBlockEntity(oven, BrickOvenBlockEntity.class, be -> be.setDoor(open));
        if (!open) {
            scene.idle(8);
            for (BlockPos pos : Cuboid.positions(oven, 2, 2)) scene.world().modifyBlock(pos, state -> state.setValue(BrickOvenBlock.OPEN, false), false);
        }
    }

    public static void tinSilo(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("tin_silo", "Storing items in Tin Silos");
        scene.configureBasePlate(0, 0, 5);
        scene.scaleSceneView(0.75F);
        scene.showBasePlate();
        scene.idle(10);

        Selection silo = util.select().fromTo(2, 1, 2, 3, 4, 3);
        BlockPos middle = util.grid().at(2, 2, 2);
        BlockPos hopper = util.grid().at(2, 5, 2);
        BlockPos funnel = util.grid().at(1, 1, 3);
        for (int y = 1; y <= 4; y++) {
            scene.world().showSection(util.select().fromTo(2, y, 2, 3, y, 3), Direction.DOWN);
            scene.idle(5);
        }
        scene.idle(10);
        scene.overlay().showText(80)
                .attachKeyFrame()
                .text("Tin Silos store items like an Item Vault, but stand upright")
                .pointAt(util.vector().blockSurface(middle, Direction.WEST))
                .placeNearTarget();
        scene.idle(90);

        scene.overlay().showOutline(PonderPalette.GREEN, "silo", silo, 80);
        scene.overlay().showText(80)
                .attachKeyFrame()
                .text("Place more together and they join into one, up to three blocks wide. Wider silos can be taller")
                .pointAt(util.vector().blockSurface(middle, Direction.WEST))
                .placeNearTarget();
        scene.idle(90);

        scene.overlay().showControls(util.vector().blockSurface(middle, Direction.NORTH), Pointing.RIGHT, 50).rightClick();
        scene.idle(7);
        scene.overlay().showText(70)
                .attachKeyFrame()
                .text("Right-click any part of a silo to open its inventory")
                .pointAt(util.vector().blockSurface(middle, Direction.WEST))
                .placeNearTarget();
        scene.idle(80);

        scene.world().showSection(util.select().position(hopper), Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(70)
                .attachKeyFrame()
                .text("Any components for item transfer can both insert...")
                .colored(PonderPalette.GREEN)
                .pointAt(util.vector().centerOf(hopper))
                .placeNearTarget();
        ItemStack[] items = {new ItemStack(Items.WHEAT), new ItemStack(Items.POTATO), new ItemStack(Items.CARROT)};
        for (ItemStack stack : items) {
            scene.world().createItemEntity(util.vector().topOf(hopper).add(0, 1.2, 0), Vec3.ZERO, stack);
            scene.idle(14);
            scene.world().modifyEntities(ItemEntity.class, ItemEntity::discard);
        }
        scene.idle(38);

        scene.world().showSection(util.select().position(funnel), Direction.EAST);
        scene.idle(10);
        scene.overlay().showText(70)
                .text("...and take contents from this container")
                .colored(PonderPalette.GREEN)
                .pointAt(util.vector().centerOf(funnel))
                .placeNearTarget();
        for (ItemStack stack : items) {
            scene.world().flapFunnel(funnel, true);
            scene.world().createItemEntity(util.vector().centerOf(funnel).add(-0.2, -0.2, 0), util.vector().of(-0.05, 0, 0), stack);
            scene.idle(18);
        }
        scene.idle(30);
        scene.world().modifyEntities(ItemEntity.class, ItemEntity::discard);
    }
}
