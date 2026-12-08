package com.wdiscute.sellingbin.trigger;

import com.google.gson.JsonObject;
import com.wdiscute.sellingbin.SellingBin;
import net.minecraft.advancements.critereon.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public class ItemSoldTrigger extends SimpleCriterionTrigger<ItemSoldTrigger.ItemSoldTriggerInstance>
{
    private static final ResourceLocation ID = SellingBin.rl("item_sold");

    @Override
    public ResourceLocation getId()
    {
        return ID;
    }

    @Override
    protected ItemSoldTriggerInstance createInstance(JsonObject json, ContextAwarePredicate player, DeserializationContext context)
    {
        return new ItemSoldTriggerInstance(player, ItemPredicate.fromJson(json.get("item")));
    }

    public void trigger(ServerPlayer player, ItemStack stack)
    {
        this.trigger(player, instance -> instance.matches(stack));
    }

    public static ItemSoldTriggerInstance soldAnything()
    {
        return new ItemSoldTriggerInstance(ContextAwarePredicate.ANY, ItemPredicate.ANY);
    }

    public static ItemSoldTriggerInstance soldItem(ItemPredicate.Builder item)
    {
        return new ItemSoldTriggerInstance(ContextAwarePredicate.ANY, item.build());
    }

    public static class ItemSoldTriggerInstance extends AbstractCriterionTriggerInstance
    {
        private final ItemPredicate item;

        public ItemSoldTriggerInstance(ContextAwarePredicate player, ItemPredicate item)
        {
            super(ID, player);
            this.item = item;
        }

        //the any predicate matches every item
        public boolean matches(ItemStack stack)
        {
            return item.matches(stack);
        }

        @Override
        public JsonObject serializeToJson(SerializationContext context)
        {
            JsonObject json = super.serializeToJson(context);
            json.add("item", item.serializeToJson());
            return json;
        }
    }
}
