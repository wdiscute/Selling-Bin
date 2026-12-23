package com.wdiscute.sellingbin.bin;

import com.wdiscute.sellingbin.SBConfig;
import com.wdiscute.sellingbin.registry.SBBlocks;
import com.wdiscute.utils.ConfigDisplay;
import com.wdiscute.utils.ConfigScreen;
import com.wdiscute.utils.MaybeStack;
import com.wdiscute.utils.ScreenUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.ModConfigSpec;
import org.joml.Vector2i;

import java.util.ArrayList;
import java.util.List;

public class PriceTooltipDisplay extends ConfigDisplay
{
    public PriceTooltipDisplay(ModConfigSpec spec)
    {
        super(spec, "price_tooltip", 62);
    }

    @Override
    public void render(GuiGraphicsExtractor guiGraphics, ConfigScreen screen, int x, int y, int w)
    {
        Font font = Minecraft.getInstance().font;

        //outside a world
        if (Minecraft.getInstance().level == null)
        {
            hint(guiGraphics, font, "no_world", x + w / 2, y + 27);
            return;
        }

        //no currencies
        Currency lowest = Currency.getCurrencies().getFirst();
        if (lowest.equals(Currency.EMPTY))
        {
            hint(guiGraphics, font, "no_currencies", x + w / 2, y + 27);
            return;
        }

        SBConfig.ShowMode showPrice = screen.getPending(SBConfig.SHOW_PRICE);
        SBConfig.ShowMode showStackPrice = screen.getPending(SBConfig.SHOW_STACK_PRICE);
        ItemStack stack = SBBlocks.SELLING_BIN.toStack(16);

        //item name
        List<ClientTooltipComponent> lines = new ArrayList<>();
        lines.add(ClientTooltipComponent.create(stack.getHoverName().getVisualOrderText()));

        //example price, 2.5 of the lowest currency each
        if (showPrice.shouldShow())
        {
            int count = showStackPrice.shouldShow() ? stack.getCount() : 1;
            lines.add(new CurrencyTooltipRenderer(
                    new CurrencyTooltip(lowest.value() * 5 / 2, count),
                    screen.getPending(SBConfig.ONLY_STACK_PRICE),
                    screen.getPending(SBConfig.SHOW_CURRENCY_NAMES),
                    screen.getPending(SBConfig.PRICE_CURRENCY),
                    new MaybeStack(Identifier.parse(screen.getPending(SBConfig.SPECIFIC_CURRENCY.value))).toItem()));
        }

        int width = 0;
        for (ClientTooltipComponent line : lines)
            width = Math.max(width, line.getWidth(font));

        //item
        int itemX = Math.max(x + 8, x + (w - width - 28) / 2);
        ScreenUtils.item(guiGraphics, stack, itemX, y + 14);
        guiGraphics.itemDecorations(font, stack, itemX, y + 14);

        //tooltip
        guiGraphics.tooltip(font, lines, itemX + 28, y + 10, (sw, sh, tx, ty, tw, th) -> new Vector2i(tx, ty), null, false);

        //hold shift hint
        boolean needsShift = showPrice == SBConfig.ShowMode.HOLDING_SHIFT;
        if (showPrice == SBConfig.ShowMode.ALWAYS && showStackPrice == SBConfig.ShowMode.HOLDING_SHIFT)
            needsShift = true;
        if (needsShift && !Minecraft.getInstance().hasShiftDown())
            hint(guiGraphics, font, "hold_shift", x + w / 2, y + 49);
    }

    void hint(GuiGraphicsExtractor guiGraphics, Font font, String key, int x, int y)
    {
        ScreenUtils.centeredText(guiGraphics, font, Component.translatable("selling_bin.configuration.preview." + key), x, y, 0xff8a8f9c, false);
    }
}
