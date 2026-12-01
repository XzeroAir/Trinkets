package xzeroair.trinkets.util.rules;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import xzeroair.trinkets.Trinkets;
import xzeroair.trinkets.attributes.ElementalAttributes;
import xzeroair.trinkets.util.TrinketsConfig;
import xzeroair.trinkets.util.compat.ddd.DDDCompat;
import xzeroair.trinkets.util.damage.DamageArmor;
import xzeroair.trinkets.util.damage.DamageClassification;
import xzeroair.trinkets.util.damage.DamageTypeConfigParser;
import xzeroair.trinkets.util.helpers.EntityHelper;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.*;
import java.util.function.ToDoubleFunction;

/** Applies server-side rule effects, potion protection and race/item effect lifecycles. */
public class RuleEffects {

    private static volatile Prepared prepared = new Prepared(new PotionRules.Labels(new String[0]), Collections.emptyList(), Collections.emptyMap(), Collections.emptyMap());
    private static final ThreadLocal<Boolean> applying = ThreadLocal.withInitial(() -> false);

    /** Prepares config rules after registry and custom-label initialization, or on config reload. */
    public static synchronized void refresh() {
        Prepared previous = prepared;
        PotionRules.Labels labels = previous.labels;
        List<PotionRules.Rule> protections = previous.protections;
        try {
            labels = new PotionRules.Labels(TrinketsConfig.SERVER.DAMAGE.POTION_LABELS);
            for (String id : labels.entries.keySet()) potion(id);
        } catch (IllegalArgumentException e) {
            labels = previous.labels;
            Trinkets.LOGGER.warn("Invalid potion labels; keeping last valid mappings: {}", e.getMessage());
        }
        try {
            protections = prepare(TrinketsConfig.SERVER.DAMAGE.POTION_PROTECTION, false);
        } catch (IllegalArgumentException e) {
            Trinkets.LOGGER.warn("Invalid potion protection rules; keeping last valid list: {}", e.getMessage());
        }
        Map<String[], Owner> owners = new IdentityHashMap<>();
        Map<String, Owner> byName = new LinkedHashMap<>(previous.byName);
        Set<Object> visited = Collections.newSetFromMap(new IdentityHashMap<>());
        collectOwners(TrinketsConfig.SERVER, "SERVER", owners, byName, visited);
        // Use one config snapshot per callback, retaining the last valid version of invalid lists.
        prepared = new Prepared(labels, protections, owners, byName);
    }

    /** Lets add-ons prepare their own rule arrays when their configuration changes. */
    public static synchronized void prepareOwner(String owner, String[] entries, boolean applyEffects) {
        Prepared previous = prepared;
        Map<String[], Owner> owners = new IdentityHashMap<>(previous.owners);
        Map<String, Owner> byName = new LinkedHashMap<>(previous.byName);
        prepareOwner(owner, entries, applyEffects, owners, byName);
        prepared = new Prepared(previous.labels, previous.protections, owners, byName);
    }

    private static void prepareOwner(String name, String[] entries, boolean applyEffects, Map<String[], Owner> owners, Map<String, Owner> byName) {
        Owner owner;
        try {
            if (entries == null) {
                throw new IllegalArgumentException("Owner list cannot be null");
            }
            List<ActionRules.Rule> actions = new ArrayList<>();
            if (applyEffects) {
                for (String text : entries) {
                    if (text != null && RuleJson.isObjectEntry(text) && RuleJson.read(text).has("actions")) {
                        actions.add(new ActionRules.Rule(RuleJson.read(text)));
                    }
                }
            }
            owner = new Owner(prepare(entries, applyEffects), applyEffects, actions);
            for (ActionRules.Rule action : actions) {
                if (action.description != null) {
                    owner.description = action.description;
                    break;
                }
            }
            byName.put(name, owner);
        } catch (IllegalArgumentException e) {
            Trinkets.LOGGER.warn("Invalid owner potion rules; keeping last valid list: {}", name + ": " + e.getMessage());
            owner = byName.get(name);
        }
        if (owner != null) {
            owners.put(entries, owner);
        }
    }

