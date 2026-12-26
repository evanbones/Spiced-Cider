package com.evandev.spicedcider.content.multiblock;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.List;

public class Cuboid {
    public static final int MAX_WIDTH = 3;
    public static final int MAX_HEIGHT = 3;
    public static final int MAX_VOLUME = MAX_WIDTH * MAX_WIDTH * MAX_HEIGHT;

    public static final int AUTO = 0;
    public static final int INPUT = 1;
    public static final int OUTPUT = 2;
    public static final int BOTH = 3;
    public static final int CLOSED = 4;
    public static final int PORT_BITS = 3;
    private static final int PORT_MASK = 7;

    private int dx;
    private int dy;
    private int dz;
    private int width = 1;
    private int height = 1;
    private int ports;
    private boolean pending = true;
    private boolean verified;

    public record Shape(int dx, int dy, int dz, int width, int height, int ports) {
        public static final Shape SINGLE = new Shape(0, 0, 0, 1, 1, 0);

        public int port(Direction side) {
            return ports >> side.get3DDataValue() * PORT_BITS & PORT_MASK;
        }
    }

    public Shape shape() {
        return new Shape(dx, dy, dz, width, height, ports);
    }

    public BlockPos origin(BlockPos pos) {
        return pos.offset(-dx, -dy, -dz);
    }

    public boolean isController() {
        return dx == 0 && dy == 0 && dz == 0;
    }

    public int width() {
        return width;
    }

    public int height() {
        return height;
    }

    public int volume() {
        return width * width * height;
    }

    public int port(Direction side) {
        return ports >> side.get3DDataValue() * PORT_BITS & PORT_MASK;
    }

    public void setPort(Direction side, int mode) {
        int shift = side.get3DDataValue() * PORT_BITS;
        ports = ports & ~(PORT_MASK << shift) | (mode & PORT_MASK) << shift;
    }

    public boolean exposed(Direction side) {
        return switch (side) {
            case DOWN -> dy == 0;
            case UP -> dy == height - 1;
            case NORTH -> dz == 0;
            case SOUTH -> dz == width - 1;
            case WEST -> dx == 0;
            case EAST -> dx == width - 1;
        };
    }

    public void assign(BlockPos pos, BlockPos origin, int width, int height) {
        this.dx = pos.getX() - origin.getX();
        this.dy = pos.getY() - origin.getY();
        this.dz = pos.getZ() - origin.getZ();
        this.width = width;
        this.height = height;
        this.pending = false;
        this.verified = true;
        for (Direction side : Direction.values()) {
            if (!exposed(side)) setPort(side, 0);
        }
    }

    public boolean matches(BlockPos pos, BlockPos origin, int width, int height) {
        return !pending && this.width == width && this.height == height && origin(pos).equals(origin);
    }

    public boolean pending() {
        return pending;
    }

    public void markPending() {
        pending = true;
    }

    public boolean verified() {
        return verified;
    }

    public void markVerified() {
        verified = true;
    }

    public static List<BlockPos> positions(BlockPos origin, int width, int height) {
        List<BlockPos> list = new ArrayList<>(width * width * height);
        for (int y = 0; y < height; y++) {
            for (int z = 0; z < width; z++) {
                for (int x = 0; x < width; x++) {
                    list.add(origin.offset(x, y, z));
                }
            }
        }
        return list;
    }

    public AABB bounds(BlockPos origin) {
        return new AABB(origin.getX(), origin.getY(), origin.getZ(), origin.getX() + width, origin.getY() + height, origin.getZ() + width);
    }

    public void save(CompoundTag tag) {
        CompoundTag cuboid = new CompoundTag();
        cuboid.putIntArray("Offset", new int[]{dx, dy, dz});
        cuboid.putInt("Width", width);
        cuboid.putInt("Height", height);
        cuboid.putInt("Sides", ports);
        cuboid.putBoolean("Pending", pending);
        tag.put("Cuboid", cuboid);
    }

    public void load(CompoundTag tag) {
        if (!tag.contains("Cuboid")) {
            pending = true;
            return;
        }
        CompoundTag cuboid = tag.getCompound("Cuboid");
        int[] offset = cuboid.getIntArray("Offset");
        dx = offset.length == 3 ? offset[0] : 0;
        dy = offset.length == 3 ? offset[1] : 0;
        dz = offset.length == 3 ? offset[2] : 0;
        width = Math.clamp(cuboid.getInt("Width"), 1, MAX_WIDTH);
        height = Math.clamp(cuboid.getInt("Height"), 1, MAX_HEIGHT);
        ports = cuboid.getInt("Sides");
        pending = cuboid.getBoolean("Pending");
        verified = false;
    }
}
