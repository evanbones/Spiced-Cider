package com.evandev.spicedcider.client.windfx.streak;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.client.windfx.WindFx;
import com.evandev.spicedcider.client.windfx.WindFxConfig;
import com.evandev.spicedcider.client.windfx.streak.StreakTuning.Fade;
import com.evandev.spicedcider.client.windfx.streak.StreakTuning.Path;
import com.evandev.spicedcider.client.windfx.streak.StreakTuning.Pool;
import com.evandev.spicedcider.client.windfx.streak.StreakTuning.Render;
import com.evandev.spicedcider.compat.vista.VistaFeeds;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4fStack;

import java.util.HashMap;
import java.util.Map;
import java.util.OptionalDouble;

public final class WindStreakRenderer {
    private static final ResourceLocation SHADER = ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "wind_streak");
    private static final int POINTS = Path.SEGMENTS + 1;
    private static final Frame[] FRAMES = new Frame[Pool.SLOTS];
    private static final Map<Float, RenderType> TYPES = new HashMap<>();
    private static ShaderInstance shader;

    private static final class Frame {
        final double[] points = new double[POINTS * 3];
        final double[] strokes = new double[POINTS];
        double alpha;
    }

    static {
        for (int i = 0; i < FRAMES.length; i++) FRAMES[i] = new Frame();
    }

    public static void registerShader(RegisterShadersEvent event) {
        try {
            event.registerShader(new ShaderInstance(event.getResourceProvider(), SHADER, DefaultVertexFormat.POSITION_COLOR_NORMAL), loaded -> shader = loaded);
        } catch (Exception e) {
            shader = null;
            SpicedCider.LOGGER.warn("Wind streak shader failed to load, using the vanilla line shader", e);
        }
    }

    static ShaderInstance shader() {
        ShaderInstance loaded = shader;
        return loaded != null ? loaded : GameRenderer.getRendertypeLinesShader();
    }

    @SubscribeEvent
    public static void onRenderLevel(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_LEVEL || !WindFx.streaksEnabled() || VistaFeeds.rendering()) return;
        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel level = minecraft.level;
        if (level == null || minecraft.player == null || !WindStreaks.anyActive()) return;
        WindFxConfig config = WindFx.config();
        float opacity = config.airStreakOpacity();
        if (config.airStreakAmount() <= 0.0F || opacity <= 0.0F) return;

        double partial = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        double time = WindFx.time();
        Vec3 camera = event.getCamera().getPosition();
        long tick = level.getGameTime();
        boolean visible = false;
        for (int i = 0; i < Pool.SLOTS; i++) {
            Frame frame = FRAMES[i];
            frame.alpha = build(level, WindStreaks.POOL[i], frame, partial, time, camera, tick);
            visible |= frame.alpha > 0.0;
        }
        if (!visible) return;

        minecraft.getMainRenderTarget().bindWrite(false);
        Matrix4fStack stack = RenderSystem.getModelViewStack();
        stack.pushMatrix();
        stack.mul(event.getModelViewMatrix());
        RenderSystem.applyModelViewMatrix();
        float thickness = config.airStreakWidth();
        submit(level, camera, tick, opacity * Render.HALO_OPACITY, Render.HALO_WIDTH, thickness);
        submit(level, camera, tick, opacity, Render.CORE_WIDTH, thickness);
        stack.popMatrix();
        RenderSystem.applyModelViewMatrix();
    }

    private static double build(ClientLevel level, WindStreak streak, Frame frame, double partial, double time, Vec3 camera, long tick) {
        if (!streak.active) return 0.0;
        double life = StreakMath.appear(streak.inTicks, partial) * StreakMath.expire(streak.fading, streak.age, streak.lifetime(), partial);
        if (life <= Fade.SKIP) return 0.0;
        double bx = Mth.lerp(partial, streak.prevX, streak.x);
        double by = Mth.lerp(partial, streak.prevY, streak.y);
        double bz = Mth.lerp(partial, streak.prevZ, streak.z);
        if (!streak.fading) {
            if (!streak.skyCached(tick)) streak.cacheSky(tick, StreakWorld.openAir(level, bx, by, bz, 0.0));
            if (!streak.skyOpen()) return 0.0;
        }
        double distance = Math.sqrt(camera.distanceToSqr(bx, by, bz));
        double alpha = Render.ALPHA_SCALE * life * StreakMath.range(distance) * StreakMath.vanish(streak.fading, streak.outTicks, partial);
        if (alpha <= 0.0) return 0.0;
        StreakShape shape = streak.shape;
        shape.trace(bx, by, bz, streak.dirX, streak.dirZ, streak.turbulence, time, frame.points);
        double head = shape.headAt(streak.age, partial);
        for (int k = 0; k < POINTS; k++) frame.strokes[k] = shape.stroke(k / (double) Path.SEGMENTS, time, head);
        return alpha;
    }

    private static void submit(ClientLevel level, Vec3 camera, long tick, float opacity, float widthScale, float thickness) {
        for (int i = 0; i < Pool.SLOTS; i++) {
            Frame frame = FRAMES[i];
            double alpha = frame.alpha * opacity;
            if (frame.alpha <= 0.0 || alpha <= Render.ALPHA_SKIP) continue;
            WindStreak streak = WindStreaks.POOL[i];
            BufferBuilder lines = null;
            for (int k = 0; k < Path.SEGMENTS; k++) {
                double from = frame.strokes[k];
                double to = frame.strokes[k + 1];
                if (Math.max(from, to) <= Render.TAPER_SKIP) continue;
                int fromAlpha = StreakMath.alphaByte(alpha, from);
                int toAlpha = StreakMath.alphaByte(alpha, to);
                if ((fromAlpha | toAlpha) == 0 || !passable(level, streak, frame.points, k, tick)) continue;
                if (lines == null) lines = Tesselator.getInstance().begin(VertexFormat.Mode.LINES, DefaultVertexFormat.POSITION_COLOR_NORMAL);
                segment(lines, streak, frame.points, k, camera, fromAlpha, toAlpha, from, to);
            }
            if (lines == null) continue;
            MeshData mesh = lines.build();
            if (mesh != null) typeFor(StreakMath.pixelWidth(widthScale * streak.shape.brush().width(), thickness)).draw(mesh);
        }
    }

    private static void segment(BufferBuilder lines, WindStreak streak, double[] points, int k, Vec3 camera,
                                int fromAlpha, int toAlpha, double from, double to) {
        int a = k * 3;
        int b = a + 3;
        double dx = points[b] - points[a];
        double dy = points[b + 1] - points[a + 1];
        double dz = points[b + 2] - points[a + 2];
        double span = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (span > 1.0E-4) {
            dx /= span;
            dy /= span;
            dz /= span;
        } else {
            dx = streak.dirX;
            dy = 0.0;
            dz = streak.dirZ;
        }
        emit(lines, points, a, camera, fromAlpha, StreakMath.thinning(from), dx, dy, dz);
        emit(lines, points, b, camera, toAlpha, StreakMath.thinning(to), dx, dy, dz);
    }

    private static void emit(BufferBuilder lines, double[] points, int i, Vec3 camera, int alpha, double thin, double dx, double dy, double dz) {
        lines.addVertex((float) (points[i] - camera.x), (float) (points[i + 1] - camera.y), (float) (points[i + 2] - camera.z))
                .setColor(Render.RED, Render.GREEN, Render.BLUE, alpha)
                .setNormal((float) (dx * thin), (float) (dy * thin), (float) (dz * thin));
    }

    private static boolean passable(ClientLevel level, WindStreak streak, double[] points, int k, long tick) {
        WindStreak.Gate known = streak.gate(tick, k);
        if (known != WindStreak.Gate.UNKNOWN) return known == WindStreak.Gate.OPEN;
        int a = k * 3;
        int b = a + 3;
        boolean open = !StreakWorld.inWater(level, points[a], points[a + 1], points[a + 2])
                && !StreakWorld.inWater(level, points[b], points[b + 1], points[b + 2])
                && (streak.fading || StreakWorld.openAir(level, points[a], points[a + 1], points[a + 2], 0.0)
                && StreakWorld.openAir(level, points[b], points[b + 1], points[b + 2], 0.0))
                && StreakWorld.unobstructed(level, points[a], points[a + 1], points[a + 2], points[b], points[b + 1], points[b + 2]);
        streak.cacheGate(k, open);
        return open;
    }

    private static RenderType typeFor(float width) {
        return TYPES.computeIfAbsent(width, StreakRenderType::of);
    }

    private static final class StreakRenderType extends RenderType {
        private StreakRenderType(String name, VertexFormat format, VertexFormat.Mode mode, int bufferSize, boolean affectsCrumbling, boolean sortOnUpload, Runnable setup, Runnable clear) {
            super(name, format, mode, bufferSize, affectsCrumbling, sortOnUpload, setup, clear);
        }

        static RenderType of(float width) {
            return create("spicedcider_wind_streak_" + width, DefaultVertexFormat.POSITION_COLOR_NORMAL, VertexFormat.Mode.LINES,
                    1536, false, false, CompositeState.builder()
                            .setShaderState(new ShaderStateShard(WindStreakRenderer::shader))
                            .setLineState(new LineStateShard(OptionalDouble.of(width)))
                            .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                            .setDepthTestState(LEQUAL_DEPTH_TEST)
                            .setWriteMaskState(COLOR_WRITE)
                            .setCullState(NO_CULL)
                            .createCompositeState(false));
        }
    }
}
