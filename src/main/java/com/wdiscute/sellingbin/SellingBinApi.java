package com.wdiscute.sellingbin;

import com.wdiscute.sellingbin.processors.AbstractProcessor;
import com.wdiscute.sellingbin.registry.SBDataAttachments;
import net.minecraft.world.entity.player.Player;
import net.nikdo53.neobackports.io.attachment.DataAttachmentRegistry;

import java.util.ArrayList;
import java.util.List;

public class SellingBinApi
{
    public static List<AbstractProcessor> getProcessors(Player player)
    {
        return DataAttachmentRegistry.getOrDefault(player, SBDataAttachments.PROCESSORS.get());
    }

    public static boolean hasProcessor(Player player, AbstractProcessor processor)
    {
        return getProcessors(player).stream().anyMatch(o -> o.getRegistryHolderOrThrow().equals(processor.getRegistryHolderOrThrow()));
    }

    public static void addProcessor(Player player, AbstractProcessor processor)
    {
        if (hasProcessor(player, processor)) return;

        List<AbstractProcessor> processors = new ArrayList<>(getProcessors(player));
        processors.add(processor);
        DataAttachmentRegistry.set(player, SBDataAttachments.PROCESSORS.get(), processors);
    }

    public static void removeProcessor(Player player, AbstractProcessor processor)
    {
        List<AbstractProcessor> processors = new ArrayList<>(getProcessors(player));
        processors.removeIf(o -> o.getRegistryHolderOrThrow().equals(processor.getRegistryHolderOrThrow()));
        DataAttachmentRegistry.set(player, SBDataAttachments.PROCESSORS.get(), processors);
    }
}
