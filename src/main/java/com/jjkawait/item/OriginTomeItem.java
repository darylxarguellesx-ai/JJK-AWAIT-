package com.jjkawait.item;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

/**
 * The book you spawn with. Right-click opens the path menu (client side), or toggles your
 * ability once a path is chosen.
 */
public class OriginTomeItem extends Item {
    /** Set by the client entrypoint so this class never touches client-only code directly. */
    public static Runnable CLIENT_USE = () -> { };

    public OriginTomeItem(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (world.isClient) {
            CLIENT_USE.run();
        }
        return TypedActionResult.success(stack);
    }
}
