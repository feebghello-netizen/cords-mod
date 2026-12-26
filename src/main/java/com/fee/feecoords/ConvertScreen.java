package com.fee.feecoords;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class ConvertScreen extends Screen {
    private final Screen parent;
    private EditBox x, y, z;
    private String result = "";

    public ConvertScreen(Screen parent) {
        super(Component.literal("Coordinate Converter"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        var pos = minecraft.player.blockPosition();
        x = box(-105, "X", x == null ? String.valueOf(pos.getX()) : x.getValue());
        y = box(-35, "Y", y == null ? String.valueOf(pos.getY()) : y.getValue());
        z = box(35, "Z", z == null ? String.valueOf(pos.getZ()) : z.getValue());
        addRenderableWidget(Button.builder(Component.literal("Overworld > Nether"), b -> convert(true))
            .bounds(width / 2 - 154, 80, 150, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Nether > Overworld"), b -> convert(false))
            .bounds(width / 2 + 4, 80, 150, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Back"), b -> onClose())
            .bounds(width / 2 - 50, 140, 100, 20).build());
    }

    private EditBox box(int offset, String label, String value) {
        EditBox box = new EditBox(font, width / 2 + offset, 50, 70, 20, Component.literal(label));
        box.setValue(value);
        return addRenderableWidget(box);
    }

    private void convert(boolean toNether) {
        try {
            int ix = Integer.parseInt(x.getValue().trim());
            int iy = Integer.parseInt(y.getValue().trim());
            int iz = Integer.parseInt(z.getValue().trim());
            int nx = toNether ? Math.floorDiv(ix, 8) : ix * 8;
            int nz = toNether ? Math.floorDiv(iz, 8) : iz * 8;
            String coords = nx + " " + iy + " " + nz;
            minecraft.keyboardHandler.setClipboard(coords);
            result = (toNether ? "Nether: " : "Overworld: ") + coords + " (copied). " + LunarWaypoints.queue(minecraft, nx, iy, nz, toNether);
        } catch (NumberFormatException e) {
            result = "Enter whole numbers";
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        super.render(graphics, mouseX, mouseY, delta);
        graphics.drawCenteredString(font, title, width / 2, 20, 0xFFFFFFFF);
        graphics.drawCenteredString(font, "X  /  Y  /  Z", width / 2, 38, 0xFFAAAAAA);
        graphics.drawCenteredString(font, result, width / 2, 115, 0xFF55FF55);
    }

    @Override
    public void onClose() {
        minecraft.setScreen(parent);
    }
}
