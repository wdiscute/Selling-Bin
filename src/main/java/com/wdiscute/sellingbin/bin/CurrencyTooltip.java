package com.wdiscute.sellingbin.bin;

import net.minecraft.world.inventory.tooltip.TooltipComponent;

public record CurrencyTooltip(int value, int count) implements TooltipComponent
{
}
