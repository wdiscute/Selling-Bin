package com.wdiscute.sellingbin.event;

import com.wdiscute.sellingbin.SellingBin;
import com.wdiscute.sellingbin.bin.SellingBinBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = SellingBin.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class SBPickEvents
{
    //ctrl + middle click in creative copies the whole bin from either half
    @SubscribeEvent
    public static void pickBin(InputEvent.InteractionKeyMappingTriggered event)
    {
        Minecraft mc = Minecraft.getInstance();
        if (!event.isPickBlock()) return;
        if (!mc.player.getAbilities().instabuild) return;
        if (!Screen.hasControlDown()) return;

        if (mc.hitResult instanceof BlockHitResult hit
                && mc.level.getBlockEntity(hit.getBlockPos()) instanceof SellingBinBlockEntity part
                && mc.level.getBlockEntity(part.getCenter()) instanceof SellingBinBlockEntity center)
        {
            mc.player.getInventory().setPickedItem(center.toItem());
            mc.gameMode.handleCreativeModeItemAdd(mc.player.getMainHandItem(), 36 + mc.player.getInventory().selected);
            event.setCanceled(true);
        }
    }
}
