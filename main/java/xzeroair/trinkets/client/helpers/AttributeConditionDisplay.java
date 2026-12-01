package xzeroair.trinkets.client.helpers;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import xzeroair.trinkets.util.ConstantsLang;
import xzeroair.trinkets.util.rules.RuleJson;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/** Formats attribute-rule conditions for display. */
public class AttributeConditionDisplay {

    public static String format(String definition, Function<String, String> translate) {
        if (definition == null || definition.isEmpty()) {
            return "";
        }
        try {
            JsonObject condition = RuleJson.read(definition);
            // If validation fails, show the original condition rather than an incomplete description.
            new RuleJson.EntityConditions(condition);
            return describe(condition, RuleJson.RECEIVER, translate);
        } catch (IllegalArgumentException e) {
            return definition;
        }
    }

    private static String describe(JsonObject condition, String parent, Function<String, String> translate) {
        String subject = RuleJson.subject(condition, parent);
        if (!condition.has("label")) {
            if (condition.has("not")) {
                return label("not", translate) + " (" + describe(condition.getAsJsonObject("not"), subject, translate) + ")";
            }
            String operator = condition.has("any") ? "any" : "all";
            List<String> entries = new ArrayList<>();
            for (JsonElement entry : condition.getAsJsonArray(operator)) {
                entries.add(describe(entry.getAsJsonObject(), subject, translate));
            }
            if (entries.size() == 1) {
                return entries.get(0);
            }
            return "(" + String.join(" " + label(operator, translate) + " ", entries) + ")";
        }
        String input = condition.get("label").getAsString();
        String name = input.equals("gender") ? translate.apply(ConstantsLang.TOOLTIP_GENDER) : label(input, translate);
        if (input.equals("attribute")) {
            String id = condition.get("name").getAsString();
            String key = "attribute.name." + id;
            String translated = translate.apply(key);
            name = translated.equals(key) ? id : translated;
        }
        String suffix = "";
        if (input.equals("nbt")) {
            name += " " + condition.get("path").toString();
            boolean exists = !condition.has("exists") || condition.get("exists").getAsBoolean();
            suffix = condition.has("value") ? " = " + condition.get("value")
                    .toString() : " " + label(exists ? "exists" : "absent", translate);
        } else if (condition.has("equals") || condition.has("notEquals")) {
            boolean inverted = condition.has("notEquals");
            suffix = (inverted ? " ≠ " : " = ") + condition.get(inverted ? "notEquals" : "equals").getAsString();
        } else {
            String unit = condition.has("percent") && condition.get("percent").getAsBoolean() ? "%" : "";
            if (condition.has("op")) {
                String operator = condition.get("op").getAsString();
                operator = operator.equals(">=") ? "≥" : operator.equals("<=") ? "≤" : operator.equals("!=") ? "≠" : operator.equals("==") ? "=" : operator;
                suffix = " " + operator + " " + number(condition.get("value")) + unit;
            } else if (condition.has("min") && condition.has("max")) {
                name = number(condition.get("min")) + unit + " ≤ " + name;
                suffix = " ≤ " + number(condition.get("max")) + unit;
            } else if (condition.has("min")) {
                suffix = " ≥ " + number(condition.get("min")) + unit;
            } else if (condition.has("max")) {
                suffix = " ≤ " + number(condition.get("max")) + unit;
            }
        }
        if (condition.has("slot")) {
            name += " (" + condition.get("slot").getAsString() + ")";
        }
        if (!subject.equals(RuleJson.RECEIVER)) {
            String key = ConstantsLang.STATS_CONDITION + "subject." + subject;
            String translated = translate.apply(key);
            name = (translated.equals(key) ? subject : translated) + ": " + name;
        }
        return name + suffix;
    }

    private static String number(JsonElement value) {
        return value.getAsBigDecimal().stripTrailingZeros().toPlainString();
    }

    private static String label(String name, Function<String, String> translate) {
        String key = ConstantsLang.STATS_CONDITION + name;
        String value = translate.apply(key);
        return value.equals(key) ? name : value;
    }
}
