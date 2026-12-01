package xzeroair.trinkets.util.damage;

import xzeroair.trinkets.util.rules.RuleJson;

import javax.annotation.Nullable;
import java.util.*;
import java.util.function.DoubleUnaryOperator;
import java.util.function.Predicate;

/** An immutable, ordered list of damage rules from the race and worn items. */
public final class DamageRulePool {

    private final List<Entry> entries;
    private final Map<String, Double> attributeTotals;
    private final Map<String, Map<String, Double>> attributeSources;

    private DamageRulePool(List<Entry> entries, Map<String, Double> attributes, Map<String, Map<String, Double>> sources) {
        this.entries = Collections.unmodifiableList(new ArrayList<>(entries));
        this.attributeTotals = Collections.unmodifiableMap(new LinkedHashMap<>(attributes));
        Map<String, Map<String, Double>> copy = new LinkedHashMap<>();
        sources.forEach((category, contributions) -> copy.put(category, Collections.unmodifiableMap(new LinkedHashMap<>(contributions))));
        this.attributeSources = Collections.unmodifiableMap(copy);
    }

    public Map<String, Double> getAttributeTotals() {
        return this.attributeTotals;
    }

    /** Returns each damage category's contributions, grouped by source label for display. */
    public Map<String, Map<String, Double>> getAttributeSources() {
        return this.attributeSources;
    }

    /** Builds numeric display rows for one stage without including conditional rules. */
    public Map<String, Double> getStageTotals(int stage) {
        Map<String, Double> totals = new LinkedHashMap<>();
        for (Entry entry : this.entries) {
            String category = entry.rule.numericCategory();
            if (entry.rule.stage == stage && category != null && !entry.rule.converts) {
                totals.merge(category, -entry.rule.adjustment, Double::sum);
            }
        }
        return Collections.unmodifiableMap(totals);
    }

    /** Conversion percentages are separate from resistance and capped only after matching a portion. */
    public Map<String, Double> getConversionTotals(int stage) {
        Map<String, Double> totals = new LinkedHashMap<>();
        for (Entry entry : this.entries) {
            String category = entry.rule.numericCategory();
            if (entry.rule.stage == stage && entry.rule.converts && category != null) {
                totals.merge(category, entry.rule.conversion, Double::sum);
            }
        }
        return Collections.unmodifiableMap(totals);
    }

    /** Returns unconditional damage categories that allow excess resistance to heal. */
    public Set<String> getOverhealCategories(int stage) {
        Set<String> categories = new LinkedHashSet<>();
        for (Entry entry : this.entries) {
            String category = entry.rule.numericCategory();
            if (entry.rule.stage == stage && entry.rule.healExcess && category != null) {
                categories.add(category);
            }
        }
        return Collections.unmodifiableSet(categories);
    }

    /** Match stage rules, then resolve elemental portions with attributes and ability/potion contributions. */
    public Result resolveElemental(int stage, String damageId, float amount, String attacker, String immediate, Predicate<String> classifier, DamageComposition composition, Map<String, Double> attributes, Contributions contributions, boolean attributeBacked, ElementalDamage.ImmunityPolicy policy) {
        return this.resolveElemental(stage, damageId, amount, attacker, immediate, classifier, composition, attributes, contributions, attributeBacked, policy, stage <= 1);
    }

    public Result resolveElemental(int stage, String damageId, float amount, String attacker, String immediate, Predicate<String> classifier, DamageComposition composition, Map<String, Double> attributes, Contributions contributions, boolean attributeBacked, ElementalDamage.ImmunityPolicy policy, boolean useBase) {
        return this.resolveElemental(stage, damageId, amount, attacker, immediate, classifier, composition, attributes, contributions, attributeBacked, policy, useBase, value -> value);
    }

    public Result resolveElemental(int stage, String damageId, float amount, String attacker, String immediate, Predicate<String> classifier, DamageComposition composition, Map<String, Double> attributes, Contributions contributions, boolean attributeBacked, ElementalDamage.ImmunityPolicy policy, boolean useBase, DoubleUnaryOperator armor) {
        return this.resolveElemental(stage, damageId, amount, attacker, immediate, classifier, composition, attributes, contributions, attributeBacked, policy, useBase, armor, null, false);
    }

