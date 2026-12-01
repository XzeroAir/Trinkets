package xzeroair.trinkets.util.rules;

import com.google.gson.JsonObject;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;
import xzeroair.trinkets.capabilities.Capabilities;
import xzeroair.trinkets.capabilities.magic.MagicStats;
import xzeroair.trinkets.util.TrinketsConfig;
import xzeroair.trinkets.util.compat.SurvivalCompat;
import xzeroair.trinkets.util.helpers.DebugHelper;
import xzeroair.trinkets.util.helpers.EntityHelper;

import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/** Executes prepared actions with mana costs and per-owner timing. */
public class ActionRules {

    protected static ThreadLocal<Map<EntityLivingBase, Boolean>> committing = ThreadLocal.withInitial(IdentityHashMap::new);

    public static class Rule {

        protected RuleJson.EntityConditions conditions;
        protected List<RuleActions.Node> actions;
        protected int interval;
        protected double chance;
        protected String description;

        public Rule(JsonObject root) {
            RuleJson.fields(root, "conditions", "actions", "intervalTicks", "description", "chancePercent");
            this.chance = root.has("chancePercent") ? RuleJson.number(root.get("chancePercent"), "chancePercent", 100D) : 100D;
            if (root.has("description")) {
                this.description = RuleJson.string(root.get("description"), "description");
            }
            JsonObject conditions = root.has("conditions") ? RuleJson.object(root.get("conditions"), "conditions") : new JsonObject();
            RuleJson.fields(conditions, "entity");
            this.conditions = new RuleJson.EntityConditions(conditions.get("entity"));
            this.interval = root.has("intervalTicks") ? RuleJson.integer(root.get("intervalTicks"), "intervalTicks", 0) : 0;
            this.actions = RuleActions.read(root.get("actions"));
            for (RuleActions.Node action : this.actions)
                action.visit(node -> {
                    if (node.stage != null) {
                        throw new IllegalArgumentException("Owner actions use owner callbacks, not a combat stage");
                    }
                    if (!node.subject.equals(RuleJson.RECEIVER)) {
                        throw new IllegalArgumentException("Owner actions require receiver targets");
                    }
                    prepare(node);
                });
        }
    }

    public static void prepare(RuleActions.Node node) {
        if (node.id != null && Potion.getPotionFromResourceLocation(node.id) == null) {
            throw new IllegalArgumentException("Unregistered potion: " + node.id);
        }
        if (node.nbt != null) {
            RuleSummon.prepare(node);
        }
    }

    /** Add-on API wrapper around the shared action definition. */
    public static class Action extends RuleActions.Node {

        public Action(JsonObject root) {
            super(root);
            prepare(this);
        }

        public boolean available(EntityLivingBase entity) {
            return ActionRules.available(this, entity);
        }

        public void execute(EntityLivingBase entity) {
            ActionRules.execute(this, entity, null);
        }
    }

    public static boolean available(RuleActions.Node action, EntityLivingBase entity) {
        if (action.chance <= 0D) {
            return false;
        }
        switch (action.type) {
            case "extinguish":
                return entity.isBurning();
            case "fireTrail":
            case "snowTrail":
                return RuleTrail.available(action, entity);
            case "ignite":
                return !entity.isBurning();
            case "heal":
                return entity.getHealth() < entity.getMaxHealth();
            case "damage":
                return !entity.isEntityInvulnerable(DamageSource.GENERIC);
            case "food":
                return entity instanceof EntityPlayer && ((EntityPlayer) entity).getFoodStats().getFoodLevel() < 20;
            case "temperature":
                return SurvivalCompat.changeTemperature(entity, action.count, true);
            case "oxygen":
                return entity.getAir() != action.count;
            case "damageEquipment":
            case "repairEquipment":
                return RuleEquipment.available(action, entity);
            case "randomTeleport":
            case "teleportToBed":
            case "changeDimension":
                return RuleTravel.available(action, entity);
            case "water":
                double water = SurvivalCompat.getWater(entity);
                return Double.isFinite(water) && water < 20D;
            case "apply":
                return action.chance > 0D;
            case "remove":
                Potion potion = Potion.getPotionFromResourceLocation(action.id);
                if (potion == null || action.chance <= 0D) {
                    return false;
                }
                for (PotionEffect effect : entity.getActivePotionEffects()) {
                    if (effect.getPotion() == potion && (action.amplifier < 0 || action.amplifier == effect.getAmplifier())) {
                        return true;
                    }
                }
                return false;
            case "summon":
                return action.prepared != null;
            default:
                return false;
        }
    }

