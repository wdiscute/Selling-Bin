package com.wdiscute.sellingbin.event;

import com.wdiscute.sellingbin.registry.SBBlockEntities;
import com.wdiscute.sellingbin.registry.SBMenuTypes;
import com.wdiscute.sellingbin.SBConfig;
import com.wdiscute.sellingbin.SellingBin;
import com.wdiscute.sellingbin.bin.CurrencyTooltip;
import com.wdiscute.sellingbin.bin.CurrencyTooltipRenderer;
import com.wdiscute.sellingbin.bin.SellingBinRenderer;
import com.wdiscute.sellingbin.bin.SellingBinScreen;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterClientTooltipComponentFactoriesEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(modid = SellingBin.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public class SBClientEvents
{
    @SubscribeEvent
    public static void registerScreens(FMLClientSetupEvent event)
    {
        MenuScreens.register(SBMenuTypes.SELLING_BIN_MENU.get(), SellingBinScreen::new);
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