    public Result resolveElemental(int stage, String damageId, float amount, String attacker, String immediate, Predicate<String> classifier, DamageComposition composition, Map<String, Double> attributes, Contributions contributions, boolean attributeBacked, ElementalDamage.ImmunityPolicy policy, boolean useBase, DoubleUnaryOperator armor, RuleJson.EntityInput entity, boolean bypass) {
        if (!Float.isFinite(amount) || amount <= 0F) {
            return new Result(false, false, 1F, 0F, 0D);
        }
        if (bypass) {
            composition = new DamageComposition(composition.labels, composition.shares, 0D, Collections.emptyMap());
            classifier = composition::matchesTag;
        }
        Contributions matched = this.match(stage, damageId, amount, attacker, immediate, classifier, contributions, attributes, attributeBacked, useBase, entity, bypass);
        Set<String> labels = new LinkedHashSet<>(composition.labels);
        labels.add("Any");
        DamageComposition hit = new DamageComposition(labels, composition);
        ElementalDamage.Result result = ElementalDamage.resolve(amount, hit, matched.resistanceByCategory, matched.overheal, matched.immune, matched.hasAbsoluteProtection, policy, stage == 0 || stage == 1 && useBase, matched.conversion, matched.incomingOverheal, armor);
        float multiplier = (float) Math.min(Float.MAX_VALUE, result.damage / amount);
        return new Result(matched.matched || multiplier != 1F || result.healing > 0D, result.hasAbsoluteProtection, multiplier, (float) Math.min(Float.MAX_VALUE, result.healing / amount), multiplier - 1D, (float) Math.min(Float.MAX_VALUE, result.remainingDamage / amount), (float) Math.min(Float.MAX_VALUE, result.earnedHealing / amount));
    }

    /** Converts both rule formats into the same category-based contributions. */
    private Contributions match(int stage, String damageId, float amount, String attacker, String immediate, Predicate<String> classifier, Contributions contributions, Map<String, Double> attributes, boolean attributeBacked, boolean useBase, RuleJson.EntityInput entity, boolean bypass) {
        Contributions matched = new Contributions();
        if (!bypass) {
            matched.resistanceByCategory.putAll(attributes);
            contributions.resistanceByCategory.forEach((category, resistance) -> matched.resistanceByCategory.merge(category, resistance, Double::sum));
            matched.overheal.addAll(contributions.overheal);
            matched.incomingOverheal.addAll(contributions.incomingOverheal);
            matched.immune.addAll(contributions.immune);
            matched.conversion.putAll(contributions.conversion);
            matched.matched = !attributes.isEmpty() || contributions.matched;
            matched.hasAbsoluteProtection = contributions.hasAbsoluteProtection;
        }
        for (Entry entry : this.entries) {
            DamageRule rule = entry.rule;
            if (bypass && !rule.affectBypassingDamage || (rule.isBaseRule() && (!useBase || stage > 1)) || !rule.matches(stage, damageId, amount, attacker, immediate, classifier, entry.element, entity)) {
                continue;
            }
            double strength = rule.strength(entity);
            if (!Double.isFinite(strength)) {
                continue;
            }
            matched.matched = true;
            String category = rule.category();
            if (rule.isAbsoluteAtStage(stage)) {
                matched.hasAbsoluteProtection = true;
                if (rule.immune && !category.equals("Any")) {
                    matched.immune.add(category);
                }
            } else if (rule.converts) {
                matched.conversion.merge(category, strength, Double::sum);
            } else {
                // Attribute-backed rules already supply numeric resistance through the entity's attributes.
                // Still keep their overheal permission below; only skip counting the number twice.
                if (bypass || !attributeBacked || !entry.attributeBacked || rule.attributeCategory() == null) {
                    matched.resistanceByCategory.merge(category, -rule.adjustment(strength), Double::sum);
                }
                if (rule.healExcess) {
                    matched.allowOverheal(category, rule.incomingOverheal ? HealingBasis.INCOMING : HealingBasis.ARMOR);
                }
            }
        }
        return matched;
    }

    public static Builder builder() {
        return new Builder();
    }