    public static void execute(RuleActions.Node action, EntityLivingBase entity, DamageSource source) {
        action.execute(() -> new RuleEntity(entity, source), node -> commit(node, entity, source), entity.getRNG()::nextDouble);
    }

    public static void commit(RuleActions.Node action, EntityLivingBase entity, DamageSource source) {
        Entity selected = action.subject.equals(RuleJson.RECEIVER) ? entity : source == null ? null : action.subject.equals("entity:attacker") ? source.getTrueSource() : source.getImmediateSource();
        if (!(selected instanceof EntityLivingBase)) {
            return;
        }
        EntityLivingBase target = (EntityLivingBase) selected;
        final World world = target.getEntityWorld();
        if (!EntityHelper.isServerWorld(world) || (target != entity && world != entity.getEntityWorld()) || target.isDead || !target.isEntityAlive() || committing.get()
                .containsKey(target) || !available(action, target)) {
            return;
        }
        if (action.chance < 100D) {
            double roll = target.getRNG().nextDouble() * 100D;
            DebugHelper.info(() -> "[Actions/Chance] target=" + target.getEntityId() + " entityTick=" + target.ticksExisted + " source=" + (source == null ? "owner" : source.damageType) + " action=" + action.type + " id=" + action.id + " chance=" + action.chance + " roll=" + roll + " passed=" + (roll < action.chance));
            if (roll >= action.chance) {
                return;
            }
        }
        committing.get().put(target, true);
        try {
            boolean resultPaid = action.type.equals("randomTeleport") || action.type.equals("teleportToBed") || action.type.equals("changeDimension") || action.type.equals("damageEquipment") || action.type.equals("repairEquipment") || RuleTrail.isTrail(action);
            if (resultPaid && !action.prevent) {
                MagicStats magic = action.cost > 0F && TrinketsConfig.SERVER.MAGIC.mana_enabled ? Capabilities.getMagicStats(target) : null;
                if (action.cost > 0F && TrinketsConfig.SERVER.MAGIC.mana_enabled && (magic == null || !magic.canSpendMana(action.cost))) {
                    return;
                }
                boolean changed = action.type.equals("damageEquipment") || action.type.equals("repairEquipment") ? RuleEquipment.execute(action, target) : RuleTrail.isTrail(action) ? RuleTrail.execute(action, target) : RuleTravel.execute(action, target);
                if (changed && magic != null) {
                    magic.spendMana(action.cost);
                }
                return;
            }
            if (action.cost > 0F) {
                MagicStats magic = TrinketsConfig.SERVER.MAGIC.mana_enabled ? Capabilities.getMagicStats(target) : null;
                boolean paid = !TrinketsConfig.SERVER.MAGIC.mana_enabled || magic != null && magic.spendMana(action.cost);
                if (action.prevent == paid) {
                    return;
                }
            }
            if (target.isDead || !target.isEntityAlive()) {
                return;
            }
            switch (action.type) {
                case "extinguish":
                    target.extinguish();
                    break;
                case "fireTrail":
                case "snowTrail":
                    RuleTrail.execute(action, target);
                    break;
                case "ignite":
                    target.setFire(action.count);
                    break;
                case "temperature":
                    SurvivalCompat.changeTemperature(target, action.count, false);
                    break;
                case "oxygen":
                    target.setAir(action.count);
                    break;
                case "damageEquipment":
                case "repairEquipment":
                    RuleEquipment.execute(action, target);
                    break;
                case "randomTeleport":
                case "teleportToBed":
                case "changeDimension":
                    RuleTravel.execute(action, target);
                    break;
                case "heal":
                    target.heal(action.amount);
                    break;
                case "damage":
                    target.attackEntityFrom(DamageSource.GENERIC, action.amount);
                    break;
                case "food":
                    EntityPlayer player = (EntityPlayer) target;
                    int food = (int) Math.min(action.count, Math.max(0L, 20L - player.getFoodStats().getFoodLevel()));
                    if (food > 0) {
                        player.getFoodStats().addStats(food, 0F);
                    }
                    break;
                case "water":
                    int water = (int) Math.min(action.count, Math.max(0D, 20D - SurvivalCompat.getWater(target)));
                    if (water > 0) {
                        SurvivalCompat.restoreWater(target, water);
                    }
                    break;
                case "apply":
                case "remove":
                    Potion potion = Potion.getPotionFromResourceLocation(action.id);
                    if (potion == null) {
                        return;
                    }
                    if (action.remove) {
                        target.removePotionEffect(potion);
                    } else {
                        target.addPotionEffect(new PotionEffect(potion, action.duration, action.amplifier));
                    }
                    break;
                case "summon":
                    RuleSummon.execute(action, target, source);
                    break;
            }
        } finally {
            committing.get().remove(target);
            if (committing.get().isEmpty()) {
                committing.remove();
            }
        }
    }

