package com.wdiscute.sellingbin.bin;

import com.wdiscute.sellingbin.SBConfig;
import com.wdiscute.sellingbin.registry.SBBlocks;
import com.wdiscute.utils.ConfigDisplay;
import com.wdiscute.utils.ConfigScreen;
import com.wdiscute.utils.MaybeStack;
import com.wdiscute.utils.ScreenUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.TooltipRenderUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.ArrayList;
import java.util.List;

public class PriceTooltipDisplay extends ConfigDisplay
{
    public PriceTooltipDisplay(ModConfigSpec spec)
    {
        super(spec, "price_tooltip", 62);
    }

    @Override
    public void render(GuiGraphics guiGraphics, ConfigScreen screen, int x, int y, int w)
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
                    new MaybeStack(ResourceLocation.parse(screen.getPending(SBConfig.SPECIFIC_CURRENCY.value))).toItem()));
        }

        int width = 0;
        int height = lines.size() == 1 ? -2 : 0;
        for (ClientTooltipComponent line : lines)
        {
            width = Math.max(width, line.getWidth(font));
            height += line.getHeight();
        }

        //item
        int itemX = Math.max(x + 8, x + (w - width - 28) / 2);
        ScreenUtils.item(guiGraphics, stack, itemX, y + 14);
        guiGraphics.renderItemDecorations(font, stack, itemX, y + 14);

        //tooltip background
        int lineX = itemX + 28;
        int lineY = y + 10;
        TooltipRenderUtil.renderTooltipBackground(guiGraphics, lineX, lineY, width, height, 0);

        //tooltip lines, 2 pixel gap under the name
        for (ClientTooltipComponent line : lines)
        {
            line.renderText(font, lineX, lineY, guiGraphics.pose().last().pose(), guiGraphics.bufferSource());
            line.renderImage(font, lineX, lineY, guiGraphics);
            lineY += line.getHeight();
            if (line == lines.getFirst())
                lineY += 2;
        }
        guiGraphics.flush();

        //hold shift hint
        boolean needsShift = showPrice == SBConfig.ShowMode.HOLDING_SHIFT;
        if (showPrice == SBConfig.ShowMode.ALWAYS && showStackPrice == SBConfig.ShowMode.HOLDING_SHIFT)
            needsShift = true;
        if (needsShift && !Screen.hasShiftDown())
            hint(guiGraphics, font, "hold_shift", x + w / 2, y + 49);
    }

    void hint(GuiGraphics guiGraphics, Font font, String key, int x, int y)
    {
        ScreenUtils.centeredText(guiGraphics, font, Component.translatable("selling_bin.configuration.preview." + key), x, y, 0xff8a8f9c, false);
    }
}
