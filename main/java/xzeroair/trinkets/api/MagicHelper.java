package xzeroair.trinkets.api;

import net.minecraft.entity.Entity;
import xzeroair.trinkets.capabilities.Capabilities;
import xzeroair.trinkets.capabilities.magic.MagicStats;

/**
 * Restores or spends an entity's mana through its {@link MagicStats} capability.
 * Call these methods on the server. They cannot directly change the client's mana.
 * Refill methods do nothing if the entity has no mana capability.
 * See {@link #spendMana(Entity, float)} for how spending handles a missing capability.
 *
 * @see MagicStats
 */
public class MagicHelper {

    /**
     * Restores mana to the entity's current maximum.
     *
     * @param entity entity whose mana to change, or null to do nothing
     */
    public static void refillMana(Entity entity) {
        Capabilities.getMagicStats(entity, MagicStats::refillMana);
    }

    /**
     * Adds mana without exceeding the entity's maximum.
     * Negative amounts remove mana, but cannot reduce it below zero.
     *
     * @param entity entity whose mana to change, or null to do nothing
     * @param amount amount to add, expressed as a finite number
     */
    public static void refillMana(Entity entity, float amount) {
        Capabilities.getMagicStats(entity, magic -> magic.addMana(amount));
    }

    /**
     * Restores mana based on the entity's maximum mana.
     * For example, {@code 0.25F} adds 25 percent of maximum mana, regardless of how much is missing.
     * Mana stays between zero and the entity's maximum.
     *
     * @param entity  entity whose mana to change, or null to do nothing
     * @param percent fraction of maximum mana to add, expressed as a finite number
     */
    public static void refillManaByPercentage(Entity entity, float percent) {
        Capabilities.getMagicStats(entity, magic -> magic.addMana(magic.getMaxMana() * percent));
    }

    /**
     * Tries to spend mana, applying the entity's affinity to the cost.
     * Pass the original cost. This method applies affinity scaling for you.
     * No mana is deducted for Creative players or when the mana system is disabled.
     * When mana is deducted, regeneration is delayed.
     * <p>
     * Returns {@code true} if the entity is null, its mana capability is missing, or the
     * capability callback fails. A true result does not necessarily mean that mana was deducted.
     *
     * @param entity entity paying the cost
     * @param cost   cost before affinity scaling. MagicStats rejects NaN and infinite values
     * @return true if the cost is accepted or no result could be obtained from the capability, otherwise false
     *
     * @see MagicStats#spendMana(float)
     */
    public static boolean spendMana(Entity entity, float cost) {
        return Capabilities.getMagicStats(entity, true, (magic, rtn) -> magic.spendMana(cost));
    }

}
