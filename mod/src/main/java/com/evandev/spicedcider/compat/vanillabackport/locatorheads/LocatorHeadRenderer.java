/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Ported from Locator Heads by Haage001 (https://github.com/Haage001/locator-heads),
 * licensed under the GNU Lesser General Public License v3.0 only.
 * Modified for Vanilla Backport's locator bar on NeoForge 1.21.1.
 * See META-INF/licenses/locatorheads-LICENSE.txt and META-INF/licenses/locatorheads-GPL-3.0.txt.
 */
package com.evandev.spicedcider.compat.vanillabackport.locatorheads;

import com.blackgear.vanillabackport.client.api.modules.waypoints.WaypointStyle;
import com.blackgear.vanillabackport.client.api.modules.waypoints.WaypointStyleManager;
import com.blackgear.vanillabackport.common.api.modules.waypoints.TrackedWaypoint;
import com.blackgear.vanillabackport.common.api.modules.waypoints.Waypoint;
import com.blackgear.vanillabackport.core.util.Utilities;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.PlayerFaceRenderer;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.PlayerModelPart;

import java.util.UUID;

public final class LocatorHeadRenderer {

    private static final int UNIT = 100;
    private static final int DOT_SIZE = 9;
    private static final int FAR_SIZE = 5;

    public static boolean render(GuiGraphics graphics, TrackedWaypoint waypoint, Entity camera, int x, int y) {
        Minecraft minecraft = Minecraft.getInstance();
        UUID uuid = waypoint.id().left().orElse(null);
        if (uuid == null || minecraft.getConnection() == null) return false;
        PlayerInfo info = minecraft.getConnection().getPlayerInfo(uuid);
        if (info == null) return false;

        Waypoint.Icon icon = waypoint.icon();
        WaypointStyle style = WaypointStyleManager.INSTANCE.get(icon.style);
        float distance = Mth.sqrt((float) waypoint.distanceSquared(camera));
        float range = style.farDistance() - style.nearDistance();
        float progress = range <= 0.0F
                ? (distance <= style.nearDistance() ? 1.0F : 0.0F)
                : 1.0F - Mth.clamp((distance - style.nearDistance()) / range, 0.0F, 1.0F);
        int size = Mth.lerpInt(progress, FAR_SIZE * UNIT, DOT_SIZE * UNIT);

        Player player = minecraft.level != null ? minecraft.level.getPlayerByUUID(uuid) : null;
        boolean upsideDown = player != null && LivingEntityRenderer.isEntityUpsideDown(player);
        boolean hat = player == null || player.isModelPartShown(PlayerModelPart.HAT);
        int border = color(waypoint, icon) | 0xFF000000;

        int left = x * UNIT + DOT_SIZE * UNIT / 2 - size / 2;
        int top = y * UNIT + DOT_SIZE * UNIT / 2 - size / 2;
        int right = left + size;
        int bottom = top + size;

        graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
        graphics.pose().pushPose();
        graphics.pose().scale(1.0F / UNIT, 1.0F / UNIT, 1.0F);
        graphics.fill(left - UNIT, top - UNIT, right + UNIT, top, border);
        graphics.fill(left - UNIT, bottom, right + UNIT, bottom + UNIT, border);
        graphics.fill(left - UNIT, top, left, bottom, border);
        graphics.fill(right, top, right + UNIT, bottom, border);
        PlayerFaceRenderer.draw(graphics, info.getSkin().texture(), left, top, size, hat, upsideDown);
        graphics.pose().popPose();
        return true;
    }

    private static int color(TrackedWaypoint waypoint, Waypoint.Icon icon) {
        return icon.color.orElseGet(() -> waypoint.id().map(
                uuid -> Utilities.ColorUtils.setBrightness(FastColor.ARGB32.color(255, uuid.hashCode()), 0.9F),
                name -> Utilities.ColorUtils.setBrightness(FastColor.ARGB32.color(255, name.hashCode()), 0.9F)
        ));
    }
}
