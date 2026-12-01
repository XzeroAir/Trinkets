package xzeroair.trinkets.api;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.boss.EntityDragon;
import net.minecraft.entity.boss.EntityWither;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.common.util.FakePlayer;
import xzeroair.trinkets.Trinkets;
import xzeroair.trinkets.api.TrinketHelper.SlotInformation.ItemHandlerType;
import xzeroair.trinkets.capabilities.Capabilities;
import xzeroair.trinkets.capabilities.InventoryContainerCapability.ITrinketContainerHandler;
import xzeroair.trinkets.races.EntityRace;
import xzeroair.trinkets.traits.abilities.interfaces.IAbilityInterface;
import xzeroair.trinkets.util.TrinketsConfig;
import xzeroair.trinkets.util.compat.baubles.BaublesHelper;
import xzeroair.trinkets.util.interfaces.IAccessoryInterface;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Predicate;

/**
 * Finds items in accessory slots, armor, hands and player inventories.
 * Accessory methods search T&amp;B and Baubles slots. They do not search armor or ordinary inventory
 * slots. Most accessory searches check T&amp;B first. Event callbacks use the order described by
 * {@link #forEachAccessory(EntityLivingBase, BiConsumer)}.
 * <p>
 * Returned stacks and handlers are the inventory objects themselves, not copies. Methods that
 * return lists create new lists, but do not copy the stacks inside them.
 * Use the server thread when changing inventory contents. These helpers do not move work
 * between threads or between the server and client.
 * <p>
 * Supply non-null entities, predicates and callbacks unless a method says otherwise.
 * Equipment and inventory searches may pass empty stacks to their filters.
 */
public class TrinketHelper {

    /**
     * Reads one slot from the T&amp;B container.
     *
     * @param entity container owner
     * @param slot   valid zero-based index in that container
     * @return the stack, or EMPTY if the container query is unavailable or fails
     */
    public static ItemStack getTrinketInSlot(EntityLivingBase entity, final int slot) {
        return getTrinketHandler(entity, ItemStack.EMPTY, (handler, rtn) -> handler.getStackInSlot(slot));
    }

    /**
     * Gets the entity's T&amp;B container and sets the entity as its owner.
     *
     * @param entity entity whose container to get, or null to return null
     * @return the container handler, or null if unavailable
     */
    public static ITrinketContainerHandler getTrinketHandler(EntityLivingBase entity) {
        return Capabilities.getTrinketContainer(entity, handler -> handler.setPlayer(entity));
    }

    /**
     * Runs an action on the entity's T&amp;B container, if it has one.
     * Sets the entity as the container's owner before running the action.
     * The capability helper catches and prints Exceptions from the action, then returns the handler.
     *
     * @param entity   entity whose container to get, or null to return null
     * @param consumer action to perform, or null to retrieve the handler without an action
     * @return the container handler even if the action throws an Exception, or null if unavailable
     */
    public static ITrinketContainerHandler getTrinketHandler(EntityLivingBase entity, Consumer<ITrinketContainerHandler> consumer) {
        return Capabilities.getTrinketContainer(entity, handler -> {
            handler.setPlayer(entity);
            if (consumer != null) {
                consumer.accept(handler);
            }
        });
    }

    /**
     * Runs a function on the entity's T&amp;B container and returns its result.
     * Sets the entity as the container's owner before calling the function.
     * Returns {@code ret} if there is no container or the function throws an Exception.
     *
     * @param <R>    result type
     * @param entity entity whose container to query, or null to return ret
     * @param ret    default value passed to the function and returned if it cannot run or throws an Exception
     * @param func   function receiving the container and default value
     * @return the function's result, which may be null, or ret if the function could not return a result
     */
    public static <R> R getTrinketHandler(EntityLivingBase entity, R ret, BiFunction<ITrinketContainerHandler, R, R> func) {
        return Capabilities.getTrinketContainer(entity, ret, (handler, rtn) -> {
            handler.setPlayer(entity);
            return func.apply(handler, rtn);
        });
    }

    /**
     * Gets the item currently stored at a container or equipment location.
     * RACE, POTION, OTHER and NONE do not refer to item slots, so they return EMPTY.
     * For equipment types such as HEAD, the type selects the slot and the slot number is ignored.
     *
     * @param entity  owner; null returns EMPTY
     * @param handler container or equipment location to read
     * @param slot    valid slot index within the container. HOTBAR only accepts hotbar indices
     * @return the stack, or EMPTY for an unavailable or unsupported location
     */
    public static ItemStack getStackFromHandler(EntityLivingBase entity, ItemHandlerType handler, int slot) {
        if (entity == null) {
            return ItemStack.EMPTY;
        }
        switch (handler) {
            case TRINKETS:
                return getTrinketInSlot(entity, slot);
            case BAUBLES:
                return BaublesHelper.getBaubleInSlot(entity, slot);
            case HEAD:
                return entity.getItemStackFromSlot(EntityEquipmentSlot.HEAD);
            case CHEST:
                return entity.getItemStackFromSlot(EntityEquipmentSlot.CHEST);
            case LEGS:
                return entity.getItemStackFromSlot(EntityEquipmentSlot.LEGS);
            case FEET:
                return entity.getItemStackFromSlot(EntityEquipmentSlot.FEET);
            case OFFHAND:
                return entity.getItemStackFromSlot(EntityEquipmentSlot.OFFHAND);
            case MAINHAND:
                return entity.getItemStackFromSlot(EntityEquipmentSlot.MAINHAND);
            case HOTBAR:
                return (entity instanceof EntityPlayer) && InventoryPlayer.isHotbar(slot) ? ((EntityPlayer) entity).inventory.getStackInSlot(slot) : ItemStack.EMPTY;
            case INVENTORY:
                return (entity instanceof EntityPlayer) ? ((EntityPlayer) entity).inventory.getStackInSlot(slot) : ItemStack.EMPTY;
            default:
                return ItemStack.EMPTY;
        }
    }