    /** Finds EFFECTS_TO_ADD and EFFECTS_TO_REMOVE lists in the config's nested objects. */
    private static void collectOwners(Object config, String path, Map<String[], Owner> owners, Map<String, Owner> byName, Set<Object> visited) {
        if (config == null || !visited.add(config)) {
            return;
        }
        for (Field field : config.getClass().getFields()) {
            if (Modifier.isStatic(field.getModifiers()) || field.isSynthetic()) {
                continue;
            }
            try {
                Object value = field.get(config);
                String name = field.getName();
                if (field.getType() == String[].class && (name.equals("EFFECTS_TO_ADD") || name.equals("EFFECTS_TO_REMOVE"))) {
                    prepareOwner(path + "." + name, (String[]) value, name.equals("EFFECTS_TO_ADD"), owners, byName);
                } else if (value != null && value.getClass().getName().startsWith("xzeroair.trinkets.")) {
                    collectOwners(value, path + "." + name, owners, byName, visited);
                }
            } catch (IllegalAccessException e) {
                throw new IllegalStateException("Cannot prepare potion owner " + path + "." + field.getName(), e);
            }
        }
    }

    protected static List<PotionRules.Rule> prepare(String[] entries, boolean applyEffects) {
        if (entries == null) {
            throw new IllegalArgumentException("Potion list cannot be null");
        }
        List<PotionRules.Rule> rules = new ArrayList<>();
        for (int i = 0; i < entries.length; i++) {
            String text = entries[i];
            if (text == null) {
                throw new IllegalArgumentException("Null potion entry " + (i + 1));
            }
            if (text.trim().isEmpty() || RuleJson.isReference(text)) {
                continue;
            }
            if (applyEffects && RuleJson.read(text).has("actions")) {
                continue;
            }
            try {
                PotionRules.Rule rule = applyEffects ? PotionRules.effects(text) : PotionRules.protection(text);
                if (!rule.id.equals("*")) {
                    potion(rule.id);
                }
                for (DamageClassification.PotionAction action : rule.actions) potion(action.id);
                rules.add(rule);
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("Entry " + (i + 1) + ": " + e.getMessage(), e);
            }
        }
        return Collections.unmodifiableList(rules);
    }

    /**
     * Runs at LOWEST LivingDamage priority, after our damage calculation and normal reductions.
     * Health has not been updated yet, and later listeners can still change the event.
     */
    public static void onHit(EntityLivingBase target, DamageSource source, float remaining) {
        if (!Float.isFinite(remaining) || remaining <= 0F || !sourceEligible(target, source)) {
            return;
        }
        List<RuleActions.Node> actions = new ArrayList<>();
        for (RuleActions.Node action : DamageTypeConfigParser.sourceActions(source, target)) {
            if (action.sourceStage() == RuleActions.Stage.DAMAGE) {
                actions.add(action);
            }
        }
        apply(target, actions, source);
    }

    public static boolean sourceEligible(EntityLivingBase target, DamageSource source) {
        return EntityHelper.isServerWorld(target) && target.isEntityAlive() && !target.isDead && !applying.get() && source != null && source.getTrueSource() instanceof EntityLivingBase && source.getImmediateSource() != null && !DamageArmor.bypassesProtection(source) && !DDDCompat.isModEnabled(target);
    }

    protected static void apply(EntityLivingBase entity, List<DamageClassification.PotionAction> actions) {
        apply(entity, actions, null);
    }

