package com.wdiscute.sellingbin.mixin;

import com.wdiscute.sellingbin.bin.CurrencyTooltip;
import com.wdiscute.sellingbin.bin.CurrencyTooltipRenderer;
import com.wdiscute.sellingbin.event.SBTooltipEvents;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import java.util.List;

@Mixin(GuiGraphicsExtractor.class)
public abstract class GuiGraphicsExtractorMixin
{
    @Shadow
    private ItemStack tooltipStack;

    //price on slot tooltips
    @ModifyArg(
            method = "setTooltipForNextFrame(Lnet/minecraft/client/gui/Font;Ljava/util/List;Ljava/util/Optional;Lnet/minecraft/client/gui/screens/inventory/tooltip/ClientTooltipPositioner;IIZLnet/minecraft/resources/Identifier;I)V",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;setTooltipForNextFrameInternal(Lnet/minecraft/client/gui/Font;Ljava/util/List;IILnet/minecraft/client/gui/screens/inventory/tooltip/ClientTooltipPositioner;Lnet/minecraft/resources/Identifier;ZI)V"),
            index = 1)
    private List<ClientTooltipComponent> sb$addPrice(List<ClientTooltipComponent> lines)
    {
        if (lines.isEmpty() || tooltipStack.isEmpty()) return lines;

        CurrencyTooltip tooltip = SBTooltipEvents.getTooltip(tooltipStack);
        if (tooltip != null)
            lines.add(1, new CurrencyTooltipRenderer(tooltip));

        return lines;
    }
}