    /**
     * Stores an item stack and its recorded container and slot.
     * The item now in that slot may differ from the stored stack. Use
     * {@link #getStackFromHandler(EntityLivingBase)} to get the item currently in the slot.
     * Call {@link #setChanged()} yourself when needed. Changing the slot or handler does not set
     * the changed flag automatically.
     */
    public static class SlotInformation {

        protected int Slot = -1;
        protected String handler;
        protected ItemStack stack;
        protected boolean hasChanged;

        /** Shared empty instance. Create a new SlotInformation instead of modifying this one. */
        public static SlotInformation EMPTY = new SlotInformation();

        public SlotInformation() {
            this(ItemStack.EMPTY, ItemHandlerType.NONE, -1);
        }

        public SlotInformation(ItemHandlerType handler) {
            this(handler.getName(), -1);
        }

        public SlotInformation(ItemHandlerType handler, int slot) {
            this(handler.getName(), slot);
        }

        public SlotInformation(String handler, int slot) {
            this(ItemStack.EMPTY, handler, slot);
        }

        public SlotInformation(ItemStack stack, ItemHandlerType handler, int slot) {
            this(stack, handler.getName(), slot);
        }

        /**
         * Stores a stack reference and its location. Does not copy the stack or look up an inventory.
         *
         * @param stack   source stack; null is stored as EMPTY
         * @param handler handler name, normally from {@link ItemHandlerType#getName()}
         * @param slot    slot index within the container, or -1 if unspecified
         */
        public SlotInformation(ItemStack stack, String handler, int slot) {
            if (stack == null) {
                stack = ItemStack.EMPTY;
            }
            this.stack = stack;
            this.setChanged(false);
            this.setSlot(slot);
            this.setHandler(handler);
        }

        public void setSlot(int slot) {
            if (this.Slot != slot) {
                this.Slot = slot;
            }
        }

        public int getSlot() {
            return this.Slot;
        }

        public void setHandler(ItemHandlerType handler) {
            this.setHandler(handler.getName());
        }

        public void setHandler(String handler) {
            if (this.handler == null || this.handler.compareToIgnoreCase(handler) != 0) {
                this.handler = handler;
            }
        }

        /** @return whether setChanged has marked this object as changed */
        public boolean changed() {
            return this.hasChanged;
        }

        public void setChanged() {
            this.setChanged(true);
        }

        public void setChanged(boolean bool) {
            this.hasChanged = bool;
        }

        /** @return the stored stack's item registry ID, or {@code "EMPTY"} if the stack is empty */
        public String getItemID() {
            return this.stack.isEmpty() ? "EMPTY" : this.stack.getItem().getRegistryName().toString();
        }

        public String getHandler() {
            return this.handler;
        }

        public ItemHandlerType getHandlerType() {
            return ItemHandlerType.byName(this.handler);
        }

        /** @return the stack stored when this object was created, not a copy or the current inventory slot */
        public ItemStack getSourceStack() {
            return this.stack;
        }

        /**
         * Gets the item currently in the recorded slot, which may differ from {@link #getSourceStack()}.
         *
         * @param entity owner whose inventory/equipment should be queried
         * @return the stack in that slot, or EMPTY if the location cannot be read
         *
         * @see TrinketHelper#getStackFromHandler(EntityLivingBase, TrinketHelper.SlotInformation.ItemHandlerType, int)
         */
        public ItemStack getStackFromHandler(EntityLivingBase entity) {
            return TrinketHelper.getStackFromHandler(entity, this.getHandlerType(), this.getSlot());
        }

        /**
         * Identifies a container, equipment slot or another source such as a race or potion.
         * BAUBLES means the Baubles container, not a ring or amulet category.
         * The IDs here differ from the numeric handler codes used by
         * {@link TrinketHelper#getItemStackFromSlot(EntityLivingBase, int, int)} helper.
         */
        public enum ItemHandlerType {

            NONE(0, "None"),
            RACE(1, "Race"),
            TRINKETS(2, "Trinkets"),
            BAUBLES(3, "Baubles"),
            INVENTORY(4, "Inventory"),
            HOTBAR(5, "Hotbar"),
            HEAD(6, "Head"),
            CHEST(7, "Chest"),
            LEGS(8, "Legs"),
            FEET(9, "Feet"),
            OFFHAND(10, "OffHand"),
            MAINHAND(11, "MainHand"),
            POTION(12, "Potion"),
            OTHER(13, "Other");

            private static final ItemHandlerType[] ID = new ItemHandlerType[values().length];
            private final int id;
            private final String name;

            ItemHandlerType(int id, String name) {
                this.id = id;
                this.name = name;
            }

            public int getId() {
                return this.id;
            }

            public String getName() {
                return this.name;
            }

