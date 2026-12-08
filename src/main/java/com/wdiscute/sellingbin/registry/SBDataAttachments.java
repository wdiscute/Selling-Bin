package com.wdiscute.sellingbin.registry;

import com.wdiscute.sellingbin.SellingBin;
import com.wdiscute.sellingbin.processors.AbstractProcessor;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;
import net.nikdo53.neobackports.io.attachment.AdvancedCapabilityType;
import net.nikdo53.neobackports.io.attachment.AttachmentType;
import net.nikdo53.neobackports.io.attachment.DataAttachment;
import net.nikdo53.neobackports.io.utils.ByteBufCodecs;
import net.nikdo53.neobackports.registry.NeoForgeRegistries;

import java.util.List;

public interface SBDataAttachments
{
    DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES = DeferredRegister.create(
            NeoForgeRegistries.Keys.ATTACHMENT_TYPES, SellingBin.MOD_ID);

    class ProcessorsAttachment extends DataAttachment<List<AbstractProcessor>>
    {
    }

    RegistryObject<AttachmentType<List<AbstractProcessor>>> PROCESSORS = ATTACHMENT_TYPES.register(
            "processors", () -> AttachmentType.builder(CapabilityManager.get(new CapabilityToken<ProcessorsAttachment>()
            {
            }), () -> List.<AbstractProcessor>of())
                    .serialize(AbstractProcessor.ABSTRACT_PROCESSOR_CODEC_LIST)
                    .sync(ByteBufCodecs.fromCodec(AbstractProcessor.ABSTRACT_PROCESSOR_CODEC_LIST))
                    .copyOnDeath()
                    .canAttachTo(AdvancedCapabilityType.PLAYER)
                    .build()
    );

    static void register(IEventBus eventBus)
    {
        ATTACHMENT_TYPES.register(eventBus);
    }
}
