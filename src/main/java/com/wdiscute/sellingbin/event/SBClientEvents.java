package com.wdiscute.sellingbin.event;

import com.wdiscute.sellingbin.registry.SBBlockEntities;
import com.wdiscute.sellingbin.registry.SBMenuTypes;
import com.wdiscute.sellingbin.SBConfig;
import com.wdiscute.sellingbin.SellingBin;
import com.wdiscute.sellingbin.bin.CurrencyTooltip;
import com.wdiscute.sellingbin.bin.CurrencyTooltipRenderer;
import com.wdiscute.sellingbin.bin.SellingBinRenderer;
import com.wdiscute.sellingbin.bin.SellingBinScreen;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;

@EventBusSubscriber(modid = SellingBin.MOD_ID, value = Dist.CLIENT)
public class SBClientEvents
{
    @SubscribeEvent
    public static void registerScreens(RegisterMenuScreensEvent event)
    {
        event.register(SBMenuTypes.SELLING_BIN_MENU.get(), SellingBinScreen::new);
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event)
    {
        event.registerBlockEntityRenderer(SBBlockEntities.SELLING_BIN.get(), SellingBinRenderer::new);
    }

    @SubscribeEvent
    public static void registerTooltips(RegisterClientTooltipComponentFactoriesEvent event)
    {
        event.register(CurrencyTooltip.class, o -> new CurrencyTooltipRenderer(o,
                SBConfig.ONLY_STACK_PRICE.get(),
                SBConfig.SHOW_CURRENCY_NAMES.get(),
                SBConfig.PRICE_CURRENCY.get(),
                SBConfig.SPECIFIC_CURRENCY.get().toItem()));
    }
}
