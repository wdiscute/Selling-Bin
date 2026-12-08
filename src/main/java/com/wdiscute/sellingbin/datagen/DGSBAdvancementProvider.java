package com.wdiscute.sellingbin.datagen;

import com.wdiscute.sellingbin.SellingBin;
import com.wdiscute.sellingbin.registry.SBBlocks;
import com.wdiscute.sellingbin.trigger.ItemSoldTrigger;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.data.advancements.AdvancementSubProvider;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public class DGSBAdvancementProvider extends AdvancementSubProvider
{
    public DGSBAdvancementProvider(BootstrapContext<Advancement> output)
    {
        super(output);
    }

    @Override
    public void generate()
    {
        //first sale, in the husbandry tab
        Advancement.Builder.advancement()
                .parent(Advancement.Builder.advancement().build(Identifier.withDefaultNamespace("husbandry/root")))
                .display(SBBlocks.SELLING_BIN.asItem(),
                        Component.translatable("advancements.selling_bin.first_sale.title"),
                        Component.translatable("advancements.selling_bin.first_sale.description"),
                        AdvancementType.TASK, true, true, false)
                .addCriterion("item_sold", ItemSoldTrigger.soldAnything())
                .save(output, SellingBin.rl("first_sale").toString());
    }
}
