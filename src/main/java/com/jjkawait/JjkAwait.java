package com.jjkawait;

import com.jjkawait.net.Net;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Minecraft JJK AWAIT - main entrypoint. */
public class JjkAwait implements ModInitializer {
    public static final String MOD_ID = "jjkawait";
    public static final Logger LOGGER = LoggerFactory.getLogger("JJK AWAIT");

    @Override
    public void onInitialize() {
        ModItems.init();
        ModEntities.init();
        Net.register();
        Abilities.init();

        ServerLifecycleEvents.SERVER_STARTED.register(PlayerStore::load);
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> PlayerStore.save());

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayerEntity p = handler.getPlayer();
            PlayerData d = PlayerStore.get(p);
            if (d.origin == 0) {
                giveTomeIfMissing(p);
            }
            Net.sync(p);
        });
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            PlayerData d = PlayerStore.get(handler.getPlayer());
            d.veil = false;
            PlayerStore.save();
        });
        ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> {
            PlayerData d = PlayerStore.get(newPlayer);
            d.veil = false;
            d.hasLast = false;
            d.stillTicks = 0;
            d.focus = 0;
            d.sentFocus = 0;
            if (d.origin == 0) {
                giveTomeIfMissing(newPlayer);
            }
            Net.sync(newPlayer);
        });

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
            dispatcher.register(CommandManager.literal("jjkawait")
                .requires(src -> src.hasPermissionLevel(2))
                .then(CommandManager.literal("reset").executes(ctx -> {
                    ServerPlayerEntity p = ctx.getSource().getPlayerOrThrow();
                    PlayerData d = PlayerStore.get(p);
                    d.origin = 0;
                    d.level = 1;
                    d.xp = 0;
                    d.energy = Progress.maxEnergy(1);
                    d.veil = false;
                    giveTomeIfMissing(p);
                    Net.sync(p);
                    ctx.getSource().sendFeedback(() -> Text.literal("Your path was reset. Use the Origin Tome to choose again."), false);
                    return 1;
                }))
                .then(CommandManager.literal("tome").executes(ctx -> {
                    ServerPlayerEntity p = ctx.getSource().getPlayerOrThrow();
                    giveTome(p);
                    return 1;
                }))
                .then(CommandManager.literal("energy").executes(ctx -> {
                    ServerPlayerEntity p = ctx.getSource().getPlayerOrThrow();
                    PlayerData d = PlayerStore.get(p);
                    d.energy = Progress.maxEnergy(d.level);
                    Net.sync(p);
                    ctx.getSource().sendFeedback(() -> Text.literal("Curse energy refilled."), false);
                    return 1;
                }))
                .then(CommandManager.literal("level")
                    .then(CommandManager.argument("n", IntegerArgumentType.integer(1, Progress.MAX_LEVEL))
                        .executes(ctx -> {
                            ServerPlayerEntity p = ctx.getSource().getPlayerOrThrow();
                            PlayerData d = PlayerStore.get(p);
                            d.level = IntegerArgumentType.getInteger(ctx, "n");
                            d.xp = 0;
                            d.energy = Progress.maxEnergy(d.level);
                            Net.sync(p);
                            ctx.getSource().sendFeedback(() -> Text.literal("Level set to " + d.level + "."), false);
                            return 1;
                        })))));

        LOGGER.info("Minecraft JJK AWAIT loaded.");
    }

    public static void giveTomeIfMissing(ServerPlayerEntity p) {
        if (p.getInventory().count(ModItems.ORIGIN_TOME) == 0) {
            giveTome(p);
        }
    }

    public static void giveTome(ServerPlayerEntity p) {
        ItemStack stack = new ItemStack(ModItems.ORIGIN_TOME);
        if (!p.getInventory().insertStack(stack)) {
            p.dropItem(stack, false);
        }
    }
}
