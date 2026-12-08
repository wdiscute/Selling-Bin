package com.wdiscute.sellingbin.registry;

import com.wdiscute.sellingbin.SellingBin;
import com.wdiscute.sellingbin.processors.AbstractProcessor;
import net.minecraft.network.codec.ByteBufCodecs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.List;
import java.util.function.Supplier;

public interface SBDataAttachments
{
    DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES = DeferredRegister.create(
            NeoForgeRegistries.ATTACHMENT_TYPES, SellingBin.MOD_ID);

    Supplier<AttachmentType<List<AbstractProcessor>>> PROCESSORS = ATTACHMENT_TYPES.register(
            "processors", () -> AttachmentType.builder(() -> List.<AbstractProcessor>of())
                    .serialize(AbstractProcessor.ABSTRACT_PROCESSOR_CODEC_LIST.fieldOf("processors"))
                    .sync(ByteBufCodecs.fromCodecWithRegistries(AbstractProcessor.ABSTRACT_PROCESSOR_CODEC_LIST))
                    .copyOnDeath()
                    .build()
    );

    static void register(IEventBus eventBus)
    {
        ATTACHMENT_TYPES.register(eventBus);
    }
}
