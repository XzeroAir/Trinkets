package xzeroair.trinkets.util.rules;

import xzeroair.trinkets.util.damage.DamageClassification;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;

import java.io.IOException;
import java.io.StringReader;
import java.math.BigDecimal;
import java.util.*;
import java.util.function.Predicate;

/** Shared rule JSON parsing, validation and entity-condition definitions. */
public final class RuleJson {

    public static final String SUBJECT = "subject", INHERIT = "rule:inherit", RECEIVER = "entity:receiver";
    public static final List<String> ELEMENTS = Collections.unmodifiableList(Arrays.asList("Neutral", "Fire", "Ice", "Lightning", "Light", "Dark", "Water", "Earth", "Air", "Poison", "Void", "Wood"));
    public static final List<String> ROLES = Collections.unmodifiableList(Arrays.asList("receiver", "attacker", "immediate"));
    public static final List<String> SLOTS = Collections.unmodifiableList(Arrays.asList("mainhand", "offhand", "head", "chest", "legs", "feet"));

    public static String subject(JsonObject value, String parent) {
        if (value.has(SUBJECT) && value.has("role")) {
            throw new IllegalArgumentException("Use subject or role, not both");
        }
        String subject = value.has(SUBJECT) ? string(value.get(SUBJECT), SUBJECT) : value.has("role") ? "entity:" + entityRole(value.get("role")) : RECEIVER;
        if (subject.equals(INHERIT)) {
            subject = parent;
        }
        String[] parts = subject.split(":", -1);
        if (parts.length == 2) {
            if ((parts[0].equals("entity") || parts[0].equals("block")) && ROLES.contains(parts[1])) {
                return subject;
            }
            String[] item = parts[1].split("\\.", -1);
            if (parts[0].equals("item") && item.length == 2 && ROLES.contains(item[0]) && SLOTS.contains(item[1])) {
                return subject;
            }
        }
        throw new IllegalArgumentException("Unknown typed subject: " + subject);
    }

    private RuleJson() {
    }

    /** Recognizes JSON object entries without passing them to legacy readers. */
    public static boolean isObjectEntry(String text) {
        if (text == null) {
            return false;
        }
        String entry = text.trim();
        return entry.startsWith("{") || entry.startsWith("\"");
    }

    /** A leading # marks an inactive reference row, not executable JSON. */
    public static boolean isReference(String text) {
        return text != null && text.trim().startsWith("#");
    }

    public static JsonObject read(String text) {
        if (text == null) {
            throw new IllegalArgumentException("Expected a JSON object");
        }
        text = text.trim();
        // Only outer object entries may omit delimiters. Nested JSON stays strict.
        if (text.startsWith("\"")) {
            text = "{" + text + "}";
        }
        try (JsonReader reader = new JsonReader(new StringReader(text))) {
            reader.setLenient(false);
            JsonElement value = read(reader);
            if (reader.peek() != JsonToken.END_DOCUMENT) {
                throw new IllegalArgumentException("Trailing JSON data");
            }
            return object(value, "rule");
        } catch (IOException | IllegalStateException e) {
            throw new IllegalArgumentException("Invalid damage JSON: " + e.getMessage(), e);
        }
    }

    private static JsonElement read(JsonReader reader) throws IOException {
        switch (reader.peek()) {
            case BEGIN_OBJECT:
                JsonObject object = new JsonObject();
                reader.beginObject();
                while (reader.hasNext()) {
                    String key = reader.nextName();
                    if (object.has(key)) {
                        throw new IllegalArgumentException("Duplicate key at " + reader.getPath() + ": " + key);
                    }
                    object.add(key, read(reader));
                }
                reader.endObject();
                return object;
            case BEGIN_ARRAY:
                JsonArray array = new JsonArray();
                reader.beginArray();
                while (reader.hasNext()) array.add(read(reader));
                reader.endArray();
                return array;
            case STRING:
                return new JsonPrimitive(reader.nextString());
            case NUMBER:
                return new JsonPrimitive(new BigDecimal(reader.nextString()));
            case BOOLEAN:
                return new JsonPrimitive(reader.nextBoolean());
            default:
                throw new IllegalArgumentException("Expected a non-null JSON value at " + reader.getPath());
        }
    }

    public static JsonObject object(JsonElement value, String path) {
        if (value == null || !value.isJsonObject()) {
            throw new IllegalArgumentException(path + " must be an object");
        }
        return value.getAsJsonObject();
    }

