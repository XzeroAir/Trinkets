package xzeroair.trinkets.util.damage;

import xzeroair.trinkets.util.rules.RuleActions;
import xzeroair.trinkets.util.rules.RuleJson;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.util.*;
import java.util.function.Consumer;
import java.util.function.Predicate;

/** Uses portions and bonuses from the first matching source entry, preserving native labels. */
public class DamageClassification {

    public static final List<String> CATEGORIES = Collections.unmodifiableList(Arrays.asList("Fire", "Ice", "Lightning", "Light", "Dark", "Water", "Earth", "Air", "Poison", "Void", "Wood", "Neutral", "Melee", "Magic", "Projectile", "Explosion", "Indirect", "Absolute", "Unblockable", "CreativePlayer", "Bleed", "Slashing", "Blunt", "Piercing"));

    private static volatile Set<String> customLabels = Collections.emptySet();

    public static boolean isCategory(String category) {
        return CATEGORIES.contains(category) || customLabels.contains(category);
    }

    public static void setCustomLabels(String[] labels) {
        Set<String> accepted = new LinkedHashSet<>();
        for (String label : labels) {
            if (RuleJson.isReference(label)) {
                continue;
            }
            if (label == null || !label.matches("[A-Za-z][A-Za-z0-9_]*") || CATEGORIES.contains(label) || label.equals("Any") || label.equals("base") || !accepted.add(label)) {
                throw new IllegalArgumentException("Invalid or duplicate custom damage label: " + label);
            }
        }
        if (!accepted.equals(customLabels)) {
            customLabels = Collections.unmodifiableSet(accepted);
            DamageRule.clearCache();
        }
    }

    private final List<Entry> entries;

    public DamageClassification(String[] configs) {
        List<Entry> entries = new ArrayList<>();
        for (int index = 0; index < configs.length; index++) {
            if (RuleJson.isReference(configs[index])) {
                continue;
            }
            try {
                entries.add(parse(configs[index]));
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("Source entry " + (index + 1) + ": " + e.getMessage(), e);
            }
        }
        this.entries = Collections.unmodifiableList(entries);
    }

    public DamageComposition classify(String damage, String attacker, String immediate, Predicate<String> nativeFlags) {
        return this.classify(damage, attacker, immediate, nativeFlags, null);
    }

    public DamageComposition classify(String damage, String attacker, String immediate, Predicate<String> nativeFlags, RuleJson.EntityInput entity) {
        Entry entry = this.select(damage, attacker, immediate, nativeFlags, entity);
        DamageComposition selected = entry == null ? new DamageComposition(Collections.emptySet(), Collections.emptyMap(), 0D, Collections.emptyMap()) : entry.composition;
        Set<String> labels = new LinkedHashSet<>(selected.labels);
        for (String category : CATEGORIES) {
            if (!category.equals("Neutral") && !selected.shares.containsKey(category) && nativeFlags.test("is" + category)) {
                labels.add(category);
            }
        }
        DamageComposition hit = new DamageComposition(labels, selected);
        boolean elemental = false;
        boolean indirect = false;
        for (String category : hit.getPositiveLabels()) {
            int index = CATEGORIES.indexOf(category);
            elemental |= index >= 0 && index < 11;
            indirect |= category.equals("Magic") || category.equals("Projectile") || category.equals("Explosion");
        }
        if (!elemental && !selected.shares.containsKey("Neutral")) {
            labels.add("Neutral");
        }
        if (indirect && !selected.shares.containsKey("Indirect")) {
            labels.add("Indirect");
        }
        return labels.equals(hit.labels) ? hit : new DamageComposition(labels, selected);
    }

    public List<PotionAction> potions(String damage, String attacker, String immediate, Predicate<String> nativeFlags) {
        return this.potions(damage, attacker, immediate, nativeFlags, null);
    }

    public List<PotionAction> potions(String damage, String attacker, String immediate, Predicate<String> nativeFlags, RuleJson.EntityInput entity) {
        Entry entry = this.select(damage, attacker, immediate, nativeFlags, entity);
        return entry == null ? Collections.emptyList() : entry.potions;
    }

    public void validatePotions(Predicate<String> registered) {
        for (Entry entry : this.entries) {
            for (RuleActions.Node action : entry.actions)
                action.visit(node -> {
                    if (node.id != null && !registered.test(node.id)) {
                        throw new IllegalArgumentException("Unregistered potion: " + node.id);
                    }
                });
        }
    }