    /** Keeps timing in the race or item effect state and checks conditions as each rule is reached. */
    public static class Active {

        protected Map<Object, Schedule> schedules = new IdentityHashMap<>();
        protected int lastTick = Integer.MIN_VALUE;
        protected boolean executing;
        protected int revision;

        public void tick(EntityLivingBase entity, List<Rule> rules) {
            if (!EntityHelper.isServerWorld(entity) || !entity.isEntityAlive() || this.executing || this.lastTick == entity.ticksExisted) {
                return;
            }
            if (entity.ticksExisted < this.lastTick) {
                this.clear();
            }
            this.lastTick = entity.ticksExisted;
            this.executing = true;
            int revision = this.revision;
            try {
                for (Rule rule : rules) {
                    if (revision != this.revision || entity.isDead || !entity.isEntityAlive()) {
                        return;
                    }
                    if (!rule.conditions.matches(new RuleEntity(entity))) {
                        this.schedules.remove(rule);
                        for (RuleActions.Node action : rule.actions) action.visit(this.schedules::remove);
                        continue;
                    }
                    Schedule parent = this.schedules.computeIfAbsent(rule, key -> new Schedule());
                    boolean pulse = parent.ready(entity.ticksExisted, rule.interval);
                    if (pulse) {
                        parent.passed = roll(entity, rule.chance);
                    }
                    for (RuleActions.Node action : rule.actions) {
                        if (revision != this.revision || entity.isDead || !entity.isEntityAlive()) {
                            return;
                        }
                        this.tick(action, entity, rule.interval, pulse, parent.passed, revision);
                    }
                }
            } finally {
                this.executing = false;
            }
        }

        protected void tick(RuleActions.Node action, EntityLivingBase entity, int inherited, boolean pulse, boolean allowed, int revision) {
            if (revision != this.revision || entity.isDead || !entity.isEntityAlive()) {
                return;
            }
            if (!action.conditions.matches(new RuleEntity(entity))) {
                action.visit(this.schedules::remove);
                return;
            }
            int interval = action.interval == null ? inherited : action.interval;
            Schedule local = this.schedules.computeIfAbsent(action, key -> new Schedule());
            if (RuleTrail.isTrail(action)) {
                Object ground = RuleTrail.position(entity);
                boolean moved = ground != null && (entity.world != local.world || !ground.equals(local.ground));
                if (ground != null) {
                    local.ground = ground;
                    local.world = entity.world;
                }
                // Consume this position before chance/payment, including failed rolls and blocked placements.
                if (moved && allowed && (interval == 0 || (action.interval == null && inherited > 0 ? pulse : local.ready(entity.ticksExisted, interval)))) {
                    commit(action, entity, null);
                }
                return;
            }
            // Track eligibility even when the enclosing action has already run or failed.
            boolean ready = allowed && (action.interval == null && inherited > 0 ? pulse : local.ready(entity.ticksExisted, interval));
            if (action.type != null) {
                if (ready) {
                    commit(action, entity, null);
                }
                return;
            }
            if (ready) {
                local.passed = roll(entity, action.chance);
            }
            for (RuleActions.Node child : action.actions)
                this.tick(child, entity, interval, ready, allowed && local.passed, revision);
        }

        public void clear() {
            this.revision++;
            if (!this.schedules.isEmpty()) {
                this.schedules.clear();
            }
            this.lastTick = Integer.MIN_VALUE;
        }
    }

    protected static boolean roll(EntityLivingBase entity, double chance) {
        return chance > 0D && (chance >= 100D || entity.getRNG().nextDouble() * 100D < chance);
    }

    protected static class Schedule {

        protected Object ground, world;
        protected long next;
        protected boolean started, passed;

        protected boolean ready(int tick, int interval) {
            if (this.started && (interval == 0 || tick < this.next)) {
                return false;
            }
            this.started = true;
            this.next = (long) tick + interval;
            return true;
        }
    }
}