            /**
             * Finds a handler type by its exact name. Letter case must match.
             *
             * @param name handler name, such as {@code "Trinkets"}
             * @return the matching type, or NONE when unrecognized
             */
            public static ItemHandlerType byName(String name) {
                for (int i = 0; i < values().length; i++) {
                    if (byID(i).getName().contentEquals(name)) {
                        return byID(i);
                    }
                }
                return NONE;
            }

            /**
             * Finds a handler type by its index in this enum.
             *
             * @param value index in the declared handler-type order
             * @return the corresponding handler type, or NONE
             */
            public static ItemHandlerType byID(int value) {
                if ((value < 0) || (value >= values().length)) {
                    value = 0;
                }
                return values()[value];
            }
        }

        /**
         * Checks whether the item, slot index and handler type match.
         * Items are compared with {@link ItemStack#isItemEqual(ItemStack)}, which does not compare
         * all stack data or NBT. This method does not check the inventory itself.
         *
         * @param stack   source item to compare
         * @param slot    expected slot index within the container
         * @param handler expected handler type
         * @return whether the item comparison and both location values match
         */
        public boolean compare(ItemStack stack, int slot, ItemHandlerType handler) {
            return this.getSourceStack().isItemEqual(stack) && this.getSlot() == slot && this.getHandlerType()
                    .compareTo(handler) == 0;
        }

        /**
         * Compares the stored item, slot index and handler type. The changed flags are ignored.
         *
         * @param other location to compare
         * @return the result of {@link #compare(ItemStack, int, ItemHandlerType)} using the other location
         */
        public boolean compare(SlotInformation other) {
            return this.compare(other.getSourceStack(), other.getSlot(), other.getHandlerType());
        }

        @Override
        public String toString() {
            return "ID:" + this.getItemID() + ", Handler:" + this.getHandler() + ", Slot:" + this.getSlot();
        }
    }

    /**
     * Finds a match in accessories, then armor, then hands, then the player's hotbar.
     * Other player inventory slots are not searched.
     *
     * @param entity    owner to search
     * @param predicate filter that accepts the wanted stacks. It may be called with an empty stack
     * @return the first matching location, or null when none is found
     */
    @Nullable
    public static SlotInformation getSlotInfoForItem(EntityLivingBase entity, Predicate<ItemStack> predicate) {
        final SlotInformation info = getSlotInfoForItemFromAccessory(entity, predicate);
        if (info == null) {
            final SlotInformation equipmentInfo = getSlotInfoForItemFromEquipment(entity, predicate);
            if (equipmentInfo == null) {
                final SlotInformation heldInfo = getSlotInfoForItemFromHeldEquipment(entity, predicate);
                if ((heldInfo == null) && (entity instanceof EntityPlayer)) {
                    return getSlotInfoForItemFromPlayerInventory(entity, predicate, true);
                }
                return heldInfo;
            }
            return equipmentInfo;
        }
        return info;
    }

    /**
     * Searches T&amp;B slots before Baubles slots; ordinary equipment is excluded.
     *
     * @param entity    accessory owner
     * @param predicate filter for the wanted item. Return false for empty stacks when searching for an item
     * @return the first matching accessory location, or null
     */
    @Nullable
    public static SlotInformation getSlotInfoForItemFromAccessory(EntityLivingBase entity, Predicate<ItemStack> predicate) {
        final SlotInformation info = getTrinketSlotInformation(entity, predicate);
        if (info == null) {
            return BaublesHelper.getBaubleSlotInformation(entity, predicate);
        }
        return info;
    }

    /**
     * Searches armor in head, chest, legs, feet order; hands are excluded.
     *
     * @param entity    armor owner; null returns no match
     * @param predicate filter evaluated even for empty armor slots
     * @return the first matching armor location, or null
     */
    @Nullable
    public static SlotInformation getSlotInfoForItemFromEquipment(EntityLivingBase entity, Predicate<ItemStack> predicate) {
        if (entity == null) {
            return null;
        }
        final ItemStack head = entity.getItemStackFromSlot(EntityEquipmentSlot.HEAD);
        if (predicate.test(head)) {
            return getSlotInfo(head, ItemHandlerType.HEAD.getName(), EntityEquipmentSlot.HEAD.getSlotIndex());
        }
        final ItemStack chest = entity.getItemStackFromSlot(EntityEquipmentSlot.CHEST);
        if (predicate.test(chest)) {
            return getSlotInfo(chest, ItemHandlerType.CHEST.getName(), EntityEquipmentSlot.CHEST.getSlotIndex());
        }
        final ItemStack legs = entity.getItemStackFromSlot(EntityEquipmentSlot.LEGS);
        if (predicate.test(legs)) {
            return getSlotInfo(legs, ItemHandlerType.LEGS.getName(), EntityEquipmentSlot.LEGS.getSlotIndex());
        }
        final ItemStack feet = entity.getItemStackFromSlot(EntityEquipmentSlot.FEET);
        if (predicate.test(feet)) {
            return getSlotInfo(feet, ItemHandlerType.FEET.getName(), EntityEquipmentSlot.FEET.getSlotIndex());
        }
        return null;
    }

