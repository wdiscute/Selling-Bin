package com.wdiscute.sellingbin.datagen;

import com.wdiscute.sellingbin.SellingBin;
import com.wdiscute.sellingbin.registry.SBBlocks;
import com.wdiscute.sellingbin.trigger.ItemSoldTrigger;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.FrameType;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.common.data.ForgeAdvancementProvider;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

public class DGSBAdvancementProvider extends ForgeAdvancementProvider
{
    public DGSBAdvancementProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries, ExistingFileHelper existingFileHelper)
    {
        super(output, registries, existingFileHelper, List.of(new Generator()));
    }

    private static class Generator implements AdvancementGenerator
    {
        @Override
        public void generate(HolderLookup.Provider provider, Consumer<Advancement> consumer, ExistingFileHelper efh)
        {
            //first sale
            Advancement.Builder.advancement()
                    .parent(new ResourceLocation("husbandry/root"))
                    .display(SBBlocks.SELLING_BIN_ITEM.get(),
                            Component.translatable("advancements.selling_bin.first_sale.title"),
                            Component.translatable("advancements.selling_bin.first_sale.description"),
                            null, FrameType.TASK, true, true, false)
                    .addCriterion("item_sold", ItemSoldTrigger.soldAnything())
                    .save(consumer, SellingBin.rl("first_sale"), efh);
        }
    }
}
