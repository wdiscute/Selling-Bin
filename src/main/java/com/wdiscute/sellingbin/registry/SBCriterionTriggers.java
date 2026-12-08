package com.wdiscute.sellingbin.registry;

import com.wdiscute.sellingbin.trigger.ItemSoldTrigger;
import net.minecraft.advancements.CriteriaTriggers;

public interface SBCriterionTriggers
{
    ItemSoldTrigger ITEM_SOLD = new ItemSoldTrigger();

    static void register()
    {
        CriteriaTriggers.register(ITEM_SOLD);
    }
}
