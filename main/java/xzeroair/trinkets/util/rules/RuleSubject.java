package xzeroair.trinkets.util.rules;

import com.google.gson.JsonPrimitive;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ResourceLocation;

import java.util.List;

/** Supplies item, block and nonliving-entity values for rule conditions. */
public class RuleSubject implements RuleJson.EntityInput {

    protected Entity entity;
    protected String type, slot;

    public RuleSubject(Entity entity, String type, String slot) {
        this.entity = entity;
        this.type = type;
        this.slot = slot;
    }

    public static Entity entity(EntityLivingBase receiver, DamageSource source, String role) {
        return role.equals("receiver") ? receiver : source == null ? null : role.equals("attacker") ? source.getTrueSource() : source.getImmediateSource();
    }

    public static RuleJson.EntityInput resolve(EntityLivingBase receiver, DamageSource source, String subject) {
        String[] parts = subject.split(":");
        String[] selected = parts[1].split("\\.");
        Entity entity = entity(receiver, source, selected[0]);
        if (entity == null) {
            return null;
        }
        if (parts[0].equals("entity") && entity instanceof EntityLivingBase) {
            return new RuleEntity((EntityLivingBase) entity);
        }
        if (parts[0].equals("item") && !(entity instanceof EntityLivingBase)) {
            return null;
        }
        return new RuleSubject(entity, parts[0], selected.length == 2 ? selected[1] : null);
    }

    protected ItemStack stack() {
        for (EntityEquipmentSlot slot : EntityEquipmentSlot.values()) {
            if (slot.getName().equals(this.slot)) {
                return ((EntityLivingBase) this.entity).getItemStackFromSlot(slot);
            }
        }
        throw new IllegalStateException("Unprepared item slot: " + this.slot);
    }

    public double number(String input, String name, boolean percent) {
        if (!this.type.equals("item")) {
            return Double.NaN;
        }
        ItemStack stack = this.stack();
        if (input.equals("count")) {
            return stack.getCount();
        }
        return input.equals("metadata") && !stack.isEmpty() ? stack.getMetadata() : Double.NaN;
    }

    public Boolean test(String input, String name) {
        if (!input.equals("id")) {
            return null;
        }
        if (this.type.equals("item")) {
            Item item = Item.getByNameOrId(name);
            if (item == null) {
                return null;
            }
            return !this.stack().isEmpty() && this.stack().getItem() == item;
        }
        ResourceLocation id;
        if (this.type.equals("block")) {
            if (this.entity.world == null || !this.entity.world.isBlockLoaded(this.entity.getPosition())) {
                return null;
            }
            id = this.entity.world.getBlockState(this.entity.getPosition()).getBlock().getRegistryName();
        } else {
            id = EntityList.getKey(this.entity);
        }
        return id == null ? null : name.equals(id.toString());
    }

    public Boolean nbt(List<Object> path, boolean exists, JsonPrimitive value) {
        NBTTagCompound root;
        if (this.type.equals("item")) {
            root = this.stack().getTagCompound();
        } else if (this.type.equals("block")) {
            if (this.entity.world == null || !this.entity.world.isBlockLoaded(this.entity.getPosition())) {
                return null;
            }
            TileEntity tile = this.entity.world.getTileEntity(this.entity.getPosition());
            if (tile == null) {
                return null;
            }
            root = tile.writeToNBT(new NBTTagCompound());
        } else {
            root = this.entity.writeToNBT(new NBTTagCompound());
        }
        return RuleNbt.matches(root, path, exists, value);
    }
}
