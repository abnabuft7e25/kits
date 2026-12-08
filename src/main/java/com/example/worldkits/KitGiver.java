package com.example.worldkits;

import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class KitGiver {
    private static final String GIVEN_TAG = "worldkits_given";

    public static void register() {
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            if (!server.isSingleplayer()) return;
            Kit kit = KitStore.selectedKit();
            if (kit == null) return;

            ServerPlayerEntity player = handler.getPlayer();
            // Only in a brand new world (first ~5 seconds) and only once per player
            if (server.getOverworld().getTime() > 100) return;
            if (player.getCommandTags().contains(GIVEN_TAG)) return;
            player.addCommandTag(GIVEN_TAG);

            server.execute(() -> give(player, kit));
        });
    }

    private static void give(ServerPlayerEntity player, Kit kit) {
        equip(player, EquipmentSlot.HEAD, kit.head);
        equip(player, EquipmentSlot.CHEST, kit.chest);
        equip(player, EquipmentSlot.LEGS, kit.legs);
        equip(player, EquipmentSlot.FEET, kit.feet);
        equip(player, EquipmentSlot.OFFHAND, kit.offhand);
        for (int i = 0; i < 9; i++) {
            ItemStack stack = parse(kit.hotbar[i]);
            if (!stack.isEmpty()) player.getInventory().setStack(i, stack);
        }
        player.sendMessage(Text.literal("Kit given: " + kit.name), false);
    }

    private static void equip(ServerPlayerEntity player, EquipmentSlot slot, String text) {
        ItemStack stack = parse(text);
        if (!stack.isEmpty()) player.equipStack(slot, stack);
    }

    /** Accepts "minecraft:diamond_sword" or "cooked_beef 64". */
    public static ItemStack parse(String text) {
        if (text == null) return ItemStack.EMPTY;
        String[] parts = text.trim().split("\\s+");
        if (parts.length == 0 || parts[0].isEmpty()) return ItemStack.EMPTY;
        Identifier id = Identifier.tryParse(parts[0]);
        if (id == null || !Registries.ITEM.containsId(id)) return ItemStack.EMPTY;
        Item item = Registries.ITEM.get(id);
        int count = 1;
        if (parts.length > 1) {
            try {
                count = Integer.parseInt(parts[1]);
            } catch (NumberFormatException ignored) {
            }
        }
        count = Math.max(1, Math.min(count, item.getMaxCount()));
        return new ItemStack(item, count);
    }
}
