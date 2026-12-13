package com.jjkawait.client;

import com.jjkawait.net.ActionPayload;
import com.jjkawait.net.Net;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

/** The menu that opens when you right-click the Origin Tome: pick one of two paths. */
public class OriginScreen extends Screen {
    public OriginScreen() {
        super(Text.literal("Origin Tome"));
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        int top = this.height / 2 - 70;
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Boundless Sorcerer"), b -> choose(Net.CHOOSE_BOUNDLESS))
            .dimensions(cx - 155, top + 110, 145, 20).build());
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Vessel Fighter"), b -> choose(Net.CHOOSE_VESSEL))
            .dimensions(cx + 10, top + 110, 145, 20).build());
    }

    private void choose(int action) {
        ClientPlayNetworking.send(new ActionPayload(action));
        this.close();
    }

    @Override
    public void renderBackground(DrawContext g, int mouseX, int mouseY, float delta) {
        super.renderBackground(g, mouseX, mouseY, delta);
        int cx = this.width / 2;
        int top = this.height / 2 - 70;
        g.fill(cx - 170, top - 12, cx + 170, top + 142, 0xE0140C1E);
        g.fill(cx - 170, top - 12, cx + 170, top - 10, 0xFF7C4DFF);
        g.fill(cx - 170, top + 140, cx + 170, top + 142, 0xFF7C4DFF);
    }

    @Override
    public void render(DrawContext g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        int cx = this.width / 2;
        int top = this.height / 2 - 70;
        g.drawCenteredTextWithShadow(this.textRenderer, Text.literal("ORIGIN TOME"), cx, top, 0xFFE0B0FF);
        g.drawCenteredTextWithShadow(this.textRenderer, Text.literal("Choose your path. This cannot be undone."), cx, top + 12, 0xFFAAAAAA);

        String[] left = {
            "Boundless Veil [V]:", "blocks hits, turns", "shots away.",
            "Sixfold Sight:", "see curses, regain", "energy twice as fast."
        };
        String[] right = {
            "Strength I fists.", "Stand still and wait", "for the ring to flash,",
            "then punch for an", "Umbral Strike."
        };
        int y = top + 34;
        for (String s : left) {
            g.drawTextWithShadow(this.textRenderer, Text.literal(s), cx - 155, y, 0xFF9AD8FF);
            y += 11;
        }
        y = top + 34;
        for (String s : right) {
            g.drawTextWithShadow(this.textRenderer, Text.literal(s), cx + 10, y, 0xFFFF8A8A);
            y += 11;
        }
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
