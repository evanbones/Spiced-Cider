package com.evandev.spicedcider.client.screen;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.content.casting.smeltery.SmelteryBlockEntity;
import com.evandev.spicedcider.content.casting.smeltery.SmelteryMenu;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.InventoryMenu;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

public class SmelteryScreen extends AbstractContainerScreen<SmelteryMenu> {
    private static final ResourceLocation LARGE_LAVA = ResourceLocation.fromNamespaceAndPath("bigwater", "block/lava_still");
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "textures/gui/container/smeltery.png");
    private static final int BASE_WIDTH = 176;
    private static final int SPLIT_X = 64;
    private static final int EDGE = 7;
    private static final int INVENTORY_TOP = 82;
    public static final int FUEL_X = 8;
    public static final int FUEL_Y = 18;
    public static final int FUEL_W = 14;
    private static final int BODY_TOP = 20;
    private static final int BODY_H = 44;
    private static final int TICK_V = 20;
    private static final int TICK_W = 9;
    public static final int TANK_X = 131;
    public static final int TANK_Y = 18;
    public static final int TANK_W = 37;
    private static final int MIN_LAYER = 3;
    private static final int SLOT_U = 176;
    public static final int BAR_W = 2;
    public static final int BAR_COLOR = 0xFFE8752A;

    public SmelteryScreen(SmelteryMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = BASE_WIDTH + menu.widening();
        this.imageHeight = 166 + menu.growth();
        this.inventoryLabelX = menu.inventoryX();
        this.inventoryLabelY = this.imageHeight - 94;
    }

    private SmelteryBlockEntity smeltery() {
        SmelteryBlockEntity smeltery = this.menu.smeltery();
        if (smeltery == null && Minecraft.getInstance().level != null
                && Minecraft.getInstance().level.getBlockEntity(this.menu.pos()) instanceof SmelteryBlockEntity be) {
            smeltery = be;
        }
        return smeltery;
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int x = this.leftPos;
        int y = this.topPos;
        int body = BODY_H + this.menu.growth();
        machineRow(graphics, y, 0, BODY_TOP);
        for (int row = 0; row < body; row += BODY_H) {
            machineRow(graphics, y + BODY_TOP + row, BODY_TOP, Math.min(BODY_H, body - row));
        }
        machineRow(graphics, y + BODY_TOP + body, BODY_TOP + BODY_H, INVENTORY_TOP - BODY_TOP - BODY_H);
        inventoryRows(graphics, y + INVENTORY_TOP + this.menu.growth());
        for (int tick = 1; tick < 4; tick++) {
            graphics.blit(TEXTURE, x + tankX() + TANK_W - TICK_W, y + TANK_Y + tankHeight() * tick / 4, SLOT_U, TICK_V, TICK_W, 1);
        }
        for (int slot = 0; slot < this.menu.machineSlots(); slot++) {
            graphics.blit(TEXTURE, x + this.menu.slotX(slot) - 1, y + this.menu.slotY(slot) - 1, SLOT_U, 0, 20, 18);
            int height = Math.round(this.menu.progress(slot) * 16.0F);
            if (height > 0) {
                int bx = x + this.menu.slotX(slot) + 17;
                int by = y + this.menu.slotY(slot) + 16;
                graphics.fill(bx, by - height, bx + BAR_W, by, BAR_COLOR);
            }
        }
        SmelteryBlockEntity smeltery = smeltery();
        if (smeltery == null) {
            return;
        }
        FluidStack fuel = smeltery.getFuel();
        if (!fuel.isEmpty()) {
            int height = Math.max(1, Math.round((float) tankHeight() * fuel.getAmount() / smeltery.fuelCapacity()));
            fluid(graphics, fuel, x + FUEL_X, y + FUEL_Y + tankHeight() - height, FUEL_W, height);
        }
        int bottom = y + TANK_Y + tankHeight();
        for (Segment segment : segments(smeltery)) {
            fluid(graphics, segment.fluid(), x + tankX(), bottom - segment.top(), TANK_W, segment.top() - segment.bottom());
        }
    }

    private void machineRow(GuiGraphics graphics, int y, int v, int height) {
        int widening = this.menu.widening();
        graphics.blit(TEXTURE, this.leftPos, y, 0, v, SPLIT_X, height);
        plain(graphics, this.leftPos + SPLIT_X, y, v, widening, height);
        graphics.blit(TEXTURE, this.leftPos + SPLIT_X + widening, y, SPLIT_X, v, BASE_WIDTH - SPLIT_X, height);
    }

    private void inventoryRows(GuiGraphics graphics, int y) {
        int widening = this.menu.widening();
        int height = 166 - INVENTORY_TOP;
        int left = widening / 2;
        graphics.blit(TEXTURE, this.leftPos, y, 0, INVENTORY_TOP, EDGE, height);
        plain(graphics, this.leftPos + EDGE, y, INVENTORY_TOP, left, height);
        graphics.blit(TEXTURE, this.leftPos + EDGE + left, y, EDGE, INVENTORY_TOP, BASE_WIDTH - 2 * EDGE, height);
        plain(graphics, this.leftPos + BASE_WIDTH - EDGE + left, y, INVENTORY_TOP, widening - left, height);
        graphics.blit(TEXTURE, this.leftPos + BASE_WIDTH - EDGE + widening, y, BASE_WIDTH - EDGE, INVENTORY_TOP, EDGE, height);
    }

    private static void plain(GuiGraphics graphics, int x, int y, int v, int width, int height) {
        if (width > 0) graphics.blit(TEXTURE, x, y, width, height, v < INVENTORY_TOP ? SPLIT_X : EDGE - 1, v, 1, height, 256, 256);
    }

    private int tankX() {
        return TANK_X + this.menu.widening();
    }

    private int tankHeight() {
        return 48 + this.menu.growth();
    }

    private record Segment(FluidStack fluid, int index, int bottom, int top) {
    }

    private List<Segment> segments(SmelteryBlockEntity smeltery) {
        List<Segment> list = new ArrayList<>();
        int level = 0;
        int amount = 0;
        List<FluidStack> metals = smeltery.getMetals();
        for (int i = 0; i < metals.size(); i++) {
            amount += metals.get(i).getAmount();
            int top = Math.max(level + MIN_LAYER, Math.round((float) tankHeight() * amount / smeltery.metalCapacity()));
            top = Math.min(tankHeight() - MIN_LAYER * (metals.size() - 1 - i), top);
            top = Math.min(tankHeight(), top);
            if (top > level) {
                list.add(new Segment(metals.get(i), i, level, top));
                level = top;
            }
        }
        return list;
    }

    private static void fluid(GuiGraphics graphics, FluidStack fluid, int x, int y, int width, int height) {
        if (height <= 0) {
            return;
        }
        IClientFluidTypeExtensions extensions = IClientFluidTypeExtensions.of(fluid.getFluid());
        TextureAtlasSprite sprite = stillSprite(fluid, extensions);
        int tileWidth = sprite.contents().width();
        int tileHeight = sprite.contents().height();
        int tint = extensions.getTintColor(fluid);
        float r = FastColor.ARGB32.red(tint) / 255.0F;
        float g = FastColor.ARGB32.green(tint) / 255.0F;
        float b = FastColor.ARGB32.blue(tint) / 255.0F;
        graphics.enableScissor(x, y, x + width, y + height);
        for (int ty = y + height - tileHeight; ty > y - tileHeight; ty -= tileHeight) {
            for (int tx = x; tx < x + width; tx += tileWidth) {
                graphics.blit(tx, ty, 0, tileWidth, tileHeight, sprite, r, g, b, 1.0F);
            }
        }
        graphics.disableScissor();
    }

    private static TextureAtlasSprite stillSprite(FluidStack fluid, IClientFluidTypeExtensions extensions) {
        Function<ResourceLocation, TextureAtlasSprite> atlas = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS);
        if (fluid.is(Fluids.LAVA)) {
            TextureAtlasSprite large = atlas.apply(LARGE_LAVA);
            if (!large.contents().name().equals(MissingTextureAtlasSprite.getLocation())) return large;
        }
        return atlas.apply(extensions.getStillTexture(fluid));
    }

    private boolean inTank(double mouseX, double mouseY) {
        double x = mouseX - this.leftPos;
        double y = mouseY - this.topPos;
        return x >= tankX() && x < tankX() + TANK_W && y >= TANK_Y && y < TANK_Y + tankHeight();
    }

    private Segment segmentAt(double mouseY) {
        SmelteryBlockEntity smeltery = smeltery();
        if (smeltery == null) {
            return null;
        }
        double fromBottom = this.topPos + TANK_Y + tankHeight() - mouseY;
        for (Segment segment : segments(smeltery)) {
            if (fromBottom >= segment.bottom() && fromBottom < segment.top()) {
                return segment;
            }
        }
        return null;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (inTank(mouseX, mouseY) && this.minecraft != null && this.minecraft.gameMode != null) {
            Segment segment = segmentAt(mouseY);
            if (segment != null && button == 0 && hasShiftDown()) {
                this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, SmelteryMenu.DUMP_OFFSET + segment.index());
                return true;
            }
            if (segment != null && button == 0 && segment.index() > 0) {
                this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, segment.index());
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    protected void renderTooltip(GuiGraphics graphics, int mouseX, int mouseY) {
        super.renderTooltip(graphics, mouseX, mouseY);
        if (!this.menu.getCarried().isEmpty()) {
            return;
        }
        SmelteryBlockEntity smeltery = smeltery();
        int x = mouseX - this.leftPos;
        int y = mouseY - this.topPos;
        if (inTank(mouseX, mouseY)) {
            List<Component> lines = new ArrayList<>();
            Segment segment = segmentAt(mouseY);
            if (segment == null) {
                lines.add(Component.translatable("spicedcider.smeltery.metal", smeltery == null ? 0 : smeltery.metalAmount(), smeltery == null ? 0 : smeltery.metalCapacity()));
            } else {
                lines.add(Component.translatable("spicedcider.crucible.fluid", segment.fluid().getAmount(), segment.fluid().getHoverName()));
                lines.add(Component.translatable(segment.index() == 0 ? "spicedcider.smeltery.draining" : "spicedcider.smeltery.select").withStyle(ChatFormatting.GRAY));
                lines.add(Component.translatable("spicedcider.smeltery.dump").withStyle(ChatFormatting.DARK_GRAY));
            }
            graphics.renderComponentTooltip(this.font, lines, mouseX, mouseY);
        } else if (x >= FUEL_X && x < FUEL_X + FUEL_W && y >= FUEL_Y && y < FUEL_Y + tankHeight()) {
            FluidStack fuel = smeltery == null ? FluidStack.EMPTY : smeltery.getFuel();
            Component line = fuel.isEmpty()
                    ? Component.translatable("spicedcider.smeltery.no_fuel")
                    : Component.translatable("spicedcider.crucible.fluid", fuel.getAmount(), fuel.getHoverName());
            graphics.renderComponentTooltip(this.font, List.of(line), mouseX, mouseY);
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
    }
}