    protected static void apply(EntityLivingBase entity, List<? extends RuleActions.Node> actions, DamageSource source) {
        if (actions.isEmpty() || applying.get()) {
            return;
        }
        applying.set(true);
        try {
            Map<RuleActions.Gate, Boolean> chances = new IdentityHashMap<>();
            for (RuleActions.Node action : actions) {
                if (entity.isDead || !entity.isEntityAlive()) {
                    return;
                }
                if (action.ruleChance != null && !chances.computeIfAbsent(action.ruleChance, gate -> gate.passes(entity.getRNG()::nextDouble))) {
                    continue;
                }
                ActionRules.execute(action, entity, source);
            }
        } finally {
            applying.set(false);
        }
    }

    /** Returns the prepared description for this race or item's effect list, or null if it is unknown. */
    public static String description(String[] entries) {
        Owner owner = prepared.owners.get(entries);
        return owner == null ? null : owner.description;
    }

    public static boolean blocks(EntityLivingBase entity, PotionEffect incoming) {
        Prepared active = prepared;
        return blocks(entity, incoming, active.protections, active.labels);
    }

    public static boolean blocks(EntityLivingBase entity, PotionEffect incoming, String[] owner) {
        Prepared active = prepared;
        Owner rules = active.owners.get(owner);
        return rules != null && !rules.applyEffects && blocks(entity, incoming, rules.rules, active.labels);
    }

    protected static boolean blocks(EntityLivingBase entity, PotionEffect incoming, List<PotionRules.Rule> rules) {
        return blocks(entity, incoming, rules, prepared.labels);
    }

    private static boolean blocks(EntityLivingBase entity, PotionEffect incoming, List<PotionRules.Rule> rules, PotionRules.Labels labels) {
        if (!EntityHelper.isServerWorld(entity) || rules.isEmpty()) {
            return false;
        }
        String id = incoming.getPotion().getRegistryName().toString();
        ToDoubleFunction<String> resistance = resistance(entity);
        RuleEntity current = new RuleEntity(entity);
        for (PotionRules.Rule rule : rules) {
            // The protected list adapter may be used by add-ons with mixed prepared rules.
            if (rule.actions.isEmpty() && rule.matches(id, incoming.getAmplifier(), labels, resistance, current)) {
                return true;
            }
        }
        return false;
    }

    /** Removes active potion effects matching this race or item's rules. */
    public static void remove(EntityLivingBase entity, String[] owner) {
        Prepared active = prepared;
        Owner rules = active.owners.get(owner);
        remove(entity, rules, active.labels);
    }

    private static void remove(EntityLivingBase entity, Owner rules, PotionRules.Labels labels) {
        if (!EntityHelper.isServerWorld(entity) || rules == null || rules.rules.isEmpty() && rules.grantedLevels.isEmpty()) {
            return;
        }
        ToDoubleFunction<String> resistance = resistance(entity);
        RuleEntity current = new RuleEntity(entity);
        for (PotionEffect effect : new ArrayList<>(entity.getActivePotionEffects())) {
            String id = effect.getPotion().getRegistryName().toString();
            boolean remove = rules.applyEffects && rules.grantedLevels.getOrDefault(id, Collections.emptySet())
                    .contains(effect.getAmplifier());
            if (!rules.applyEffects) {
                for (PotionRules.Rule rule : rules.rules) {
                    if (rule.matches(id, effect.getAmplifier(), labels, resistance, current)) {
                        remove = true;
                        break;
                    }
                }
            }
            // Owner cleanup does not remove a stronger effect granted by another provider.
            if (remove) {
                entity.removePotionEffect(effect.getPotion());
            }
        }
    }

    public static void receive(EntityLivingBase entity, String[] owner) {
        Prepared active = prepared;
        Owner rules = active.owners.get(owner);
        if (!EntityHelper.isServerWorld(entity) || !entity.isEntityAlive() || rules == null || !rules.applyEffects || rules.rules.isEmpty() || applying.get()) {
            return;
        }
        ToDoubleFunction<String> resistance = resistance(entity);
        for (PotionRules.Rule rule : rules.rules) {
            for (DamageClassification.PotionAction action : rule.actions) {
                if (rule.matches(action.id, action.amplifier, active.labels, resistance, new RuleEntity(entity))) {
                    apply(entity, Collections.singletonList(action));
                }
            }
        }
    }

