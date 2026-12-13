package com.jjkawait;

import com.jjkawait.entity.CurseEntity;
import com.jjkawait.entity.CurseVariant;
import com.jjkawait.item.OriginTomeItem;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.entity.EntityType;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public final class ModItems {
    public static Item ORIGIN_TOME;

    private ModItems() {
    }

    public static void init() {
        ORIGIN_TOME = Registry.register(Registries.ITEM, Identifier.of(JjkAwait.MOD_ID, "origin_tome"),
            new OriginTomeItem(new Item.Settings().maxCount(1)));
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.TOOLS).register(entries -> entries.add(ORIGIN_TOME));
    }

    public static void registerEgg(CurseVariant v, EntityType<CurseEntity> type) {
        Item egg = Registry.register(Registries.ITEM, Identifier.of(JjkAwait.MOD_ID, v.id + "_spawn_egg"),
            new SpawnEggItem(type, v.eggPrimary, v.eggSecondary, new Item.Settings()));
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.SPAWN_EGGS).register(entries -> entries.add(egg));
    }
}
