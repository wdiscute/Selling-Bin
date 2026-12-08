package com.wdiscute.sellingbin.datagen;

import com.wdiscute.sellingbin.SellingBin;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.minecraftforge.common.data.BlockTagsProvider;
import net.minecraftforge.data.event.GatherDataEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.concurrent.CompletableFuture;

@Mod.EventBusSubscriber(modid = SellingBin.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class SBDataGenerators
{

    @SubscribeEvent
    public static void gatherData(GatherDataEvent event)
    {
        DataGenerator gen = event.getGenerator();

        PackOutput output = gen.getPackOutput();
        CompletableFuture<HolderLookup.Provider> lookupProvider = event.getLookupProvider();

        //recipe
        gen.addProvider(event.includeServer(), new DGSBRecipeProvider(output));

        //data map
        gen.addProvider(event.includeServer(), new DGSBDataMapsProvider(output, lookupProvider));

        //block tags
        BlockTagsProvider btp = new DGSBBlocksTagsProvider(output, lookupProvider, event.getExistingFileHelper());
        gen.addProvider(event.includeServer(), btp);

        //advancements
        gen.addProvider(event.includeServer(), new DGSBAdvancementProvider(output, lookupProvider, event.getExistingFileHelper()));

    }
}
