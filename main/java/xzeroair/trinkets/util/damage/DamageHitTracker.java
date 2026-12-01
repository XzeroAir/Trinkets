package xzeroair.trinkets.util.damage;

import net.minecraft.util.DamageSource;

/** Tracks base resistance use, composition and healing credit for one defender's current hit. */
public final class DamageHitTracker {

    private DamageSource source;
    private int tick;
    private boolean resistanceUsed;
    private float healingCredit;
    private DamageComposition composition;

    public void beginHit(DamageSource source, int tick) {
        this.source = source;
        this.tick = tick;
        this.resistanceUsed = false;
        this.healingCredit = 0F;
        this.composition = null;
    }

    public void setComposition(DamageSource source, int tick, DamageComposition composition) {
        if (this.source != source || this.tick != tick) {
            this.beginHit(source, tick);
        }
        this.composition = composition;
    }

    public DamageComposition getComposition(DamageSource source, int tick) {
        return this.source == source && this.tick == tick ? this.composition : null;
    }

    public void setHealingCredit(DamageSource source, int tick, float healing) {
        if (this.source != source || this.tick != tick) {
            this.beginHit(source, tick);
        }
        this.healingCredit = healing;
    }

    /** Returns the matching hit's healing credit and clears any stored credit. */
    public float takeHealingCredit(DamageSource source, int tick) {
        float credit = this.source == source && this.tick == tick ? this.healingCredit : 0F;
        this.healingCredit = 0F;
        return credit;
    }

    /** Returns true on the first use of base resistance for this hit, false on later uses. */
    public boolean useResistance(DamageSource source, int tick) {
        if (this.source != source || this.tick != tick) {
            this.beginHit(source, tick);
        }
        if (this.resistanceUsed) {
            return false;
        }
        this.resistanceUsed = true;
        return true;
    }
}
