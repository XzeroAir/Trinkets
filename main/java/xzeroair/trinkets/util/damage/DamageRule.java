package xzeroair.trinkets.util.damage;

import xzeroair.trinkets.util.rules.RuleJson;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import javax.annotation.Nullable;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;

/** Parses damage conditions and effects for later matching against a hit. */
final class DamageRule {

    private static final Map<String, Optional<DamageRule>> CACHE = new ConcurrentHashMap<>();
    final int stage;
    final String damage;
    final double adjustment;
    final boolean healExcess;
    final boolean immune;
    final boolean cancel;
    final double conversion;
    final boolean converts;
    final boolean incomingOverheal;
    private final IdCondition damageCondition;
    private final IdCondition attacker;
    private final IdCondition immediate;
    private final String element;
    private final RuleJson.Tags tags;
    private final float amount;
    private final String comparison;
    private final boolean hasEffect;
    final RuleJson.EntityConditions entity;
    final RuleJson.Strength strength;
    final boolean affectBypassingDamage;
    private final double sign;

    static DamageRule parseCached(String text) {
        return text == null || RuleJson.isReference(text) ? null : CACHE.computeIfAbsent(text, rule -> {
            try {
                return Optional.of(new DamageRule(RuleJson.read(rule)));
            } catch (IllegalArgumentException e) {
                java.util.logging.Logger.getLogger("xat.damage")
                        .warning("Rejected damage rule: " + e.getMessage() + " in " + rule);
                return Optional.empty();
            }
        }).orElse(null);
    }

    static void clearCache() {
        if (!CACHE.isEmpty()) {
            CACHE.clear();
        }
    }

