package com.wdiscute.sellingbin.registry;

import com.wdiscute.sellingbin.SellingBin;
import com.wdiscute.sellingbin.bin.SellingBinBlock;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.eventbus.api.IEventBus;
import net.nikdo53.neobackports.registry.DeferredBlock;
import net.nikdo53.neobackports.registry.DeferredItem;
import net.nikdo53.neobackports.registry.DeferredRegisterTyped;

public interface SBBlocks
{
    DeferredRegisterTyped.Items ITEMS = DeferredRegisterTyped.createItems(SellingBin.MOD_ID);
    DeferredRegisterTyped.Blocks BLOCKS = DeferredRegisterTyped.createBlocks(SellingBin.MOD_ID);

    DeferredBlock<Block> SELLING_BIN = BLOCKS.registerBlock("selling_bin", SellingBinBlock::new);
    DeferredItem<Item> SELLING_BIN_ITEM = ITEMS.registerItem("selling_bin",
            (p) -> new BlockItem(SELLING_BIN.get(), p));

    static void register(IEventBus eventBus)
    {
        BLOCKS.register(eventBus);
        ITEMS.register(eventBus);
    }
}
