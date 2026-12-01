package xzeroair.trinkets.items.potions;

import xzeroair.trinkets.items.base.BasePotion;

/** Mana behavior is applied by the entity's MagicStats update, not potion tick order. */
public class ManaPotion extends BasePotion {

    public ManaPotion(String name, int duration, int color, boolean isBadEffect) {
        super(name, color, duration, isBadEffect);
    }

    @Override
    public boolean isInstant() {
        return false;
    }

    @Override
    public boolean isReady(int duration, int amplifier) {
        return false;
    }
}
