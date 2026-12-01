package xzeroair.trinkets.util.rules;

import com.google.gson.JsonObject;
import xzeroair.trinkets.util.config.ConfigHelper;
import xzeroair.trinkets.util.config.ConfigHelper.AttributeEntry;

import java.util.*;

/** Parses conditional attribute modifiers from JSON. */
public class AttributeRule extends AttributeEntry {

    protected static final Map<String[], List<AttributeEntry>> LISTS = new WeakHashMap<>();
    protected RuleJson.EntityConditions conditions;
    protected RuleJson.Strength strength;
    protected String conditionDefinition;

    public AttributeRule(JsonObject root) {
        super(attribute(root), 0D, operation(root), saved(root));
        RuleJson.fields(root, "attribute", "amount", "operation", "saved", "conditions");
        JsonObject conditions = root.has("conditions") ? RuleJson.object(root.get("conditions"), "conditions") : new JsonObject();
        RuleJson.fields(conditions, "entity");
        this.conditions = new RuleJson.EntityConditions(conditions.get("entity"));
        this.conditionDefinition = conditions.has("entity") ? conditions.get("entity").toString() : "";
        this.strength = new RuleJson.Strength(root.get("amount"), true, Double.MAX_VALUE);
        this.conditions.validateAttribute(this.getAttribute());
        this.strength.validateAttribute(this.getAttribute());
    }

    protected static String attribute(JsonObject root) {
        String attribute = RuleJson.string(root.get("attribute"), "attribute");
        if (!attribute.matches("[A-Za-z0-9_.:-]+")) {
            throw new IllegalArgumentException("Invalid attribute name");
        }
        return attribute;
    }

    protected static int operation(JsonObject root) {
        double value = RuleJson.number(root.get("operation"), "operation", 2D);
        if (value < 0D || value != Math.floor(value)) {
            throw new IllegalArgumentException("Attribute operation must be 0, 1 or 2");
        }
        return (int) value;
    }

    protected static boolean saved(JsonObject root) {
        return root.has("saved") && RuleJson.bool(root.get("saved"), "saved");
    }

    /** Returns validated condition JSON for the attribute's display description. */
    public String getConditionDefinition() {
        return this.conditionDefinition;
    }

    @Override
    public double getAmount() {
        return this.strength.value(null);
    }

    @Override
    public double getAmount(RuleJson.EntityInput entity) {
        return this.matches(entity) ? this.strength.value(entity) : Double.NaN;
    }

    @Override
    public boolean matches(RuleJson.EntityInput entity) {
        return this.conditions.matches(entity);
    }

    @Override
    public boolean isConditional() {
        return !this.conditions.isEmpty() || this.strength.isDynamic();
    }

    public static List<AttributeEntry> prepare(String[] definitions) {
        if (definitions == null) {
            return Collections.emptyList();
        }
        synchronized (LISTS) {
            List<AttributeEntry> entries = LISTS.get(definitions);
            if (entries == null) {
                entries = new ArrayList<>();
                for (String text : definitions) {
                    AttributeEntry entry = ConfigHelper.getAttributeEntry(text);
                    if (entry != null) {
                        entries.add(entry);
                    }
                }
                entries = Collections.unmodifiableList(entries);
                LISTS.put(definitions, entries);
            }
            return entries;
        }
    }

    public static void clearCache() {
        synchronized (LISTS) {
            if (!LISTS.isEmpty()) {
                LISTS.clear();
            }
        }
    }
}
