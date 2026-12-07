package com.wdiscute.sellingbin.processors;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.stirdrem.overgeared.ForgingQuality;
import net.stirdrem.overgeared.components.ModComponents;

import java.util.List;
import java.util.Map;

public class ForgingQualityProcessor extends AbstractProcessor
{
    private Map<String, Float> qualityMultipliers;

    public ForgingQualityProcessor()
    {
    }

    public ForgingQualityProcessor(Map<String, Float> qualityMultipliers)
    {
        this.qualityMultipliers = qualityMultipliers;
    }

    public static final MapCodec<ForgingQualityProcessor> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    Codec.unboundedMap(Codec.STRING, Codec.FLOAT)
                            .fieldOf("quality_multipliers")
                            .forGetter(ForgingQualityProcessor::getQualityMultipliers)
            ).apply(instance, ForgingQualityProcessor::new));

    private Map<String, Float> getQualityMultipliers()
    {
        return qualityMultipliers;
    }

    @Override
    public MapCodec<? extends AbstractProcessor> codec()
    {
        return CODEC;
    }

    @Override
    public DeferredHolder<AbstractProcessor, AbstractProcessor> getRegistryHolder()
    {
        return SBProcessors.FORGING_QUALITY_PROCESSOR;
    }

    @Override
    public boolean showDescriptionOnEmi()
    {
        return true;
    }

    @Override
    public List<Component> getDescription()
    {
        return List.of(Component.translatable("gui.selling_bin.processor.forging_quality_processor"));
    }

    @Override
    public int addValue(int baseValue, int currentValue, ItemStack itemStack, BlockEntity blockEntity, Player player)
    {
        ForgingQuality quality = itemStack.get(ModComponents.FORGING_QUALITY.get());

        if (quality == null)
        {
            return 0;
        }

        String name = quality.getSerializedName();

        if (qualityMultipliers.containsKey(name))
            return (int) (currentValue * qualityMultipliers.get(name)) - currentValue;
        else
            return 0;
    }
}
