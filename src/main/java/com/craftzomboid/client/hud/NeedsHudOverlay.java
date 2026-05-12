package com.craftzomboid.client.hud;

import com.craftzomboid.CraftZomboid;
import com.craftzomboid.client.ClientStatsCache;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * First-pass HUD: 6 vertical bars top-left showing hunger, thirst, fatigue,
 * panic, boredom, happiness. Plain-rectangle rendering — moodle icons and
 * temperature/weight readouts arrive in subsequent passes.
 */
@Mod.EventBusSubscriber(modid = CraftZomboid.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class NeedsHudOverlay {

    public static final String ID = "needs";

    public static final IGuiOverlay INSTANCE = NeedsHudOverlay::render;

    private static final int BAR_WIDTH = 80;
    private static final int BAR_HEIGHT = 6;
    private static final int BAR_SPACING = 8;
    private static final int MARGIN_LEFT = 6;
    private static final int MARGIN_TOP = 6;

    private static final int COLOR_BG       = 0x80000000;
    private static final int COLOR_BORDER   = 0xFF202020;
    private static final int COLOR_HUNGER   = 0xFFE08020;
    private static final int COLOR_THIRST   = 0xFF20A0E0;
    private static final int COLOR_FATIGUE  = 0xFF808080;
    private static final int COLOR_PANIC    = 0xFFE02020;
    private static final int COLOR_BOREDOM  = 0xFF7050A0;
    private static final int COLOR_HAPPY    = 0xFF40C040;

    private NeedsHudOverlay() {}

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

        int y = MARGIN_TOP;

        // Project Zomboid bars deplete from full (right) toward empty (left)
        // for needs, but rise from empty for fatigue/panic/boredom. We render
        // "alarm" stats inverted so visually-full == bad.
        y = drawBar(graphics, MARGIN_LEFT, y, ClientStatsCache.getHunger() / 100f,    COLOR_HUNGER,  false);
        y = drawBar(graphics, MARGIN_LEFT, y, ClientStatsCache.getThirst() / 100f,    COLOR_THIRST,  false);
        y = drawBar(graphics, MARGIN_LEFT, y, ClientStatsCache.getFatigue() / 100f,   COLOR_FATIGUE, true);
        y = drawBar(graphics, MARGIN_LEFT, y, ClientStatsCache.getPanic() / 100f,     COLOR_PANIC,   true);
        y = drawBar(graphics, MARGIN_LEFT, y, ClientStatsCache.getBoredom() / 100f,   COLOR_BOREDOM, true);
        y = drawBar(graphics, MARGIN_LEFT, y, ClientStatsCache.getHappiness() / 100f, COLOR_HAPPY,   false);
    }

    private static int drawBar(GuiGraphics g, int x, int y, float frac, int color, boolean inverted) {
        frac = Math.max(0f, Math.min(1f, frac));
        int filledWidth = Math.round(BAR_WIDTH * frac);

        g.fill(x - 1, y - 1, x + BAR_WIDTH + 1, y + BAR_HEIGHT + 1, COLOR_BORDER);
        g.fill(x, y, x + BAR_WIDTH, y + BAR_HEIGHT, COLOR_BG);
        if (inverted) {
            g.fill(x + BAR_WIDTH - filledWidth, y, x + BAR_WIDTH, y + BAR_HEIGHT, color);
        } else {
            g.fill(x, y, x + filledWidth, y + BAR_HEIGHT, color);
        }

        return y + BAR_HEIGHT + BAR_SPACING;
    }
}