    public static void fields(JsonObject value, String... allowed) {
        Set<String> names = new HashSet<>(Arrays.asList(allowed));
        for (Map.Entry<String, JsonElement> entry : value.entrySet()) {
            if (!names.contains(entry.getKey())) {
                throw new IllegalArgumentException("Unknown field: " + entry.getKey());
            }
        }
    }

    public static String string(JsonElement value, String path) {
        if (value == null || !value.isJsonPrimitive() || !value.getAsJsonPrimitive().isString() || value.getAsString()
                .isEmpty()) {
            throw new IllegalArgumentException(path + " must be a nonempty string");
        }
        return value.getAsString();
    }

    public static String registry(JsonElement value, String path) {
        String id = string(value, path);
        if (!id.matches("[a-z0-9_.-]+:[a-z0-9_./-]+")) {
            throw new IllegalArgumentException(path + " requires an exact registry ID");
        }
        return id;
    }

    public static double number(JsonElement value, String path, double maximum) {
        if (value == null || !value.isJsonPrimitive() || !value.getAsJsonPrimitive().isNumber()) {
            throw new IllegalArgumentException(path + " must be a number");
        }
        double number = value.getAsDouble();
        if (!Double.isFinite(number) || number < 0D || number > maximum) {
            throw new IllegalArgumentException(path + " is outside 0.." + maximum);
        }
        return number;
    }

    public static int integer(JsonElement value, String path, int minimum) {
        double number = number(value, path, Integer.MAX_VALUE);
        if (number < minimum || number != Math.rint(number)) {
            throw new IllegalArgumentException(path + " must be an integer >= " + minimum);
        }
        return (int) number;
    }

    /** Shares tag syntax while damage flags and potion labels use their own matching rules. */
    public static final class Tags {

        private final List<Tag> all = new ArrayList<>();
        private final List<Tag> any = new ArrayList<>();
        private final List<Tag> none = new ArrayList<>();
        private final String category;

        public Tags(JsonElement value) {
            if (value != null) {
                JsonObject groups = object(value, "tags");
                fields(groups, "all", "any", "none");
                if (groups.entrySet().isEmpty()) {
                    throw new IllegalArgumentException("tags cannot be empty");
                }
                this.read(groups, "all", this.all);
                this.read(groups, "any", this.any);
                this.read(groups, "none", this.none);
                for (Tag tag : this.none) {
                    if (this.contains(this.all, tag.label, false) || this.any.size() == 1 && this.contains(this.any, tag.label, false)) {
                        throw new IllegalArgumentException("Conflicting tag: " + tag.label);
                    }
                }
            }
            Tag single = this.all.size() == 1 && this.any.isEmpty() ? this.all.get(0) : this.any.size() == 1 && this.all.isEmpty() ? this.any.get(0) : null;
            this.category = this.none.isEmpty() && single != null && !single.negated ? single.label : "Any";
        }

        private void read(JsonObject groups, String group, List<Tag> target) {
            if (!groups.has(group)) {
                return;
            }
            JsonElement values = groups.get(group);
            if (!values.isJsonArray() || values.getAsJsonArray().size() == 0) {
                throw new IllegalArgumentException("tags." + group + " must be nonempty");
            }
            for (JsonElement value : values.getAsJsonArray()) {
                boolean negated = group.equals("any") && value.isJsonObject();
                if (negated) {
                    fields(value.getAsJsonObject(), "not");
                }
                String label = string(negated ? value.getAsJsonObject().get("not") : value, "tags." + group);
                if (!DamageClassification.isCategory(label)) {
                    throw new IllegalArgumentException("Unknown tag: " + label);
                }
                if (this.contains(target, label, negated)) {
                    throw new IllegalArgumentException("Duplicate tag: " + label);
                }
                target.add(new Tag(label, negated));
            }
        }

        private boolean contains(List<Tag> tags, String label, boolean negated) {
            for (Tag tag : tags)
                if (tag.label.equals(label) && tag.negated == negated) {
                    return true;
                }
            return false;
        }

        public boolean isEmpty() {
            return this.all.isEmpty() && this.any.isEmpty() && this.none.isEmpty();
        }

        public String category() {
            return this.category;
        }

        public boolean matchesDamage(Predicate<String> flags) {
            return this.matches(flags, null);
        }

        public boolean matches(Set<String> labels) {
            return this.matches(null, labels);
        }

