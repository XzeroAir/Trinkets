package xzeroair.trinkets.mixin;

import net.minecraft.entity.passive.EntityWolf;
import org.spongepowered.asm.mixin.Mixin;
import xzeroair.trinkets.compatibility.wolfarmor.IStoredWolfArmor;

@Mixin(EntityWolf.class)
public abstract class WolfArmorEntityMixin implements IStoredWolfArmor {
    // Wolf Armor supplies these public armor/chest getters.
}
