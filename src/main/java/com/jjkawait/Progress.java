package com.jjkawait;

import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

/** Leveling formulas and shared names. */
public final class Progress {
    public static final int MAX_LEVEL = 30;

    private Progress() {
    }

    public static int maxEnergy(int level) {
        return 100 + 15 * level;
    }

    public static int xpForNext(int level) {
        return 80 + 40 * level;
    }

    public static String originName(int origin) {
        return switch (origin) {
            case 1 -> "Boundless Sorcerer";
            case 2 -> "Vessel Fighter";
            default -> "Unchosen";
        };
    }

    public static String originHint(int origin) {
        return switch (origin) {
            case 1 -> "Press V (or right-click the Tome) to raise the Boundless Veil. Sixfold Sight shows nearby curses.";
            case 2 -> "Stand still. When the ring under your crosshair flashes, punch for an Umbral Strike.";
            default -> "Right-click the Origin Tome to choose a path.";
        };
    }

    public static void addXp(ServerPlayerEntity p, PlayerData d, int amount) {
        if (d.level >= MAX_LEVEL) {
            return;
        }
        d.xp += amount;
        boolean up = false;
        while (d.level < MAX_LEVEL && d.xp >= xpForNext(d.level)) {
            d.xp -= xpForNext(d.level);
            d.level++;
            up = true;
        }
        if (d.level >= MAX_LEVEL) {
            d.xp = 0;
        }
        if (up) {
            d.energy = maxEnergy(d.level);
            p.sendMessage(Text.literal("Level up! You are now level " + d.level + ".").formatted(Formatting.LIGHT_PURPLE), false);
            p.getWorld().playSound(null, p.getBlockPos(), SoundEvents.ENTITY_PLAYER_LEVELUP, SoundCategory.PLAYERS, 1.0f, 0.8f);
        }
    }
}
