package xzeroair.trinkets.traits.abilities.interfaces;

import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;

import javax.annotation.Nullable;

public interface IContainerAbility extends IAbilityInterface {

    /** Called during the player tick for the player's own inventory container. */
    default void inventoryContainer(Container inventoryContainer) {

    }

    /** Called for the player's open container, which may be null. */
    default void openContainer(@Nullable Container openContainer) {

    }

    /** Called during the player tick with the player's inventory. */
    default void playerInventory(InventoryPlayer inventory) {

    }

}
