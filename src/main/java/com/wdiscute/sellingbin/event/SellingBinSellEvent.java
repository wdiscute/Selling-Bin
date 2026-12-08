package com.wdiscute.sellingbin.event;

import com.wdiscute.sellingbin.bin.SellingBinBlockEntity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.Event;

import javax.annotation.Nullable;

public class SellingBinSellEvent extends Event
{
    @Nullable
    private final ServerPlayer player;
    private final ItemStack soldStack;
    private final int amount;
    private int price;
    private final SellingBinBlockEntity blockEntity;

    public SellingBinSellEvent(@Nullable ServerPlayer player, ItemStack soldStack, int amount, int price, SellingBinBlockEntity blockEntity)
    {
        this.player = player;
        this.soldStack = soldStack;
        this.amount = amount;
        this.price = price;
        this.blockEntity = blockEntity;
    }

    //bin owner, null when offline
    @Nullable
    public ServerPlayer getPlayer()
    {
        return player;
    }

    //copy of the sold item with a count of 1
    public ItemStack getSoldStack()
    {
        return soldStack;
    }

    public int getAmount()
    {
        return amount;
    }

    //total value of everything sold
    public int getPrice()
    {
        return price;
    }

    public void setPrice(int price)
    {
        this.price = price;
    }

    public SellingBinBlockEntity getBlockEntity()
    {
        return blockEntity;
    }
}