    public void prepareActions(Consumer<RuleActions.Node> prepare) {
        for (Entry entry : this.entries) for (RuleActions.Node action : entry.actions) action.visit(prepare);
    }

    public List<RuleActions.Node> actions(String damage, String attacker, String immediate, Predicate<String> nativeFlags, RuleJson.EntityInput entity) {
        Entry entry = this.select(damage, attacker, immediate, nativeFlags, entity);
        return entry == null ? Collections.emptyList() : entry.actions;
    }

    private Entry select(String damage, String attacker, String immediate, Predicate<String> nativeFlags, RuleJson.EntityInput entity) {
        for (Entry entry : this.entries) {
            if (entry.selector.matches(-1, damage, 0F, attacker, immediate, nativeFlags, null, entity)) {
                return entry;
            }
        }
        return null;
    }

    private static Entry parse(String text) {
        JsonObject root = RuleJson.read(text);
        RuleJson.fields(root, "attack", "conditions", "classification", "potions", "actions", "chancePercent");
        if (!root.has("classification") && !root.has("potions") && !root.has("actions")) {
            throw new IllegalArgumentException("A source requires classification or actions");
        }
        if (root.has("potions") && root.has("actions")) {
            throw new IllegalArgumentException("Use one ordered actions array, not actions plus potions");
        }
        JsonObject attack = RuleJson.object(root.get("attack"), "attack");
        RuleJson.fields(attack, "damage", "attacker", "immediate", "tags");
        JsonObject selector = new JsonObject();
        selector.add("attack", attack);
        if (root.has("conditions")) {
            selector.add("conditions", root.get("conditions"));
        }
        DamageComposition composition = root.has("classification") ? composition(RuleJson.object(root.get("classification"), "classification")) : new DamageComposition(Collections.emptySet(), Collections.emptyMap(), 0D, Collections.emptyMap());
        List<PotionAction> potions = root.has("potions") ? PotionAction.read(root.get("potions")) : Collections.emptyList();
        List<RuleActions.Node> actions = root.has("actions") ? RuleActions.read(root.get("actions")) : Collections.unmodifiableList(new ArrayList<>(potions));
        for (RuleActions.Node action : actions)
            action.visit(node -> {
                if (node.interval != null) {
                    throw new IllegalArgumentException("intervalTicks is only supported by owner actions");
                }
                if (node.type != null && (node.type.equals("fireTrail") || node.type.equals("snowTrail"))) {
                    throw new IllegalArgumentException("Walking trails require owner actions");
                }
            });
        if (root.has("chancePercent")) {
            if (actions.isEmpty()) {
                throw new IllegalArgumentException("chancePercent requires actions");
            }
            RuleActions.Gate gate = new RuleActions.Gate(RuleJson.number(root.get("chancePercent"), "chancePercent", 100D));
            for (RuleActions.Node action : actions) action.ruleChance = gate;
        }
        return new Entry(new DamageRule(selector), composition, potions, actions);
    }

    public static DamageComposition equipment(String text) {
        return composition(RuleJson.read(text));
    }

    public static DamageComposition composition(JsonObject json) {
        RuleJson.fields(json, "labels", "portionsPercent", "remainder", "bonusDamage");
        if (json.entrySet().isEmpty()) {
            throw new IllegalArgumentException("classification cannot be empty");
        }
        Set<String> labels = new LinkedHashSet<>();
        Map<String, Double> shares = new LinkedHashMap<>(), bonuses = new LinkedHashMap<>(), exact = new LinkedHashMap<>();
        if (json.has("labels")) {
            for (String label : RuleJson.strings(json.get("labels"), "labels")) labels.add(category(label));
        }
        if (json.has("portionsPercent")) {
            for (Map.Entry<String, JsonElement> entry : RuleJson.object(json.get("portionsPercent"), "portionsPercent")
                    .entrySet()) {
                shares.put(category(entry.getKey()), RuleJson.number(entry.getValue(), "portionsPercent." + entry.getKey(), 100D) / 100D);
            }
        }
        if (json.has("remainder")) {
            for (String label : RuleJson.strings(json.get("remainder"), "remainder")) {
                if (shares.containsKey(label)) {
                    throw new IllegalArgumentException("Conflicting remainder label: " + label);
                }
                shares.put(category(label), Double.NaN);
            }
        }
        double basePercent = 0D, baseExact = 0D;
        if (json.has("bonusDamage")) {
            JsonObject amounts = RuleJson.object(json.get("bonusDamage"), "bonusDamage");
            if (amounts.entrySet().isEmpty()) {
                throw new IllegalArgumentException("bonusDamage cannot be empty");
            }
            for (Map.Entry<String, JsonElement> entry : amounts.entrySet()) {
                String label = entry.getKey();
                if (!label.equals("base")) {
                    category(label);
                }
                JsonObject units = RuleJson.object(entry.getValue(), "bonusDamage." + label);
                RuleJson.fields(units, "percent", "exact");
                if (units.entrySet().isEmpty()) {
                    throw new IllegalArgumentException("bonusDamage." + label + " requires percent or exact");
                }
                double percent = units.has("percent") ? RuleJson.number(units.get("percent"), "bonusDamage." + label + ".percent", Double.MAX_VALUE) / 100D : 0D;
                double points = units.has("exact") ? RuleJson.number(units.get("exact"), "bonusDamage." + label + ".exact", Double.MAX_VALUE) : 0D;
                if (label.equals("base")) {
                    basePercent = percent;
                    baseExact = points;
                } else {
                    bonuses.put(label, percent);
                    exact.put(label, points);
                }
            }
        }
        return new DamageComposition(labels, shares, basePercent, bonuses, baseExact, exact);
    }

