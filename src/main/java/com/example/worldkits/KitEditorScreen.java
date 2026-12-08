package com.example.worldkits;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

public class KitEditorScreen extends Screen {
    private final Screen parent;
    private final Kit kit;

    private TextFieldWidget nameField, headField, chestField, legsField, feetField, offhandField;
    private final TextFieldWidget[] hotbarFields = new TextFieldWidget[9];
    private final String[] labels = new String[15];
    private final int[] labelX = new int[15];
    private final int[] labelY = new int[15];

    public KitEditorScreen(Screen parent, Kit kit) {
        super(Text.literal("Edit Kit"));
        this.parent = parent;
        this.kit = kit;
    }

    private TextFieldWidget field(int index, String label, int col, int row, String value, int maxLen) {
        int colW = 165;
        int startX = this.width / 2 - (colW * 3) / 2;
        int x = startX + col * colW;
        int y = 40 + row * 24;
        labels[index] = label;
        labelX[index] = x;
        labelY[index] = y + 6;
        TextFieldWidget f = new TextFieldWidget(this.textRenderer, x + 50, y, 108, 20, Text.literal(label));
        f.setMaxLength(maxLen);
        f.setText(value == null ? "" : value);
        addDrawableChild(f);
        return f;
    }

    @Override
    protected void init() {
        nameField = field(0, "Name", 0, 0, kit.name, 24);
        headField = field(1, "Helmet", 0, 1, kit.head, 64);
        chestField = field(2, "Chest", 0, 2, kit.chest, 64);
        legsField = field(3, "Legs", 0, 3, kit.legs, 64);
        feetField = field(4, "Boots", 0, 4, kit.feet, 64);
        offhandField = field(5, "Offhand", 0, 5, kit.offhand, 64);

        for (int i = 0; i < 9; i++) {
            int col = i < 5 ? 1 : 2;
            int row = i < 5 ? i : i - 5;
            hotbarFields[i] = field(6 + i, "Slot " + (i + 1), col, row, kit.hotbar[i], 64);
        }

        addDrawableChild(ButtonWidget.builder(Text.literal("Save"), b -> saveAndClose())
                .dimensions(this.width / 2 - 105, this.height - 28, 100, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Cancel"), b -> this.client.setScreen(parent))
                .dimensions(this.width / 2 + 5, this.height - 28, 100, 20).build());
    }

    private void saveAndClose() {
        String n = nameField.getText().trim();
        kit.name = n.isEmpty() ? "Kit" : n;
        kit.head = headField.getText().trim();
        kit.chest = chestField.getText().trim();
        kit.legs = legsField.getText().trim();
        kit.feet = feetField.getText().trim();
        kit.offhand = offhandField.getText().trim();
        for (int i = 0; i < 9; i++) kit.hotbar[i] = hotbarFields[i].getText().trim();
        KitStore.save();
        this.client.setScreen(parent);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, 15, 0xFFFFFFFF);
        for (int i = 0; i < 15; i++) {
            if (labels[i] != null) {
                context.drawTextWithShadow(this.textRenderer, Text.literal(labels[i]), labelX[i], labelY[i], 0xFFFFFFFF);
            }
        }
        context.drawCenteredTextWithShadow(this.textRenderer,
                Text.literal("Type item ids, e.g. minecraft:diamond_sword or cooked_beef 64"),
                this.width / 2, this.height - 46, 0xFFAAAAAA);
    }
}