    static DamageRule parse(String text) {
        if (RuleJson.isReference(text)) {
            return null;
        }
        try {
            return new DamageRule(RuleJson.read(text));
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    DamageRule(JsonObject root) {
        RuleJson.fields(root, "attack", "conditions", "stage", "effect", "affectBypassingDamage");
        this.affectBypassingDamage = root.has("affectBypassingDamage") && RuleJson.bool(root.get("affectBypassingDamage"), "affectBypassingDamage");
        this.stage = root.has("stage") ? Arrays.asList("attack", "hurt", "damage")
                .indexOf(RuleJson.string(root.get("stage"), "stage")) : -1;
        if (root.has("stage") && this.stage < 0) {
            throw new IllegalArgumentException("stage must be attack, hurt or damage; omit for base");
        }
        JsonObject conditions = root.has("conditions") ? RuleJson.object(root.get("conditions"), "conditions") : new JsonObject();
        RuleJson.fields(conditions, "entity");
        this.entity = new RuleJson.EntityConditions(conditions.get("entity"));
        JsonObject attack = RuleJson.object(root.get("attack"), "attack");
        RuleJson.fields(attack, "damage", "attacker", "immediate", "element", "tags", "amount");
        this.damageCondition = new IdCondition(attack.get("damage"), false);
        this.damage = this.damageCondition.excluded.isEmpty() ? this.damageCondition.id : "!excluded";
        this.attacker = attack.has("attacker") ? new IdCondition(attack.get("attacker"), true) : null;
        this.immediate = attack.has("immediate") ? new IdCondition(attack.get("immediate"), true) : null;
        this.element = attack.has("element") ? RuleJson.string(attack.get("element"), "element") : null;
        if (this.element != null && !knownElement(this.element)) {
            throw new IllegalArgumentException("Unknown element: " + this.element);
        }
        this.tags = new RuleJson.Tags(attack.get("tags"));
        if (attack.has("amount")) {
            JsonObject threshold = RuleJson.object(attack.get("amount"), "amount");
            RuleJson.fields(threshold, "op", "value");
            this.comparison = RuleJson.string(threshold.get("op"), "amount.op");
            if (!Arrays.asList(">", ">=", "<", "<=").contains(this.comparison)) {
                throw new IllegalArgumentException("Invalid amount operator");
            }
            this.amount = (float) RuleJson.number(threshold.get("value"), "amount.value", Float.MAX_VALUE);
        } else {
            this.comparison = null;
            this.amount = 0F;
        }
        this.hasEffect = root.has("effect");
        JsonObject effect = this.hasEffect ? RuleJson.object(root.get("effect"), "effect") : new JsonObject();
        RuleJson.fields(effect, "cancel", "type", "percent", "healBasis");
        boolean cancellation = effect.has("cancel");
        String type;
        if (cancellation) {
            JsonElement value = effect.get("cancel");
            if (effect.entrySet().size() != 1 || !value.isJsonPrimitive() || !value.getAsJsonPrimitive().isBoolean()) {
                throw new IllegalArgumentException("Cancellation requires only an unquoted boolean cancel");
            }
            type = value.getAsBoolean() ? "cancel" : "none";
        } else {
            type = this.hasEffect ? RuleJson.string(effect.get("type"), "effect.type") : "predicate";
            if (!Arrays.asList("predicate", "resist", "weak", "heal", "healExcess", "convert", "immune")
                    .contains(type) || this.hasEffect && type.equals("predicate")) {
                throw new IllegalArgumentException("Unknown effect: " + type);
            }
        }
        boolean numeric = Arrays.asList("resist", "weak", "heal", "convert").contains(type);
        if (!numeric && effect.has("percent")) {
            throw new IllegalArgumentException("percent requires a numeric effect");
        }
        this.strength = numeric ? new RuleJson.Strength(effect.get("percent"), false, type.equals("convert") ? 100D : Double.MAX_VALUE) : null;
        double percent = numeric && !this.strength.isDynamic() ? this.strength.value(null) / 100D : 0D;
        this.sign = type.equals("weak") ? 1D : type.equals("resist") || type.equals("heal") ? -1D : 0D;
        this.adjustment = type.equals("weak") ? percent : type.equals("resist") || type.equals("heal") ? -percent : 0D;
        this.healExcess = type.equals("heal") || type.equals("healExcess");
        this.immune = type.equals("immune");
        this.cancel = type.equals("cancel");
        this.converts = type.equals("convert");
        this.conversion = this.converts ? percent : 0D;
        String basis = effect.has("healBasis") ? RuleJson.string(effect.get("healBasis"), "effect.healBasis") : "armor";
        if (!Arrays.asList("armor", "incoming").contains(basis) || effect.has("healBasis") && !this.healExcess) {
            throw new IllegalArgumentException("healBasis requires heal/healExcess and armor/incoming");
        }
        this.incomingOverheal = basis.equals("incoming");
        if (this.stage >= 0 && !this.hasEffect || this.stage == 0 && (this.immune || this.converts) || this.cancel && this.stage < 0 || (this.immune || this.cancel) && (this.damage.equals("*") || !this.damageCondition.excluded.isEmpty()) && !(this.immune && this.stage == -1 && !this.category()
                .equals("Any"))) {
            throw new IllegalArgumentException("Invalid stage/terminal/conversion combination");
        }
    }

    boolean matches(int event, String damageId, float incoming, @Nullable String trueSource, @Nullable String directSource, Predicate<String> classifier, @Nullable String defenderElement) {
        return this.matches(event, damageId, incoming, trueSource, directSource, classifier, defenderElement, null);
    }

    boolean matches(int event, String damageId, float incoming, String trueSource, String directSource, Predicate<String> classifier, String defenderElement, RuleJson.EntityInput entity) {
        if (this.stage >= 0 && this.stage != event || !this.damageCondition.matches(damageId) || this.attacker != null && !this.attacker.matches(trueSource) || this.immediate != null && !this.immediate.matches(directSource) || this.element != null && !this.element.equals(defenderElement)) {
            return false;
        }
        if (this.comparison != null) {
            switch (this.comparison) {
                case ">":
                    if (!(incoming > this.amount)) {
                        return false;
                    }
                    break;
                case ">=":
                    if (!(incoming >= this.amount)) {
                        return false;
                    }
                    break;
                case "<":
                    if (!(incoming < this.amount)) {
                        return false;
                    }
                    break;
                case "<=":
                    if (!(incoming <= this.amount)) {
                        return false;
                    }
                    break;
                default:
                    return false;
            }
        }
        return this.tags.matchesDamage(classifier) && this.entity.matches(entity);
    }

    double strength(RuleJson.EntityInput entity) {
        return this.strength == null ? 0D : this.strength.value(entity) / 100D;
    }

    double adjustment(double strength) {
        return this.sign * strength;
    }

    String category() {
        return this.tags.category();
    }

    String attributeCategory() {
        String category = this.numericCategory();
        return this.stage == -1 && this.hasEffect && !this.converts && DamageClassification.CATEGORIES.contains(category) ? category : null;
    }

    String numericCategory() {
        return this.entity.isEmpty() && (this.strength == null || !this.strength.isDynamic()) && !this.affectBypassingDamage && this.damage.equals("*") && this.attacker == null && this.immediate == null && this.element == null && this.comparison == null && !this.immune && !this.cancel && !this.category()
                .equals("Any") ? this.category() : null;
    }

    boolean isAbsoluteAtStage(int event) {
        return this.cancel || this.immune;
    }

    boolean isEventRule() {
        return this.hasEffect;
    }

    boolean isBaseRule() {
        return this.stage == -1 && this.hasEffect && !this.immune;
    }

    private static class IdCondition {

        String id;
        Set<String> excluded = new HashSet<>();

        IdCondition(JsonElement value, boolean entity) {
            if (value != null && value.isJsonObject()) {
                JsonObject condition = value.getAsJsonObject();
                RuleJson.fields(condition, "exclude");
                this.excluded.addAll(RuleJson.strings(condition.get("exclude"), "exclude"));
                for (String name : this.excluded) this.validate(name, entity, false);
            } else {
                this.id = RuleJson.string(value, "ID condition");
                this.validate(this.id, entity, !entity);
            }
        }

        void validate(String value, boolean entity, boolean wildcard) {
            if (wildcard && value.equals("*")) {
                return;
            }
            if (!value.matches(entity ? "[a-z0-9_.-]+:[a-z0-9_./-]+" : "[A-Za-z0-9_.:-]+")) {
                throw new IllegalArgumentException("Invalid exact ID: " + value);
            }
        }

        boolean matches(String actual) {
            return !this.excluded.isEmpty() ? !this.excluded.contains(actual) : this.id.equals("*") || this.id.equals(actual);
        }
    }

    static float combine(double... adjustments) {
        double multiplier = 1D;
        for (double adjustment : adjustments) multiplier += adjustment;
        return (float) Math.max(0D, Math.min(Float.MAX_VALUE, multiplier));
    }

    static boolean eligibleAttackHealing(float incoming) {
        return Float.isFinite(incoming) && incoming >= 1F;
    }

    static Resolution resolve(double adjustment, boolean healExcess) {
        double healing = healExcess && adjustment < -1D ? -1D - adjustment : 0D;
        return new Resolution(combine(adjustment), (float) Math.min(Float.MAX_VALUE, healing));
    }

    static final class Resolution {

        final float multiplier, healFraction;

        private Resolution(float multiplier, float healFraction) {
            this.multiplier = multiplier;
            this.healFraction = healFraction;
        }
    }

    private static boolean knownElement(String element) {
        return Arrays.asList("eleFire", "eleIce", "eleLightning", "eleLight", "eleDark", "eleWater", "eleEarth", "eleAir", "elePoison", "eleVoid", "eleWood", "eleNeutral")
                .contains(element);
    }
}
