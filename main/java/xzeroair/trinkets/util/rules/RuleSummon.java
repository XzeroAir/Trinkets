package xzeroair.trinkets.util.rules;

import xzeroair.trinkets.util.helpers.EntityHelper;

import com.google.gson.JsonPrimitive;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.nbt.JsonToNBT;
import net.minecraft.nbt.NBTException;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.chunk.storage.AnvilChunkLoader;

/** Spawns entities from prepared NBT using vanilla passenger loading and spawn checks. */
public class RuleSummon {

    public static void prepare(RuleActions.Node action) {
        try {
            NBTTagCompound template = JsonToNBT.getTagFromJson(action.nbt);
            validate(template);
            action.prepared = template;
        } catch (NBTException e) {
            throw new IllegalArgumentException("Invalid summon.nbt: " + e.getMessage(), e);
        }
    }

    protected static void validate(NBTTagCompound tag) {
        if (!tag.hasKey("id", 8)) {
            throw new IllegalArgumentException("summon.nbt requires its entity id");
        }
        String id = RuleJson.registry(new JsonPrimitive(tag.getString("id")), "summon.nbt.id");
        if (!EntityList.isRegistered(new ResourceLocation(id))) {
            throw new IllegalArgumentException("Unknown summon entity: " + id);
        }
        if (tag.hasKey("Pos")) {
            NBTTagList position = tag.getTagList("Pos", 6);
            if (position.tagCount() != 3) {
                throw new IllegalArgumentException("Explicit summon Pos requires three native double tags");
            }
            for (int i = 0; i < 3; i++)
                if (!Double.isFinite(position.getDoubleAt(i))) {
                    throw new IllegalArgumentException("summon Pos must be finite");
                }
        }
        if (tag.hasKey("Passengers")) {
            if (!tag.hasKey("Passengers", 9)) {
                throw new IllegalArgumentException("Passengers requires a native list");
            }
            NBTTagList passengers = tag.getTagList("Passengers", 10);
            if (passengers.tagCount() != ((NBTTagList) tag.getTag("Passengers")).tagCount()) {
                throw new IllegalArgumentException("Passengers requires entity compounds");
            }
            for (int i = 0; i < passengers.tagCount(); i++) validate(passengers.getCompoundTagAt(i));
        }
    }

    protected static void fresh(NBTTagCompound tag) {
        tag.removeTag("UUIDMost");
        tag.removeTag("UUIDLeast");
        tag.removeTag("UUID");
        NBTTagList passengers = tag.getTagList("Passengers", 10);
        for (int i = 0; i < passengers.tagCount(); i++) fresh(passengers.getCompoundTagAt(i));
    }

    public static boolean execute(RuleActions.Node action, EntityLivingBase target, DamageSource source) {
        if (!(action.prepared instanceof NBTTagCompound) || !EntityHelper.isServerWorld(target) || !target.isEntityAlive()) {
            return false;
        }
        NBTTagCompound tag = ((NBTTagCompound) action.prepared).copy();
        fresh(tag);
        // Vanilla returns null if the root entity is rejected and handles passenger failures itself.
        if (tag.hasKey("Pos")) {
            return AnvilChunkLoader.readWorldEntity(tag, target.world, true) != null;
        }
        Entity anchor = action.placement.equals("attacker") ? source == null ? null : source.getTrueSource() : target;
        if (anchor == null || !anchor.isEntityAlive() || anchor.world != target.world) {
            return false;
        }
        double x = anchor.posX, z = anchor.posZ;
        if (action.placement.equals("random")) {
            double angle = target.getRNG().nextDouble() * Math.PI * 2D;
            double distance = Math.sqrt(target.getRNG().nextDouble()) * 8D;
            x += Math.cos(angle) * distance;
            z += Math.sin(angle) * distance;
        }
        return AnvilChunkLoader.readWorldEntityPos(tag, target.world, x, anchor.posY, z, true) != null;
    }
}
