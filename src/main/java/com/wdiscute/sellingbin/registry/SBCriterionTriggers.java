package com.wdiscute.sellingbin.registry;

import com.wdiscute.sellingbin.SellingBin;
import com.wdiscute.sellingbin.trigger.ItemSoldTrigger;
import net.minecraft.advancements.triggers.CriterionTrigger;
import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public interface SBCriterionTriggers
{
    DeferredRegister<CriterionTrigger<?>> REGISTRY =
            DeferredRegister.create(Registries.TRIGGER_TYPE, SellingBin.MOD_ID);

    Supplier<ItemSoldTrigger> ITEM_SOLD = REGISTRY.register("item_sold", ItemSoldTrigger::new);

    static void register(IEventBus eventBus)
    {
        REGISTRY.register(eventBus);
    }
}
