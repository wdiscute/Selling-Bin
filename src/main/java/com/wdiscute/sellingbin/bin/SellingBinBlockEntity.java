package com.wdiscute.sellingbin.bin;

import com.wdiscute.sellingbin.SBConfig;
import com.wdiscute.sellingbin.SellingBinApi;
import com.wdiscute.sellingbin.compat.NumismaticsCompat;
import com.wdiscute.sellingbin.event.SellingBinSellEvent;
import com.wdiscute.sellingbin.processors.AbstractProcessor;
import com.wdiscute.sellingbin.registry.SBBlockEntities;
import com.wdiscute.sellingbin.registry.SBCriterionTriggers;
import com.wdiscute.sellingbin.registry.SBDataMaps;
import com.wdiscute.sellingbin.registry.SBDataComponents;
import com.wdiscute.utils.MaybeStack;
import com.wdiscute.utils.ValueHelper;
import net.minecraft.core.*;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.ContainerUser;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.NeoForge;
import net.nikdo53.tinymultiblocklib.blockentities.AbstractMultiBlockEntity;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class SellingBinBlockEntity extends AbstractMultiBlockEntity implements WorldlyContainer, MenuProvider
{

    private NonNullList<ItemStack> itemStacks;
    public int storedValue;
    public boolean instaSell = false;
    public boolean sound = true;
    public Currency currencySelected = Currency.NONE;
    public UUID owner;
    public List<AbstractProcessor> ownerProcessors = List.of();
    public List<ItemStack> storage = new ArrayList<>();
    public long lastSellDay = 0;
    private Component name = Component.empty();

    public SellingBinBlockEntity(BlockPos pos, BlockState blockState)
    {
        super(SBBlockEntities.SELLING_BIN.get(), pos, blockState);
        this.itemStacks = NonNullList.withSize(3, ItemStack.EMPTY);
    }

    public void refreshOwnerProcessors()
    {
        if (owner == null || !(level instanceof ServerLevel serverLevel)) return;

        Player player = serverLevel.getServer().getPlayerList().getPlayer(owner);
        if (player == null) return;

        ownerProcessors = List.copyOf(SellingBinApi.getProcessors(player));
        setChanged();
    }

    public long currentDay()
    {
        return level.getOverworldClockTime() / 24000;
    }

    //stores the sell slot item when the incoming one can't stack onto it
    public void storeIfBlocking(ItemStack incoming)
    {
        ItemStack inSlot = getItem(SellingBinMenu.ITEM_SLOT);
        if (!isBlocking(incoming)) return;

        //storage full
        if (getStoredCount() + inSlot.getCount() > SBConfig.STORAGE.get()) return;

        storage.add(inSlot);
        itemStacks.set(SellingBinMenu.ITEM_SLOT, ItemStack.EMPTY);
        setChanged();
    }

    //if the incoming item can't stack onto the sell slot item
    public boolean isBlocking(ItemStack incoming)
    {
        ItemStack inSlot = getItem(SellingBinMenu.ITEM_SLOT);
        if (inSlot.isEmpty()) return false;

        return !ItemStack.isSameItemSameComponents(inSlot, incoming) || inSlot.getCount() >= inSlot.getMaxStackSize();
    }

    //value of the sell slot and everything in storage
    public int getPlannedValue()
    {
        int value = Currency.calculateValueFromSingleStack(getItem(SellingBinMenu.ITEM_SLOT), this) * getItem(SellingBinMenu.ITEM_SLOT).getCount();
        for (ItemStack stack : storage)
            value += Currency.calculateValueFromSingleStack(stack, this) * stack.getCount();

        return value;
    }

    public int getStoredCount()
    {
        int count = 0;
        for (ItemStack stack : storage)
            count += stack.getCount();

        return count;
    }

    //refills the sell slot from storage
    void retrieveFromStorage()
    {
        if (!getItem(SellingBinMenu.ITEM_SLOT).isEmpty() || storage.isEmpty()) return;

        itemStacks.set(SellingBinMenu.ITEM_SLOT, storage.removeLast());
        setChanged();
    }

    //sells the sell slot and everything in storage, unsold items go back to storage
    public void sellStorage()
    {
        List<ItemStack> toSell = new ArrayList<>(storage);
        toSell.add(getItem(SellingBinMenu.ITEM_SLOT));
        storage.clear();

        List<ItemStack> unsold = new ArrayList<>();
        for (ItemStack stack : toSell)
        {
            itemStacks.set(SellingBinMenu.ITEM_SLOT, stack);
            sell(true);
            if (!getItem(SellingBinMenu.ITEM_SLOT).isEmpty()) unsold.add(getItem(SellingBinMenu.ITEM_SLOT));
        }

        itemStacks.set(SellingBinMenu.ITEM_SLOT, ItemStack.EMPTY);
        storage.addAll(unsold);
        retrieveFromStorage();
        update();
    }

    void playSound(SoundEvent soundEvent)
    {
        if (!sound) return;
        double d0 = (double) this.worldPosition.getX() + 0.5;
        double d1 = (double) this.worldPosition.getY() + 0.5;
        double d2 = (double) this.worldPosition.getZ() + 0.5;
        this.level.playSound(null, d0, d1, d2, soundEvent, SoundSource.BLOCKS, 0.5F, this.level.getRandom().nextFloat() * 0.1F + 0.9F);
    }

    @Override
    public void startOpen(ContainerUser containerUser)
    {
        if (!level.isClientSide() && sound) playSound(SoundEvents.BARREL_OPEN);
        WorldlyContainer.super.startOpen(containerUser);
    }

    @Override
    public void stopOpen(ContainerUser containerUser)
    {
        if (!level.isClientSide() && sound) playSound(SoundEvents.BARREL_CLOSE);
        WorldlyContainer.super.stopOpen(containerUser);
    }

    public void sell(boolean all)
    {
        if (getItem(SellingBinMenu.ITEM_SLOT).isEmpty()) return;

        refreshOwnerProcessors();
        int value = Currency.calculateValueFromSingleStack(getItem(SellingBinMenu.ITEM_SLOT), this);
        List<AbstractProcessor> processors = Currency.getProcessors(getItem(SellingBinMenu.ITEM_SLOT), this, null);
        if (value <= 0) return;

        //copy of the item being sold
        ItemStack soldStack = getItem(SellingBinMenu.ITEM_SLOT).copyWithCount(1);

        boolean sold = false;
        int amountSold = 0;

        while (getItem(SellingBinMenu.ITEM_SLOT).getCount() > 0)
        {
            processors.forEach(o -> o.onSellStart(getItem(SellingBinMenu.ITEM_SLOT)));
            boolean shrink = processors.stream().noneMatch(o -> o.shouldCancelShrink(getItem(SellingBinMenu.ITEM_SLOT)));
            if (shrink)
                getItem(SellingBinMenu.ITEM_SLOT).shrink(1);

            sold = true;
            amountSold++;
            processors.forEach(o -> o.onSellComplete(getItem(SellingBinMenu.ITEM_SLOT)));

            //sell only once when the item wasn't shrunk
            if (!all || !shrink)
            {
                onSold(soldStack, amountSold, value * amountSold);
                retrieveFromStorage();
                update();
                if (!level.isClientSide() && sound)
                    level.playSound(null, getBlockPos(), SoundEvents.NOTE_BLOCK_BELL.value(), SoundSource.BLOCKS, 0.2f, 1.3f);
                return;
            }
        }

        if (sold)
        {
            onSold(soldStack, amountSold, value * amountSold);
            if (!level.isClientSide() && sound)
                level.playSound(null, getBlockPos(), SoundEvents.NOTE_BLOCK_BELL.value(), SoundSource.BLOCKS, 0.2f, 1.3f);
        }

        update();
    }

    //award item sold criterion to the owner, post the sell event and store its price
    private void onSold(ItemStack stack, int amount, int price)
    {
        if (!(level instanceof ServerLevel serverLevel))
        {
            storedValue += price;
            return;
        }

        ServerPlayer player = owner == null ? null : serverLevel.getServer().getPlayerList().getPlayer(owner);
        if (player != null)
            SBCriterionTriggers.ITEM_SOLD.get().trigger(player, stack);

        SellingBinSellEvent event = NeoForge.EVENT_BUS.post(new SellingBinSellEvent(player, stack, amount, price, this));
        storedValue += event.getPrice();
    }

    public int getProgressAvailable()
    {
        return storedValue + SBDataMaps.getOrDefault(getItem(SellingBinMenu.RESULT_SLOT), SBDataMaps.SELLING_BIN_CURRENCIES, 0) * getItem(SellingBinMenu.RESULT_SLOT).getCount();
    }

    public void update()
    {
        if (level == null || level.isClientSide()) return;

        ItemStack result = getItem(SellingBinMenu.RESULT_SLOT);
        ItemStack card = getItem(SellingBinMenu.CARD_SLOT);

        int progressAvailable = getProgressAvailable();

        //if none run through all currencies to find the highest one
        if (currencySelected.isNone())
            for (Currency c : Currency.getCurrencies().reversed())
            {
                if (progressAvailable >= c.value())
                {
                    if (!result.is(c.item())) result = new ItemStack(c.item());

                    int count = Math.clamp(progressAvailable / c.value(), 0, c.item().getMaxStackSize(new ItemStack(c.item())));

                    result.setCount(count);

                    setItem(SellingBinMenu.RESULT_SLOT, result);

                    storedValue = progressAvailable - c.value() * count;

                    break;
                }
            }
        else
        {
            //else run the math for the selected currency
            if (!result.is(currencySelected.item())) result = new ItemStack(currencySelected.item());

            int count = Math.clamp(progressAvailable / currencySelected.value(), 0, currencySelected.item().getMaxStackSize(new ItemStack(currencySelected.item())));

            result.setCount(count);

            setItem(SellingBinMenu.RESULT_SLOT, result);

            storedValue = progressAvailable - currencySelected.value() * count;
        }

        if (ModList.get().isLoaded("numismatics"))
        {
            if (NumismaticsCompat.deposit(result, card))
            {
                setItem(SellingBinMenu.RESULT_SLOT, ItemStack.EMPTY);
                update();
                return;
            }
        }

        updateToClient();
    }

    @Nullable
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player)
    {
        if (!player.isSpectator())
            return new SellingBinMenu(containerId, playerInventory, this, this);
        else
            return null;
    }

    @Override
    protected void saveAdditional(ValueOutput output)
    {
        super.saveAdditional(output);

        if (!isCenter()) return;

        output.store("CustomName", ComponentSerialization.CODEC, name);

        //insta sell
        output.putBoolean("insta_sell", instaSell);

        //sound
        output.putBoolean("sound", sound);

        //owner
        ValueHelper.store("owner", UUIDUtil.CODEC, owner, output);
        ValueHelper.store("owner_processors", AbstractProcessor.ABSTRACT_PROCESSOR_CODEC_LIST, ownerProcessors, output);

        //currency selected
        List<Currency> currencies = Currency.getCurrencies();
        if (!currencySelected.isNone())
        {
            for (int i = 0; i < currencies.size(); i++)
                if (currencySelected.equals(currencies.get(i))) output.putInt("currency", i);
        }
        else
            output.putInt("currency", -1);

        //stored progress
        output.putInt("stored_progress", storedValue);

        //last sell day
        output.putLong("last_sell_day", lastSellDay);

        //storage
        ValueHelper.store("storage", ItemStack.CODEC.listOf(), storage, output);

        //save items (from ShulkerBoxBlockEntity)
        ContainerHelper.saveAllItems(output, this.itemStacks);
    }

    @Override
    protected void loadAdditional(ValueInput input)
    {
        super.loadAdditional(input);
        if (!isCenter()) return;

        this.name = input.read("CustomName", ComponentSerialization.CODEC).orElse(Component.empty());

        //insta sell
        instaSell = input.getBooleanOr("insta_sell", false);

        //sound
        sound = input.getBooleanOr("sound", true);

        //owner
        owner = ValueHelper.read("owner", UUIDUtil.CODEC, input).orElse(null);
        ownerProcessors = ValueHelper.read("owner_processors", AbstractProcessor.ABSTRACT_PROCESSOR_CODEC_LIST, input).orElse(List.of());

        //currency
        List<Currency> currencies = Currency.getCurrencies();
        int currency = input.getIntOr("currency", -1);
        if (currency == -1) currencySelected = Currency.NONE;
        else if (currencies.size() > currency)
            currencySelected = currencies.get(currency);

        //stored progress
        storedValue = input.getIntOr("stored_progress", 0);

        //last sell day
        lastSellDay = input.getLongOr("last_sell_day", 0);

        //storage
        storage = new ArrayList<>(ValueHelper.read("storage", ItemStack.CODEC.listOf(), input).orElse(List.of()));

        //retrieve items (from ShulkerBoxBlockEntity)
        this.itemStacks = NonNullList.withSize(this.getContainerSize(), ItemStack.EMPTY);
        ContainerHelper.loadAllItems(input, this.itemStacks);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket()
    {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    protected NonNullList<ItemStack> getItems()
    {
        return this.itemStacks;
    }

    @Override
    public int getContainerSize()
    {
        return 3;
    }

    @Override
    public boolean isEmpty()
    {
        for (ItemStack itemstack : this.getItems())
        {
            if (!itemstack.isEmpty())
            {
                return false;
            }
        }

        return true;
    }

    @Override
    public ItemStack getItem(int slot)
    {
        return this.getItems().get(slot);
    }

    @Override
    public ItemStack removeItem(int slot, int amount)
    {
        ItemStack itemstack = ContainerHelper.removeItem(this.getItems(), slot, amount);
        if (!itemstack.isEmpty())
        {
            this.setChanged();
        }

        //refill result slot when taken from
        if (slot == SellingBinMenu.RESULT_SLOT) update();

        //refill sell slot from storage
        if (slot == SellingBinMenu.ITEM_SLOT) retrieveFromStorage();

        return itemstack;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot)
    {
        return ContainerHelper.takeItem(this.getItems(), slot);
    }

    @Override
    public void setItem(int slot, ItemStack stack)
    {
        this.getItems().set(slot, stack);
        stack.limitSize(this.getMaxStackSize(stack));
        if (slot == SellingBinMenu.ITEM_SLOT) retrieveFromStorage();
        this.setChanged();
    }

    @Override
    public boolean stillValid(Player player)
    {
        return Container.stillValidBlockEntity(this, player);
    }

    @Override
    public void clearContent()
    {
        this.getItems().clear();
    }

    @Override
    public Component getDisplayName()
    {
        return Component.empty();
    }

    @Override
    public void writeClientSideData(AbstractContainerMenu menu, RegistryFriendlyByteBuf buffer)
    {
        buffer.writeBlockPos(getBlockPos());
    }

    public void updateToClient()
    {
        setChanged();
    }

    //syncs to the client on every change
    @Override
    public void setChanged()
    {
        super.setChanged();
        if (level instanceof ServerLevel serverLevel)
            serverLevel.sendBlockUpdated(getBlockPos(), this.getBlockState(), this.getBlockState(), 3);
    }

    @Override
    public int[] getSlotsForFace(Direction direction)
    {
        BlockState blockState = level.getBlockState(getBlockPos());
        //if (!blockState.is(ModBlocks.SELLING_BIN)) return new int[0];
        //if (!blockState.getValue(AbstractMultiBlock.CENTER)) return new int[0];

        if (direction == Direction.DOWN) return new int[]{1};
        return new int[]{0};
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components)
    {
        super.collectImplicitComponents(components);

        //second half copies the main half's components
        if (!isCenter() && level.getBlockEntity(getCenter()) instanceof SellingBinBlockEntity center)
        {
            components.addAll(center.collectComponents());
            return;
        }

        if (!name.equals(Component.empty()))
            components.set(DataComponents.CUSTOM_NAME, this.name);
        components.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(this.getItems()));
        components.set(SBDataComponents.STORED_VALUE, storedValue);
        components.set(SBDataComponents.STORAGE, storage.stream().map(MaybeStack::new).toList());
    }

    @Override
    protected void applyImplicitComponents(DataComponentGetter components)
    {
        super.applyImplicitComponents(components);
        components.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).copyInto(this.getItems());
        storedValue = components.getOrDefault(SBDataComponents.STORED_VALUE, 0);
        storage = new ArrayList<>(components.getOrDefault(SBDataComponents.STORAGE, List.<MaybeStack>of()).stream().map(MaybeStack::toStack).filter(o -> !o.isEmpty()).toList());
        this.name = components.getOrDefault(DataComponents.CUSTOM_NAME, Component.empty());
    }

    //removes the multiblock data from the ctrl + picked item
    @Override
    public void removeComponentsFromTag(ValueOutput output)
    {
        super.removeComponentsFromTag(output);

        //second half copies the main half's data
        if (!isCenter() && level.getBlockEntity(getCenter()) instanceof SellingBinBlockEntity center)
            center.saveCustomOnly(output);

        output.discard("offset");
        output.discard("placed");
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state)
    {
        //not called since we don't want to drop container contents
        //super.preRemoveSideEffects(pos, state);
    }

    @Override
    public boolean canPlaceItemThroughFace(int i, ItemStack itemStack, @org.jetbrains.annotations.Nullable Direction direction)
    {
        return Currency.canPlaceInBin(itemStack, this) && direction != Direction.DOWN;
    }

    @Override
    public boolean canTakeItemThroughFace(int i, ItemStack itemStack, Direction direction)
    {
        return direction == Direction.DOWN;
    }

    public void tick()
    {
        //sell when a new day starts
        if (SBConfig.SELL_ONCE_A_DAY.get())
        {
            if (currentDay() != lastSellDay)
            {
                lastSellDay = currentDay();
                sellStorage();
            }
            return;
        }

        if (instaSell && !getItem(SellingBinMenu.ITEM_SLOT).isEmpty()) sellStorage();
    }

    public void cycleCurrency()
    {
        List<Currency> currencies = Currency.getCurrencies();
        if (currencySelected.isNone())
        {
            currencySelected = currencies.getFirst();
            update();
            return;
        }


        for (int i = 0; i < currencies.size() - 1; i++)
        {
            if (currencies.get(i).equals(currencySelected))
            {
                currencySelected = currencies.get(i + 1);
                update();
                return;
            }

        }


        currencySelected = Currency.NONE;
        update();
    }

    public void toggleSound()
    {
        sound = !sound;
    }
}