    private static String category(String label) {
        if (!isCategory(label)) {
            throw new IllegalArgumentException("Unknown damage label: " + label);
        }
        return label;
    }

    /** Explicit source portions win; weapon labels and bonuses remain additional contributions. */
    public static DamageComposition withEquipment(DamageComposition source, DamageComposition equipment) {
        Set<String> labels = new LinkedHashSet<>(source.labels);
        labels.addAll(equipment.labels);
        Map<String, Double> shares = source.shares.isEmpty() ? equipment.shares : source.shares;
        labels.removeAll(shares.keySet());
        Map<String, Double> bonuses = new LinkedHashMap<>(source.bonuses);
        equipment.bonuses.forEach((category, amount) -> bonuses.merge(category, amount, Double::sum));
        Map<String, Double> exact = new LinkedHashMap<>(source.bonusExact);
        equipment.bonusExact.forEach((category, amount) -> exact.merge(category, amount, Double::sum));
        DamageComposition result = new DamageComposition(labels, shares, source.bonusDamage + equipment.bonusDamage, bonuses, source.baseExact + equipment.baseExact, exact);
        for (String category : result.getPositiveLabels()) {
            int index = CATEGORIES.indexOf(category);
            if (index >= 0 && index < 11) {
                labels.remove("Neutral");
                break;
            }
        }
        return labels.equals(result.labels) ? result : new DamageComposition(labels, result);
    }

    public static class PotionAction extends RuleActions.Node {

        public final String target;

        /** Prepares shared actions; each owner's effect state limits execution to its own grants. */
        public static List<PotionAction> read(JsonElement value) {
            if (value == null || !value.isJsonArray() || value.getAsJsonArray().size() == 0) {
                throw new IllegalArgumentException("potions must be a nonempty array");
            }
            List<PotionAction> actions = new ArrayList<>();
            for (JsonElement action : value.getAsJsonArray()) {
                actions.add(new PotionAction(RuleJson.object(action, "potions entry")));
            }
            return Collections.unmodifiableList(actions);
        }

        protected PotionAction(JsonObject json) {
            super(potion(json));
            if (!this.type.equals("apply") && !this.type.equals("remove")) {
                throw new IllegalArgumentException("potions requires apply or remove");
            }
            this.target = this.subject.substring(7);
        }

        protected static JsonObject potion(JsonObject json) {
            RuleJson.fields(json, "id", "durationTicks", "amplifier", "chancePercent", "type", "target", "conditions", RuleJson.SUBJECT);
            JsonObject value = new JsonObject();
            for (Map.Entry<String, JsonElement> entry : json.entrySet()) value.add(entry.getKey(), entry.getValue());
            if (value.has("target")) {
                if (value.has(RuleJson.SUBJECT)) {
                    throw new IllegalArgumentException("Use subject or target, not both");
                }
                value.addProperty(RuleJson.SUBJECT, "entity:" + RuleJson.entityRole(value.remove("target")));
            }
            return value;
        }
    }

    private static class Entry {

        private final DamageRule selector;
        private final DamageComposition composition;
        private final List<PotionAction> potions;
        private final List<RuleActions.Node> actions;

        private Entry(DamageRule selector, DamageComposition composition, List<PotionAction> potions, List<RuleActions.Node> actions) {
            this.selector = selector;
            this.composition = composition;
            this.potions = potions;
            this.actions = actions;
        }
    }
}