    /**
     * Searches the main hand before the offhand.
     *
     * @param entity    equipment owner; null returns no match
     * @param predicate filter evaluated even for empty hand slots
     * @return the first matching hand location, or null
     */
    @Nullable
    public static SlotInformation getSlotInfoForItemFromHeldEquipment(EntityLivingBase entity, Predicate<ItemStack> predicate) {
        if (entity == null) {
            return null;
        }
        final ItemStack mainHand = entity.getItemStackFromSlot(EntityEquipmentSlot.MAINHAND);
        if (predicate.test(mainHand)) {
            return getSlotInfo(mainHand, ItemHandlerType.MAINHAND.getName(), EntityEquipmentSlot.MAINHAND.getSlotIndex());
        }
        final ItemStack offHand = entity.getItemStackFromSlot(EntityEquipmentSlot.OFFHAND);
        if (predicate.test(offHand)) {
            return getSlotInfo(offHand, ItemHandlerType.OFFHAND.getName(), EntityEquipmentSlot.OFFHAND.getSlotIndex());
        }
        return null;
    }

    /**
     * Searches either the player's hotbar or the remaining inventory slots, from lowest index to highest.
     *
     * @param entity    player to search; non-players return no match
     * @param predicate filter evaluated even for empty slots
     * @param onHotbar  true searches only the hotbar. False searches the other slots, including armor and offhand
     * @return the first matching location, or null
     */
    @Nullable
    public static SlotInformation getSlotInfoForItemFromPlayerInventory(EntityLivingBase entity, Predicate<ItemStack> predicate, boolean onHotbar) {
        if (entity instanceof EntityPlayer) {
            final InventoryPlayer inventory = ((EntityPlayer) entity).inventory;
            for (int i = 0; i < inventory.getSizeInventory(); i++) {
                final ItemStack stack = inventory.getStackInSlot(i);
                final boolean isHotBar = InventoryPlayer.isHotbar(i);
                final boolean flag = onHotbar == isHotBar;
                if (predicate.test(stack) && flag) {
                    final String type = isHotBar ? ItemHandlerType.HOTBAR.getName() : ItemHandlerType.INVENTORY.getName();
                    return getSlotInfo(stack, type, i);
                }
            }
        }
        return null;
    }

    /**
     * Creates a SlotInformation with the supplied item and location. The location is not checked.
     *
     * @param stack   stack to store, or null to store EMPTY
     * @param handler location name, normally from {@link ItemHandlerType#getName()}
     * @param slot    slot index within the container, or -1 if unspecified
     * @return a new SlotInformation
     */
    @Nonnull
    public static SlotInformation getSlotInfo(ItemStack stack, String handler, int slot) {
        return new SlotInformation(stack, handler, slot);
    }

    /**
     * Collects matching nonempty T&amp;B slots followed by matching nonempty Baubles slots.
     *
     * @param entity    accessory owner
     * @param predicate stack filter
     * @return a new list of locations, empty if nothing matches
     */
    public static List<SlotInformation> getSlotInfoForAccessories(EntityLivingBase entity, Predicate<ItemStack> predicate) {
        final List<SlotInformation> list = new ArrayList<>();
        final List<SlotInformation> trinkets = getSlotInfoForTrinkets(entity, predicate);
        final List<SlotInformation> baubles = BaublesHelper.getSlotInfoForBaubles(entity, predicate);
        list.addAll(trinkets);
        list.addAll(baubles);
        return list;
    }

    /**
     * Collects matching armor locations followed by matching hand locations.
     *
     * @param entity    equipment owner; null returns an empty list
     * @param predicate filter evaluated even for empty slots
     * @return a new list in head, chest, legs, feet, main-hand, offhand order
     */
    public static List<SlotInformation> getSlotInfoForEquipment(EntityLivingBase entity, Predicate<ItemStack> predicate) {
        final List<SlotInformation> list = new ArrayList<>();
        list.addAll(getSlotInfoForArmor(entity, predicate));
        list.addAll(getSlotInfoForHeldEquipment(entity, predicate));
        return list;
    }

    /**
     * Collects matching armor locations; hands are excluded.
     *
     * @param entity    armor owner; null returns an empty list
     * @param predicate filter evaluated even for empty slots
     * @return a new list in head, chest, legs, feet order
     */
    public static List<SlotInformation> getSlotInfoForArmor(EntityLivingBase entity, Predicate<ItemStack> predicate) {
        final List<SlotInformation> list = new ArrayList<>();
        if (entity == null) {
            return list;
        }
        final ItemStack head = entity.getItemStackFromSlot(EntityEquipmentSlot.HEAD);
        if (predicate.test(head)) {
            final SlotInformation info = getSlotInfo(head, ItemHandlerType.HEAD.getName(), EntityEquipmentSlot.HEAD.getSlotIndex());
            list.add(info);
        }
        final ItemStack chest = entity.getItemStackFromSlot(EntityEquipmentSlot.CHEST);
        if (predicate.test(chest)) {
            final SlotInformation info = getSlotInfo(chest, ItemHandlerType.CHEST.getName(), EntityEquipmentSlot.CHEST.getSlotIndex());
            list.add(info);
        }
        final ItemStack legs = entity.getItemStackFromSlot(EntityEquipmentSlot.LEGS);
        if (predicate.test(legs)) {
            final SlotInformation info = getSlotInfo(legs, ItemHandlerType.LEGS.getName(), EntityEquipmentSlot.LEGS.getSlotIndex());
            list.add(info);
        }
        final ItemStack feet = entity.getItemStackFromSlot(EntityEquipmentSlot.FEET);
        if (predicate.test(feet)) {
            final SlotInformation info = getSlotInfo(feet, ItemHandlerType.FEET.getName(), EntityEquipmentSlot.FEET.getSlotIndex());
            list.add(info);
        }
        return list;
    }

