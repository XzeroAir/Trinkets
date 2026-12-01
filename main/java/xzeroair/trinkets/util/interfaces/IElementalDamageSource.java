package xzeroair.trinkets.util.interfaces;

/**
 * Identifies a damage source's elements so Trinkets damage rules can check them.
 * A source can have more than one element. These methods only identify the elements.
 * They do not set damage amounts or decide whether an entity resists the damage.
 * The fire method uses the same signature as vanilla DamageSource's fire check.
 *
 * @see xzeroair.trinkets.init.TrinketsDamageSource
 * @see xzeroair.trinkets.init.TrinketsIndirectDamageSource
 */
public interface IElementalDamageSource {

    /** @return whether this source carries the fire flag */
    boolean isFireDamage();

    /** @return whether this source carries the poison flag */
    boolean isPoisonDamage();

    /** @return whether this source carries the air flag */
    boolean isAirDamage();

    /** @return whether this source carries the dark flag */
    boolean isDarkDamage();

    /** @return whether this source carries the earth flag */
    boolean isEarthDamage();

    /** @return whether this source carries the ice flag */
    boolean isIceDamage();

    /** @return whether this source carries the light flag */
    boolean isLightDamage();

    /** @return whether this source carries the lightning flag */
    boolean isLightningDamage();

    /** @return whether this source carries the void flag */
    boolean isVoidDamage();

    /** @return whether this source carries the water flag */
    boolean isWaterDamage();

    /** @return whether this source carries the wood flag */
    boolean isWoodDamage();
}
