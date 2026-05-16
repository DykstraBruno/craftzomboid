package com.craftzomboid.client.hud;

import com.craftzomboid.CraftZomboid;
import com.craftzomboid.client.ClientBodyHealthCache;
import com.craftzomboid.client.ClientStatsCache;
import com.craftzomboid.needs.Moodle;
import com.craftzomboid.needs.MoodleEvaluator;
import com.craftzomboid.needs.MoodleEvaluator.Snapshot;
import com.craftzomboid.network.SyncBodyHealthPacket.WoundView;
import com.craftzomboid.needs.BodyPart;
import com.craftzomboid.registry.ModEffects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;
import java.util.Map;

/**
 * PZ-style status icons stacked top-right. Each active moodle renders as a
 * 18x18 colored square with severity dots in the lower-right corner. A tiny
 * label is drawn left of the icon. No texture atlas yet — colored shapes
 * fill in until real iconography lands.
 */
@Mod.EventBusSubscriber(modid = CraftZomboid.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class MoodlesHudOverlay {

    public static final String ID = "moodles";
    public static final IGuiOverlay INSTANCE = MoodlesHudOverlay::render;

    private static final int ICON_SIZE = 18;
    private static final int MARGIN = 6;
    private static final int SPACING = 4;

    private MoodlesHudOverlay() {}

    @SubscribeEvent
    public static void onRegister(RegisterGuiOverlaysEvent event) {
        event.registerAboveAll(ID, INSTANCE);
    }

    private static void render(net.minecraftforge.client.gui.overlay.ForgeGui gui,
                               GuiGraphics graphics, float partialTick,
                               int screenWidth, int screenHeight) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null) return;
        if (mc.options.hideGui) return;
        if (player.isCreative() || player.isSpectator()) return;
        if (!ClientStatsCache.isPopulated()) return;

        Snapshot snap = buildSnapshot(player);
        Map<Moodle, Integer> levels = MoodleEvaluator.evaluate(snap);

        int x = screenWidth - MARGIN - ICON_SIZE;
        int y = MARGIN;
        for (Moodle m : Moodle.values()) {
            int level = levels.getOrDefault(m, 0);
            if (level <= 0) continue;
            drawIcon(graphics, x, y, m, level);
            String label = Component.translatable(m.translationKey()).getString();
            int lblW = mc.font.width(label);
            graphics.drawString(mc.font, label, x - lblW - 4, y + (ICON_SIZE - 8) / 2,
                    0xFFE0E0E0, true);
            y += ICON_SIZE + SPACING;
        }
    }

    private static void drawIcon(GuiGraphics g, int x, int y, Moodle moodle, int level) {
        // background plate + colored core
        g.fill(x - 1, y - 1, x + ICON_SIZE + 1, y + ICON_SIZE + 1, 0xFF101010);
        g.fill(x, y, x + ICON_SIZE, y + ICON_SIZE, moodle.getColor());
        // severity dots — 1 to 4, bottom row
        int dotY = y + ICON_SIZE - 4;
        for (int i = 0; i < level; i++) {
            int dotX = x + 2 + i * 4;
            g.fill(dotX, dotY, dotX + 2, dotY + 2, 0xFFFFFFFF);
        }
    }

    private static Snapshot buildSnapshot(LocalPlayer player) {
        int bleedingCount = 0;
        float totalSeverity = 0f;
        boolean infected = false;
        boolean zomb = false;

        if (ClientBodyHealthCache.isPopulated()) {
            for (BodyPart p : BodyPart.values()) {
                List<WoundView> list = ClientBodyHealthCache.get(p);
                for (WoundView w : list) {
                    if (w.bleeding) bleedingCount++;
                    totalSeverity += w.severity;
                    if (w.infected) infected = true;
                    if (w.zombified) zomb = true;
                }
            }
        }

        boolean painSuppressed = ModEffects.PAINKILLER.isPresent()
                && player.hasEffect(ModEffects.PAINKILLER.get());

        return new Snapshot(
                ClientStatsCache.getHunger(),
                ClientStatsCache.getThirst(),
                ClientStatsCache.getFatigue(),
                ClientStatsCache.getPanic(),
                ClientStatsCache.getBoredom(),
                ClientStatsCache.getHappiness(),
                ClientStatsCache.getTemperature(),
                bleedingCount,
                totalSeverity,
                infected,
                zomb,
                painSuppressed
        );
    }
}