    /**
     * Collects matching hand locations.
     *
     * @param entity    equipment owner; null returns an empty list
     * @param predicate filter evaluated even for empty slots
     * @return a new list in main-hand, offhand order
     */
    public static List<SlotInformation> getSlotInfoForHeldEquipment(EntityLivingBase entity, Predicate<ItemStack> predicate) {
        final List<SlotInformation> list = new ArrayList<>();
        if (entity == null) {
            return list;
        }
        final ItemStack mainHand = entity.getItemStackFromSlot(EntityEquipmentSlot.MAINHAND);
        if (predicate.test(mainHand)) {
            final SlotInformation info = getSlotInfo(mainHand, ItemHandlerType.MAINHAND.getName(), EntityEquipmentSlot.MAINHAND.getSlotIndex());
            list.add(info);
        }
        final ItemStack offHand = entity.getItemStackFromSlot(EntityEquipmentSlot.OFFHAND);
        if (predicate.test(offHand)) {
            final SlotInformation info = getSlotInfo(offHand, ItemHandlerType.OFFHAND.getName(), EntityEquipmentSlot.OFFHAND.getSlotIndex());
            list.add(info);
        }
        return list;
    }

    /**
     * Finds matching slots in either the player's hotbar or the rest of the inventory, in slot order.
     *
     * @param entity    player to search; non-players return an empty list
     * @param predicate filter evaluated even for empty slots
     * @param onHotbar  true searches only the hotbar. False searches the other slots, including armor and offhand
     * @return a new list of matching locations
     */
    public static List<SlotInformation> getSlotInfoForItems(EntityLivingBase entity, Predicate<ItemStack> predicate, boolean onHotbar) {
        final List<SlotInformation> list = new ArrayList<>();
        if (entity instanceof EntityPlayer) {
            final InventoryPlayer inventory = ((EntityPlayer) entity).inventory;
            for (int i = 0; i < inventory.getSizeInventory(); i++) {
                final ItemStack stack = inventory.getStackInSlot(i);
                final boolean isHotBar = InventoryPlayer.isHotbar(i);
                final boolean flag = onHotbar == isHotBar;
                if (predicate.test(stack) && flag) {
                    final String type = isHotBar ? ItemHandlerType.HOTBAR.getName() : ItemHandlerType.INVENTORY.getName();
                    final SlotInformation info = getSlotInfo(stack, type, i);
                    list.add(info);
                }
            }
        }
        return list;
    }


    /**
     * Reads the helmet slot without filtering.
     *
     * @param entity equipment owner
     * @return the helmet stack, possibly EMPTY
     */
    public static ItemStack getHead(EntityLivingBase entity) {
        return getHead(entity, null);
    }

    /**
     * Reads the helmet slot, optionally filtering its nonempty stack.
     *
     * @param entity    equipment owner
     * @param predicate filter, or null for no filtering; empty stacks are not tested
     * @return the helmet stack, or EMPTY if absent or rejected
     */
    public static ItemStack getHead(EntityLivingBase entity, @Nullable Predicate<ItemStack> predicate) {
        final ItemStack item = entity.getItemStackFromSlot(EntityEquipmentSlot.HEAD);
        if (predicate != null && !item.isEmpty() && !predicate.test(item)) {
            return ItemStack.EMPTY;
        }
        return item;
    }

    /**
     * Reads the chest armor slot without filtering.
     *
     * @param entity equipment owner
     * @return the chest stack, possibly EMPTY
     */
    public static ItemStack getChest(EntityLivingBase entity) {
        return getChest(entity, null);
    }

    /**
     * Reads the chest armor slot, optionally filtering its nonempty stack.
     *
     * @param entity    equipment owner
     * @param predicate filter, or null for no filtering; empty stacks are not tested
     * @return the chest stack, or EMPTY if absent or rejected
     */
    public static ItemStack getChest(EntityLivingBase entity, @Nullable Predicate<ItemStack> predicate) {
        final ItemStack item = entity.getItemStackFromSlot(EntityEquipmentSlot.CHEST);
        if (predicate != null && !item.isEmpty() && !predicate.test(item)) {
            return ItemStack.EMPTY;
        }
        return item;
    }

    /**
     * Reads the leggings slot without filtering.
     *
     * @param entity equipment owner
     * @return the leggings stack, possibly EMPTY
     */
    public static ItemStack getLegs(EntityLivingBase entity) {
        return getLegs(entity, null);
    }

    /**
     * Reads the leggings slot, optionally filtering its nonempty stack.
     *
     * @param entity    equipment owner
     * @param predicate filter, or null for no filtering; empty stacks are not tested
     * @return the leggings stack, or EMPTY if absent or rejected
     */
    public static ItemStack getLegs(EntityLivingBase entity, @Nullable Predicate<ItemStack> predicate) {
        final ItemStack item = entity.getItemStackFromSlot(EntityEquipmentSlot.LEGS);
        if (predicate != null && !item.isEmpty() && !predicate.test(item)) {
            return ItemStack.EMPTY;
        }
        return item;
    }

