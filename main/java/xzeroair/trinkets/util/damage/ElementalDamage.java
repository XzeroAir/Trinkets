package xzeroair.trinkets.util.damage;

import java.util.*;
import java.util.function.DoubleUnaryOperator;

/** Pure damage resolution. Attribute totals are signed fractions, with 1 meaning 100%. */
public class ElementalDamage {

    public enum ImmunityPolicy {
        OFF,
        NUMERIC,
        INCLUDE_IMMUNITY
    }

    public static Result resolve(double incoming, DamageComposition composition, Map<String, Double> resistanceByCategory, Set<String> overheal, Set<String> immune, boolean canceled, ImmunityPolicy policy) {
        return resolve(incoming, composition, resistanceByCategory, overheal, immune, canceled, policy, true);
    }

    public static Result resolve(double incoming, DamageComposition composition, Map<String, Double> resistanceByCategory, Set<String> overheal, Set<String> immune, boolean canceled, ImmunityPolicy policy, boolean applyBonuses) {
        return resolve(incoming, composition, resistanceByCategory, overheal, immune, canceled, policy, applyBonuses, Collections.emptyMap(), Collections.emptySet(), value -> value);
    }

    public static Result resolve(double incoming, DamageComposition composition, Map<String, Double> resistanceByCategory, Set<String> overheal, Set<String> immune, boolean canceled, ImmunityPolicy policy, boolean applyBonuses, Map<String, Double> conversion, Set<String> incomingOverheal, DoubleUnaryOperator armor) {
        if (!Double.isFinite(incoming) || incoming <= 0D) {
            return new Result(incoming, 0D, canceled);
        }
        Map<String, Double> damageByCategory = new LinkedHashMap<>();
        double damage = 0D;
        double scale = 1D;
        if (!applyBonuses) {
            if (composition.baseExact > 0D || composition.bonusExact.values().stream().anyMatch(value -> value > 0D)) {
                throw new IllegalArgumentException("Late exact bonuses require the original hit basis through forAmount");
            }
            // Later stages already include attack bonuses. Undo their scale before composing again.
            scale = 1D / composition.getBonusMultiplier();
        }
        List<DamageComposition.Portion> portions = composition.compose(incoming * scale);
        double basis = 0D;
        for (DamageComposition.Portion portion : portions) {
            basis += portion.amount;
        }
        double armorScale = basis > 0D ? Math.max(0D, Math.min(1D, armor.applyAsDouble(basis) / basis)) : 1D;
        double converted = 0D;
        for (DamageComposition.Portion portion : portions) {
            double fraction = 0D;
            for (String category : portion.labels) {
                fraction += conversion.getOrDefault(category, 0D);
            }
            double claimed = portion.amount * Math.max(0D, Math.min(1D, fraction));
            converted += claimed;
            double available = portion.amount - claimed;
            double remaining = available;
            for (String category : portion.labels) {
                // Whole-hit labels can count the same portion under more than one category.
                damageByCategory.merge(category, available, Double::sum);
                if (portion.amount > 0D && immune.contains(category)) {
                    canceled = true;
                }
                double totalResistance = resistanceByCategory.getOrDefault(category, 0D);
                remaining *= 1D - Math.min(Math.max(totalResistance, 0D), 1D);
            }
            damage += remaining;
        }
        if (canceled && policy == ImmunityPolicy.OFF) {
            return new Result(0D, 0D, true);
        }
        double healing = 0D;
        // Excess resistance without overheal can offset weakness, but cannot heal.
        double excessResistance = 0D;
        double weakness = 0D;
        for (Map.Entry<String, Double> entry : damageByCategory.entrySet()) {
            String category = entry.getKey();
            double totalResistance = resistanceByCategory.getOrDefault(category, 0D);
            if (canceled && policy == ImmunityPolicy.INCLUDE_IMMUNITY && immune.contains(category)) {
                totalResistance += 1D;
            }
            double surplus = entry.getValue() * Math.max(totalResistance - 1D, 0D);
            if (overheal.contains(category)) {
                healing += surplus * (incomingOverheal.contains(category) ? 1D : armorScale);
            } else {
                excessResistance += surplus;
            }
            weakness += entry.getValue() * Math.max(-totalResistance, 0D);
        }
        // Weakness spends ordinary overheal first, then non-healing reserve. Conversion credit is netted after armor.
        double healingOffset = Math.min(weakness, healing);
        healing -= healingOffset;
        weakness -= healingOffset;
        weakness = Math.max(0D, weakness - excessResistance);
        healing += converted;
        if (canceled) {
            return new Result(0D, healing, true);
        }
        double remaining = damage + weakness;
        double net = (healing > 0D ? armor.applyAsDouble(remaining) : remaining) - healing;
        return new Result(Math.max(net, 0D), Math.max(-net, 0D), false, remaining, healing);
    }

    public static class Result {

        /** Remaining damage in health points, not a multiplier. */
        public final double damage;
        /** Healing in health points, not a fraction of the incoming hit. */
        public final double healing;
        public final boolean hasAbsoluteProtection;
        /** Unsettled pre-armor damage and healing, retained only until final health settlement. */
        public final double remainingDamage;
        public final double earnedHealing;

        public Result(double damage, double healing, boolean hasAbsoluteProtection) {
            this(damage, healing, hasAbsoluteProtection, damage, healing);
        }

        private Result(double damage, double healing, boolean hasAbsoluteProtection, double remainingDamage, double earnedHealing) {
            this.remainingDamage = remainingDamage;
            this.earnedHealing = earnedHealing;
            this.damage = damage;
            this.healing = healing;
            this.hasAbsoluteProtection = hasAbsoluteProtection;
        }
    }
}
