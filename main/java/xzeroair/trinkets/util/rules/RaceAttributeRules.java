package xzeroair.trinkets.util.rules;

import xzeroair.trinkets.util.config.ConfigHelper;
import xzeroair.trinkets.util.config.ConfigHelper.AttributeEntry;

import java.math.BigDecimal;
import java.util.*;

/** Resolves race attribute rules and summarizes their modifier amounts. */
public final class RaceAttributeRules {

    private static final Map<String, Definition> CACHE = new HashMap<>();
    private static final Definition INVALID = new Definition(null, -1);

    private RaceAttributeRules() {
    }

    public static void clearCache() {
        if (!CACHE.isEmpty()) {
            CACHE.clear();
        }
    }

    public static Definition parse(String text) {
        if (text == null || text.trim().isEmpty()) {
            return INVALID;
        }
        return CACHE.computeIfAbsent(text, RaceAttributeRules::parseUncached);
    }

    private static Definition parseUncached(String text) {
        AttributeEntry entry = ConfigHelper.getAttributeEntry(text);
        return entry == null ? INVALID : new Definition(entry, -1);
    }

    public static List<AttributeEntry> resolve(String[] definitions, int gender) {
        return resolve(definitions, gender, null);
    }

    public static List<AttributeEntry> resolve(String[] definitions, int gender, RuleJson.EntityInput entity) {
        final List<AttributeEntry> result = new ArrayList<>();
        if (definitions != null) {
            for (String text : definitions) {
                final Definition definition = parse(text);
                if (definition.matches(gender)) {
                    AttributeEntry entry = definition.entry;
                    double amount = entry.getAmount(entity);
                    if (Double.isFinite(amount)) {
                        result.add(entry.isConditional() ? new AttributeEntry(entry.getAttribute(), amount, entry.getOperation(), entry.isSaved()) : entry);
                    }
                }
            }
        }
        return result;
    }

    /** One row per attribute; operations stay distinct, and OP2 factors multiply. */
    public static Map<String, BigDecimal[]> summarize(List<AttributeEntry> entries) {
        final Map<String, BigDecimal[]> rows = new LinkedHashMap<>();
        for (AttributeEntry entry : entries) {
            final BigDecimal[] values = rows.computeIfAbsent(entry.getAttribute(), key -> new BigDecimal[]{
                    BigDecimal.ZERO,
                    BigDecimal.ZERO,
                    BigDecimal.ONE
            });
            final BigDecimal amount = BigDecimal.valueOf(entry.getAmount());
            final int operation = entry.getOperation();
            values[operation] = operation == 2 ? values[operation].multiply(BigDecimal.ONE.add(amount)) : values[operation].add(amount);
        }
        for (BigDecimal[] values : rows.values()) {
            values[2] = values[2].subtract(BigDecimal.ONE);
        }
        rows.values().removeIf(values -> values[0].signum() == 0 && values[1].signum() == 0 && values[2].signum() == 0);
        return rows;
    }

    public static final class Definition {

        public final AttributeEntry entry;
        public final int gender;

        private Definition(AttributeEntry entry, int gender) {
            this.entry = entry;
            this.gender = gender;
        }

        public boolean matches(int selectedGender) {
            return this.entry != null && (this.gender == -1 || this.gender == selectedGender);
        }
    }
}
