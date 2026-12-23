package com.wdiscute.sellingbin;

import com.wdiscute.utils.ConfigItem;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.TranslatableEnum;

import java.util.Locale;

public class SBConfig
{
    private static final ModConfigSpec.Builder BUILDER_CLIENT = new ModConfigSpec.Builder();

    public static final ModConfigSpec.EnumValue<ShowMode> SHOW_PRICE = BUILDER_CLIENT
            .comment("How prices show on item tooltips")
            .translation("selling_bin.configuration.price_tooltip")
            .push("price_tooltip")
            .comment("When to show the selling bin price of the item hovered")
            .translation("selling_bin.configuration.show_price")
            .defineEnum("show_price", ShowMode.HOLDING_SHIFT);

    public static final ModConfigSpec.EnumValue<ShowMode> SHOW_STACK_PRICE = BUILDER_CLIENT
            .comment("When to show the selling bin price of the whole stack hovered")
            .translation("selling_bin.configuration.show_stack_price")
            .defineEnum("show_stack_price", ShowMode.HOLDING_SHIFT);

    public static final ModConfigSpec.BooleanValue ONLY_STACK_PRICE = BUILDER_CLIENT
            .comment("Shows only the price of the whole stack when the stack price is shown")
            .translation("selling_bin.configuration.only_stack_price")
            .define("only_stack_price", false);

    public static final ModConfigSpec.EnumValue<PriceCurrency> PRICE_CURRENCY = BUILDER_CLIENT
            .comment("Which currency prices are shown in, SPLIT shows whole amounts of each currency, like 1 emerald block and 4 emeralds, VALUE shows the flat value with no currency")
            .translation("selling_bin.configuration.price_currency")
            .defineEnum("price_currency", PriceCurrency.HIGHEST);

    public static final ConfigItem SPECIFIC_CURRENCY = ConfigItem.define(BUILDER_CLIENT
            .comment("Item id of the currency prices are shown in when Price Currency is SPECIFIC, falls back to the highest if it isn't a currency")
            .translation("selling_bin.configuration.specific_currency"), "specific_currency", "minecraft:emerald");

    public static final ModConfigSpec.BooleanValue SHOW_CURRENCY_NAMES = BUILDER_CLIENT
            .comment("Shows the currency name next to its icon and amount")
            .translation("selling_bin.configuration.show_currency_names")
            .define("show_currency_names", false);

    public static final ModConfigSpec.BooleanValue SHOW_PLANNED_SALE = BUILDER_CLIENT
            .pop()
            .comment("What selling bins show")
            .translation("selling_bin.configuration.bin")
            .push("bin")
            .comment("Shows how much the stored items will sell for when hovering the arrow")
            .translation("selling_bin.configuration.show_planned_sale")
            .define("show_planned_sale", true);

    public static final ModConfigSpec.BooleanValue RENDER_ITEMS = BUILDER_CLIENT
            .comment("Renders the items inside selling bins")
            .translation("selling_bin.configuration.render_items")
            .define("render_items", true);

    static final ModConfigSpec SPEC = BUILDER_CLIENT.pop().build();

    private static final ModConfigSpec.Builder BUILDER_SERVER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.DoubleValue SELLING_BIN_MULTIPLIER = BUILDER_SERVER
            .comment("How selling bins sell and store items")
            .translation("selling_bin.configuration.selling")
            .push("selling")
            .comment("Adjusts the selling bin sell rates globally")
            .translation("selling_bin.configuration.selling_in_multiplier")
            .defineInRange("selling_bin_multiplier", 1d, 0d, 9999999d);

    public static final ModConfigSpec.BooleanValue SELL_ONCE_A_DAY = BUILDER_SERVER
            .comment("Selling bins store items and sell them all at the start of each day, sell buttons and auto sell are disabled")
            .translation("selling_bin.configuration.sell_once_a_day")
            .define("sell_once_a_day", false);

    public static final ModConfigSpec.IntValue STORAGE = BUILDER_SERVER
            .comment("How many items a selling bin can store, counted in items, not stacks")
            .translation("selling_bin.configuration.storage")
            .defineInRange("storage", 1728, 0, Integer.MAX_VALUE);

    static final ModConfigSpec SPEC_SERVER = BUILDER_SERVER.pop().build();

    public enum PriceCurrency implements TranslatableEnum
    {
        LOWEST,
        HIGHEST,
        SPLIT,
        SPECIFIC,
        VALUE;

        @Override
        public Component getTranslatedName()
        {
            return Component.translatable("selling_bin.configuration.enum." + name().toLowerCase(Locale.ROOT));
        }
    }

    public enum ShowMode implements TranslatableEnum
    {
        NEVER,
        ALWAYS,
        HOLDING_SHIFT;

        @Override
        public Component getTranslatedName()
        {
            return Component.translatable("selling_bin.configuration.enum." + name().toLowerCase(Locale.ROOT));
        }

        public boolean shouldShow()
        {
            if (this == ALWAYS) return true;
            if (this == HOLDING_SHIFT) return Minecraft.getInstance().hasShiftDown();
            return false;
        }
    }
}
