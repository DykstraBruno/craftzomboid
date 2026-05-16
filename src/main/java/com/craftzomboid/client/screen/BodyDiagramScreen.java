package com.craftzomboid.client.screen;

import com.craftzomboid.CraftZomboid;
import com.craftzomboid.client.ClientBodyHealthCache;
import com.craftzomboid.needs.BodyPart;
import com.craftzomboid.network.NetworkHandler;
import com.craftzomboid.network.SyncBodyHealthPacket.WoundView;
import com.craftzomboid.network.TreatBodyPartPacket;
import com.craftzomboid.survival.medical.MedicalItem;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/**
 * Project-Zomboid-style body panel. Left side: silhouette with clickable
 * regions for each BodyPart, colored by worst wound. Right side: list of
 * wounds on the selected part with one button per applicable inventory
 * item that can treat the selected wound.
 *
 * Server is authoritative — every action goes through TreatBodyPartPacket.
 * This screen never mutates state directly.
 */
public final class BodyDiagramScreen extends Screen {

    private static final int PANEL_W = 240;
    private static final int PANEL_H = 180;

    private BodyPart selected = BodyPart.TORSO;
    private int selectedWound = 0;

    public BodyDiagramScreen() {
        super(Component.translatable("screen." + CraftZomboid.MOD_ID + ".body_diagram.title"));
    }

    @Override
    protected void init() {
        super.init();
    }

