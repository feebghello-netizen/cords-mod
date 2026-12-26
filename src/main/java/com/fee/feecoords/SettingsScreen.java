package com.fee.feecoords;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.controls.KeyBindsScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;

public class SettingsScreen extends Screen {
    private final Screen parent;
    private EditBox input;
    private int scroll = 0;
    private static final int PINK = 0xFFFF4FD8, CYAN = 0xFF3DF5FF, LIME = 0xFFB6FF3D, PURPLE = 0xFF9B5CFF;

    public SettingsScreen(Screen parent) {
        super(Component.literal("Trusted Players"));
        this.parent = parent;
    }

    private static List<String> names() {
        return new ArrayList<>(Arrays.stream(FeeCoords.config.players.split("[,\\s]+"))
            .filter(n -> !n.isEmpty()).toList());
    }

    @Override
    protected void init() {
        int left = width / 2 - 154;
        String typed = input == null ? "" : input.getValue();
        input = new EditBox(font, left + 8, 56, 214, 12, Component.literal("Name"));
        input.setBordered(false);
        input.setMaxLength(17);
        input.setHint(Component.literal("drop a username..."));
        input.setValue(typed);
        addRenderableWidget(input);
        addRenderableWidget(new NeonButton(left + 234, 50, 74, 20, "+ add", LIME, this::addName));

        List<String> list = names();
        int rows = Math.max(1, (height - 130) / 24);
        scroll = Math.max(0, Math.min(scroll, (list.size() + 2) / 3 - rows));
        for (int i = scroll * 3; i < Math.min(list.size(), (scroll + rows) * 3); i++) {
            String name = list.get(i);
            int n = i - scroll * 3;
            addRenderableWidget(new NeonButton(left + (n % 3) * 104, 92 + (n / 3) * 24, 100, 20,
                font.plainSubstrByWidth(name, 80) + " \u2715", PINK, () -> {
                    List<String> remaining = names();
                    remaining.remove(name);
                    update(remaining);
                }));
        }
        addRenderableWidget(new NeonButton(left, height - 28, 150, 20, "\u2328 change keys", CYAN,
            () -> minecraft.setScreen(new KeyBindsScreen(this, minecraft.options))));
        addRenderableWidget(new NeonButton(left + 158, height - 28, 150, 20, "done \u2714", PURPLE, this::onClose));
    }

    private void addName() {
        String name = input.getValue().trim();
        List<String> list = names();
        if (name.matches("\\.?[A-Za-z0-9_]{1,16}") && list.stream().noneMatch(name::equalsIgnoreCase)) {
            list.add(name);
            input.setValue("");
            update(list);
        }
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        // Enter or numpad Enter adds the name
        if (input.isFocused() && (event.key() == 257 || event.key() == 335)) {
            addName();
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public boolean mouseScrolled(double x, double y, double sideways, double amount) {
        scroll -= (int) Math.signum(amount);
        rebuildWidgets();
        return true;
    }

    private void update(List<String> list) {
        FeeCoords.config.players = String.join(",", list);
        FeeCoords.save();
        rebuildWidgets();
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
        g.fillGradient(0, 0, width, height, 0xF0140A2E, 0xF0061A2B);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        int left = width / 2 - 154;
        // Input card goes under the text box
        g.fill(left, 50, left + 228, 70, 0xE01A1630);
        g.fill(left, 68, left + 228, 70, PURPLE);
        super.render(g, mouseX, mouseY, delta);
        g.drawCenteredString(font, "\u2726 FEECOORDS \u2726", width / 2, 14, PINK);
        g.drawCenteredString(font, "your trusted squad  |  " + names().size() + " in", width / 2, 28, CYAN);
        g.drawString(font, "THE SQUAD", left, 78, 0xFF8F88B8);
        if (names().isEmpty()) {
            g.drawCenteredString(font, "no besties yet. add one up there", width / 2, 108, 0xFF8F88B8);
        }
    }

    @Override
    public void onClose() {
        minecraft.setScreen(parent);
    }
}
