package com.jjkawait.client;

import com.jjkawait.Progress;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.text.Text;

/** Curse energy bar, level, xp bar, veil status and the Umbral Strike timing ring. */
public final class Hud {
    private Hud() {
    }

    public static void render(DrawContext g, RenderTickCounter tickCounter) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden || ClientState.origin == 0) {
            return;
        }
        TextRenderer tr = mc.textRenderer;
        int w = g.getScaledWindowWidth();
        int h = g.getScaledWindowHeight();

        int level = ClientState.level;
        int max = Progress.maxEnergy(level);
        int need = Progress.xpForNext(level);

        int x = 8;
        int y = h - 62;
        g.fill(x - 4, y - 4, x + 126, y + 50, 0x99000000);
        g.drawTextWithShadow(tr, Text.literal(Progress.originName(ClientState.origin) + "  Lv " + level), x, y, 0xFFE0B0FF);

        float xpFrac = level >= Progress.MAX_LEVEL ? 1.0f : Math.min(1.0f, ClientState.xp / (float) need);
        g.fill(x, y + 12, x + 120, y + 16, 0xFF2A2A2A);
        g.fill(x, y + 12, x + (int) (120 * xpFrac), y + 16, 0xFF7C4DFF);

        float eFrac = Math.min(1.0f, ClientState.energy / (float) max);
        g.fill(x, y + 21, x + 120, y + 31, 0xFF1A1A1A);
        g.fill(x, y + 21, x + (int) (120 * eFrac), y + 31, 0xFF3AA6FF);
        g.drawTextWithShadow(tr, Text.literal("Curse Energy " + ClientState.energy + "/" + max), x, y + 35, 0xFFFFFFFF);

        if (ClientState.origin == 1 && ClientState.veil) {
            g.drawTextWithShadow(tr, Text.literal("Boundless Veil: ON"), x, y - 14, 0xFF7FE9FF);
        }

        if (ClientState.origin == 2 && ClientState.focus > 0) {
            int cx = w / 2;
            int cy = h / 2 + 18;
            int f = ClientState.focus;
            g.fill(cx - 22, cy, cx + 22, cy + 5, 0xAA000000);
            if (f >= 100) {
                boolean blink = (System.currentTimeMillis() / 60) % 2 == 0;
                int color = blink ? 0xFFFF2020 : 0xFFFFFFFF;
                g.fill(cx - 22, cy, cx + 22, cy + 5, color);
                g.drawCenteredTextWithShadow(tr, Text.literal("STRIKE!"), cx, cy - 11, color);
            } else {
                g.fill(cx - 22, cy, cx - 22 + (int) (44 * f / 100.0f), cy + 5, 0xFF8A1020);
            }
        }
    }
}
