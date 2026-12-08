package com.wdiscute.sellingbin.bin;

import com.mojang.datafixers.util.Either;
import com.wdiscute.sellingbin.SBConfig;
import com.wdiscute.sellingbin.SellingBin;
import com.wdiscute.utils.ScreenUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.joml.Matrix3x2fStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SellingBinScreen extends AbstractContainerScreen<SellingBinMenu>
{
    private static final ScreenUtils.Image TEXTURE = new ScreenUtils.Image(SellingBin.rl("textures/gui/selling_bin/selling_bin_background.png"), 256, 256);

    private int uiX = 0;
    private int uiY = 0;
    int imageHeight = 176;

    private boolean mousePressed;

    @Override
    protected void init()
    {
        super.init();
        imageHeight = 176;
        uiX = (this.width - this.imageWidth) / 2;
        uiY = (this.height - this.imageHeight) / 2;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event)
    {
        mousePressed = false;
        return super.mouseReleased(event);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick)
    {
        double x = event.x() - uiX;
        double y = event.y() - uiY;

        //sell / sell all
        LocalPlayer player = Minecraft.getInstance().player;
        MultiPlayerGameMode gameMode = Minecraft.getInstance().gameMode;
        boolean daily = SBConfig.SELL_ONCE_A_DAY.get();
        if (x > 80 && x < 121 && y > 10 && y < 24 && !menu.be.instaSell && !daily)
        {
            mousePressed = true;
            if (menu.be.getItem(0).isEmpty())
                player.playSound(SoundEvents.DISPENSER_FAIL, 0.7f, SellingBin.r.nextFloat() / 8 + 1f);

            if (Minecraft.getInstance().hasShiftDown())
                //sell all
                gameMode.handleInventoryButtonClick(this.menu.containerId, 68);
            else
                //sell
                gameMode.handleInventoryButtonClick(this.menu.containerId, 67);
        }

        //toggle currency
        if (x > 126 && x < 137 && y > 40 && y < 51)
        {
            player.playSound(SoundEvents.UI_BUTTON_CLICK.value(), 0.7f, 1f);
            gameMode.handleInventoryButtonClick(this.menu.containerId, 70);
        }

        //toggle sound
        if (x > 140 && x < 151 && y > 40 && y < 51)
        {
            player.playSound(SoundEvents.UI_BUTTON_CLICK.value(), 0.7f, 1f);
            gameMode.handleInventoryButtonClick(this.menu.containerId, 71);
        }

        //toggle insta-sell
        if (x > 56 && x < 70 && y > 10 && y < 24 && !daily)
        {
            player.playSound(SoundEvents.UI_BUTTON_CLICK.value(), 0.7f, 1f);
            gameMode.handleInventoryButtonClick(this.menu.containerId, 69);
        }

        return super.mouseClicked(event, doubleClick);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int xm, int ym)
    {
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick)
    {
        super.extractRenderState(g, mouseX, mouseY, partialTick);

        double x = mouseX - uiX;
        double y = mouseY - uiY;
        Matrix3x2fStack pose = g.pose();
        boolean daily = SBConfig.SELL_ONCE_A_DAY.get();

        int progressAvailable = menu.be.getProgressAvailable();

        //arrow tooltip
        if (x > 79 && x < 96 && y > 37 && y < 54)
        {
            List<Either<FormattedText, TooltipComponent>> elements = new ArrayList<>();

            //stored currency
            elements.add(Either.left(Component.translatable("gui.selling_bin.currencies")));
            elements.add(Either.right(new CurrencyTooltip(progressAvailable, 1)));

            //storage
            elements.add(Either.left(Component.empty()));
            elements.add(Either.left(Component.translatable("gui.selling_bin.storage")));
            elements.add(Either.left(Component.literal(menu.be.getStoredCount() + "/" + SBConfig.STORAGE.get())));

            //planned sale
            if (SBConfig.SHOW_PLANNED_SALE.get())
            {
                elements.add(Either.left(Component.empty()));
                elements.add(Either.left(Component.translatable("gui.selling_bin.planned_sale")));
                elements.add(Either.right(new CurrencyTooltip(menu.be.getPlannedValue(), 1)));
            }

            g.setComponentTooltipFromElementsForNextFrame(font, elements, mouseX, mouseY, ItemStack.EMPTY);
        }

        //render arrow
        //scales [0, SELLING_BIN_LOWEST_VALUE]   ->   [0, 16]
        Currency currency = menu.be.currencySelected;
        if (currency.isNone()) currency = Currency.getCurrencies().getFirst();
        int arrow = (int) ((((float) progressAvailable) / ((float) currency.value())) * 16);
        TEXTURE.render(g, uiX + 80, uiY + 37, 192, 16, Math.clamp(arrow, 0, 16), 16);

        //insta sell pressed
        if (menu.be.instaSell && !daily)
            TEXTURE.render(g, uiX + 80, uiY + 11, 192, 128, 42, 13);

        //sell button pressed down
        if (mousePressed)
            TEXTURE.render(g, uiX + 80, uiY + 11, 192, 128, 42, 13);

        //sell / sell all
        MutableComponent sellComp;
        if (Minecraft.getInstance().hasShiftDown())
            sellComp = Component.translatable("gui.selling_bin.sell_all");
        else
            sellComp = Component.translatable("gui.selling_bin.sell");

        //sell text
        if (!daily)
            ScreenUtils.centeredText(g, this.font, sellComp, uiX + 101, uiY + 14, 0xff87583a, false);

        //sell outline when hovering
        if (x > 80 && x < 121 && y > 10 && y < 24 && !menu.be.instaSell && !daily)
        {
            TEXTURE.render(g, uiX + 79, uiY + 10, 192, 80, 48, 16);
            ScreenUtils.centeredText(g, this.font, sellComp, uiX + 101 + 1, uiY + 14, 0xffffffff, false);
            ScreenUtils.centeredText(g, this.font, sellComp, uiX + 101 - 1, uiY + 14, 0xffffffff, false);
            ScreenUtils.centeredText(g, this.font, sellComp, uiX + 101, uiY + 14 + 1, 0xffffffff, false);
            ScreenUtils.centeredText(g, this.font, sellComp, uiX + 101, uiY + 14 - 1, 0xffffffff, false);
            ScreenUtils.centeredText(g, this.font, sellComp, uiX + 101, uiY + 14, 0xff87583a, false);
        }

        //insta sell outline when hovering
        if (x > 56 && x < 70 && y > 10 && y < 24 && !daily)
            TEXTURE.render(g, uiX + 56, uiY + 10, 192, 96, 16, 16);

        //insta sell checkmark
        if (menu.be.instaSell && !daily)
            TEXTURE.render(g, uiX + 56, uiY + 9, 208, 16, 16, 16);

        //auto sell tooltip
        if (x > 58 && x < 69 && y > 12 && y < 23 && !daily)
        {
            if (menu.be.instaSell)
                TEXTURE.render(g, uiX + 55, uiY + 10, 192, 112, 18, 16);

            ScreenUtils.Tooltip.set(Component.translatable("gui.selling_bin.auto_sell"));
        }

        //sound tooltip
        if (x > 140 && x < 151 && y > 40 && y < 51)
            ScreenUtils.Tooltip.set(Component.translatable("gui.selling_bin.sell_sound"));

        //render currency selected
        ItemStack currencyStack = new ItemStack(menu.be.currencySelected.item());
        if (currencyStack.isEmpty())
            TEXTURE.render(g, uiX + 128, uiY + 42, 192, 144, 10, 10);
        else
            ScreenUtils.item(g, currencyStack, uiX + 136, uiY + 50, pose, 0.5f);

        //render sound
        ItemStack bell = new ItemStack(Items.BELL);
        ScreenUtils.item(g, bell, uiX + 150, uiY + 50, pose, 0.5f);
        if (!menu.be.sound)
            ScreenUtils.item(g, new ItemStack(Items.BARRIER), uiX + 150, uiY + 50, pose, 0.5f);

        //currency selected tooltip
        if (x > 126 && x < 137 && y > 40 && y < 51)
        {
            List<Component> components = new ArrayList<>();
            components.add(Component.translatable("gui.selling_bin.currency_selected"));
            if (menu.be.currencySelected.isNone())
                components.add(Component.translatable("gui.selling_bin.highest"));
            else
            {
                MutableComponent mutableComponent = Component.empty();
                mutableComponent.append(Component.translatable(menu.be.currencySelected.item().getDescriptionId()));
                if (Minecraft.getInstance().hasShiftDown())
                    mutableComponent.append(" (" + menu.be.currencySelected.value() + ")");

                components.add(mutableComponent);
            }
            ScreenUtils.Tooltip.set(components);
        }

        ScreenUtils.Tooltip.render(g, font, mouseX, mouseY);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float a)
    {
        super.extractBackground(g, mouseX, mouseY, a);
        TEXTURE.render(g, uiX, uiY, 0, 0, this.imageWidth, this.imageHeight);

        //sell and auto sell buttons
        if (!SBConfig.SELL_ONCE_A_DAY.get())
        {
            TEXTURE.render(g, uiX + 80, uiY + 11, 192, 48, 42, 13);
            TEXTURE.render(g, uiX + 57, uiY + 11, 192, 64, 13, 13);
        }
    }

    public SellingBinScreen(SellingBinMenu menu, Inventory playerInventory, Component title)
    {
        super(menu, playerInventory, title);
        ++this.imageHeight;
    }
}
