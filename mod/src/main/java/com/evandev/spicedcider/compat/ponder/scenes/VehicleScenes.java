package com.evandev.spicedcider.compat.ponder.scenes;

import com.evandev.spicedcider.compat.carryon.CarryOnCompat;
import com.evandev.spicedcider.entities.vehicle.HitchedVehicle;
import com.evandev.spicedcider.entities.vehicle.VehicleKind;
import com.evandev.spicedcider.registry.ModEntityTypes;
import com.evandev.spicedcider.registry.ModItems;
import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.element.ElementLink;
import net.createmod.ponder.api.element.EntityElement;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.animal.horse.Horse;
import net.minecraft.world.entity.animal.horse.Variant;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.function.IntConsumer;

public class VehicleScenes {
    private static final int FLOOR = 9;
    private static final float WEST = 90.0F;
    private static final double LANE = 4.5;
    private static final double TINES_BEHIND = 1.0;
    private static final double PACE = 0.08;

    public static void cart(SceneBuilder scene, SceneBuildingUtil util) {
        scene.title("cart", "Hauling Chests with a Cart");
        Rig rig = begin(scene, VehicleKind.CART, 5.0);
        rig.hitch(ModItems.CART.get());
        scene.overlay().showText(70)
                .attachKeyFrame()
                .text("Use a Cart on a tamed Horse, Donkey or Mule to hitch it up")
                .pointAt(rig.vehicleTop());
        scene.idle(80);

        rig.load(1);
        scene.overlay().showText(70)
                .attachKeyFrame()
                .text("Sneak and use a Chest or Barrel on either half to load it")
                .pointAt(rig.chestTop(1));
        scene.idle(80);
        rig.load(0);
        scene.overlay().showText(60)
                .text("Two matching Chests join together")
                .pointAt(rig.chestTop(0));
        scene.idle(70);

        rig.board();
        scene.overlay().showText(60)
                .attachKeyFrame()
                .text("Climb on to drive")
                .pointAt(rig.vehicleTop());
        scene.idle(20);
        rig.drive(2.4, List.of(), tick -> {
        });
        scene.idle(20);

        rig.unhitch();
        scene.overlay().showText(70)
                .attachKeyFrame()
                .text("Sneak and use an empty hand on the Cart to unhitch it")
                .pointAt(rig.vehicleSide());
        scene.idle(80);
        if (CarryOnCompat.isLoaded()) {
            scene.overlay().showControls(rig.chestTop(0), Pointing.DOWN, 40).rightClick().whileSneaking();
            scene.idle(10);
            scene.world().modifyEntity(rig.vehicle, entity -> ((HitchedVehicle) entity).showChest(0, ItemStack.EMPTY));
            scene.overlay().showText(60)
                    .text("The same on a Chest picks it up")
                    .pointAt(rig.chestTop(0));
            scene.idle(70);
        }
        scene.markAsFinished();
    }

    public static void wagon(SceneBuilder scene, SceneBuildingUtil util) {
        scene.title("wagon", "Travelling by Wagon");
        Rig rig = begin(scene, VehicleKind.WAGON, 4.2);
        rig.hitch(ModItems.WAGON.get());
        scene.overlay().showText(70)
                .attachKeyFrame()
                .text("Use a Wagon on a tamed Horse, Donkey or Mule to hitch it up")
                .pointAt(rig.vehicleTop());
        scene.idle(80);

        Vec3 start = new Vec3(rig.vehicleX(), 1, 0.7);
        Vec3 beside = new Vec3(rig.vehicleX(), 1, 3.0);
        ElementLink<EntityElement> pig = SceneHelper.spawn(scene, EntityType.PIG, start, 0, entity -> ((Mob) entity).setNoAi(true));
        scene.idle(10);
        SceneHelper.walk(scene, pig, start, beside, 25);
        scene.world().modifyEntity(pig, entity -> {
            entity.startRiding(rig.shown, true);
            SceneHelper.face(entity, WEST);
            seat(entity);
        });
        scene.overlay().showText(70)
                .attachKeyFrame()
                .text("Mobs climb in when they bump into a Wagon nobody is driving")
                .pointAt(rig.vehicleTop());
        scene.idle(80);

        rig.board();
        scene.overlay().showText(70)
                .attachKeyFrame()
                .text("There is room for four, with the driver in front. Large mobs take up more space")
                .pointAt(rig.vehicleTop());
        scene.idle(20);
        rig.drive(2.4, List.of(pig), tick -> {
        });
        scene.idle(30);

        rig.unhitch();
        scene.overlay().showText(70)
                .attachKeyFrame()
                .text("Sneak and use an empty hand on the Wagon to unhitch it")
                .pointAt(rig.vehicleSide());
        scene.idle(80);
        scene.markAsFinished();
    }