        private boolean matches(Predicate<String> flags, Set<String> labels) {
            for (Tag tag : this.all)
                if (!tag.present(flags, labels)) {
                    return false;
                }
            for (Tag tag : this.none)
                if (tag.present(flags, labels)) {
                    return false;
                }
            if (this.any.isEmpty()) {
                return true;
            }
            for (Tag tag : this.any)
                if (tag.present(flags, labels) != tag.negated) {
                    return true;
                }
            return false;
        }

        private static final class Tag {

            private final String label, damageFlag;
            private final boolean negated;

            private Tag(String label, boolean negated) {
                this.label = label;
                this.damageFlag = "is" + label;
                this.negated = negated;
            }

            private boolean present(Predicate<String> flags, Set<String> labels) {
                return flags == null ? labels.contains(this.label) : flags.test(this.damageFlag);
            }
        }
    }

    /** Supplies entity values for rule conditions. */
    public interface EntityInput {

        double number(String input, String name, boolean percent);

        Boolean test(String input, String name);

        default EntityInput subject(String subject) {
            return subject.startsWith("entity:") ? this.role(subject.substring(7)) : null;
        }

        default Boolean nbt(List<Object> path, boolean exists, JsonPrimitive value) {
            return null;
        }

        default EntityInput role(String role) {
            return role.equals("receiver") ? this : null;
        }

        default Boolean test(String input, String name, String slot) {
            return slot == null ? this.test(input, name) : null;
        }
    }

    public static double signed(JsonElement value, String path) {
        if (value == null || !value.isJsonPrimitive() || !value.getAsJsonPrimitive()
                .isNumber() || !Double.isFinite(value.getAsDouble())) {
            throw new IllegalArgumentException(path + " must be a finite number");
        }
        return value.getAsDouble();
    }

    public static boolean bool(JsonElement value, String path) {
        if (value == null || !value.isJsonPrimitive() || !value.getAsJsonPrimitive().isBoolean()) {
            throw new IllegalArgumentException(path + " must be a boolean");
        }
        return value.getAsBoolean();
    }

    /** Prepared condition trees. Unavailable entity data cannot match through negation. */
    public static class EntityConditions {

        protected List<EntityConditions> entries = new ArrayList<>();
        protected EntityCondition condition;
        protected String operator = "all";

        public EntityConditions(JsonElement value) {
            this(value, RECEIVER);
        }

        public EntityConditions(JsonElement value, String parent) {
            if (value == null) {
                return;
            }
            JsonObject group = object(value, "entity condition");
            String subject = subject(group, parent);
            if (group.has("label")) {
                this.condition = new EntityCondition(group, subject);
                return;
            }
            fields(group, "all", "any", "not", SUBJECT);
            int operators = 0;
            for (String key : Arrays.asList("all", "any", "not"))
                if (group.has(key)) {
                    this.operator = key;
                    operators++;
                }
            if (operators != 1) {
                throw new IllegalArgumentException("entity group requires exactly one of all, any or not");
            }
            JsonElement children = group.get(this.operator);
            if (this.operator.equals("not")) {
                this.entries.add(new EntityConditions(object(children, "not condition"), subject));
                return;
            }
            if (!children.isJsonArray() || children.getAsJsonArray().size() == 0) {
                throw new IllegalArgumentException("entity group must be a nonempty array");
            }
            for (JsonElement entry : children.getAsJsonArray())
                this.entries.add(new EntityConditions(object(entry, "entity condition"), subject));
        }

        public boolean isEmpty() {
            return this.condition == null && this.entries.isEmpty();
        }

        public boolean matches(EntityInput entity) {
            return Boolean.TRUE.equals(this.evaluate(entity));
        }

        protected Boolean evaluate(EntityInput entity) {
            if (this.condition != null) {
                return this.condition.evaluate(entity);
            }
            if (this.operator.equals("not")) {
                Boolean result = this.entries.get(0).evaluate(entity);
                return result == null ? null : !result;
            }
            boolean any = this.operator.equals("any"), missing = false;
            for (EntityConditions entry : this.entries) {
                Boolean result = entry.evaluate(entity);
                if (result == null) {
                    missing = true;
                } else if (result == any) {
                    return any;
                }
            }
            return missing ? null : !any;
        }

        public void validateAttribute(String attribute) {
            if (this.condition != null) {
                this.condition.validateAttribute(attribute);
            }
            for (EntityConditions entry : this.entries) entry.validateAttribute(attribute);
        }
    }

