package com.evandev.spicedcider.compat.ponder.scenes;

import com.evandev.spicedcider.content.drawer.ItemDrawerBlock;
import com.evandev.spicedcider.content.drawer.ItemDrawerBlockEntity;
import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

public class StorageScenes {

    public static void itemDrawer(SceneBuilder scene, SceneBuildingUtil util) {
        scene.title("item_drawer", "Storing Items in Item Drawers");
        scene.configureBasePlate(1, 1, 3);
        scene.scaleSceneView(1.5F);
        scene.showBasePlate();
        scene.idle(10);

        BlockPos drawer = util.grid().at(2, 1, 2);
        Vec3 front = util.vector().blockSurface(drawer, Direction.NORTH);
        Vec3 top = util.vector().topOf(drawer);
        ItemStack cobblestone = new ItemStack(Items.COBBLESTONE);
        scene.world().showSection(util.select().position(drawer), Direction.DOWN);
        scene.idle(15);
        scene.overlay().showText(60)
                .attachKeyFrame()
                .text("Item Drawers hold up to 80 stacks of a single item")
                .pointAt(front)
                .placeNearTarget();
        scene.idle(70);

        scene.overlay().showControls(top, Pointing.DOWN, 40).rightClick().withItem(cobblestone);
        scene.idle(7);
        fill(scene, util, drawer, Items.COBBLESTONE, 64);
        scene.overlay().showText(60)
                .attachKeyFrame()
                .text("Right-click the front to put in the stack you're holding")
                .pointAt(front)
                .placeNearTarget();
        scene.idle(70);

        scene.overlay().showControls(top, Pointing.DOWN, 8).rightClick();
        scene.idle(12);
        scene.overlay().showControls(top, Pointing.DOWN, 30).rightClick();
        scene.idle(5);
        fill(scene, util, drawer, Items.COBBLESTONE, 448);
        scene.overlay().showText(60)
                .text("Double-click to put in every matching item you carry")
                .pointAt(front)
                .placeNearTarget();
        scene.idle(70);

        scene.overlay().showControls(top, Pointing.DOWN, 30).leftClick();
        scene.idle(7);
        fill(scene, util, drawer, Items.COBBLESTONE, 447);
        scene.overlay().showText(50)
                .attachKeyFrame()
                .text("Left-click to take one item out")
                .pointAt(front)
                .placeNearTarget();
        scene.idle(60);
        scene.overlay().showControls(top, Pointing.DOWN, 30).leftClick().whileSneaking();
        scene.idle(7);
        fill(scene, util, drawer, Items.COBBLESTONE, 383);
        scene.overlay().showText(50)
                .text("Sneak to take a whole stack")
                .pointAt(front)
                .placeNearTarget();
        scene.idle(60);

        scene.overlay().showControls(top, Pointing.DOWN, 40).rightClick().withItem(SceneHelper.item("supplementaries:key"));
        scene.idle(7);
        scene.world().modifyBlock(drawer, state -> state.setValue(ItemDrawerBlock.LOCKED, true), false);
        scene.overlay().showText(70)
                .attachKeyFrame()
                .text("Lock it with a Key and it only takes that item, even once it's empty")
                .pointAt(front)
                .placeNearTarget();
        scene.idle(80);
        scene.markAsFinished();
    }

    public static void distributor(SceneBuilder scene, SceneBuildingUtil util) {
        scene.title("item_drawer_distributor", "Sorting with an Item Drawer Distributor");
        scene.configureBasePlate(0, 0, 5);
        scene.showBasePlate();
        scene.idle(10);

        BlockPos distributor = util.grid().at(2, 2, 2);
        BlockPos left = util.grid().at(3, 2, 2);
        BlockPos right = util.grid().at(1, 2, 2);
        BlockPos below = util.grid().at(2, 1, 2);
        BlockPos hopper = util.grid().at(2, 3, 2);
        Vec3 front = util.vector().blockSurface(distributor, Direction.NORTH);
        Vec3 top = util.vector().topOf(distributor);
        fill(scene, util, left, Items.COBBLESTONE, 320);
        fill(scene, util, right, Items.OAK_LOG, 192);
        fill(scene, util, below, Items.COAL, 128);
        scene.world().showSection(util.select().fromTo(1, 1, 2, 3, 1, 2), Direction.DOWN);
        scene.idle(5);
        scene.world().showSection(util.select().position(left).add(util.select().position(right)), Direction.DOWN);
        scene.idle(5);
        scene.world().showSection(util.select().position(distributor), Direction.DOWN);
        scene.idle(15);
        scene.overlay().showText(60)
                .attachKeyFrame()
                .text("An Item Drawer Distributor fills every Item Drawer connected to it")
                .pointAt(front)
                .placeNearTarget();
        scene.idle(70);
        scene.overlay().showOutlineWithText(util.select().fromTo(1, 1, 2, 3, 2, 2), 70)
                .text("Drawers connect by touching the Distributor or each other")
                .pointAt(util.vector().blockSurface(util.grid().at(1, 1, 2), Direction.WEST))
                .placeNearTarget();
        scene.idle(80);

        scene.overlay().showControls(top, Pointing.DOWN, 40).rightClick().withItem(new ItemStack(Items.COAL));
        scene.idle(7);
        fill(scene, util, below, Items.COAL, 192);
        scene.overlay().showText(70)
                .attachKeyFrame()
                .text("Right-click the front to send the stack you're holding to its drawer, or to an empty one")
                .pointAt(front)
                .placeNearTarget();
        scene.idle(80);

        scene.overlay().showControls(top, Pointing.DOWN, 8).rightClick();
        scene.idle(12);
        scene.overlay().showControls(top, Pointing.DOWN, 30).rightClick();
        scene.idle(5);
        fill(scene, util, left, Items.COBBLESTONE, 512);
        fill(scene, util, right, Items.OAK_LOG, 224);
        fill(scene, util, below, Items.COAL, 211);
        scene.overlay().showText(70)
                .text("Double-click to send every item you carry that already has a drawer")
                .pointAt(front)
                .placeNearTarget();
        scene.idle(80);

        scene.world().showSection(util.select().position(hopper), Direction.DOWN);
        scene.idle(15);
        scene.overlay().showText(70)
                .attachKeyFrame()
                .text("Hoppers and Chutes can feed it, or pull items out of any connected drawer")
                .pointAt(util.vector().blockSurface(hopper, Direction.WEST))
                .placeNearTarget();
        scene.idle(80);
        scene.markAsFinished();
    }

    private static void fill(SceneBuilder scene, SceneBuildingUtil util, BlockPos drawer, Item item, int count) {
        scene.world().modifyBlockEntityNBT(util.select().position(drawer), ItemDrawerBlockEntity.class, nbt -> {
            CompoundTag stack = new CompoundTag();
            stack.putString("id", BuiltInRegistries.ITEM.getKey(item).toString());
            stack.putInt("count", 1);
            nbt.put("Item", stack);
            nbt.putInt("Count", count);
        });
    }
}
