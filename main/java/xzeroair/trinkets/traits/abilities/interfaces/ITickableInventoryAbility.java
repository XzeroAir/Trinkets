package xzeroair.trinkets.traits.abilities.interfaces;

import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public interface ITickableInventoryAbility extends IContainerAbility {

    /** Called when an item with this ability receives an inventory update tick. */
    default void onUpdate(ItemStack stack, World world, Entity entity, int itemSlot, boolean inHand) {

    }

}