    protected static class Input {

        protected String input, name;
        protected boolean percent, predicate;

        protected Input(JsonObject value) {
            this.input = string(value.get("label"), "label");
            if (this.input.equals("nbt")) {
                this.predicate = true;
                return;
            }
            if (!Arrays.asList("biome", "biomeType", "dimension", "y", "attribute", "health", "food", "water", "mana", "potion", "gender", "state", "season", "temperature", "oxygen", "race", "level", "fallDistance", "light", "timeOfDay", "equipmentWeight", "weather", "equipment", "element", "id", "count", "metadata")
                    .contains(this.input)) {
                throw new IllegalArgumentException("Unknown entity label: " + this.input);
            }
            this.predicate = this.input.equals("biome") || this.input.equals("biomeType") || this.input.equals("potion") || this.input.equals("gender") || this.input.equals("state") || this.input.equals("season") || this.input.equals("weather") || this.input.equals("equipment") || this.input.equals("element") || this.input.equals("race") || this.input.equals("id");
            boolean named = this.predicate || this.input.equals("attribute");
            if (this.predicate && value.has("equals") == value.has("notEquals")) {
                throw new IllegalArgumentException("Choose exactly one of equals or notEquals");
            }
            String selector = this.predicate ? value.has("notEquals") ? "notEquals" : "equals" : "name";
            this.name = named ? string(value.get(selector), selector) : null;
            if (this.input.equals("element") && !ELEMENTS.contains(this.name)) {
                throw new IllegalArgumentException("Unknown entity element: " + this.name);
            }
            if (this.input.equals("id") || this.input.equals("race")) {
                registry(value.get(selector), selector);
            }
            if ((value.has("equals") || value.has("notEquals")) && !this.predicate) {
                throw new IllegalArgumentException("equals/notEquals require a named predicate");
            }
            if (value.has("name") && !this.input.equals("attribute")) {
                throw new IllegalArgumentException("name requires an attribute label");
            }
            if (this.input.equals("season") && !Arrays.asList("SPRING", "SUMMER", "AUTUMN", "WINTER")
                    .contains(this.name)) {
                throw new IllegalArgumentException("season requires SPRING, SUMMER, AUTUMN or WINTER");
            }
            if (this.input.equals("weather") && !Arrays.asList("raining", "thundering").contains(this.name)) {
                throw new IllegalArgumentException("weather requires raining or thundering");
            }
            if (this.input.equals("gender") && !Arrays.asList("Normal", "Male", "Female").contains(this.name)) {
                throw new IllegalArgumentException("gender requires Normal, Male or Female");
            }
            if (this.input.equals("state") && !Arrays.asList("inWater", "inLava", "inFluid", "onGround", "flying", "gliding", "swimming", "sprinting", "sneaking", "riding", "beingRidden", "onLadder", "climbing", "burning", "wet", "usingItem", "blocking", "drawingBow", "sleeping", "underOpenSky", "rainingAtEntity", "mainhandEmpty", "offhandEmpty", "emptyHands", "equipmentWeightExempt")
                    .contains(this.name)) {
                throw new IllegalArgumentException("Unknown entity state: " + this.name);
            }
            if (this.input.equals("biome") || this.input.equals("potion") || this.input.equals("equipment")) {
                registry(value.get(selector), selector);
            }
            if (this.input.equals("biomeType") && !this.name.matches("[A-Z][A-Z0-9_]*")) {
                throw new IllegalArgumentException("biomeType requires an uppercase Forge dictionary type");
            }
            this.percent = value.has("percent") && bool(value.get("percent"), "percent");
            if (value.has("percent") && !Arrays.asList("health", "food", "water", "mana").contains(this.input)) {
                throw new IllegalArgumentException("percent requires health, food, water or mana");
            }
        }

        protected double value(EntityInput entity) {
            return entity == null ? Double.NaN : entity.number(this.input, this.name, this.percent);
        }

        protected void validateAttribute(String attribute) {
            boolean feedback = this.input.equals("attribute") && attribute.equals(this.name) || this.input.equals("health") && attribute.equals("generic.maxHealth") || this.input.equals("mana") && (attribute.equals("xat.entityMagic.maxMana") || attribute.equals("xat.entityMagic.affinity") || attribute.equals("xat.entityMagic.regen") || attribute.equals("xat.entityMagic.regen.cooldown")) || this.input.equals("food") && (attribute.equals("generic.hunger") || attribute.equals("generic.maxFood")) || this.input.equals("water") && (attribute.equals("generic.thirst") || attribute.equals("generic.maxWater"));
            if (feedback) {
                throw new IllegalArgumentException("Attribute " + attribute + " cannot depend on its own " + this.input + " input");
            }
        }
    }

