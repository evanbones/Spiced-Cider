package com.evandev.spicedcider.entities.vehicle;

import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public enum VehicleKind {
    CART("cart", 2.2125, 0.1, -0.15, 0.0, 0.0, 1.125,
            List.of(new Vec3(0.0, 1.09, 1.06)), null,
            new Vec3(0.0, 0.6875, -0.5), new Vec3(0.0, 0.6875, 0.5)),
    WAGON("wagon", 2.2125, 0.1, -0.3, 0.8125, -0.8125, 1.125,
            List.of(new Vec3(0.0, 0.64, 0.45), new Vec3(0.0, 0.64, -0.5)), new Vec3(0.0, 0.625, -0.5)),
    PLOW("plow", 1.65, 0.1, -0.45, 0.0, 0.0, 0.5625, List.of(), null, new Vec3(0.0, 0.6875, -0.0625));

    public final String id;
    public final double hitchLength;
    public final double shaftTip;
    public final double drag;
    public final double frontAxle;
    public final double rearAxle;
    public final double shaftHinge;
    public final List<Vec3> seats;
    @Nullable
    public final Vec3 mobSeat;
    public final List<Vec3> chests;

    VehicleKind(String id, double hitchLength, double shaftTip, double drag, double frontAxle, double rearAxle, double shaftHinge, List<Vec3> seats, @Nullable Vec3 mobSeat, Vec3... chests) {
        this.id = id;
        this.hitchLength = hitchLength;
        this.shaftTip = shaftTip;
        this.drag = drag;
        this.frontAxle = frontAxle;
        this.rearAxle = rearAxle;
        this.shaftHinge = shaftHinge;
        this.seats = seats;
        this.mobSeat = mobSeat;
        this.chests = List.of(chests);
    }
}