    public static void plow(SceneBuilder scene, SceneBuildingUtil util) {
        scene.title("plow", "Tilling Fields with a Plow");
        Rig rig = begin(scene, VehicleKind.PLOW, 5.6);
        scene.world().showSection(util.select().fromTo(0, 1, 3, FLOOR - 1, 1, 5), Direction.DOWN);
        scene.idle(10);
        rig.hitch(ModItems.PLOW.get());
        scene.overlay().showText(70)
                .attachKeyFrame()
                .text("Use a Plow on a tamed Horse, Donkey or Mule to hitch it up")
                .pointAt(rig.vehicleTop());
        scene.idle(80);

        scene.overlay().showControls(rig.horseTop(), Pointing.DOWN, 40).rightClick().withItem(new ItemStack(Items.LEAD));
        scene.overlay().showText(60)
                .attachKeyFrame()
                .text("Ride the animal or lead it along")
                .pointAt(rig.horseTop());
        scene.idle(70);

        rig.fit(Items.IRON_HOE);
        scene.overlay().showText(70)
                .attachKeyFrame()
                .text("Use a Hoe, Shovel or Shears on the Plow to fit it")
                .pointAt(rig.vehicleSide());
        scene.idle(80);

        scene.overlay().showText(80)
                .attachKeyFrame()
                .text("A Hoe tills a strip three blocks wide and clears away grass and flowers")
                .pointAt(rig.vehicleSide());
        scene.idle(10);
        int[] tilled = {FLOOR};
        double from = rig.horseX;
        rig.drive(1.4, List.of(), tick -> {
            double tines = from - tick * PACE + VehicleKind.PLOW.hitchLength + TINES_BEHIND;
            while (tilled[0] > 0 && tines < tilled[0] - 0.5) {
                int column = --tilled[0];
                for (int z = 3; z <= 5; z++) {
                    if (hasCover(column, z)) scene.world().destroyBlock(new BlockPos(column, 1, z));
                }
                scene.world().setBlocks(util.select().fromTo(column, 0, 3, column, 0, 5), Blocks.FARMLAND.defaultBlockState(), false);
            }
        });
        scene.idle(40);

        rig.load(0);
        scene.overlay().showText(90)
                .attachKeyFrame()
                .text("With a Chest on board, the Plow collects what it clears and plants any seeds inside")
                .pointAt(rig.chestTop(0));
        scene.idle(100);

        rig.fit(Items.IRON_SHOVEL);
        scene.overlay().showText(60)
                .attachKeyFrame()
                .text("A Shovel makes paths instead")
                .pointAt(rig.vehicleSide());
        scene.idle(70);
        rig.fit(Items.SHEARS);
        scene.overlay().showText(80)
                .text("Shears harvest and replant grown crops without tilling")
                .pointAt(rig.vehicleSide());
        scene.idle(90);

        rig.unhitch();
        scene.overlay().showText(70)
                .attachKeyFrame()
                .text("Sneak and use an empty hand on the Plow to unhitch it")
                .pointAt(rig.vehicleSide());
        scene.idle(80);
        scene.markAsFinished();
    }

    private static boolean hasCover(int x, int z) {
        return (x * 5 + z * 3) % 4 == 0;
    }

    private static Rig begin(SceneBuilder scene, VehicleKind kind, double horseX) {
        scene.configureBasePlate(0, 0, FLOOR);
        scene.scaleSceneView(0.75F);
        scene.showBasePlate();
        scene.idle(15);
        return new Rig(scene, kind, horseX);
    }

