package com.wdiscute.sellingbin.emi;

import com.wdiscute.sellingbin.bin.Currency;
import com.wdiscute.sellingbin.bin.CurrencyTooltipRenderer;
import com.wdiscute.sellingbin.processors.AbstractProcessor;
import com.wdiscute.sellingbin.registry.SBDataMaps;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class SellingBinSellingEmiRecipe implements EmiRecipe
{

    private final ResourceLocation id;
    private final List<EmiIngredient> input;
    private final Item item;
    private final SBDataMaps.ItemValue itemValue;
    private final List<Component> description;

    public SellingBinSellingEmiRecipe(Item item, SBDataMaps.ItemValue itemValue)
    {
        this.id = BuiltInRegistries.ITEM.getKey(item);
        this.input = List.of(EmiIngredient.of(Ingredient.of(item)));
        this.item = item;
        this.itemValue = itemValue;

        List<Component> comps = new ArrayList<>();

        for (int i = 0; i < itemValue.processors().size(); i++)
        {
            AbstractProcessor processor = itemValue.processors().get(i);
            if (processor.showDescriptionOnEmi())
                comps.addAll(processor.getDescription());
        }

        description = comps;
    }

    @Override
    public EmiRecipeCategory getCategory()
    {
        return SellingBinEmiPlugin.SELLING_BIN_SELLING_CATEGORY;
    }

    @Override
    public @Nullable ResourceLocation getId()
    {
        return ResourceLocation.fromNamespaceAndPath(id.getNamespace(), "/selling/" + id.getPath());
    }

    @Override
    public List<EmiIngredient> getInputs()
    {
        return input;
    }

    @Override
    public List<EmiStack> getOutputs()
    {
        List<EmiStack> list = new ArrayList<>();

        for (EmiIngredient emiIng : SellingBinEmiPlugin.currencies)
        {
            list.addAll(emiIng.getEmiStacks());
        }
        return list;
    }

    @Override
    public int getDisplayWidth()
    {
        return 150;
    }

    @Override
    public int getDisplayHeight()
    {
        return 22;
    }

    @Override
    public void addWidgets(WidgetHolder widgets)
    {
        widgets.addSlot(input.get(0), 5, 2);

        widgets.addTexture(SellingBinEmiPlugin.ARROW, 25, 2);

        widgets.addSlot(EmiIngredient.of(SellingBinEmiPlugin.currencies.isEmpty() ? List.of(EmiIngredient.of(Ingredient.of(Items.BARRIER))) : SellingBinEmiPlugin.currencies), 45, 2).recipeContext(this);

        int price = Currency.calculateValueFromSingleStack(new ItemStack(item), Minecraft.getInstance().player);

        widgets.add(new CurrencyWidget(67, 2, CurrencyTooltipRenderer.getParts(price)));

        widgets.add(new HoverTextWidget(138, 6, 10, 10, description));

        if (itemValue.processors().stream().anyMatch(AbstractProcessor::showDescriptionOnEmi))
            widgets.addText(Component.literal("[!]"), 141, 8, 0x880000, false);
    }
}
