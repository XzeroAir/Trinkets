package xzeroair.trinkets.util.rules;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;

/** Worn armor only. Inventory, hands and accessory containers are deliberately excluded. */
public class RuleEquipment {

    public static boolean available(RuleActions.Node action, EntityLivingBase target) {
        for (EntityEquipmentSlot slot : EntityEquipmentSlot.values()) {
            if (slot.getSlotType() != EntityEquipmentSlot.Type.ARMOR || !action.slot.equals("all") && !action.slot.equals(slot.getName())) {
                continue;
            }
            ItemStack stack = target.getItemStackFromSlot(slot);
            if (!stack.isEmpty() && stack.isItemStackDamageable() && (!action.type.equals("repairEquipment") || stack.isItemDamaged())) {
                return true;
            }
        }
        return false;
    }

    public static boolean execute(RuleActions.Node action, EntityLivingBase target) {
        boolean changed = false;
        for (EntityEquipmentSlot slot : EntityEquipmentSlot.values()) {
            if (slot.getSlotType() != EntityEquipmentSlot.Type.ARMOR || !action.slot.equals("all") && !action.slot.equals(slot.getName())) {
                continue;
            }
            ItemStack stack = target.getItemStackFromSlot(slot);
            if (stack.isEmpty() || !stack.isItemStackDamageable()) {
                continue;
            }
            int damage = stack.getItemDamage(), count = stack.getCount();
            if (action.type.equals("repairEquipment")) {
                stack.setItemDamage(Math.max(0, damage - action.count));
            } else {
                int amount = (int) Math.min(action.count, Math.max(1L, (long) stack.getMaxDamage() - damage + 1L));
                stack.damageItem(amount, target);
            }
            changed |= stack.getItemDamage() != damage || stack.getCount() != count;
        }
        return changed;
    }
}
