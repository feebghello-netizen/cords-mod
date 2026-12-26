package com.fee.feecoords;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class NeonButton extends AbstractWidget {
    private final int color;
    private final Runnable action;

    public NeonButton(int x, int y, int w, int h, String label, int color, Runnable action) {
        super(x, y, w, h, Component.literal(label));
        this.color = color;
        this.action = action;
    }

    @Override
    protected void renderWidget(GuiGraphics g, int mouseX, int mouseY, float delta) {
        int x = getX(), y = getY(), r = x + width, b = y + height;
        boolean hot = isHoveredOrFocused();
        // Two overlapping fills give cut corners
        g.fill(x + 1, y, r - 1, b, hot ? color : 0xE01A1630);
        g.fill(x, y + 1, r, b - 1, hot ? color : 0xE01A1630);
        g.fill(x + 3, b - 2, r - 3, b - 1, color);
        g.drawCenteredString(Minecraft.getInstance().font, getMessage(),
            x + width / 2, y + (height - 8) / 2, hot ? 0xFF0D0B1A : 0xFFFFFFFF);
    }

    @Override
    public void onClick(MouseButtonEvent event, boolean doubleClick) {
        action.run();
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput out) {
        defaultButtonNarrationText(out);
    }
}
