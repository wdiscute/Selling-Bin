package com.wdiscute.sellingbin.processors;

import alabaster.hearthandharvest.common.item.VintageHelper;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.List;
import java.util.Map;

public class VintageProcessor extends AbstractProcessor
{
    private Map<String, Float> vintageMultipliers;

    public VintageProcessor()
    {
    }

    public VintageProcessor(Map<String, Float> vintageMultipliers)
    {
        this.vintageMultipliers = vintageMultipliers;
    }

    public static final MapCodec<VintageProcessor> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    Codec.unboundedMap(Codec.STRING, Codec.FLOAT)
                            .fieldOf("vintage_multipliers")
                            .forGetter(VintageProcessor::getVintageMultipliers)
            ).apply(instance, VintageProcessor::new));

    private Map<String, Float> getVintageMultipliers()
    {
        return vintageMultipliers;
    }

    @Override
    public MapCodec<? extends AbstractProcessor> codec()
    {
        return CODEC;
    }

    @Override
    public DeferredHolder<AbstractProcessor, AbstractProcessor> getRegistryHolder()
    {
        return SBProcessors.VINTAGE_PROCESSOR;
    }

    @Override
    public boolean showDescriptionOnEmi()
    {
        return true;
    }

    @Override
    public List<Component> getDescription()
    {
        return List.of(Component.translatable("gui.selling_bin.processor.vintage_processor"));
    }

    @Override
    public int addValue(int baseValue, int currentValue, ItemStack itemStack, BlockEntity blockEntity, Player player)
    {
        int vintage = VintageHelper.getVintage(itemStack);

        //fresh
        if (vintage == 0) return 0;

        //aged, fine or reserve
        String stage = VintageHelper.STAGE_NAMES[vintage - 1];

        if (vintageMultipliers.containsKey(stage))
            return (int) (currentValue * vintageMultipliers.get(stage)) - currentValue;
        else
            return 0;
    }
}
