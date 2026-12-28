package com.evandev.spicedcider.entities.vehicle;

import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public enum VehicleKind {
    CART("cart", 2.2125, 0.1, -0.15, 0.0, 0.0, 1.125,
            new Vec3(0.0, 1.09, 1.06),
            new Vec3(0.0, 0.6875, -0.5), new Vec3(0.0, 0.6875, 0.5)),
    WAGON("wagon", 2.9, 0.1, -0.3, 1.25, -1.25, 1.8125, null),
    PLOW("plow", 1.65, 0.1, -0.45, 0.0, 0.0, 0.5625, null, new Vec3(0.0, 0.6875, -0.0625));

    public final String id;
    public final double hitchLength;
    public final double shaftTip;
    public final double drag;
    public final double frontAxle;
    public final double rearAxle;
    public final double shaftHinge;
    @Nullable
    public final Vec3 seat;
    public final List<Vec3> chests;

    VehicleKind(String id, double hitchLength, double shaftTip, double drag, double frontAxle, double rearAxle, double shaftHinge, @Nullable Vec3 seat, Vec3... chests) {
        this.id = id;
        this.hitchLength = hitchLength;
        this.shaftTip = shaftTip;
        this.drag = drag;
        this.frontAxle = frontAxle;
        this.rearAxle = rearAxle;
        this.shaftHinge = shaftHinge;
        this.seat = seat;
        this.chests = List.of(chests);
    }
}
