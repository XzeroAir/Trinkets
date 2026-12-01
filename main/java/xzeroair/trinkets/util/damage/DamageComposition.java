package xzeroair.trinkets.util.damage;

import java.util.*;

/** Labels cover the whole hit; shares divide its base amount into distinct portions. */
public class DamageComposition {

    public final Set<String> labels;
    public final Map<String, Double> shares;
    public final double bonusDamage;
    public final Map<String, Double> bonuses;
    public final double baseExact;
    public final Map<String, Double> bonusExact;
    private final Set<String> positiveLabels;
    private final Set<String> bonusLabels;
    private final double bonusMultiplier;

    public DamageComposition(Set<String> labels, Map<String, Double> shares, double bonusDamage, Map<String, Double> bonuses) {
        this(labels, shares, bonusDamage, bonuses, 0D, Collections.emptyMap());
    }

    public DamageComposition(Set<String> labels, DamageComposition source) {
        for (String label : labels) {
            if (source.shares.containsKey(label)) {
                throw new IllegalArgumentException("A damage label cannot be both whole-hit and a portion: " + label);
            }
        }
        this.labels = Collections.unmodifiableSet(new LinkedHashSet<>(labels));
        this.shares = source.shares;
        this.bonusDamage = source.bonusDamage;
        this.bonuses = source.bonuses;
        this.baseExact = source.baseExact;
        this.bonusExact = source.bonusExact;
        this.bonusLabels = source.bonusLabels;
        this.bonusMultiplier = source.bonusMultiplier;
        this.positiveLabels = this.positiveLabels();
    }

    public DamageComposition(Set<String> labels, Map<String, Double> shares, double bonusDamage, Map<String, Double> bonuses, double baseExact, Map<String, Double> bonusExact) {
        double allocated = 0D;
        int automatic = 0;
        for (Map.Entry<String, Double> entry : shares.entrySet()) {
            if (labels.contains(entry.getKey())) {
                throw new IllegalArgumentException("A damage label cannot be both whole-hit and a portion: " + entry.getKey());
            }
            double value = entry.getValue();
            if (Double.isNaN(value)) {
                automatic++;
            } else if (!Double.isFinite(value) || value < 0D || value > 1D) {
                throw new IllegalArgumentException("Damage portions must be between 0% and 100%");
            } else {
                allocated += value;
            }
        }
        if (allocated > 1D + 1E-12 || !Double.isFinite(bonusDamage) || bonusDamage < 0D || !Double.isFinite(baseExact) || baseExact < 0D) {
            throw new IllegalArgumentException("Overallocated damage portions or invalid damage bonus");
        }
        Map<String, Double> resolved = new LinkedHashMap<>();
        for (Map.Entry<String, Double> entry : shares.entrySet()) {
            resolved.put(entry.getKey(), Double.isNaN(entry.getValue()) ? Math.max(0D, 1D - allocated) / automatic : entry.getValue());
        }
        for (double bonus : bonuses.values()) {
            if (!Double.isFinite(bonus) || bonus < 0D) {
                throw new IllegalArgumentException("Damage bonuses must be finite and nonnegative");
            }
        }
        for (double bonus : bonusExact.values()) {
            if (!Double.isFinite(bonus) || bonus < 0D) {
                throw new IllegalArgumentException("Exact damage bonuses must be finite and nonnegative");
            }
        }
        this.labels = Collections.unmodifiableSet(new LinkedHashSet<>(labels));
        this.shares = Collections.unmodifiableMap(resolved);
        this.bonusDamage = bonusDamage;
        this.bonuses = Collections.unmodifiableMap(new LinkedHashMap<>(bonuses));
        this.baseExact = baseExact;
        this.bonusExact = Collections.unmodifiableMap(new LinkedHashMap<>(bonusExact));
        Set<String> bonusLabels = new LinkedHashSet<>(this.bonuses.keySet());
        bonusLabels.addAll(this.bonusExact.keySet());
        this.bonusLabels = Collections.unmodifiableSet(bonusLabels);
        double multiplier = 1D + this.bonusDamage;
        for (double bonus : this.bonuses.values()) multiplier += bonus;
        this.bonusMultiplier = multiplier;
        this.positiveLabels = this.positiveLabels();
    }

    private Set<String> positiveLabels() {
        Set<String> positive = new LinkedHashSet<>(this.labels);
        this.shares.forEach((category, amount) -> {
            if (amount > 0D) {
                positive.add(category);
            }
        });
        this.bonuses.forEach((category, amount) -> {
            if (amount > 0D) {
                positive.add(category);
            }
        });
        this.bonusExact.forEach((category, amount) -> {
            if (amount > 0D) {
                positive.add(category);
            }
        });
        return Collections.unmodifiableSet(positive);
    }

    /** Finds labels on positive portions using a unit hit, without calculating damage amounts. */
    public Set<String> getPositiveLabels() {
        return this.positiveLabels;
    }

    public boolean matchesTag(String tag) {
        return tag != null && tag.startsWith("is") && this.positiveLabels.contains(tag.substring(2));
    }

    /** Scales the percentage profile; flat bonuses require the original hit amount. */
    public double getBonusMultiplier() {
        return this.bonusMultiplier;
    }

    /** Records flat bonuses against the original hit so later stages can scale them proportionally. */
    public DamageComposition forAmount(double incoming) {
        if (!Double.isFinite(incoming) || incoming <= 0D) {
            throw new IllegalArgumentException("Original damage must be finite and positive");
        }
        if (this.baseExact == 0D && this.bonusExact.isEmpty()) {
            return this;
        }
        Map<String, Double> bonuses = new LinkedHashMap<>(this.bonuses);
        this.bonusExact.forEach((category, amount) -> bonuses.merge(category, amount / incoming, Double::sum));
        return new DamageComposition(this.labels, this.shares, this.bonusDamage + this.baseExact / incoming, bonuses);
    }

    /** Keeps only the percentage profile when the original hit amount is unavailable. */
    public DamageComposition withoutExact() {
        return this.baseExact == 0D && this.bonusExact.isEmpty() ? this : new DamageComposition(this.labels, this.shares, this.bonusDamage, this.bonuses);
    }

    public List<Portion> compose(double incoming) {
        List<Portion> portions = new ArrayList<>();
        double base = incoming * (1D + this.bonusDamage) + this.baseExact;
        double assigned = 0D;
        for (Map.Entry<String, Double> entry : this.shares.entrySet()) {
            portions.add(new Portion(base * entry.getValue(), this.labels, entry.getKey()));
            assigned += entry.getValue();
        }
        if (assigned < 1D) {
            portions.add(new Portion(base * (1D - assigned), this.labels, null));
        }
        for (String label : this.bonusLabels) {
            portions.add(new Portion(incoming * this.bonuses.getOrDefault(label, 0D) + this.bonusExact.getOrDefault(label, 0D), this.labels, label));
        }
        return portions;
    }

    public static class Portion {

        public final double amount;
        public final Set<String> labels;

        public Portion(double amount, Set<String> labels, String category) {
            this.amount = amount;
            this.labels = new LinkedHashSet<>(labels);
            if (category != null) {
                this.labels.add(category);
            }
        }
    }
}
