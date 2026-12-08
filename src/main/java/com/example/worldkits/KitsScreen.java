package com.example.worldkits;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class KitsScreen extends Screen {
    private final Screen parent;

    public KitsScreen(Screen parent) {
        super(Text.literal("World Kits"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        int y = this.height / 2 - 30;

        addDrawableChild(ButtonWidget.builder(Text.literal("< Previous"), b -> cycle(-1))
                .dimensions(cx - 155, y, 100, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("No kit"), b -> KitStore.data.selected = -1)
                .dimensions(cx - 50, y, 100, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Next >"), b -> cycle(1))
                .dimensions(cx + 55, y, 100, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Edit kit"), b -> {
            Kit kit = KitStore.selectedKit();
            if (kit != null) this.client.setScreen(new KitEditorScreen(this, kit));
        }).dimensions(cx - 155, y + 28, 100, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("New kit"), b -> {
            Kit kit = new Kit("Kit " + (KitStore.data.kits.size() + 1));
            KitStore.data.kits.add(kit);
            KitStore.data.selected = KitStore.data.kits.size() - 1;
            KitStore.save();
            this.client.setScreen(new KitEditorScreen(this, kit));
        }).dimensions(cx - 50, y + 28, 100, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Delete kit"), b -> {
            if (KitStore.selectedKit() != null) {
                KitStore.data.kits.remove(KitStore.data.selected);
                KitStore.data.selected = -1;
                KitStore.save();
            }
        }).dimensions(cx + 55, y + 28, 100, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Done"), b -> close())
                .dimensions(cx - 100, y + 70, 200, 20).build());
    }

    private void cycle(int dir) {
        int count = KitStore.data.kits.size();
        if (count == 0) return;
        int next = KitStore.data.selected + dir;
        if (next >= count) next = 0;
        if (next < 0) next = count - 1;
        KitStore.data.selected = next;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        Kit kit = KitStore.selectedKit();
        String name = kit == null ? "No kit" : kit.name;
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, this.height / 2 - 80, 0xFFFFFFFF);
        context.drawCenteredTextWithShadow(this.textRenderer, Text.literal("Selected: " + name),
                this.width / 2, this.height / 2 - 55, 0xFFFFFF55);
    }

    @Override
    public void close() {
        KitStore.save();
        this.client.setScreen(parent);
    }
}
