package xzeroair.trinkets.util.rules;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.util.*;
import java.util.function.Consumer;
import java.util.function.DoubleSupplier;
import java.util.function.Supplier;

/** Parses shared actions and previews block traversal; callers apply changes. */
public class RuleActions {

    public static final String ACTIONS = "actions", STAGE = "stage", BYPASS = "bypassCancellation";

    public enum Stage {
        ATTACK,
        HURT,
        DAMAGE,
        DELAYED
    }

    /** Shares one source entry's action result within an event dispatch, never across the config. */
    public static class Gate {

        public double chance;

        public Gate(double chance) {
            this.chance = chance;
        }

        public boolean passes(DoubleSupplier random) {
            return this.chance > 0D && (this.chance >= 100D || random.getAsDouble() * 100D < this.chance);
        }
    }

    public static List<Node> read(JsonElement value) {
        return read(value, RuleJson.RECEIVER, null, false, true);
    }

    protected static List<Node> read(JsonElement value, String parent, Stage stage, boolean bypass, boolean top) {
        if (value == null || !value.isJsonArray() || value.getAsJsonArray().size() == 0) {
            throw new IllegalArgumentException("actions requires a nonempty array");
        }
        List<Node> nodes = new ArrayList<>();
        for (JsonElement entry : value.getAsJsonArray())
            nodes.add(new Node(RuleJson.object(entry, "action"), parent, stage, bypass, top));
        return Collections.unmodifiableList(nodes);
    }

    public static class Node {

        public String type, subject, id, nbt, placement, slot;
        public Stage stage;
        public boolean bypassCancellation, remove, prevent, accumulate;
        public float amount, cost;
        public int count, duration, amplifier;
        public Integer interval;
        public double chance = 100D;
        public double range, verticalRange;
        public Gate ruleChance;
        public RuleJson.EntityConditions conditions;
        public List<Node> actions = Collections.emptyList();
        /** Holds native data prepared by the caller, keeping Minecraft NBT out of parsing and previews. */
        public Object prepared;

        public Node(JsonObject root) {
            this(root, RuleJson.RECEIVER, null, false, true);
        }

