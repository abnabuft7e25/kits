package com.example.worldkits;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.gui.screen.world.CreateWorldScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class WorldKitsClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        KitStore.load();
        KitGiver.register();

        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (screen instanceof CreateWorldScreen) {
                Kit kit = KitStore.selectedKit();
                String label = "Kit: " + (kit == null ? "None" : kit.name);
                ButtonWidget button = ButtonWidget.builder(Text.literal(label),
                                b -> client.setScreen(new KitsScreen(screen)))
                        .dimensions(scaledWidth - 126, 6, 120, 20).build();
                Screens.getButtons(screen).add(button);
            }
        });
    }
}
