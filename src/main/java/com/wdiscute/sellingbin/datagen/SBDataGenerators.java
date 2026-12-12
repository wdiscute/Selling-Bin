package com.wdiscute.sellingbin.datagen;

import com.wdiscute.sellingbin.SellingBin;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.minecraft.data.advancements.AdvancementProvider;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.data.loot.packs.VanillaBlockLoot;
import net.minecraft.data.loot.packs.VanillaLootTableProvider;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.neoforge.data.event.GatherDataRegistryEntriesEvent;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

@EventBusSubscriber(modid = SellingBin.MOD_ID)
public class SBDataGenerators
{
    @SubscribeEvent
    public static void gatherData(GatherDataRegistryEntriesEvent event)
    {
        //block loot table
        event.add(Registries.LOOT_TABLE,
                new LootTableProvider(
                        Set.of(),
                        List.of(
                                new LootTableProvider.SubProviderEntry(DGSBModBlockLootTableProvider::new, LootContextParamSets.BLOCK)
                        )
                ));

        //recipes
        event.add(DGSBRecipeProvider.create());

        //advancements
        event.add(Registries.ADVANCEMENT, new AdvancementProvider(List.of(DGSBAdvancementProvider::new)));
    }

    @SubscribeEvent
    public static void gatherData(GatherDataEvent.Client event)
    {
        //block tags
        event.addProvider(DGSBBlocksTagsProvider::new);

        //data map - not ran on 26+
        //event.addProvider(DGSBDataMapsProvider::new);
    }
}
