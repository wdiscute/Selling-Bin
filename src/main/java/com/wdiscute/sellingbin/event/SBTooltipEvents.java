package com.wdiscute.sellingbin.event;

import com.mojang.datafixers.util.Either;
import com.wdiscute.sellingbin.SBConfig;
import com.wdiscute.sellingbin.SellingBin;
import com.wdiscute.sellingbin.bin.Currency;
import com.wdiscute.sellingbin.bin.CurrencyTooltip;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderTooltipEvent;
import org.jspecify.annotations.Nullable;

@EventBusSubscriber(modid = SellingBin.MOD_ID, value = Dist.CLIENT)
public class SBTooltipEvents
{
    @SubscribeEvent
    public static void tooltipEvent(RenderTooltipEvent.GatherComponents event)
    {
        CurrencyTooltip tooltip = getTooltip(event.getItemStack());

        if (tooltip != null)
            event.getTooltipElements().add(1, Either.right(tooltip));
    }

    //selling bin info, or null when it shouldn't show
    public static @Nullable CurrencyTooltip getTooltip(ItemStack stack)
    {
        //outside a world
        if (Minecraft.getInstance().level == null) return null;

        if (!SBConfig.SHOW_PRICE.get().shouldShow()) return null;

        int value = Currency.calculateValueFromSingleStack(stack, Minecraft.getInstance().player);
        if (value <= 0 || Currency.getHighestCurrency(value).equals(Currency.EMPTY)) return null;

        //stack price
        int count = SBConfig.SHOW_STACK_PRICE.get().shouldShow() ? stack.getCount() : 1;
        return new CurrencyTooltip(value, count);
    }
}
