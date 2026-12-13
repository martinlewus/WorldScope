package com.pluh.kitpress;

import java.util.UUID;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;

public final class KitPressClient implements ClientModInitializer {
    private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(
            Identifier.fromNamespaceAndPath("kitpress", "main"));
    private static final KeyMapping GIVE_KIT = KeyMappingHelper.registerKeyMapping(
            new KeyMapping("key.kitpress.give", InputConstants.Type.KEYSYM, InputConstants.KEY_V, CATEGORY));

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (GIVE_KIT.consumeClick()) giveKit(client);
        });
    }

    private static void giveKit(Minecraft client) {
        if (client.player == null) return;
        MinecraftServer server = client.getSingleplayerServer();
        if (server == null) {
            client.player.sendSystemMessage(Component.literal(
                    "KitPress only changes inventory in a singleplayer or LAN-hosted world."));
            return;
        }
        UUID playerId = client.player.getUUID();
        server.execute(() -> {
            ServerPlayer player = server.getPlayerList().getPlayer(playerId);
            if (player == null) return;
            try {
                applyKit(player);
                player.sendSystemMessage(Component.literal(
                        "KitPress: kit delivered. Protection IV armor equipped; Elytra is in inventory."));
            } catch (RuntimeException exception) {
                player.sendSystemMessage(Component.literal(
                        "KitPress: kit failed: " + exception.getMessage()));
                throw exception;
            }
        });
    }

    private static void applyKit(ServerPlayer player) {
        Inventory inv = player.getInventory();
        clearInventorySafely(player);

        ItemStack protHelmet = armor(player, Items.NETHERITE_HELMET, "protection", true, false);
        ItemStack protChest = armor(player, Items.NETHERITE_CHESTPLATE, "protection", false, false);
        ItemStack protLegs = armor(player, Items.NETHERITE_LEGGINGS, "protection", false, false);
        ItemStack protBoots = armor(player, Items.NETHERITE_BOOTS, "protection", false, true);

        ItemStack blastHelmet = armor(player, Items.NETHERITE_HELMET, "blast_protection", true, false);
        ItemStack blastChest = armor(player, Items.NETHERITE_CHESTPLATE, "blast_protection", false, false);
        ItemStack blastLegs = armor(player, Items.NETHERITE_LEGGINGS, "blast_protection", false, false);
        ItemStack blastBoots = armor(player, Items.NETHERITE_BOOTS, "blast_protection", false, true);

        // Hotbar, slots 1-9.
        put(inv, 0, stack(Items.TNT_MINECART, 16));
        put(inv, 1, enchanted(player, Items.FLINT_AND_STEEL, "unbreaking", 3));
        put(inv, 2, enchanted(player, Items.NETHERITE_SWORD,
                "sharpness", 5, "mending", 1, "unbreaking", 3));
        put(inv, 3, stack(Items.RAIL, 256));
        put(inv, 4, enchanted(player, Items.BOW,
                "flame", 1, "quick_charge", 5, "mending", 1, "unbreaking", 3));
        put(inv, 5, enchanted(player, Items.NETHERITE_SPEAR,
                "mending", 1, "lunge", 3, "unbreaking", 3));
        put(inv, 6, stack(Items.FIREWORK_ROCKET, 141));
        put(inv, 7, blastChest);
        put(inv, 8, stack(Items.GOLDEN_APPLE, 128));

        // Main inventory row 1.
        put(inv, 9, stack(Items.TOTEM_OF_UNDYING, 1));
        put(inv, 10, stack(Items.TOTEM_OF_UNDYING, 1));
        put(inv, 11, stack(Items.TOTEM_OF_UNDYING, 1));
        put(inv, 12, stack(Items.TOTEM_OF_UNDYING, 1));
        put(inv, 13, stack(Items.WIND_CHARGE, 512));
        put(inv, 14, stack(Items.WIND_CHARGE, 512));
        put(inv, 15, stack(Items.TOTEM_OF_UNDYING, 1));
        put(inv, 16, stack(Items.TOTEM_OF_UNDYING, 1));
        put(inv, 17, stack(Items.TOTEM_OF_UNDYING, 1));

        // Main inventory row 2.
        put(inv, 18, protHelmet);
        put(inv, 19, protChest);
        put(inv, 20, protLegs);
        put(inv, 21, protBoots);
        put(inv, 22, stack(Items.TNT_MINECART, 16));
        put(inv, 23, stack(Items.TNT_MINECART, 16));
        put(inv, 24, stack(Items.ENDER_PEARL, 61));
        put(inv, 25, stack(Items.GOLDEN_APPLE, 128));
        put(inv, 26, enchanted(player, Items.ELYTRA, "unbreaking", 3, "mending", 1));

        // Main inventory row 3.
        put(inv, 27, stack(Items.ARROW, 512));
        put(inv, 28, enchanted(player, Items.MACE, "wind_burst", 1, "unbreaking", 3, "mending", 1));
        put(inv, 29, stack(Items.ENDER_PEARL, 64));
        put(inv, 30, stack(Items.TNT_MINECART, 16));
        put(inv, 31, stack(Items.TNT_MINECART, 16));
        put(inv, 32, stack(Items.TNT_MINECART, 16));
        put(inv, 33, stack(Items.FIREWORK_ROCKET, 512));
        put(inv, 34, stack(Items.EXPERIENCE_BOTTLE, 296));
        // Row 3, slot 9 remains empty.

        // Equip the second (Protection IV) armor set. Copies remain in row 2.
        player.setItemSlot(EquipmentSlot.HEAD, protHelmet.copy());
        player.setItemSlot(EquipmentSlot.CHEST, protChest.copy());
        player.setItemSlot(EquipmentSlot.LEGS, protLegs.copy());
        player.setItemSlot(EquipmentSlot.FEET, protBoots.copy());

        // Preserve existing Ender Chest contents when storing the rest of the
        // Blast Protection set. If it is full, safely drop the item at the player.
        stashOrDrop(player, blastHelmet);
        stashOrDrop(player, blastLegs);
        stashOrDrop(player, blastBoots);
        inv.setChanged();
    }

    private static ItemStack armor(ServerPlayer player, Item item, String protection,
            boolean helmet, boolean boots) {
        if (helmet) {
            return enchanted(player, item, protection, 4, "unbreaking", 3, "mending", 1,
                    "respiration", 3, "aqua_affinity", 1);
        }
        if (boots) {
            return enchanted(player, item, protection, 4, "unbreaking", 3, "mending", 1,
                    "feather_falling", 4, "depth_strider", 3);
        }
        return enchanted(player, item, protection, 4, "unbreaking", 3, "mending", 1);
    }

    private static ItemStack enchanted(ServerPlayer player, Item item, Object... pairs) {
        ItemStack stack = new ItemStack(item);
        for (int i = 0; i < pairs.length; i += 2) {
            String id = (String) pairs[i];
            int level = (Integer) pairs[i + 1];
            ResourceKey<Enchantment> key = ResourceKey.create(
                    Registries.ENCHANTMENT, Identifier.fromNamespaceAndPath("minecraft", id));
            Holder<Enchantment> holder = player.registryAccess()
                    .lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(key);
            stack.enchant(holder, level);
        }
        return stack;
    }

    private static ItemStack stack(Item item, int count) {
        ItemStack result = new ItemStack(item);
        result.setCount(count);
        return result;
    }

    private static void put(Inventory inv, int slot, ItemStack stack) {
        inv.setItem(slot, stack);
    }

    private static void clearInventorySafely(ServerPlayer player) {
        Inventory inventory = player.getInventory();

        // Move existing inventory stacks out before installing the fixed kit.
        // Empty Ender Chest slots are used first; anything that does not fit
        // is dropped at the player's feet rather than silently deleted.
        for (int slot = 0; slot < 36; slot++) {
            ItemStack existing = inventory.getItem(slot);
            if (!existing.isEmpty()) {
                ItemStack saved = existing.copy();
                inventory.setItem(slot, ItemStack.EMPTY);
                stashOrDrop(player, saved);
            }
        }

        // Preserve currently worn equipment and offhand items too.
        EquipmentSlot[] wornSlots = {
                EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS,
                EquipmentSlot.FEET, EquipmentSlot.OFFHAND
        };
        for (EquipmentSlot slot : wornSlots) {
            ItemStack existing = player.getItemBySlot(slot);
            if (!existing.isEmpty()) {
                ItemStack saved = existing.copy();
                player.setItemSlot(slot, ItemStack.EMPTY);
                stashOrDrop(player, saved);
            }
        }
    }

    private static void stashOrDrop(ServerPlayer player, ItemStack stack) {
        if (stack.isEmpty()) return;
        Container enderChest = player.getEnderChestInventory();
        for (int slot = 0; slot < enderChest.getContainerSize(); slot++) {
            if (enderChest.getItem(slot).isEmpty()) {
                enderChest.setItem(slot, stack);
                return;
            }
        }
        player.drop(stack, false, false);
    }
}
