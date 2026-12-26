package com.wdiscute.sellingbin.bin;

import com.wdiscute.sellingbin.SBConfig;
import com.wdiscute.utils.ScreenUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ARGB;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class CurrencyTooltipRenderer implements ClientTooltipComponent
{
    public List<Part> single;
    public List<Part> total = List.of();

    public CurrencyTooltipRenderer(CurrencyTooltip tooltip, boolean onlyStackPrice, boolean names, SBConfig.PriceCurrency priceCurrency, Item specificCurrency)
    {
        //only the whole stack
        if (onlyStackPrice && tooltip.count() > 1)
        {
            single = getParts(tooltip.value() * tooltip.count(), names, priceCurrency, specificCurrency);
            return;
        }

        //one item
        single = getParts(tooltip.value(), names, priceCurrency, specificCurrency);

        //whole stack
        if (tooltip.count() > 1)
            total = getParts(tooltip.value() * tooltip.count(), names, priceCurrency, specificCurrency);
    }

    public static List<Part> getParts(int value)
    {
        return getParts(value, SBConfig.SHOW_CURRENCY_NAMES.get(), SBConfig.PRICE_CURRENCY.get(), SBConfig.SPECIFIC_CURRENCY.get().toItem());
    }

    //icon and text for each currency the value is shown in
    public static List<Part> getParts(int value, boolean names, SBConfig.PriceCurrency priceCurrency, Item specificCurrency)
    {
        List<Part> parts = new ArrayList<>();

        //flat value
        if (priceCurrency == SBConfig.PriceCurrency.VALUE)
        {
            parts.add(new Part(ItemStack.EMPTY, Component.translatable("gui.selling_bin.flat_value", value).getString()));
            return parts;
        }

        //one currency
        if (priceCurrency != SBConfig.PriceCurrency.SPLIT)
        {
            Currency tooltipCurrency = Currency.getTooltipCurrency(value, priceCurrency, specificCurrency);
            parts.add(new Part(getStack(tooltipCurrency.item()), getText(value, tooltipCurrency, names)));
            return parts;
        }

        //whole amounts from the highest currency down, leftover goes on the lowest
        Currency lowest = Currency.getCurrencies().getFirst();
        int remaining = value;
        for (Currency c : Currency.getCurrencies().reversed())
        {
            if (c.equals(lowest))
            {
                if (remaining > 0)
                    parts.add(new Part(getStack(c.item()), getText(remaining, c, names)));
            }
            else
            {
                int amount = remaining / c.value();
                if (amount == 0) continue;

                parts.add(new Part(getStack(c.item()), getText(amount * c.value(), c, names)));
                remaining -= amount * c.value();
            }
        }

        //worth nothing
        if (parts.isEmpty())
            parts.add(new Part(getStack(lowest.item()), getText(value, lowest, names)));

        return parts;
    }

    //only the model and name before joining a world
    public static ItemStack getStack(Item item)
    {
        if (item.builtInRegistryHolder().areComponentsBound()) return new ItemStack(item);

        DataComponentMap components = DataComponentMap.builder()
                .set(DataComponents.ITEM_MODEL, BuiltInRegistries.ITEM.getKey(item))
                .set(DataComponents.ITEM_NAME, Component.translatable(item.getDescriptionId()))
                .build();
        return new ItemStack(Holder.direct(item, components));
    }

    //currency worth with names for jei and emi, the lowest currency shows 1 of itself
    public static List<Part> getCurrencyParts(Currency currency)
    {
        List<Currency> currencies = Currency.getCurrencies();
        int index = currencies.indexOf(currency);

        //lowest currency
        if (index <= 0)
            return List.of(new Part(new ItemStack(currency.item()), getText(currency.value(), currency, true)));

        //highest and split show it in the next lower currency
        if (SBConfig.PRICE_CURRENCY.get() == SBConfig.PriceCurrency.HIGHEST || SBConfig.PRICE_CURRENCY.get() == SBConfig.PriceCurrency.SPLIT)
        {
            Currency lower = currencies.get(index - 1);
            return List.of(new Part(new ItemStack(lower.item()), getText(currency.value(), lower, true)));
        }

        return getParts(currency.value(), true, SBConfig.PRICE_CURRENCY.get(), SBConfig.SPECIFIC_CURRENCY.get().toItem());
    }

    //amount, plus the currency name
    public static String getText(int value, Currency currency, boolean names)
    {
        String amount = Currency.getAmountString(value, currency);
        if (!names) return amount;

        if (amount.equals("1"))
            return amount + " " + Component.translatable(currency.item().getDescriptionId()).getString();

        return amount + " " + Currency.getPluralTranslation(currency.item()).getString();
    }

    public static int getPartsWidth(Font font, List<Part> parts)
    {
        int width = 0;
        for (Part p : parts)
        {
            width += font.width(p.text());
            if (!p.item().isEmpty()) width += 18;
        }

        //gaps between parts
        return width + (parts.size() - 1) * 4;
    }

    public static void renderParts(GuiGraphicsExtractor g, Font font, List<Part> parts, int x, int y, int color, boolean shadow)
    {
        int partX = x;
        for (Part p : parts)
        {
            //icon
            if (!p.item().isEmpty())
            {
                ScreenUtils.item(g, p.item(), partX, y);
                partX += 18;
            }

            ScreenUtils.text(g, font, p.text(), partX, y + 4, color, shadow);
            partX += font.width(p.text()) + 4;
        }
    }

    @Override
    public int getHeight(Font font)
    {
        return 18;
    }

    @Override
    public int getWidth(Font font)
    {
        int width = getPartsWidth(font, single);
        if (!total.isEmpty())
            width += 6 + font.width("(") + getPartsWidth(font, total) + font.width(")");

        return width;
    }

    @Override
    public void extractImage(Font font, int x, int y, int w, int h, GuiGraphicsExtractor g)
    {
        int color = ARGB.opaque(ChatFormatting.DARK_GRAY.getColor());

        //one item
        renderParts(g, font, single, x, y, color, true);

        //whole stack
        if (!total.isEmpty())
        {
            int totalX = x + getPartsWidth(font, single) + 6;
            ScreenUtils.text(g, font, "(", totalX, y + 4, color, true);
            renderParts(g, font, total, totalX + font.width("("), y, color, true);
            ScreenUtils.text(g, font, ")", totalX + font.width("(") + getPartsWidth(font, total), y + 4, color, true);
        }
    }

    public record Part(ItemStack item, String text)
    {
    }
}
