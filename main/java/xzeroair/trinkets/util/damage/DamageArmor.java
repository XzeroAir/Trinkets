package xzeroair.trinkets.util.damage;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.util.CombatRules;
import net.minecraft.util.DamageSource;

/** Estimates damage after vanilla armor and toughness, excluding custom armor damage callbacks. */
public class DamageArmor {

    public static boolean bypassesProtection(DamageSource source) {
        return source.isDamageAbsolute() || source.canHarmInCreative();
    }

    public static double estimate(EntityLivingBase entity, DamageSource source, double incoming) {
        if (incoming <= 0D || source.isUnblockable()) {
            return incoming;
        }
        float amount = (float) Math.min(Float.MAX_VALUE, incoming);
        return CombatRules.getDamageAfterAbsorb(amount, entity.getTotalArmorValue(), (float) entity.getEntityAttribute(SharedMonsterAttributes.ARMOR_TOUGHNESS)
                .getAttributeValue());
    }
}
