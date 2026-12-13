package com.jjkawait.net;

import com.jjkawait.Abilities;
import com.jjkawait.PlayerData;
import com.jjkawait.PlayerStore;
import com.jjkawait.Progress;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public final class Net {
    public static final int CHOOSE_BOUNDLESS = 1;
    public static final int CHOOSE_VESSEL = 2;
    public static final int VEIL = 3;

    private Net() {
    }

    public static void register() {
        PayloadTypeRegistry.playS2C().register(SyncPayload.ID, SyncPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(ActionPayload.ID, ActionPayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(ActionPayload.ID,
            (payload, context) -> handle(context.player(), payload.action()));
    }

    public static void sync(ServerPlayerEntity p) {
        PlayerData d = PlayerStore.get(p);
        ServerPlayNetworking.send(p, new SyncPayload(d.origin, d.level, d.xp, d.energy, d.focus, d.veil ? 1 : 0));
    }

    private static void handle(ServerPlayerEntity p, int action) {
        PlayerData d = PlayerStore.get(p);
        switch (action) {
            case CHOOSE_BOUNDLESS, CHOOSE_VESSEL -> {
                if (d.origin != 0) {
                    p.sendMessage(Text.literal("You already chose your path."), true);
                    return;
                }
                d.origin = action == CHOOSE_BOUNDLESS ? 1 : 2;
                d.level = 1;
                d.xp = 0;
                d.energy = Progress.maxEnergy(1);
                p.sendMessage(Text.literal("You walk the path of the " + Progress.originName(d.origin) + ".")
                    .formatted(Formatting.LIGHT_PURPLE), false);
                p.sendMessage(Text.literal(Progress.originHint(d.origin)).formatted(Formatting.GRAY), false);
                p.getWorld().playSound(null, p.getBlockPos(), SoundEvents.BLOCK_ENCHANTMENT_TABLE_USE,
                    SoundCategory.PLAYERS, 1.0f, 0.7f);
                sync(p);
            }
            case VEIL -> Abilities.toggleVeil(p, d);
            default -> {
            }
        }
    }
}
