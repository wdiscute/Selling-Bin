package com.wdiscute.sellingbin.bin;

import com.wdiscute.sellingbin.SBConfig;
import com.wdiscute.sellingbin.SellingBinApi;
import com.wdiscute.sellingbin.processors.AbstractProcessor;
import com.wdiscute.sellingbin.registry.SBDataMaps;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntity;

import javax.annotation.Nullable;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

public record Currency(Item item, int value)
{
    public static Currency EMPTY = new Currency(Items.AIR, Integer.MAX_VALUE);

    public static final Currency NONE = new Currency(Items.AIR, 0);

    public boolean isNone(){return this.equals(NONE);}

    public static List<Currency> getCurrencies()
    {
        //default currencies before joining a world
        if (!Items.EMERALD.builtInRegistryHolder().areComponentsBound())
            return List.of(new Currency(Items.EMERALD, 100), new Currency(Items.EMERALD_BLOCK, 900));

        //add all currencies from datamap
        Map<ResourceKey<Item>, Integer> dataMap = BuiltInRegistries.ITEM.getDataMap(SBDataMaps.SELLING_BIN_CURRENCIES);
        List<Currency> currenciesUnfiltered = new ArrayList<>();
        dataMap.forEach((i, v) -> currenciesUnfiltered.add(new Currency(BuiltInRegistries.ITEM.getOptional(i).get(), v)));

        //remove entries with negative value
        List<Currency> currencies = new ArrayList<>(currenciesUnfiltered.stream().filter(o -> o.value() > 0).toList());

        //if no entries remain, use default of air
        if(currencies.isEmpty()) return List.of(EMPTY);

        //sort by lowest value
        currencies.sort(Comparator.comparingInt(Currency::value));
        return currencies;
    }

    //this does not take into account stack count!
    public static int calculateValueFromSingleStack(ItemStack is, BlockEntity blockEntity, @Nullable Player player)
    {
        SBDataMaps.ItemValue itemValue = SBDataMaps.getOrDefault(is, SBDataMaps.SELLING_BIN_VALUE, SBDataMaps.ItemValue.EMPTY);
        List<AbstractProcessor> processors = getProcessors(is, blockEntity, player);

        //if one of the processors returns false on canSell()
        if(processors.stream().anyMatch(o -> !o.canSell(is, blockEntity, player))) return 0;

        //calculate value
        int value = itemValue.baseValue();
        for (var p : processors)
        {
            value += p.addValue(itemValue.baseValue(), value, is, blockEntity, player);
        }

        return (int) (value * SBConfig.SELLING_BIN_MULTIPLIER.get());
    }

    //item processors plus the bin owner's, or the player's when there's no bin
    public static List<AbstractProcessor> getProcessors(ItemStack is, @Nullable BlockEntity blockEntity, @Nullable Player player)
    {
        List<AbstractProcessor> processors = new ArrayList<>(SBDataMaps.getOrDefault(is, SBDataMaps.SELLING_BIN_VALUE, SBDataMaps.ItemValue.EMPTY).processors());

        if (blockEntity instanceof SellingBinBlockEntity sbbe)
            processors.addAll(sbbe.ownerProcessors);
        else if (player != null)
            processors.addAll(SellingBinApi.getProcessors(player));

        return processors;
    }

    //if the item has a value
    public static boolean canPlaceInBin(ItemStack is, @Nullable BlockEntity blockEntity)
    {
        return calculateValueFromSingleStack(is, blockEntity) > 0;
    }

    public static int calculateValueFromSingleStack(ItemStack is, BlockEntity blockEntity)
    {
        return calculateValueFromSingleStack(is, blockEntity, null);
    }

    public static int calculateValueFromSingleStack(ItemStack is, Player player)
    {
        return calculateValueFromSingleStack(is, null, player);
    }

    public static int calculateValueFromSingleStack(ItemStack is)
    {
        return calculateValueFromSingleStack(is, null, null);
    }

    //highest currency the value can pay for, or the lowest if it can't pay for any
    public static Currency getHighestCurrency(int value)
    {
        List<Currency> currencies = getCurrencies();
        for (Currency c : currencies.reversed())
            if (value >= c.value()) return c;

        return currencies.getFirst();
    }

    //currency to show the value in on tooltips
    public static Currency getTooltipCurrency(int value, SBConfig.PriceCurrency priceCurrency, Item specificCurrency)
    {
        if (priceCurrency == SBConfig.PriceCurrency.LOWEST)
            return getCurrencies().getFirst();

        //specific currency, if it's registered as one
        if (priceCurrency == SBConfig.PriceCurrency.SPECIFIC)
            for (Currency c : getCurrencies())
                if (c.item() == specificCurrency)
                    return c;

        return getHighestCurrency(value);
    }

    //how many of the currency the value is worth, up to 2 decimals
    public static String getAmountString(int value, Currency currency)
    {
        return new DecimalFormat("#.##").format((float) value / currency.value());
    }

    public static List<Component> getListOfCurrenciesFromValue(List<Currency> currencies, int progressAvailable, boolean addCurrenciesText)
    {
        List<Component> comps = new ArrayList<>();

        if(addCurrenciesText)
            comps.add(Component.translatable("gui.selling_bin.currencies"));

        for (Currency c : currencies)
        {
            float numOfCurrency = (float) progressAvailable / c.value();
            DecimalFormat df = new DecimalFormat("#.##");

            String s = "";

            if (numOfCurrency == 1)
                s = s + df.format(numOfCurrency) + " " + Component.translatable(c.item().getDescriptionId()).getString(100);
            else
                s = s + df.format(numOfCurrency) + " " + getPluralTranslation(c.item()).getString(100);

            comps.add(Component.literal(s));
        }

        return comps;
    }

    public static Component getPluralTranslation(Item item)
    {
        if(I18n.exists(item.getDescriptionId() + ".plural"))
            return Component.translatable(item.getDescriptionId() + ".plural");
        else
            return Component.translatable(item.getDescriptionId());
    }
}
