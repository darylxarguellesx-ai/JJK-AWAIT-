package com.jjkawait.client;

import com.jjkawait.ModEntities;
import com.jjkawait.entity.CurseEntity;
import com.jjkawait.entity.CurseVariant;
import com.jjkawait.item.OriginTomeItem;
import com.jjkawait.net.ActionPayload;
import com.jjkawait.net.Net;
import com.jjkawait.net.SyncPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.model.CreeperEntityModel;
import net.minecraft.client.render.entity.model.EndermanEntityModel;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.render.entity.model.PigEntityModel;
import net.minecraft.client.render.entity.model.SilverfishEntityModel;
import net.minecraft.client.render.entity.model.SpiderEntityModel;
import net.minecraft.client.render.entity.model.ZombieEntityModel;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class JjkAwaitClient implements ClientModInitializer {
    public static KeyBinding veilKey;

    @Override
    public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(SyncPayload.ID, (payload, context) -> ClientState.update(payload));
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> ClientState.reset());

        // Right-clicking the Tome: open the path menu, or use your ability if a path is chosen.
        OriginTomeItem.CLIENT_USE = () -> {
            if (ClientState.origin == 0) {
                MinecraftClient.getInstance().setScreen(new OriginScreen());
            } else {
                ClientPlayNetworking.send(new ActionPayload(Net.VEIL));
            }
        };

        veilKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.jjkawait.veil", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_V, "key.categories.jjkawait"));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (veilKey.wasPressed()) {
                if (client.player != null && ClientState.origin != 0) {
                    ClientPlayNetworking.send(new ActionPayload(Net.VEIL));
                }
            }
        });

        HudRenderCallback.EVENT.register(Hud::render);

        for (CurseVariant v : CurseVariant.values()) {
            EntityRendererRegistry.register(ModEntities.TYPES.get(v),
                ctx -> new CurseRenderer(ctx, makeModel(ctx, v), v));
        }
    }

    private static EntityModel<CurseEntity> makeModel(EntityRendererFactory.Context ctx, CurseVariant v) {
        switch (v.model) {
            case SPIDER:
                return new SpiderEntityModel<CurseEntity>(ctx.getPart(EntityModelLayers.SPIDER));
            case ZOMBIE:
                return new ZombieEntityModel<CurseEntity>(ctx.getPart(EntityModelLayers.ZOMBIE));
            case SILVERFISH:
                return new SilverfishEntityModel<CurseEntity>(ctx.getPart(EntityModelLayers.SILVERFISH));
            case PIG:
                return new PigEntityModel<CurseEntity>(ctx.getPart(EntityModelLayers.PIG));
            case ENDERMAN:
                return new EndermanEntityModel<CurseEntity>(ctx.getPart(EntityModelLayers.ENDERMAN));
            case CREEPER:
            default:
                return new CreeperEntityModel<CurseEntity>(ctx.getPart(EntityModelLayers.CREEPER));
        }
    }
}
