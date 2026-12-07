package com.wdiscute.sellingbin.emi;

import com.wdiscute.sellingbin.bin.CurrencyTooltipRenderer;
import dev.emi.emi.api.widget.Bounds;
import dev.emi.emi.api.widget.Widget;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

import java.util.List;

public class CurrencyWidget extends Widget
{
    protected final int x, y;
    private final List<CurrencyTooltipRenderer.Part> parts;

    public CurrencyWidget(int x, int y, List<CurrencyTooltipRenderer.Part> parts)
    {
        this.x = x;
        this.y = y;
        this.parts = parts;
    }

    @Override
    public Bounds getBounds()
    {
        return new Bounds(x, y, CurrencyTooltipRenderer.getPartsWidth(Minecraft.getInstance().font, parts), 18);
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float delta)
    {
        CurrencyTooltipRenderer.renderParts(guiGraphics, Minecraft.getInstance().font, parts, x, y, 0x000000, false);
    }
}
