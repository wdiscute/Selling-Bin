package com.wdiscute.sellingbin.emi;

import com.wdiscute.sellingbin.SellingBin;
import com.wdiscute.sellingbin.bin.Currency;
import com.wdiscute.sellingbin.bin.CurrencyTooltipRenderer;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.render.EmiTexture;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import net.minecraft.Util;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class SellingBinCurrencyEmiRecipe implements EmiRecipe
{

    private final ResourceLocation id;
    private final List<EmiStack> output;
    private final Currency currency;

    public SellingBinCurrencyEmiRecipe(Currency currency)
    {
        this.output = List.of(EmiStack.of(currency.item()));
        this.id = BuiltInRegistries.ITEM.getKey(currency.item());
        this.currency = currency;
    }

    @Override
    public EmiRecipeCategory getCategory()
    {
        return SellingBinEmiPlugin.SELLING_BIN_CURRENCIES_CATEGORY;
    }

    @Override
    public @Nullable ResourceLocation getId()
    {
        return ResourceLocation.fromNamespaceAndPath(id.getNamespace(), "/currency/" + id.getPath());
    }

    @Override
    public List<EmiIngredient> getInputs()
    {
        return List.of();
    }

    @Override
    public List<EmiStack> getOutputs()
    {
        return output;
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
        widgets.addSlot(EmiIngredient.of(output), 5, 2).recipeContext(this);

        widgets.add(new CurrencyWidget(27, 2, CurrencyTooltipRenderer.getCurrencyParts(currency)));
    }
}
