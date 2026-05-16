package com.craftzomboid.client.screen;

import com.craftzomboid.CraftZomboid;
import com.craftzomboid.survival.proximity.ProximityLootMenu;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

/**
 * Bespoke chest-like screen rendering N rows of the proximity loot menu plus
 * player inventory. Falls back to the vanilla generic-9x3 chest GUI texture,
 * stretched/sliced manually so the row count is flexible.
 */
public final class ProximityLootScreen extends AbstractContainerScreen<ProximityLootMenu> {

    private static final ResourceLocation BG =
            new ResourceLocation("textures/gui/container/generic_54.png");

    private static final int TEX_W = 256;
    private static final int TEX_H = 256;

    public ProximityLootScreen(ProximityLootMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        this.imageWidth = 176;
        this.imageHeight = 17 + menu.getRows() * 18 + 14 + 3 * 18 + 4 + 18 + 7;
        this.inventoryLabelY = this.imageHeight - 94;
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        RenderSystem.setShader(net.minecraft.client.renderer.GameRenderer::getPositionTexShader);
        RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        int x = (this.width - this.imageWidth) / 2;
        int y = (this.height - this.imageHeight) / 2;

        int rows = this.menu.getRows();
        int containerBgHeight = 17 + rows * 18;
        int playerBgHeight = this.imageHeight - containerBgHeight;

        // top + container rows
        g.blit(BG, x, y, 0, 0, this.imageWidth, containerBgHeight, TEX_W, TEX_H);
        // player inventory section (lifted from generic_54.png bottom)
        g.blit(BG, x, y + containerBgHeight, 0, 126, this.imageWidth, playerBgHeight, TEX_W, TEX_H);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(g);
        super.render(g, mouseX, mouseY, partialTick);
        this.renderTooltip(g, mouseX, mouseY);
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        g.drawString(this.font, this.title, this.titleLabelX, this.titleLabelY, 0x404040, false);
        g.drawString(this.font, this.playerInventoryTitle, this.inventoryLabelX, this.inventoryLabelY, 0x404040, false);
        int hint = this.menu.getContainerSlotCount();
        Component sub = Component.translatable(
                "screen." + CraftZomboid.MOD_ID + ".proximity_loot.slot_count", hint);
        g.drawString(this.font, sub, this.titleLabelX + 80, this.titleLabelY, 0x808080, false);
    }
}
