package xzeroair.trinkets.util.rules;

import com.google.gson.JsonPrimitive;
import net.minecraft.nbt.*;

import java.util.List;

/** Reads existing NBT tags by path without creating missing tags. */
public class RuleNbt {

    public static NBTBase get(NBTBase root, List<Object> path) {
        NBTBase tag = root;
        for (Object part : path) {
            if (part instanceof String && tag instanceof NBTTagCompound) {
                tag = ((NBTTagCompound) tag).getTag((String) part);
            } else if (part instanceof Integer && tag instanceof NBTTagList) {
                int index = (Integer) part;
                NBTTagList list = (NBTTagList) tag;
                tag = index < list.tagCount() ? list.get(index) : null;
            } else {
                return null;
            }
            if (tag == null) {
                return null;
            }
        }
        return tag;
    }

    public static boolean matches(NBTBase root, List<Object> path, boolean exists, JsonPrimitive value) {
        NBTBase tag = get(root, path);
        if (!exists) {
            return tag == null;
        }
        if (tag == null) {
            return false;
        }
        if (value == null) {
            return true;
        }
        if (value.isString()) {
            return tag instanceof NBTTagString && value.getAsString().equals(((NBTTagString) tag).getString());
        }
        if (!(tag instanceof NBTPrimitive)) {
            return false;
        }
        NBTPrimitive number = (NBTPrimitive) tag;
        if (value.isBoolean()) {
            return tag.getId() == 1 && number.getByte() == (value.getAsBoolean() ? 1 : 0);
        }
        return Double.isFinite(number.getDouble()) && number.getDouble() == value.getAsDouble();
    }
}