    protected static Potion potion(String id) {
        Potion potion = Potion.getPotionFromResourceLocation(id);
        if (potion == null) {
            throw new IllegalArgumentException("Unregistered potion: " + id);
        }
        return potion;
    }

    /**
     * Tracks effects and action timing for one race or item.
     * Keeps the previous rule's potion levels available for cleanup when the rules change.
     */
    public static class Active {

        private Owner owner;
        protected ActionRules.Active actions = new ActionRules.Active();

        public void select(EntityLivingBase entity, String[] entries) {
            if (!EntityHelper.isServerWorld(entity)) {
                return;
            }
            Owner next = prepared.owners.get(entries);
            if (next != null && !next.applyEffects) {
                next = null;
            }
            if (this.owner != next) {
                this.remove(entity);
                this.owner = next;
            }
            if (this.owner != null) {
                this.actions.tick(entity, this.owner.actions);
            }
        }

        public void remove(EntityLivingBase entity) {
            if (!EntityHelper.isServerWorld(entity)) {
                return;
            }
            RuleEffects.remove(entity, this.owner, prepared.labels);
            this.owner = null;
            this.actions.clear();
        }
    }

    /** Reads resistance totals only when a reached condition needs them, once per callback. */
    protected static ToDoubleFunction<String> resistance(EntityLivingBase entity) {
        return new ToDoubleFunction<String>() {
            protected Map<String, Double> totals;

            @Override
            public double applyAsDouble(String key) {
                if (this.totals == null) {
                    this.totals = ElementalAttributes.totals(entity);
                }
                return this.totals.getOrDefault(key, 0D);
            }
        };
    }

    /** Parsed rules and the potion amplifiers they can grant, used when removing effects. */
    private static final class Owner {

        private final List<PotionRules.Rule> rules;
        protected List<ActionRules.Rule> actions = Collections.emptyList();
        protected String description;
        private final boolean applyEffects;
        private final Map<String, Set<Integer>> grantedLevels;

        private Owner(List<PotionRules.Rule> rules, boolean applyEffects, List<ActionRules.Rule> actions) {
            this.rules = rules;
            this.applyEffects = applyEffects;
            this.actions = Collections.unmodifiableList(actions);
            Map<String, Set<Integer>> levels = new LinkedHashMap<>();
            if (applyEffects) {
                for (ActionRules.Rule rule : actions) {
                    for (RuleActions.Node action : rule.actions)
                        action.visit(node -> {
                            if (node.id != null) {
                                levels.computeIfAbsent(node.id, id -> new LinkedHashSet<>()).add(node.amplifier);
                            }
                        });
                }
                for (PotionRules.Rule rule : rules) {
                    for (DamageClassification.PotionAction action : rule.actions) {
                        levels.computeIfAbsent(action.id, id -> new LinkedHashSet<>()).add(action.amplifier);
                    }
                }
            }
            levels.replaceAll((id, values) -> Collections.unmodifiableSet(values));
            this.grantedLevels = Collections.unmodifiableMap(levels);
        }
    }

    private static final class Prepared {

        private final PotionRules.Labels labels;
        private final List<PotionRules.Rule> protections;
        private final Map<String[], Owner> owners;
        private final Map<String, Owner> byName;

        private Prepared(PotionRules.Labels labels, List<PotionRules.Rule> protections, Map<String[], Owner> owners, Map<String, Owner> byName) {
            this.labels = labels;
            this.protections = protections;
            this.owners = Collections.unmodifiableMap(new IdentityHashMap<>(owners));
            this.byName = Collections.unmodifiableMap(new LinkedHashMap<>(byName));
        }
    }
}
