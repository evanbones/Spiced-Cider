package com.evandev.spicedcider.entities.vehicle;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.entity.monster.hoglin.HoglinBase;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import java.util.List;

class WagonSeats {
    static final float WIDEST_RIDER = 1.8F;
    static final float BIG = 1.375F;
    private static final int SEATS = 4;
    private static final double FLOOR = 0.64;

    static boolean fits(List<Entity> riders, Entity rider) {
        int seats = switch (bigRiders(riders)) {
            case 0 -> SEATS;
            case 1 -> 3;
            default -> 2;
        };
        if (riders.size() >= seats - 1 && isBig(rider)) return false;
        return rider.getBbWidth() < WIDEST_RIDER && riders.size() < seats;
    }

    static Vec3 seat(List<Entity> riders, Entity rider) {
        int index = Math.max(0, riders.indexOf(rider));
        double ahead = switch (riders.size()) {
            case 0, 1 -> rider instanceof Player ? 1.0 : -0.2;
            case 2 -> ofTwo(riders, index);
            case 3 -> ofThree(riders, index);
            default -> 1.0 - index * 0.8;
        };
        if (isBig(rider)) ahead += 0.1;
        else if (isAnimalLike(rider)) ahead += 0.2;
        return new Vec3(0.0, FLOOR, ahead);
    }

    static boolean ridesSideways(List<Entity> riders, Entity rider) {
        return riders.size() > 1 && isAnimalLike(rider) && !isBig(rider);
    }

    private static double ofTwo(List<Entity> riders, int index) {
        return switch (bigRiders(riders)) {
            case 0 -> 0.4 - index * 1.2;
            case 1 -> 0.5 - index * 1.4 + (isBig(riders.get(0)) ? -0.2 : 0.2);
            default -> 0.7 - index * 1.8;
        };
    }

    private static double ofThree(List<Entity> riders, int index) {
        double ahead = 0.8 - index;
        if (isBig(riders.get(0))) return ahead + (index == 1 ? -0.1 : index == 2 ? 0.1 : 0.0);
        if (isBig(riders.get(1))) return ahead + 0.2 + (index == 1 ? -0.2 : index == 2 ? -0.4 : 0.0);
        if (isBig(riders.get(2))) return ahead + 0.2 + (index == 1 ? 0.1 : index == 2 ? -0.1 : 0.0);
        return ahead;
    }

    private static int bigRiders(List<Entity> riders) {
        int big = 0;
        for (Entity rider : riders) {
            if (isBig(rider)) big++;
        }
        return big;
    }

    private static boolean isBig(Entity rider) {
        return rider.getBbWidth() >= BIG;
    }

    private static boolean isAnimalLike(Entity rider) {
        return rider instanceof Animal || rider instanceof HoglinBase || isBig(rider) || rider instanceof Spider;
    }
}
