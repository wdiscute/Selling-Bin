package com.wdiscute.sellingbin.datagen;

import com.wdiscute.sellingbin.SellingBin;
import com.wdiscute.sellingbin.registry.SBBlocks;
import com.wdiscute.sellingbin.trigger.ItemSoldTrigger;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.advancements.AdvancementProvider;
import net.minecraft.data.advancements.AdvancementSubProvider;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

public class DGSBAdvancementProvider extends AdvancementProvider
{
    public DGSBAdvancementProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries)
    {
        super(output, registries, List.of(new Generator()));
    }

    private static class Generator implements AdvancementSubProvider
    {
        @Override
        public void generate(HolderLookup.Provider provider, Consumer<AdvancementHolder> consumer)
        {
            //first sale
            Advancement.Builder.advancement()
                    .parent(AdvancementSubProvider.createPlaceholder("minecraft:husbandry/root"))
                    .display(SBBlocks.SELLING_BIN,
                            Component.translatable("advancements.selling_bin.first_sale.title"),
                            Component.translatable("advancements.selling_bin.first_sale.description"),
                            null, AdvancementType.TASK, true, true, false)
                    .addCriterion("item_sold", ItemSoldTrigger.soldAnything())
                    .save(consumer, SellingBin.rl("first_sale").toString());
        }
    }
}
