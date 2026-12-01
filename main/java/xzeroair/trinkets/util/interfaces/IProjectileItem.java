package xzeroair.trinkets.util.interfaces;

import net.minecraft.item.ItemStack;

/**
 * Lets a projectile report the ammunition item it represents.
 * Damage rules use this item to identify the ammunition separately from the weapon that fired it.
 */
public interface IProjectileItem {

    /**
     * Gets the ammunition item represented by this projectile.
     * The returned stack may be shared. Read it without modifying it.
     *
     * @return the ammunition stack, or {@link ItemStack#EMPTY} if unavailable. Must not return null
     */
    ItemStack getProjectileItem();
}
