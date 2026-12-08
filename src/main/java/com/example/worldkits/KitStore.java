package com.example.worldkits;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class KitStore {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("worldkits.json");

    public static class Data {
        public List<Kit> kits = new ArrayList<>();
        public int selected = -1; // -1 = no kit
    }

    public static Data data = new Data();

    public static void load() {
        try {
            if (Files.exists(FILE)) {
                Data d = GSON.fromJson(Files.readString(FILE), Data.class);
                if (d != null && d.kits != null) data = d;
            } else {
                data.kits.add(defaultKit());
                save();
            }
        } catch (Exception e) {
            e.printStackTrace();
            if (data.kits.isEmpty()) data.kits.add(defaultKit());
        }
    }

    public static void save() {
        try {
            Files.writeString(FILE, GSON.toJson(data));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static Kit selectedKit() {
        if (data.selected >= 0 && data.selected < data.kits.size()) return data.kits.get(data.selected);
        return null;
    }

    private static Kit defaultKit() {
        Kit k = new Kit("Starter");
        k.head = "minecraft:iron_helmet";
        k.chest = "minecraft:iron_chestplate";
        k.legs = "minecraft:iron_leggings";
        k.feet = "minecraft:iron_boots";
        k.offhand = "minecraft:totem_of_undying";
        k.hotbar[0] = "minecraft:iron_sword";
        k.hotbar[1] = "minecraft:iron_pickaxe";
        k.hotbar[2] = "minecraft:iron_axe";
        k.hotbar[3] = "minecraft:iron_shovel";
        k.hotbar[4] = "minecraft:cooked_beef 64";
        k.hotbar[5] = "minecraft:torch 64";
        return k;
    }
}
