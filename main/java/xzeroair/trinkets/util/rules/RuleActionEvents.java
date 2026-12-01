package xzeroair.trinkets.util.rules;

import xzeroair.trinkets.util.damage.DamageTypeConfigParser;
import xzeroair.trinkets.util.helpers.DebugHelper;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.fml.common.eventhandler.Event;

import java.util.*;
import java.util.function.DoubleSupplier;

/** Keeps server events until the next tick, without treating events from different stages as the same hit. */
public class RuleActionEvents {

    protected List<Pending> pending = new ArrayList<>();
    protected Set<Event> events = Collections.newSetFromMap(new IdentityHashMap<>());

    public void attack(LivingAttackEvent event, int tick) {
        this.observe(event, event.getEntityLiving(), event.getSource(), RuleActions.Stage.ATTACK, event::getAmount, tick);
    }

    public void hurt(LivingHurtEvent event, int tick) {
        this.observe(event, event.getEntityLiving(), event.getSource(), RuleActions.Stage.HURT, event::getAmount, tick);
    }

    public void damage(LivingDamageEvent event, int tick) {
        this.observe(event, event.getEntityLiving(), event.getSource(), RuleActions.Stage.DAMAGE, event::getAmount, tick);
    }

    protected void observe(Event event, EntityLivingBase target, DamageSource source, RuleActions.Stage stage, DoubleSupplier amount, int tick) {
        if (!RuleEffects.sourceEligible(target, source) || this.events.contains(event)) {
            return;
        }
        List<RuleActions.Node> delayed = new ArrayList<>(), immediate = new ArrayList<>();
        for (RuleActions.Node action : DamageTypeConfigParser.sourceActions(source, target)) {
            if (action.sourceStage() == RuleActions.Stage.DELAYED) {
                delayed.add(action);
            } else if (action.sourceStage() == stage) {
                immediate.add(action);
            }
        }
        if (!delayed.isEmpty()) {
            this.pending.add(new Pending(event, target, source, stage, amount, delayed, tick));
            this.events.add(event);
            DebugHelper.info(() -> "[RuleActions/Queued] event=" + System.identityHashCode(event) + " source=" + source.damageType + " stage=" + stage + " serverTick=" + tick + " target=" + target.getEntityId() + " entityTick=" + target.ticksExisted + " worldTime=" + target.world.getTotalWorldTime() + " entries=" + delayed.size());
        }
        double current = amount.getAsDouble();
        // Attack observes contact attempts, including zero-damage snowballs. Later stages still require damage.
        if (!event.isCanceled() && Double.isFinite(current) && current >= 0D && (stage == RuleActions.Stage.ATTACK || current > 0D)) {
            RuleEffects.apply(target, immediate, source);
        }
    }

    public void tick(int tick) {
        List<Pending> due = new ArrayList<>();
        Iterator<Pending> entries = this.pending.iterator();
        while (entries.hasNext()) {
            Pending entry = entries.next();
            if (entry.tick == tick) {
                continue;
            }
            entries.remove();
            this.events.remove(entry.event);
            due.add(entry);
        }
        // Remove first: nested actions can queue new events without modifying the traversal.
        for (Pending entry : due) {
            DebugHelper.info(() -> "[RuleActions/DelayedCheck] event=" + System.identityHashCode(entry.event) + " source=" + entry.source.damageType + " observedStage=" + entry.stage + " queuedTick=" + entry.tick + " serverTick=" + tick + " target=" + entry.target.getEntityId() + " entityTick=" + entry.target.ticksExisted + " canceled=" + entry.event.isCanceled() + " amount=" + entry.amount.getAsDouble());
            if (entry.target.world != entry.world || !RuleEffects.sourceEligible(entry.target, entry.source)) {
                continue;
            }
            boolean canceled = entry.event.isCanceled();
            double amount = entry.amount.getAsDouble();
            if (!Double.isFinite(amount) || amount < 0D || !canceled && (entry.stage != RuleActions.Stage.DAMAGE || amount <= 0D)) {
                continue;
            }
            List<RuleActions.Node> actions = new ArrayList<>();
            for (RuleActions.Node action : entry.actions) {
                if (!canceled || action.bypassCancellation) {
                    actions.add(action);
                }
            }
            DebugHelper.info(() -> "[RuleActions/DelayedDispatch] event=" + System.identityHashCode(entry.event) + " serverTick=" + tick + " entityTick=" + entry.target.ticksExisted + " entries=" + actions.size());
            RuleEffects.apply(entry.target, actions, entry.source);
        }
    }

    public void unload(World world) {
        Iterator<Pending> entries = this.pending.iterator();
        while (entries.hasNext()) {
            Pending entry = entries.next();
            if (entry.world != world) {
                continue;
            }
            this.events.remove(entry.event);
            entries.remove();
        }
    }

    public int size() {
        return this.pending.size();
    }

    protected static class Pending {

        protected Event event;
        protected EntityLivingBase target;
        protected DamageSource source;
        protected RuleActions.Stage stage;
        protected DoubleSupplier amount;
        protected List<RuleActions.Node> actions;
        protected World world;
        protected int tick;

        protected Pending(Event event, EntityLivingBase target, DamageSource source, RuleActions.Stage stage, DoubleSupplier amount, List<RuleActions.Node> actions, int tick) {
            this.event = event;
            this.target = target;
            this.source = source;
            this.stage = stage;
            this.amount = amount;
            this.actions = actions;
            this.world = target.world;
            this.tick = tick;
        }
    }
}