    /**
     * Reads the boots slot without filtering.
     *
     * @param entity equipment owner
     * @return the boots stack, possibly EMPTY
     */
    public static ItemStack getFeet(EntityLivingBase entity) {
        return getFeet(entity, null);
    }

    /**
     * Reads the boots slot, optionally filtering its nonempty stack.
     *
     * @param entity    equipment owner
     * @param predicate filter, or null for no filtering; empty stacks are not tested
     * @return the boots stack, or EMPTY if absent or rejected
     */
    public static ItemStack getFeet(EntityLivingBase entity, @Nullable Predicate<ItemStack> predicate) {
        final ItemStack item = entity.getItemStackFromSlot(EntityEquipmentSlot.FEET);
        if (predicate != null && !item.isEmpty() && !predicate.test(item)) {
            return ItemStack.EMPTY;
        }
        return item;
    }

    /**
     * Checks worn accessory slots for an item registry ID.
     *
     * @param entity accessory owner
     * @param item   registered item to find; null returns false
     * @return whether a matching nonempty accessory is found
     */
    public static boolean AccessoryCheck(EntityLivingBase entity, Item item) {
        if (item == null) {
            return false;
        }
        return AccessoryCheck(entity, stack -> !stack.isEmpty() && stack.getItem()
                .getRegistryName()
                .toString()
                .contentEquals(item.getRegistryName().toString()));
    }

    /**
     * Checks T&amp;B then Baubles for a matching accessory.
     *
     * @param entity    accessory owner
     * @param predicate filter for the wanted item. Return false for empty stacks when searching for an item
     * @return whether a matching accessory is found
     */
    public static boolean AccessoryCheck(EntityLivingBase entity, Predicate<ItemStack> predicate) {
        if (!getTrinketStack(entity, predicate).isEmpty()) {
            return true;
        } else {
            return !BaublesHelper.getBaubleStack(entity, predicate).isEmpty();
        }
    }

    /**
     * Checks whether any supplied item is worn as an accessory.
     *
     * @param entity accessory owner
     * @param items  registered items to check; null entries are ignored
     * @return true for any match, not only when every item is present
     */
    public static boolean AccessoryCheck(EntityLivingBase entity, Item... items) {
        for (final Item item : items) {
            if (AccessoryCheck(entity, item)) {
                return true;
            }
        }
        return false;
    }