    protected static class EntityCondition extends Input {

        protected boolean inverted;
        protected String subject;
        protected List<Object> path;
        protected boolean exists = true;
        protected JsonPrimitive nbtValue;
        protected String op;
        protected String slot;
        protected double threshold, minimum = -Double.MAX_VALUE, maximum = Double.MAX_VALUE;

        protected EntityCondition(JsonObject value, String subject) {
            super(value);
            this.subject = subject;
            boolean item = subject.startsWith("item:"), block = subject.startsWith("block:");
            if ((item || block) && !Arrays.asList("id", "nbt", "count", "metadata")
                    .contains(this.input) || !item && (this.input.equals("count") || this.input.equals("metadata")) || block && (this.input.equals("count") || this.input.equals("metadata"))) {
                throw new IllegalArgumentException("Label " + this.input + " is not available for " + subject);
            }
            this.inverted = value.has("notEquals");
            if (this.input.equals("nbt")) {
                fields(value, SUBJECT, "role", "label", "path", "exists", "value");
                JsonElement path = value.get("path");
                if (path == null || !path.isJsonArray() || path.getAsJsonArray().size() == 0) {
                    throw new IllegalArgumentException("nbt.path requires nonempty keys/indices");
                }
                this.path = new ArrayList<>();
                for (JsonElement part : path.getAsJsonArray()) {
                    if (part.isJsonPrimitive() && part.getAsJsonPrimitive().isString()) {
                        this.path.add(string(part, "nbt.path key"));
                    } else {
                        this.path.add(integer(part, "nbt.path index", 0));
                    }
                }
                this.exists = !value.has("exists") || bool(value.get("exists"), "exists");
                if (value.has("value")) {
                    if (!this.exists || !value.get("value").isJsonPrimitive()) {
                        throw new IllegalArgumentException("nbt.value requires exists:true and a scalar");
                    }
                    this.nbtValue = value.getAsJsonPrimitive("value");
                    if (this.nbtValue.isNumber()) {
                        signed(this.nbtValue, "nbt.value");
                    }
                }
                return;
            }
            fields(value, "label", "equals", "notEquals", "name", "percent", "op", "value", "min", "max", "slot", "role", SUBJECT);
            if (value.has("slot")) {
                if (!this.input.equals("equipment")) {
                    throw new IllegalArgumentException("slot requires equipment");
                }
                this.slot = string(value.get("slot"), "slot");
                if (!Arrays.asList("mainhand", "offhand", "head", "chest", "legs", "feet").contains(this.slot)) {
                    throw new IllegalArgumentException("Unknown equipment slot: " + this.slot);
                }
            }
            if (this.predicate) {
                if (value.has("op") || value.has("value") || value.has("min") || value.has("max")) {
                    throw new IllegalArgumentException("Named predicates do not accept numeric comparisons");
                }
            } else if (value.has("op")) {
                if (value.has("min") || value.has("max")) {
                    throw new IllegalArgumentException("Use comparison or range, not both");
                }
                this.op = string(value.get("op"), "op");
                if (!Arrays.asList(">", ">=", "<", "<=", "==", "!=").contains(this.op)) {
                    throw new IllegalArgumentException("Invalid entity comparison operator");
                }
                this.threshold = signed(value.get("value"), "value");
            } else {
                if (value.has("value") || !value.has("min") && !value.has("max")) {
                    throw new IllegalArgumentException("Numeric input requires op/value or inclusive min/max");
                }
                if (value.has("min")) {
                    this.minimum = signed(value.get("min"), "min");
                }
                if (value.has("max")) {
                    this.maximum = signed(value.get("max"), "max");
                }
                if (this.maximum < this.minimum) {
                    throw new IllegalArgumentException("Conflicting entity range");
                }
            }
        }

        protected boolean matches(EntityInput entity) {
            return Boolean.TRUE.equals(this.evaluate(entity));
        }

