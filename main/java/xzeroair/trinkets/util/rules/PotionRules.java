package xzeroair.trinkets.util.rules;

import xzeroair.trinkets.util.damage.DamageClassification;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.util.*;
import java.util.function.ToDoubleFunction;

/** Parses potion protection and effect rules with their entity conditions. */
public class PotionRules {

    public static Rule protection(String text) {
        JsonObject root = RuleJson.read(text);
        RuleJson.fields(root, "potion", "conditions");
        JsonObject potion = RuleJson.object(root.get("potion"), "potion");
        RuleJson.fields(potion, "id", "minAmplifier", "maxAmplifier");
        Rule rule = new Rule(root);
        rule.id = RuleJson.string(potion.get("id"), "potion.id");
        if (!rule.id.equals("*")) {
            RuleJson.registry(potion.get("id"), "potion.id");
        }
        rule.minimum = potion.has("minAmplifier") ? RuleJson.integer(potion.get("minAmplifier"), "minAmplifier", 0) : 0;
        rule.maximum = potion.has("maxAmplifier") ? RuleJson.integer(potion.get("maxAmplifier"), "maxAmplifier", 0) : Integer.MAX_VALUE;
        if (rule.maximum < rule.minimum || rule.id.equals("*") && rule.tags.isEmpty()) {
            throw new IllegalArgumentException("Conflicting amplifier bounds or wildcard without potion tags");
        }
        return rule;
    }

    public static Rule effects(String text) {
        JsonObject root = RuleJson.read(text);
        RuleJson.fields(root, "potions", "conditions");
        Rule rule = new Rule(root);
        rule.actions = DamageClassification.PotionAction.read(root.get("potions"));
        for (DamageClassification.PotionAction action : rule.actions) {
            if (action.remove || !action.target.equals("receiver")) {
                throw new IllegalArgumentException("Owner effects require receiver apply actions");
            }
        }
        return rule;
    }

    /** Maps potion IDs to their configured labels. */
    public static class Labels {

        protected Map<String, Set<String>> entries = new LinkedHashMap<>();

        public Labels(String[] values) {
            for (String text : values) {
                if (RuleJson.isReference(text)) {
                    continue;
                }
                JsonObject root = RuleJson.read(text);
                RuleJson.fields(root, "potion", "labels");
                String id = RuleJson.registry(root.get("potion"), "potion");
                if (this.entries.containsKey(id)) {
                    throw new IllegalArgumentException("Duplicate potion label mapping: " + id);
                }
                Set<String> labels = new LinkedHashSet<>(RuleJson.strings(root.get("labels"), "labels"));
                for (String label : labels) category(label);
                this.entries.put(id, Collections.unmodifiableSet(labels));
            }
            this.entries = Collections.unmodifiableMap(this.entries);
        }

        public Set<String> get(String potion) {
            return this.entries.getOrDefault(potion, Collections.emptySet());
        }
    }

    public static class Rule {

        protected String id = "*";
        protected int minimum = 0, maximum = Integer.MAX_VALUE;
        protected RuleJson.Tags tags = new RuleJson.Tags(null);
        protected RuleJson.EntityConditions entity = new RuleJson.EntityConditions(null);
        protected Map<String, Threshold> resistance = new LinkedHashMap<>();
        public List<DamageClassification.PotionAction> actions = Collections.emptyList();

        protected Rule(JsonObject root) {
            if (!root.has("conditions")) {
                return;
            }
            JsonObject conditions = RuleJson.object(root.get("conditions"), "conditions");
            RuleJson.fields(conditions, "tags", "resistance", "entity");
            this.entity = new RuleJson.EntityConditions(conditions.get("entity"));
            if (conditions.entrySet().isEmpty()) {
                throw new IllegalArgumentException("conditions cannot be empty");
            }
            this.tags = new RuleJson.Tags(conditions.get("tags"));
            if (conditions.has("resistance")) {
                JsonObject entries = RuleJson.object(conditions.get("resistance"), "resistance");
                if (entries.entrySet().isEmpty()) {
                    throw new IllegalArgumentException("resistance cannot be empty");
                }
                for (Map.Entry<String, JsonElement> entry : entries.entrySet()) {
                    this.resistance.put(category(entry.getKey()), new Threshold(RuleJson.object(entry.getValue(), "resistance threshold")));
                }
            }
        }

        public boolean matches(String potion, int amplifier, Labels labels, ToDoubleFunction<String> resistance) {
            return this.matches(potion, amplifier, labels, resistance, null);
        }

        public boolean matches(String potion, int amplifier, Labels labels, ToDoubleFunction<String> resistance, RuleJson.EntityInput entity) {
            if (!this.id.equals("*") && !this.id.equals(potion) || amplifier < this.minimum || amplifier > this.maximum) {
                return false;
            }
            if (!this.tags.matches(labels.get(potion))) {
                return false;
            }
            for (Map.Entry<String, Threshold> entry : this.resistance.entrySet()) {
                if (!entry.getValue().matches(resistance.applyAsDouble(entry.getKey()))) {
                    return false;
                }
            }
            return this.entity.matches(entity);
        }
    }

    protected static class Threshold {

        protected String op;
        protected double value;

        protected Threshold(JsonObject json) {
            RuleJson.fields(json, "op", "percent");
            this.op = RuleJson.string(json.get("op"), "resistance.op");
            if (!this.op.equals(">") && !this.op.equals(">=") && !this.op.equals("<") && !this.op.equals("<=")) {
                throw new IllegalArgumentException("Invalid resistance operator");
            }
            this.value = RuleJson.number(json.get("percent"), "resistance.percent", Double.MAX_VALUE) / 100D;
        }

        protected boolean matches(double actual) {
            if (!Double.isFinite(actual)) {
                return false;
            }
            switch (this.op) {
                case ">":
                    return actual > this.value;
                case ">=":
                    return actual >= this.value;
                case "<":
                    return actual < this.value;
                case "<=":
                    return actual <= this.value;
                default:
                    return false;
            }
        }
    }

    protected static String category(String label) {
        if (!DamageClassification.isCategory(label)) {
            throw new IllegalArgumentException("Unknown potion/protection label: " + label);
        }
        return label;
    }
}
