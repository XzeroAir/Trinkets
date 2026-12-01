package xzeroair.trinkets.compatibility.wolfarmor;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

/** Exposes the optional mod's existing method without linking its shaded API. */
public interface IStoredWolfArmor {

    ItemStack getArmorItemStack();

    boolean getHasChest();

    Item getChestType();
}