        protected Boolean evaluate(EntityInput entity) {
            entity = entity == null ? null : entity.subject(this.subject);
            if (entity == null) {
                return null;
            }
            boolean match;
            if (this.path != null) {
                Boolean actual = entity.nbt(this.path, this.exists, this.nbtValue);
                return actual == null ? null : actual != this.inverted;
            } else if (this.predicate) {
                Boolean actual = entity.test(this.input, this.name, this.slot);
                if (actual == null) {
                    return null;
                }
                match = actual;
            } else {
                double actual = this.value(entity);
                if (!Double.isFinite(actual)) {
                    return null;
                }
                if (this.op == null) {
                    match = actual >= this.minimum && actual <= this.maximum;
                } else {
                    switch (this.op) {
                        case ">":
                            match = actual > this.threshold;
                            break;
                        case ">=":
                            match = actual >= this.threshold;
                            break;
                        case "<":
                            match = actual < this.threshold;
                            break;
                        case "<=":
                            match = actual <= this.threshold;
                            break;
                        case "==":
                            match = actual == this.threshold;
                            break;
                        default:
                            match = actual != this.threshold;
                    }
                }
            }
            return match != this.inverted;
        }
    }

    public static String entityRole(JsonElement value) {
        String role = string(value, "entity role");
        if (!ROLES.contains(role)) {
            throw new IllegalArgumentException("Unknown entity role: " + role);
        }
        return role;
    }

    /** Evaluates a prepared fixed value or linear mapping against current data. */
    public static class Strength {

        protected Input input;
        protected double fixed, low, high, start, end;
        protected boolean clamp = true;

        public Strength(JsonElement value, boolean signed, double maximum) {
            if (value != null && value.isJsonObject()) {
                JsonObject map = value.getAsJsonObject();
                fields(map, "label", "name", "percent", "inputRange", "outputRange", "clamp");
                this.clamp = !map.has("clamp") || bool(map.get("clamp"), "clamp");
                if (!this.clamp && !signed) {
                    throw new IllegalArgumentException("Unclamped scaling requires a signed amount");
                }
                this.input = new Input(map);
                if (this.input.predicate) {
                    throw new IllegalArgumentException("Scaling requires a numeric input");
                }
                JsonArray bounds = this.pair(map.get("inputRange"), "inputRange");
                this.low = RuleJson.signed(bounds.get(0), "inputRange[0]");
                this.high = RuleJson.signed(bounds.get(1), "inputRange[1]");
                if (this.high <= this.low || !Double.isFinite(this.high - this.low)) {
                    throw new IllegalArgumentException("Scaling input bounds must increase with finite span");
                }
                JsonArray output = this.pair(map.get("outputRange"), "outputRange");
                this.start = this.output(output.get(0), signed, maximum);
                this.end = this.output(output.get(1), signed, maximum);
            } else {
                this.fixed = this.output(value, signed, maximum);
            }
        }

        private JsonArray pair(JsonElement value, String path) {
            if (value == null || !value.isJsonArray() || value.getAsJsonArray().size() != 2) {
                throw new IllegalArgumentException(path + " requires two endpoints");
            }
            return value.getAsJsonArray();
        }

        private double output(JsonElement value, boolean signed, double maximum) {
            double output = signed ? RuleJson.signed(value, "strength") : number(value, "strength", maximum);
            if (Math.abs(output) > maximum) {
                throw new IllegalArgumentException("Strength exceeds " + maximum);
            }
            return output;
        }

        public boolean isDynamic() {
            return this.input != null;
        }

        public double value(EntityInput entity) {
            if (this.input == null) {
                return this.fixed;
            }
            double value = this.input.value(entity);
            if (!Double.isFinite(value)) {
                return Double.NaN;
            }
            double ratio = (value - this.low) / (this.high - this.low);
            if (this.clamp) {
                ratio = Math.max(0D, Math.min(1D, ratio));
            }
            return (1D - ratio) * this.start + ratio * this.end;
        }

        public void validateAttribute(String attribute) {
            if (this.input != null) {
                this.input.validateAttribute(attribute);
            }
        }
    }

    public static List<String> strings(JsonElement value, String path) {
        if (value == null || !value.isJsonArray() || value.getAsJsonArray().size() == 0) {
            throw new IllegalArgumentException(path + " must be a nonempty array");
        }
        List<String> result = new ArrayList<>();
        for (JsonElement entry : value.getAsJsonArray()) {
            String name = string(entry, path);
            if (result.contains(name)) {
                throw new IllegalArgumentException(path + " contains duplicate " + name);
            }
            result.add(name);
        }
        return result;
    }
}