    /**
     * List form of {@link #AccessoryCheck(EntityLivingBase, Item...)}.
     *
     * @param entity accessory owner
     * @param items  registered items to check; null entries are ignored
     * @return true if any listed item is worn as an accessory
     */
    public static boolean AccessoryCheck(EntityLivingBase entity, List<Item> items) {
        for (final Item item : items) {
            if (AccessoryCheck(entity, item)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Finds an accessory by item registry ID, preferring T&amp;B over Baubles.
     *
     * @param entity accessory owner
     * @param item   registered item to find; null returns EMPTY
     * @return the first matching stack, or EMPTY
     */
    public static ItemStack getAccessory(EntityLivingBase entity, Item item) {
        if (item == null) {
            return ItemStack.EMPTY;
        }
        return getAccessory(entity, stack -> !stack.isEmpty() && (stack.getItem()
                .getRegistryName()
                .toString()
                .contentEquals(item.getRegistryName().toString())));
    }

    /**
     * Searches T&amp;B first, falling back to Baubles if the result is empty.
     *
     * @param entity    accessory owner
     * @param predicate filter for the wanted item. Return false for empty stacks when searching for an item
     * @return the first matching stack, or EMPTY
     */
    public static ItemStack getAccessory(EntityLivingBase entity, Predicate<ItemStack> predicate) {
        final ItemStack stack1 = getTrinketStack(entity, predicate);
        return stack1.isEmpty() ? BaublesHelper.getBaubleStack(entity, predicate) : stack1;
    }

    /**
     * Visits nonempty T&amp;B slots followed by nonempty Baubles slots.
     * This checks T&amp;B slots even when the T&amp;B GUI is disabled, unlike forEachAccessory.
     *
     * @param entity   accessory owner
     * @param consumer action receiving each stack; null performs no action
     * @see #forEachAccessory(EntityLivingBase, BiConsumer)
     */
    public static void applyToAccessories(EntityLivingBase entity, Consumer<ItemStack> consumer) {
        applyToTrinkets(entity, consumer);
        BaublesHelper.applyToBaubles(entity, consumer);
    }

    /**
     * Runs a callback for each worn item that implements {@link IAccessoryInterface}.
     * Checks nonempty Baubles slots first, then nonempty T&amp;B slots.
     * T&amp;B slots are only checked if Baubles is absent or the T&amp;B GUI is enabled in server settings.
     *
     * @param entity   accessory wearer
     * @param consumer callback receiving the stack and its item's accessory interface
     * @see #applyToAccessories(EntityLivingBase, Consumer)
     */
    public static void forEachAccessory(EntityLivingBase entity, BiConsumer<ItemStack, IAccessoryInterface> consumer) {
        if (Trinkets.MOD_COMPAT.Baubles) {
            BaublesHelper.applyToBaubles(entity, stack -> {
                if (stack.getItem() instanceof IAccessoryInterface) {
                    consumer.accept(stack, (IAccessoryInterface) stack.getItem());
                }
            });
        }
        if (!Trinkets.MOD_COMPAT.Baubles || TrinketsConfig.SERVER.GUI.ENABLED) {
            applyToTrinkets(entity, stack -> {
                if (stack.getItem() instanceof IAccessoryInterface) {
                    consumer.accept(stack, (IAccessoryInterface) stack.getItem());
                }
            });
        }
    }

    /**
     * Counts matching occupied slots across T&amp;B and Baubles, not total item quantities.
     *
     * @param entity    accessory owner
     * @param predicate filter tested only on nonempty stacks
     * @return the number of matching occupied accessory slots
     */
    public static int countAccessories(EntityLivingBase entity, Predicate<ItemStack> predicate) {
        int amount = 0;
        amount += countTrinkets(entity, predicate);
        amount += BaublesHelper.countBaubles(entity, predicate);
        return amount;
    }


    /**
     * Checks only the T&amp;B container, not Baubles or equipment.
     *
     * @param entity container owner
     * @param item   registered item to find; null returns false
     * @return whether a matching nonempty trinket is found
     */
    public static boolean TrinketCheck(EntityLivingBase entity, Item item) {
        return !getTrinketStack(entity, item).isEmpty();
    }

    /**
     * Finds an item by registry ID in the T&amp;B container only.
     *
     * @param entity container owner
     * @param item   registered item to find; null returns EMPTY
     * @return the first matching stack, or EMPTY
     */
    public static ItemStack getTrinketStack(EntityLivingBase entity, Item item) {
        if (item == null) {
            return ItemStack.EMPTY;
        }
        return getTrinketStack(entity, stack -> !stack.isEmpty() && (stack.getItem()
                .getRegistryName()
                .toString()
                .contentEquals(item.getRegistryName().toString())));
    }

    /**
     * Searches nonempty T&amp;B slots in ascending index order.
     *
     * @param entity    container owner
     * @param predicate filter tested only on nonempty stacks
     * @return the first matching stack, or EMPTY when absent or the handler is unavailable
     */
    public static ItemStack getTrinketStack(EntityLivingBase entity, Predicate<ItemStack> predicate) {
        final ITrinketContainerHandler Trinket = getTrinketHandler(entity);
        if (Trinket != null) {
            for (int i = 0; i < Trinket.getSlots(); i++) {
                if (!Trinket.getStackInSlot(i).isEmpty()) {
                    final ItemStack stack = Trinket.getStackInSlot(i);
                    if (predicate.test(stack)) {
                        return stack;
                    }
                }
            }
        }
        return ItemStack.EMPTY;
    }

    /**
     * Visits nonempty T&amp;B slots in ascending index order.
     *
     * @param entity   container owner
     * @param consumer action receiving each stack; null performs no action
     */
    public static void applyToTrinkets(EntityLivingBase entity, Consumer<ItemStack> consumer) {
        getTrinketHandler(entity, Trinket -> {
            for (int i = 0; i < Trinket.getSlots(); i++) {
                if (!Trinket.getStackInSlot(i).isEmpty()) {
                    final ItemStack stack = Trinket.getStackInSlot(i);
                    if (consumer != null) {
                        consumer.accept(stack);
                    }
                }
            }
        });
    }

    /**
     * Counts matching occupied T&amp;B slots, not item quantities or Baubles slots.
     *
     * @param entity    container owner
     * @param predicate filter tested only on nonempty stacks
     * @return matching slot count, or zero when the handler is unavailable
     */
    public static int countTrinkets(EntityLivingBase entity, Predicate<ItemStack> predicate) {
        int ret = 0;
        final ITrinketContainerHandler Trinket = getTrinketHandler(entity);
        if (Trinket != null) {
            for (int i = 0; i < Trinket.getSlots(); i++) {
                if (!Trinket.getStackInSlot(i).isEmpty()) {
                    final ItemStack stack = Trinket.getStackInSlot(i);
                    if (predicate.test(stack)) {
                        ret++;
                    }
                }
            }
        }
        return ret;
    }

    /**
     * Locates the first matching nonempty T&amp;B slot.
     *
     * @param entity    container owner
     * @param predicate stack filter
     * @return the matching stack and its slot information, or null when no match is found
     */
    @Nullable
    public static SlotInformation getTrinketSlotInformation(EntityLivingBase entity, Predicate<ItemStack> predicate) {
        final ITrinketContainerHandler Trinket = getTrinketHandler(entity);
        if (Trinket != null) {
            for (int i = 0; i < Trinket.getSlots(); i++) {
                if (!Trinket.getStackInSlot(i).isEmpty()) {
                    final ItemStack stack = Trinket.getStackInSlot(i);
                    if (predicate.test(stack)) {
                        return getSlotInfo(stack, ItemHandlerType.TRINKETS.getName(), i);
                    }
                }
            }
        }
        return null;
    }

    /**
     * Collects matching nonempty T&amp;B slots in ascending index order.
     *
     * @param entity    container owner
     * @param predicate stack filter
     * @return a new location list, empty when no match is found or the handler is unavailable
     */
    public static List<SlotInformation> getSlotInfoForTrinkets(EntityLivingBase entity, Predicate<ItemStack> predicate) {
        final List<SlotInformation> list = new ArrayList<>();
        final ITrinketContainerHandler Trinket = getTrinketHandler(entity);
        if (Trinket != null) {
            for (int i = 0; i < Trinket.getSlots(); i++) {
                if (!Trinket.getStackInSlot(i).isEmpty()) {
                    final ItemStack stack = Trinket.getStackInSlot(i);
                    if (predicate.test(stack)) {
                        final SlotInformation info = getSlotInfo(stack, ItemHandlerType.TRINKETS.getName(), i);
                        list.add(info);
                    }
                }
            }
        }
        return list;
    }


    /**
     * Gets an accessory using the older numeric container IDs.
     * These IDs differ from {@link ItemHandlerType#getId()}. Use
     * {@link #getStackFromHandler(EntityLivingBase, TrinketHelper.SlotInformation.ItemHandlerType, int)}
     * to choose the container by its enum value instead. Reading a T&amp;B slot requires an available
     * container handler and a valid slot index.
     *
     * @param player  inventory owner; non-players return EMPTY
     * @param slot    zero-based slot; negative indices return EMPTY
     * @param handler 1 for T&amp;B, 2 for Baubles; all other values return EMPTY
     * @return the stack, or EMPTY for an unsupported location or empty slot
     */
    public static ItemStack getItemStackFromSlot(EntityLivingBase player, int slot, int handler) {
        if ((player instanceof EntityPlayer) && (slot >= 0)) {
            if (handler == 1) {
                final ITrinketContainerHandler Trinket = getTrinketHandler(player);
                if (!Trinket.getStackInSlot(slot).isEmpty()) {
                    return Trinket.getStackInSlot(slot);
                }
            } else if (handler == 2) {
                return BaublesHelper.getBaubleInSlot(player, slot);
            }
        }
        return ItemStack.EMPTY;
    }

    /**
     * Gets the stack's NBT compound, creating and attaching one if the stack has none.
     * Changes to the returned compound change the stack's NBT.
     *
     * @param stack stack whose tag should be read or created
     * @return the existing or newly attached root compound
     */
    public static NBTTagCompound getTagCompoundSafe(ItemStack stack) {
        NBTTagCompound tagCompound = stack.getTagCompound();
        if (tagCompound == null) {
            tagCompound = new NBTTagCompound();
            stack.setTagCompound(tagCompound);
        }
        return tagCompound;
    }

    /**
     * Checks whether the entity has any of the supplied abilities.
     *
     * @param entity    ability owner
     * @param abilities ability definitions; null entries do not match
     * @return true for any match, not only when every supplied ability is present
     */
    public static boolean entityHasAbility(EntityLivingBase entity, IAbilityInterface... abilities) {
        for (IAbilityInterface ability : abilities) {
            if (entityHasAbility(entity, ability)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Checks whether the entity has an ability with the given registry ID.
     * This does not check whether the ability can currently be used.
     *
     * @param entity  ability owner
     * @param ability definition with a registry ID; null returns false
     * @return whether the handler contains that ID, or false without the race capability
     */
    public static boolean entityHasAbility(EntityLivingBase entity, IAbilityInterface ability) {
        if (ability == null) {
            return false;
        }
        return entityHasAbility(entity, ability.getRegistryName().toString());
    }

    /**
     * Checks whether any supplied ability registry ID is present.
     *
     * @param entity    ability owner
     * @param abilities registry ID strings to test
     * @return true if any supplied ID is found
     */
    public static boolean entityHasAbility(EntityLivingBase entity, String... abilities) {
        for (String ability : abilities) {
            if (entityHasAbility(entity, ability)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Checks whether the entity has an ability with this registry ID.
     * This does not check cooldowns or the requirements for using the ability.
     *
     * @param entity  ability owner; null returns false
     * @param ability registry ID of the ability to check
     * @return whether the ability is present. Returns false if the capability is missing or the query fails
     */
    public static boolean entityHasAbility(EntityLivingBase entity, String ability) {
        return Capabilities.getEntityProperties(entity, false, (prop, rtn) -> prop.getAbilityHandler()
                .getAbility(ability) != null);
    }

    /**
     * Checks the current race against any supplied definition.
     *
     * @param entity race owner
     * @param races  race definitions to test
     * @return true if any race matches. Primary elements and the items or effects granting the races are ignored
     */
    public static boolean isEntityRace(final EntityLivingBase entity, final EntityRace... races) {
        for (EntityRace race : races) {
            if (isEntityRace(entity, race)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Checks the entity's current race. Its primary element and the item or effect granting the race are ignored.
     *
     * @param entity race owner; null returns false
     * @param race   race definition to compare
     * @return whether the current race matches. Returns false if the capability is missing or the query fails
     */
    public static boolean isEntityRace(final EntityLivingBase entity, final EntityRace race) {
        return Capabilities.getEntityProperties(entity, false, (prop, rtn) -> prop.getCurrentRaceCache()
                .compareRace(race));
    }

    /**
     * Checks whether Minecraft considers the entity a boss, also recognizing Withers and Ender Dragons.
     * Real players always return false. FakePlayer instances still go through the boss check.
     *
     * @param entity entity to inspect; null returns false
     * @return whether the entity is recognized as a boss; caught inspection exceptions return false
     */
    public static boolean isEntityBoss(Entity entity) {
        if (entity == null || (entity instanceof EntityPlayer && !(entity instanceof FakePlayer))) {
            return false;
        }
        try {
            return entity instanceof EntityLivingBase && !entity.isNonBoss() || entity instanceof EntityWither || entity instanceof EntityDragon;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}