        protected Node(JsonObject root, String parent, Stage stage, boolean bypass, boolean top) {
            // Owner scheduling is validated by the caller; keep it separate from combat stages.
            if (root.has("intervalTicks")) {
                this.interval = RuleJson.integer(root.get("intervalTicks"), "intervalTicks", 0);
            }
            this.subject = RuleJson.subject(root, parent);
            if (!this.subject.startsWith("entity:")) {
                throw new IllegalArgumentException("Actions require an entity subject");
            }
            this.stage = stage;
            this.bypassCancellation = bypass;
            if (!top && (root.has(STAGE) || root.has(BYPASS))) {
                throw new IllegalArgumentException("stage/bypassCancellation belong on a top-level action/block");
            }
            if (root.has(STAGE)) {
                String selected = RuleJson.string(root.get(STAGE), STAGE);
                if (!Arrays.asList("attack", "hurt", "damage", "delayed").contains(selected)) {
                    throw new IllegalArgumentException("Unknown stage: " + selected);
                }
                this.stage = Stage.valueOf(selected.toUpperCase(Locale.ROOT));
            }
            if (root.has(BYPASS)) {
                if (this.stage != Stage.DELAYED) {
                    throw new IllegalArgumentException("bypassCancellation requires delayed");
                }
                this.bypassCancellation = RuleJson.bool(root.get(BYPASS), BYPASS);
            }
            JsonObject conditions = root.has("conditions") ? RuleJson.object(root.get("conditions"), "action.conditions") : new JsonObject();
            RuleJson.fields(conditions, "entity");
            if (root.has("conditions") && !conditions.has("entity")) {
                throw new IllegalArgumentException("action.conditions requires entity");
            }
            this.conditions = new RuleJson.EntityConditions(conditions.get("entity"), this.subject);
            this.chance = root.has("chancePercent") ? RuleJson.number(root.get("chancePercent"), "chancePercent", 100D) : 100D;
            if (root.has(ACTIONS)) {
                RuleJson.fields(root, ACTIONS, RuleJson.SUBJECT, "conditions", "chancePercent", "intervalTicks", STAGE, BYPASS);
                this.actions = read(root.get(ACTIONS), this.subject, this.stage, this.bypassCancellation, false);
                return;
            }
            if (root.has("mana")) {
                JsonObject mana = RuleJson.object(root.get("mana"), "mana");
                RuleJson.fields(mana, "mode", "cost");
                String mode = RuleJson.string(mana.get("mode"), "mana.mode");
                if (!mode.equals("execute") && !mode.equals("prevent")) {
                    throw new IllegalArgumentException("mana.mode requires execute or prevent");
                }
                this.prevent = mode.equals("prevent");
                this.cost = (float) RuleJson.number(mana.get("cost"), "mana.cost", Float.MAX_VALUE);
                if (this.cost <= 0F) {
                    throw new IllegalArgumentException("mana.cost must be positive");
                }
            }
            this.type = root.has("type") ? RuleJson.string(root.get("type"), "type") : "apply";
            if (this.type.equals("apply") || this.type.equals("remove")) {
                RuleJson.fields(root, "type", "id", "durationTicks", "amplifier", "chancePercent", "mana", RuleJson.SUBJECT, "conditions", "intervalTicks", STAGE, BYPASS);
                this.remove = this.type.equals("remove");
                this.id = RuleJson.registry(root.get("id"), "potion.id");
                if (this.remove && root.has("durationTicks")) {
                    throw new IllegalArgumentException("Removal has no duration");
                }
                this.duration = this.remove ? 0 : RuleJson.integer(root.get("durationTicks"), "durationTicks", 1);
                this.amplifier = this.remove && !root.has("amplifier") ? -1 : RuleJson.integer(root.get("amplifier"), "amplifier", 0);
                return;
            }
            if (this.type.equals("fireTrail") || this.type.equals("snowTrail")) {
                RuleJson.fields(root, "type", "accumulate", "chancePercent", "mana", RuleJson.SUBJECT, "conditions", "intervalTicks", STAGE, BYPASS);
                if (this.stage != null) {
                    throw new IllegalArgumentException("Walking trails require an owner action, not a combat stage");
                }
                if (root.has("accumulate")) {
                    if (!this.type.equals("snowTrail")) {
                        throw new IllegalArgumentException("accumulate is only available for snowTrail");
                    }
                    this.accumulate = RuleJson.bool(root.get("accumulate"), "accumulate");
                }
                return;
            }
            if (this.type.equals("summon")) {
                RuleJson.fields(root, "type", "nbt", "placement", "chancePercent", "mana", RuleJson.SUBJECT, "conditions", "intervalTicks", STAGE, BYPASS);
                this.nbt = RuleJson.string(root.get("nbt"), "summon.nbt");
                this.placement = root.has("placement") ? RuleJson.string(root.get("placement"), "placement") : "target";
                if (!Arrays.asList("target", "attacker", "random").contains(this.placement)) {
                    throw new IllegalArgumentException("placement requires target, attacker or random");
                }
                return;
            }
            if (this.type.equals("randomTeleport") || this.type.equals("teleportToBed") || this.type.equals("changeDimension")) {
                if (this.type.equals("randomTeleport")) {
                    RuleJson.fields(root, "type", "range", "verticalRange", "mana", "chancePercent", RuleJson.SUBJECT, "conditions", "intervalTicks", STAGE, BYPASS);
                    this.range = RuleJson.number(root.get("range"), "range", Double.MAX_VALUE);
                    if (this.range <= 0D) {
                        throw new IllegalArgumentException("range must be positive blocks");
                    }
                    this.verticalRange = root.has("verticalRange") ? RuleJson.number(root.get("verticalRange"), "verticalRange", Double.MAX_VALUE) : 0D;
                } else if (this.type.equals("changeDimension")) {
                    RuleJson.fields(root, "type", "dimension", "mana", "chancePercent", RuleJson.SUBJECT, "conditions", "intervalTicks", STAGE, BYPASS);
                    double dimension = RuleJson.signed(root.get("dimension"), "dimension");
                    if (dimension != Math.rint(dimension) || dimension < Integer.MIN_VALUE || dimension > Integer.MAX_VALUE) {
                        throw new IllegalArgumentException("dimension requires a signed integer ID");
                    }
                    this.count = (int) dimension;
                } else {
                    RuleJson.fields(root, "type", "mana", "chancePercent", RuleJson.SUBJECT, "conditions", "intervalTicks", STAGE, BYPASS);
                }
                return;
            }
            if (this.type.equals("damageEquipment") || this.type.equals("repairEquipment")) {
                RuleJson.fields(root, "type", "amount", "slot", "mana", "chancePercent", RuleJson.SUBJECT, "conditions", "intervalTicks", STAGE, BYPASS);
                this.count = RuleJson.integer(root.get("amount"), "amount", 1);
                this.slot = RuleJson.string(root.get("slot"), "slot");
                if (!Arrays.asList("head", "chest", "legs", "feet", "all").contains(this.slot)) {
                    throw new IllegalArgumentException("slot requires a worn armor slot or all");
                }
                return;
            }
            RuleJson.fields(root, "type", "amount", "mana", "chancePercent", RuleJson.SUBJECT, "conditions", "intervalTicks", STAGE, BYPASS);
            if (this.type.equals("extinguish")) {
                if (root.has("amount")) {
                    throw new IllegalArgumentException("extinguish has no amount");
                }
            } else if (this.type.equals("heal") || this.type.equals("damage")) {
                this.amount = (float) RuleJson.number(root.get("amount"), "amount", Float.MAX_VALUE);
                if (this.amount <= 0F) {
                    throw new IllegalArgumentException("amount must be positive");
                }
            } else if (this.type.equals("temperature")) {
                double amount = RuleJson.signed(root.get("amount"), "amount");
                if (amount == 0D || amount != Math.rint(amount) || amount < Integer.MIN_VALUE || amount > Integer.MAX_VALUE) {
                    throw new IllegalArgumentException("temperature amount must be a nonzero signed integer");
                }
                this.count = (int) amount;
            } else if (this.type.equals("oxygen")) {
                this.count = RuleJson.integer(root.get("amount"), "amount", 0);
            } else if (this.type.equals("ignite") || this.type.equals("food") || this.type.equals("water")) {
                this.count = RuleJson.integer(root.get("amount"), "amount", 1);
                if (this.type.equals("ignite") && this.count > Integer.MAX_VALUE / 20) {
                    throw new IllegalArgumentException("ignite amount exceeds safely representable seconds");
                }
            } else {
                throw new IllegalArgumentException("Unknown action: " + this.type);
            }
        }

        public Stage sourceStage() {
            return this.stage == null ? Stage.DAMAGE : this.stage;
        }

        public void visit(Consumer<Node> consumer) {
            consumer.accept(this);
            for (Node child : this.actions) child.visit(consumer);
        }

        public void execute(Supplier<RuleJson.EntityInput> current, Consumer<Node> executor) {
            this.execute(current, executor, Math::random);
        }

        public void execute(Supplier<RuleJson.EntityInput> current, Consumer<Node> executor, DoubleSupplier random) {
            if (!this.conditions.matches(current.get())) {
                return;
            }
            if (this.type != null) {
                executor.accept(this);
            } else if (this.chance > 0D && (this.chance >= 100D || random.getAsDouble() * 100D < this.chance)) {
                for (Node child : this.actions) child.execute(current, executor, random);
            }
        }
    }
}