    private static void seat(Entity passenger) {
        passenger.xo = passenger.getX();
        passenger.yo = passenger.getY();
        passenger.zo = passenger.getZ();
        if (passenger.getVehicle() != null) passenger.getVehicle().positionRider(passenger);
    }

    private static class Rig {
        private final SceneBuilder scene;
        private final VehicleKind kind;
        private final ElementLink<EntityElement> horse;
        private ElementLink<EntityElement> vehicle;
        private AbstractHorse shownHorse;
        private HitchedVehicle shown;
        private double horseX;

        private Rig(SceneBuilder scene, VehicleKind kind, double horseX) {
            this.scene = scene;
            this.kind = kind;
            this.horseX = horseX;
            this.horse = SceneHelper.spawn(scene, EntityType.HORSE, new Vec3(horseX, 1, LANE), WEST, entity -> {
                shownHorse = (AbstractHorse) entity;
                shownHorse.setNoAi(true);
                shownHorse.setTamed(true);
                ((Horse) entity).setVariant(Variant.CHESTNUT);
            });
            scene.idle(15);
        }

        private double vehicleX() {
            return horseX + kind.hitchLength;
        }

        private Vec3 horseTop() {
            return new Vec3(horseX, 2.6, LANE);
        }

        private Vec3 vehicleTop() {
            return new Vec3(vehicleX(), kind == VehicleKind.WAGON ? 3.6 : 2.0, LANE);
        }

        private Vec3 vehicleSide() {
            return new Vec3(vehicleX(), 1.8, LANE - 0.6);
        }

        private Vec3 chestTop(int slot) {
            Vec3 spot = kind.chests.get(slot);
            return new Vec3(vehicleX() - spot.z, 1.9 + spot.y, LANE);
        }

        private void hitch(ItemLike item) {
            scene.overlay().showControls(horseTop(), Pointing.DOWN, 40).rightClick().withItem(new ItemStack(item));
            scene.idle(10);
            vehicle = SceneHelper.spawn(scene, ModEntityTypes.vehicle(kind), new Vec3(vehicleX(), 1, LANE), WEST, entity -> {
                shown = (HitchedVehicle) entity;
                shown.setNoGravity(true);
                shown.placeBehind(shownHorse);
                shown.showHitch(shownHorse);
            });
            scene.idle(10);
        }

        private void load(int slot) {
            ItemStack chest = new ItemStack(Items.CHEST);
            scene.overlay().showControls(chestTop(slot), Pointing.DOWN, 40).rightClick().whileSneaking().withItem(chest);
            scene.idle(10);
            scene.world().modifyEntity(vehicle, entity -> ((HitchedVehicle) entity).showChest(slot, chest));
            scene.idle(10);
        }

        private void fit(ItemLike item) {
            ItemStack tool = new ItemStack(item);
            scene.overlay().showControls(vehicleSide(), Pointing.RIGHT, 40).rightClick().withItem(tool);
            scene.idle(10);
            scene.world().modifyEntity(vehicle, entity -> ((HitchedVehicle) entity).setTool(tool));
            scene.idle(10);
        }

        private void board() {
            scene.overlay().showControls(vehicleTop(), Pointing.DOWN, 40).rightClick();
            scene.idle(10);
        }

        private void unhitch() {
            scene.overlay().showControls(vehicleSide(), Pointing.RIGHT, 40).rightClick().whileSneaking();
            scene.idle(10);
            scene.world().modifyEntity(vehicle, entity -> ((HitchedVehicle) entity).showHitch(null));
            scene.idle(10);
        }

        private void drive(double toX, List<ElementLink<EntityElement>> passengers, IntConsumer onTick) {
            double fromX = horseX;
            int ticks = (int) Math.ceil((fromX - toX) / PACE);
            for (int i = 1; i <= ticks + 2; i++) {
                double x = Math.max(toX, fromX - i * PACE);
                scene.world().modifyEntity(horse, entity -> {
                    entity.xo = entity.getX();
                    entity.setPos(x, entity.getY(), entity.getZ());
                });
                passengers.forEach(passenger -> scene.world().modifyEntity(passenger, VehicleScenes::seat));
                onTick.accept(Math.min(i, ticks));
                scene.idle(1);
            }
            horseX = toX;
        }
    }
}