    @Override
    public boolean isPauseScreen() { return false; }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g);
        super.render(g, mouseX, mouseY, partialTick);

        int left = (this.width  - PANEL_W) / 2;
        int top  = (this.height - PANEL_H) / 2;

        g.fill(left, top, left + PANEL_W, top + PANEL_H, 0xC0101010);
        g.drawCenteredString(this.font, this.title, this.width / 2, top + 6, 0xFFFFFFFF);

        drawSilhouette(g, left + 8, top + 24);
        drawWoundList(g, left + 120, top + 24, mouseX, mouseY);
    }

    private void drawSilhouette(GuiGraphics g, int x, int y) {
        // Crude humanoid silhouette built from rectangles. Each region is one
        // BodyPart hitbox so clicks select the part.
        drawPart(g, BodyPart.HEAD,  x + 32, y + 0,  16, 16);
        drawPart(g, BodyPart.TORSO, x + 24, y + 18, 32, 36);
        drawPart(g, BodyPart.L_ARM, x + 8,  y + 18, 14, 36);
        drawPart(g, BodyPart.R_ARM, x + 58, y + 18, 14, 36);
        drawPart(g, BodyPart.L_LEG, x + 26, y + 58, 12, 36);
        drawPart(g, BodyPart.R_LEG, x + 42, y + 58, 12, 36);
    }

    private void drawPart(GuiGraphics g, BodyPart part, int x, int y, int w, int h) {
        List<WoundView> wounds = ClientBodyHealthCache.get(part);
        int color = colorFor(wounds);
        int border = (part == selected) ? 0xFFFFFFFF : 0xFF202020;
        g.fill(x - 1, y - 1, x + w + 1, y + h + 1, border);
        g.fill(x, y, x + w, y + h, color);
    }

    private static int colorFor(List<WoundView> wounds) {
        if (wounds.isEmpty()) return 0xFF306030;
        boolean zomb = false, infected = false, bleeding = false;
        float worstSeverity = 0f;
        for (WoundView w : wounds) {
            if (w.zombified) zomb = true;
            if (w.infected) infected = true;
            if (w.bleeding) bleeding = true;
            if (w.severity > worstSeverity) worstSeverity = w.severity;
        }
        if (zomb) return 0xFF8030C0;
        if (infected) return 0xFFC09020;
        if (bleeding) return 0xFFC02020;
        return interpolate(0xFFA0A030, 0xFFC04040, worstSeverity);
    }

    private static int interpolate(int a, int b, float t) {
        t = Math.max(0f, Math.min(1f, t));
        int ar = (a >> 16) & 0xFF, ag = (a >> 8) & 0xFF, ab = a & 0xFF;
        int br = (b >> 16) & 0xFF, bg = (b >> 8) & 0xFF, bb = b & 0xFF;
        int r = Math.round(ar + (br - ar) * t);
        int gr = Math.round(ag + (bg - ag) * t);
        int bl = Math.round(ab + (bb - ab) * t);
        return 0xFF000000 | (r << 16) | (gr << 8) | bl;
    }

    private void drawWoundList(GuiGraphics g, int x, int y, int mouseX, int mouseY) {
        g.drawString(this.font, partLabel(selected), x, y, 0xFFFFFFFF, false);
        List<WoundView> wounds = ClientBodyHealthCache.get(selected);
        if (wounds.isEmpty()) {
            g.drawString(this.font,
                    Component.translatable("screen." + CraftZomboid.MOD_ID + ".body_diagram.no_wounds"),
                    x, y + 14, 0xFF808080, false);
            return;
        }

        int row = y + 14;
        for (int i = 0; i < wounds.size(); i++) {
            WoundView w = wounds.get(i);
            int rowColor = (i == selectedWound) ? 0xFFFFFF00 : 0xFFFFFFFF;
            Component label = Component.translatable("wound." + CraftZomboid.MOD_ID + "." + w.type.getId())
                    .copy()
                    .append(severitySuffix(w))
                    .withStyle(style -> style.withColor(rowColor));
            g.drawString(this.font, label, x, row, rowColor, false);
            row += 10;
        }

        // Hint: list applicable medical items in inventory and let click apply.
        row += 4;
        g.drawString(this.font, "Apply:", x, row, 0xFFB0B0B0, false);
        row += 10;
        WoundView selW = wounds.get(Math.min(selectedWound, wounds.size() - 1));

        Inventory inv = Minecraft.getInstance().player != null
                ? Minecraft.getInstance().player.getInventory()
                : null;
        if (inv == null) return;

        for (int slot = 0; slot < inv.getContainerSize(); slot++) {
            ItemStack stack = inv.getItem(slot);
            if (!(stack.getItem() instanceof MedicalItem med)) continue;
            if (!med.isApplicable(toServerWound(selW))) continue;
            String name = stack.getHoverName().getString();
            boolean hover = mouseX >= x && mouseX <= x + 100
                    && mouseY >= row && mouseY <= row + 10;
            int color = hover ? 0xFFFFFFAA : 0xFFAAAAAA;
            g.drawString(this.font, "[" + name + "]", x, row, color, false);
            row += 10;
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int left = (this.width  - PANEL_W) / 2;
        int top  = (this.height - PANEL_H) / 2;

        int sx = left + 8, sy = top + 24;
        if (hit(mouseX, mouseY, sx + 32, sy + 0,  16, 16)) { selected = BodyPart.HEAD;  selectedWound = 0; return true; }
        if (hit(mouseX, mouseY, sx + 24, sy + 18, 32, 36)) { selected = BodyPart.TORSO; selectedWound = 0; return true; }
        if (hit(mouseX, mouseY, sx + 8,  sy + 18, 14, 36)) { selected = BodyPart.L_ARM; selectedWound = 0; return true; }
        if (hit(mouseX, mouseY, sx + 58, sy + 18, 14, 36)) { selected = BodyPart.R_ARM; selectedWound = 0; return true; }
        if (hit(mouseX, mouseY, sx + 26, sy + 58, 12, 36)) { selected = BodyPart.L_LEG; selectedWound = 0; return true; }
        if (hit(mouseX, mouseY, sx + 42, sy + 58, 12, 36)) { selected = BodyPart.R_LEG; selectedWound = 0; return true; }

        // wound row clicks
        int x = left + 120, y = top + 24 + 14;
        List<WoundView> wounds = ClientBodyHealthCache.get(selected);
        for (int i = 0; i < wounds.size(); i++) {
            if (hit(mouseX, mouseY, x, y + i * 10, 110, 10)) {
                selectedWound = i;
                return true;
            }
        }

        // treatment row clicks
        if (!wounds.isEmpty()) {
            int rowY = top + 24 + 14 + wounds.size() * 10 + 4 + 10;
            WoundView selW = wounds.get(Math.min(selectedWound, wounds.size() - 1));
            Inventory inv = Minecraft.getInstance().player != null
                    ? Minecraft.getInstance().player.getInventory()
                    : null;
            if (inv == null) return super.mouseClicked(mouseX, mouseY, button);
            for (int slot = 0; slot < inv.getContainerSize(); slot++) {
                ItemStack stack = inv.getItem(slot);
                if (!(stack.getItem() instanceof MedicalItem med)) continue;
                if (!med.isApplicable(toServerWound(selW))) continue;
                if (hit(mouseX, mouseY, x, rowY, 110, 10)) {
                    NetworkHandler.sendToServer(new TreatBodyPartPacket(selected, selectedWound, slot));
                    return true;
                }
                rowY += 10;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private static boolean hit(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }

    private static Component partLabel(BodyPart p) {
        return Component.translatable("screen." + CraftZomboid.MOD_ID + ".body_diagram." + p.getId())
                .copy().withStyle(ChatFormatting.WHITE);
    }

    private static Component severitySuffix(WoundView w) {
        String tags = "";
        if (w.bleeding) tags += " §c(bleeding)§r";
        if (w.infected) tags += " §6(infected)§r";
        if (w.zombified) tags += " §5(zombified)§r";
        if (w.bandaged) tags += " §7(bandaged)§r";
        if (w.cleaned) tags += " §b(clean)§r";
        if (w.splinted) tags += " §f(splinted)§r";
        return Component.literal(String.format(" %.0f%%%s", w.severity * 100, tags));
    }

    /**
     * MedicalItem.isApplicable reads a server-side Wound; the client only has
     * a flag-based WoundView. Synthesize a minimal Wound that carries enough
     * state for the predicate (type, severity, bandaged/cleaned/splinted).
     */
    private static com.craftzomboid.needs.Wound toServerWound(WoundView v) {
        com.craftzomboid.needs.Wound w = new com.craftzomboid.needs.Wound(v.type, v.severity, 0L);
        w.setBandaged(v.bandaged);
        w.setCleaned(v.cleaned);
        w.setSplinted(v.splinted);
        w.setInfected(v.infected);
        w.setZombified(v.zombified);
        return w;
    }
}