    /** Whole-hit calculation without elemental portions or entity attributes. */
    public Result resolve(int stage, String damageId, float amount, @Nullable String attacker, @Nullable String immediate, Predicate<String> classifier) {
        return this.resolve(stage, damageId, amount, attacker, immediate, classifier, 0D);
    }

    /** Whole-hit calculation with an additional signed adjustment. */
    public Result resolve(int stage, String damageId, float amount, String attacker, String immediate, Predicate<String> classifier, double extraAdjustment) {
        Contributions contributions = new Contributions();
        contributions.resistanceByCategory.put("Any", -extraAdjustment);
        contributions.matched = extraAdjustment != 0D;
        return this.resolve(stage, damageId, amount, attacker, immediate, classifier, contributions);
    }

    /** Combine matching whole-hit adjustments and clamp once; no elemental portion calculation. */
    public Result resolve(int stage, String damageId, float amount, String attacker, String immediate, Predicate<String> classifier, Contributions contributions) {
        return this.resolve(stage, damageId, amount, attacker, immediate, classifier, contributions, null, false);
    }

    public Result resolve(int stage, String damageId, float amount, String attacker, String immediate, Predicate<String> classifier, Contributions contributions, RuleJson.EntityInput entity, boolean bypass) {
        Contributions matched = this.match(stage, damageId, amount, attacker, immediate, classifier, contributions, Collections.emptyMap(), false, stage <= 1, entity, bypass);
        double adjustment = 0D;
        for (double resistance : matched.resistanceByCategory.values()) {
            adjustment -= resistance;
        }
        double conversion = 0D;
        for (double value : matched.conversion.values()) {
            conversion += value;
        }
        boolean healExcess = !matched.overheal.isEmpty();
        boolean hasAbsoluteProtection = matched.hasAbsoluteProtection;
        DamageRule.Resolution resolved = DamageRule.resolve(adjustment, healExcess && !hasAbsoluteProtection);
        double claimed = Math.min(1D, conversion);
        double remaining = (1D - claimed) * resolved.multiplier;
        double healing = claimed + (1D - claimed) * resolved.healFraction;
        double net = remaining - healing;
        return new Result(matched.matched, hasAbsoluteProtection, hasAbsoluteProtection ? 0F : (float) Math.max(0D, net), hasAbsoluteProtection ? 0F : (float) Math.max(0D, -net), adjustment, (float) remaining, (float) healing);
    }

    public enum ProtectionMode {
        IMMUNITY,
        RESISTANCE,
        RESISTANCE_WITH_OVERHEAL,
        CONVERSION
    }

    public enum HealingBasis {
        ARMOR,
        INCOMING
    }

    /** Combines ability, potion and configured resistance before clamping the result. */
    public static class Contributions {

        private boolean matched;
        private boolean hasAbsoluteProtection;
        private final Map<String, Double> resistanceByCategory = new LinkedHashMap<>();
        private final Set<String> overheal = new LinkedHashSet<>();
        private final Set<String> immune = new LinkedHashSet<>();
        private final Set<String> incomingOverheal = new LinkedHashSet<>();
        private final Map<String, Double> conversion = new LinkedHashMap<>();

        public void add(ProtectionMode mode, double percentage) {
            this.add("Any", mode, percentage, true);
        }

        /** Set addResistance false when attributes already supply the number; immunity/overheal still apply. */
        public void add(String category, ProtectionMode mode, double percentage, boolean addResistance) {
            this.add(category, mode, percentage, addResistance, HealingBasis.ARMOR);
        }

        public void add(String category, ProtectionMode mode, double percentage, boolean addResistance, HealingBasis basis) {
            if (mode == ProtectionMode.IMMUNITY) {
                this.matched = true;
                this.hasAbsoluteProtection = true;
                if (!category.equals("Any")) {
                    this.immune.add(category);
                }
                return;
            }
            if (mode == null || !Double.isFinite(percentage) || percentage < 0D) {
                return;
            }
            this.matched = true;
            if (mode == ProtectionMode.CONVERSION) {
                this.conversion.merge(category, Math.min(1D, percentage / 100D), Double::sum);
                return;
            }
            if (addResistance) {
                this.resistanceByCategory.merge(category, percentage / 100D, Double::sum);
            }
            if (mode == ProtectionMode.RESISTANCE_WITH_OVERHEAL) {
                this.allowOverheal(category, basis);
            }
        }

