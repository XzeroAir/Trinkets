package xzeroair.trinkets.util.rules;

import com.google.gson.JsonObject;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/** Configured element labels for non-player entities, rather than their attacks. */
public class RuleElements {

    protected Map<String, String> entries;
    public static volatile RuleElements current = new RuleElements(new String[0]);

    public RuleElements(String[] values) {
        Map<String, String> entries = new LinkedHashMap<>();
        for (int index = 0; index < values.length; index++) {
            if (RuleJson.isReference(values[index])) {
                continue;
            }
            try {
                JsonObject row = RuleJson.read(values[index]);
                RuleJson.fields(row, "entity", "element");
                String id = RuleJson.registry(row.get("entity"), "entity");
                String element = RuleJson.string(row.get("element"), "element");
                if (!RuleJson.ELEMENTS.contains(element)) {
                    throw new IllegalArgumentException("Unknown element: " + element);
                }
                if (entries.containsKey(id)) {
                    throw new IllegalArgumentException("Duplicate entity " + id + ": " + entries.get(id) + " versus " + element);
                }
                entries.put(id, element);
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("ENTITY_ELEMENTS entry " + (index + 1) + ": " + e.getMessage(), e);
            }
        }
        this.entries = Collections.unmodifiableMap(entries);
    }

    public String get(String entity) {
        return this.entries.get(entity);
    }
}
