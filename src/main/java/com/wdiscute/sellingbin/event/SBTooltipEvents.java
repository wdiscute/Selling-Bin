package com.wdiscute.sellingbin.event;

import com.mojang.datafixers.util.Either;
import com.wdiscute.sellingbin.SBConfig;
import com.wdiscute.sellingbin.SellingBin;
import com.wdiscute.sellingbin.bin.Currency;
import com.wdiscute.sellingbin.bin.CurrencyTooltip;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = SellingBin.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class SBTooltipEvents
{
    @SubscribeEvent
    public static void tooltipEvent(RenderTooltipEvent.GatherComponents event)
    {
        //outside a world
        if (Minecraft.getInstance().level == null) return;

        ItemStack stack = event.getItemStack();

        //selling bin info
        if (SBConfig.SHOW_PRICE.get().shouldShow())
        {
            int value = Currency.calculateValueFromSingleStack(stack, Minecraft.getInstance().player);

            //stack price
            int count = SBConfig.SHOW_STACK_PRICE.get().shouldShow() ? stack.getCount() : 1;

            if (value > 0 && !Currency.getHighestCurrency(value).equals(Currency.EMPTY))
                event.getTooltipElements().add(1, Either.right(new CurrencyTooltip(value, count)));
        }
    }
}
