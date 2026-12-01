package xzeroair.trinkets.traits.abilities.interfaces;

import net.minecraft.util.DamageSource;
import xzeroair.trinkets.util.damage.DamageRulePool.HealingBasis;
import xzeroair.trinkets.util.damage.DamageRulePool.ProtectionMode;

/** Supplies configured protection to the shared Attack handler. */
public interface IElementalImmunityAbility {

    ProtectionMode getProtectionMode();

    double getProtectionAmount();

    default HealingBasis getOverhealBasis() {
        return HealingBasis.ARMOR;
    }

    /** Returns the category for unconditional numeric resistance, or null for source-specific protection. */
    default String getResistanceCategory() {
        return null;
    }

    /** Whether this protection is supplied by a maintained Fire Resistance potion instead of an extra bonus. */
    default boolean grantsFireResistancePotion() {
        return false;
    }

    /** Checks whether the source qualifies, without changing ability state. */
    boolean grantsResistance(DamageSource source);
}
