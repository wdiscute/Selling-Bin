package com.wdiscute.sellingbin.registry;

import com.wdiscute.sellingbin.SellingBin;
import com.wdiscute.sellingbin.bin.SellingBinMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.network.ExtendedMenuSupplier;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public interface SBMenuTypes
{
    DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(Registries.MENU, SellingBin.MOD_ID);

    DeferredHolder<MenuType<?>, MenuType<SellingBinMenu>> SELLING_BIN_MENU =
            registerMenuType("selling_bin_menu", SellingBinMenu::new);

    private static <T extends AbstractContainerMenu>DeferredHolder<MenuType<?>, MenuType<T>> registerMenuType(String name,
                                                                                                              ExtendedMenuSupplier<T> factory) {
        return MENUS.register(name, () -> IMenuTypeExtension.create(factory));
    }

    static void register(IEventBus eventBus) {
        MENUS.register(eventBus);
    }
}
