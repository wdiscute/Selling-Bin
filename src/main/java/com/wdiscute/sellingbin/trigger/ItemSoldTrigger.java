package com.wdiscute.sellingbin.trigger;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wdiscute.sellingbin.registry.SBCriterionTriggers;
import net.minecraft.advancements.triggers.Criterion;
import net.minecraft.advancements.predicates.ContextAwarePredicate;
import net.minecraft.advancements.predicates.entity.EntityPredicate;
import net.minecraft.advancements.predicates.ItemPredicate;
import net.minecraft.advancements.triggers.SimpleCriterionTrigger;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

import java.util.Optional;

public class ItemSoldTrigger extends SimpleCriterionTrigger<ItemSoldTrigger.ItemSoldTriggerInstance>
{
    public void trigger(ServerPlayer player, ItemStack stack)
    {
        this.trigger(player, instance -> instance.matches(stack));
    }

    @Override
    public Codec<ItemSoldTriggerInstance> codec()
    {
        return ItemSoldTriggerInstance.CODEC;
    }

    public static Criterion<ItemSoldTriggerInstance> soldAnything()
    {
        return SBCriterionTriggers.ITEM_SOLD.get().createCriterion(new ItemSoldTriggerInstance(Optional.empty(), Optional.empty()));
    }

    public static Criterion<ItemSoldTriggerInstance> soldItem(ItemPredicate.Builder item)
    {
        return SBCriterionTriggers.ITEM_SOLD.get().createCriterion(new ItemSoldTriggerInstance(Optional.empty(), Optional.of(item.build())));
    }

    public record ItemSoldTriggerInstance(
            Optional<ContextAwarePredicate> player,
            Optional<ItemPredicate> item
    )
            implements SimpleCriterionTrigger.SimpleInstance
    {

        public boolean matches(ItemStack stack)
        {
            //no item predicate means any item counts
            return item.isEmpty() || item.get().test(stack);
        }

        public static final Codec<ItemSoldTriggerInstance> CODEC =
                RecordCodecBuilder.create(instance -> instance.group(
                        EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(ItemSoldTriggerInstance::player),
                        ItemPredicate.CODEC.optionalFieldOf("item").forGetter(ItemSoldTriggerInstance::item)
                ).apply(instance, ItemSoldTriggerInstance::new));
    }
}
