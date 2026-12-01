package xzeroair.trinkets.api;

import net.minecraft.item.ItemStack;

/**
 * Describes an accessory's category and where an individual stack is stored.
 * Slot information belongs to each ItemStack, not to the Item shared by all stacks of that item.
 * A handler name identifies a container or equipment slot, such as Trinkets, Baubles or Head.
 * It does not identify a Baubles category such as ring or amulet.
 *
 * @see TrinketHelper.SlotInformation
 */
public interface ITrinketInterface {

    /**
     * Gets the item's accessory category.
     *
     * @return the category name; the default is {@code "trinket"}
     */
    default String getAccessoryType() {
        return "trinket";
    }

    /**
     * Gets the stack's recorded slot index within its container.
     *
     * @param stack stack to check
     * @return the recorded slot index, usually -1 if no slot is recorded
     *
     * @see #getItemHandler(ItemStack)
     */
    int getSlot(ItemStack stack);

    /**
     * Gets the recorded name of the stack's container or equipment slot.
     * Implementations may return null or {@code "None"} if no location is recorded.
     *
     * @param stack stack to check
     * @return the recorded handler name
     *
     * @see TrinketHelper.SlotInformation.ItemHandlerType
     */
    String getItemHandler(ItemStack stack);

}