        /** Once ARMOR is selected, later permissions cannot promote the same category to INCOMING. */
        private void allowOverheal(String category, HealingBasis basis) {
            if (basis == HealingBasis.INCOMING && !this.overheal.contains(category)) {
                this.incomingOverheal.add(category);
            } else if (basis != HealingBasis.INCOMING) {
                this.incomingOverheal.remove(category);
            }
            this.overheal.add(category);
        }
    }

    public static final class Builder {

        private final List<Entry> entries = new ArrayList<>();
        private final Map<String, Double> attributes = new LinkedHashMap<>();
        private final Map<String, Map<String, Double>> sources = new LinkedHashMap<>();

        public Builder add(String[] configs, @Nullable String element) {
            return this.add(configs, element, true);
        }

        public Builder add(DamageRulePool pool) {
            this.entries.addAll(pool.entries);
            pool.attributeSources.forEach((category, contributions) -> contributions.forEach((source, amount) ->
                    this.sources.computeIfAbsent(category, key -> new LinkedHashMap<>())
                            .merge(source, amount, Double::sum)));
            pool.attributeTotals.forEach((category, resistance) -> this.attributes.merge(category, resistance, Double::sum));
            return this;
        }

        public Builder add(String[] configs, @Nullable String element, boolean attributeBacked) {
            return this.add(configs, element, attributeBacked, "");
        }

        public Builder add(String[] configs, @Nullable String element, boolean attributeBacked, String source) {
            if (configs == null) {
                return this;
            }
            for (String config : configs) {
                if (config == null) {
                    continue;
                }
                DamageRule rule = DamageRule.parseCached(config);
                this.add(rule, element, attributeBacked, source);
            }
            return this;
        }

        Builder add(DamageRule rule, String element, boolean attributeBacked) {
            return this.add(rule, element, attributeBacked, "");
        }

        Builder add(DamageRule rule, String element, boolean attributeBacked, String source) {
            if (rule != null && rule.isEventRule()) {
                this.entries.add(new Entry(rule, element, attributeBacked));
                String category = attributeBacked ? rule.attributeCategory() : null;
                if (category != null) {
                    this.attributes.merge(category, -rule.adjustment, Double::sum);
                    this.sources.computeIfAbsent(category, key -> new LinkedHashMap<>())
                            .merge(source, -rule.adjustment, Double::sum);
                }
            }
            return this;
        }

        public DamageRulePool build() {
            return new DamageRulePool(this.entries, this.attributes, this.sources);
        }
    }

    public static final class Result {

        public final boolean matched;
        public final boolean hasAbsoluteProtection;
        /** Scales the incoming damage amount. */
        public final float multiplier;
        /** Healing relative to incoming damage, not a health-point amount; may exceed one. */
        public final float healFraction;
        public final double adjustment;
        public final float remainingMultiplier;
        public final float earnedHealFraction;

        private Result(boolean matched, boolean hasAbsoluteProtection, float multiplier, float healFraction, double adjustment) {
            this(matched, hasAbsoluteProtection, multiplier, healFraction, adjustment, multiplier, healFraction);
        }

        private Result(boolean matched, boolean hasAbsoluteProtection, float multiplier, float healFraction, double adjustment, float remainingMultiplier, float earnedHealFraction) {
            this.remainingMultiplier = remainingMultiplier;
            this.earnedHealFraction = earnedHealFraction;
            this.matched = matched;
            this.hasAbsoluteProtection = hasAbsoluteProtection;
            this.multiplier = multiplier;
            this.healFraction = healFraction;
            this.adjustment = adjustment;
        }

        public float damageAmount(float incoming) {
            return this.matched ? (float) Math.min(Float.MAX_VALUE, (double) incoming * this.multiplier) : incoming;
        }

        public boolean cancelsAttack() {
            return this.hasAbsoluteProtection || this.matched && this.multiplier == 0F;
        }
    }

    private static final class Entry {

        private final DamageRule rule;
        private final String element;
        private final boolean attributeBacked;

        private Entry(DamageRule rule, String element, boolean attributeBacked) {
            this.rule = rule;
            this.element = element;
            this.attributeBacked = attributeBacked;
        }
    }
}
