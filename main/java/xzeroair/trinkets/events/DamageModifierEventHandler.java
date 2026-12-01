package xzeroair.trinkets.events;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.MobEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import xzeroair.trinkets.Trinkets;
import xzeroair.trinkets.attributes.ElementalAttributes;
import xzeroair.trinkets.capabilities.Capabilities;
import xzeroair.trinkets.capabilities.race.EntityProperties;
import xzeroair.trinkets.items.base.AccessoryBase;
import xzeroair.trinkets.traits.AbilityHandler.AbilityHolder;
import xzeroair.trinkets.traits.abilities.interfaces.IAbilityInterface;
import xzeroair.trinkets.traits.abilities.interfaces.IAttackAbility;
import xzeroair.trinkets.traits.abilities.interfaces.IElementalImmunityAbility;
import xzeroair.trinkets.util.TrinketsConfig;
import xzeroair.trinkets.util.Utils;
import xzeroair.trinkets.util.compat.ddd.DDDCompat;
import xzeroair.trinkets.util.damage.DamageArmor;
import xzeroair.trinkets.util.damage.DamageComposition;
import xzeroair.trinkets.util.damage.DamageModifierPool;
import xzeroair.trinkets.util.damage.DamageRulePool;
import xzeroair.trinkets.util.damage.DamageTypeConfigParser;
import xzeroair.trinkets.util.helpers.*;
import xzeroair.trinkets.util.interfaces.IAccessoryInterface;
import xzeroair.trinkets.util.interfaces.IManagedFireResistance;

import java.util.Map.Entry;

/**
 * Resolves race and worn-item rules before defender abilities.
 * Accessories still receive their custom hooks and the fallback for entities without race properties.
 */
public final class DamageModifierEventHandler {

    private DamageModifierEventHandler() {
    }

    /** Base accessories provide configs here; their event hooks remain free for custom behavior. */
    public static void applyAccessoryAttack(ItemStack stack, IAccessoryInterface accessory, EntityLivingBase attacked, LivingAttackEvent event) {
        if (DDDCompat.isModEnabled(attacked) || !(accessory instanceof AccessoryBase)) {
            return;
        }
        AccessoryBase item = (AccessoryBase) accessory;
        if (!item.providesSharedDamageRules(stack)) {
            return;
        }
        boolean shared = usesSharedRules(attacked, event.getSource());
        if (shared) {
            return;
        }
        if (item.getConfiguredDamageRule(stack, attacked, event.getSource(), event.getAmount(), 0, shared).getFirst()) {
            event.setCanceled(true);
        }
    }

    public static float applyAccessoryDamage(ItemStack stack, IAccessoryInterface accessory, EntityLivingBase attacked, DamageSource source, float incoming, int stage) {
        if (DDDCompat.isModEnabled(attacked) || !(accessory instanceof AccessoryBase)) {
            return incoming;
        }
        AccessoryBase item = (AccessoryBase) accessory;
        if (!item.providesSharedDamageRules(stack)) {
            return incoming;
        }
        boolean shared = usesSharedRules(attacked, source);
        if (shared) {
            return incoming;
        }
        float amount = incoming;
        Utils.TempCache<Boolean, Float> rule = item.getConfiguredDamageRule(stack, attacked, source, amount, stage, shared);
        return rule.getFirst() ? amount * rule.getSecond() : amount;
    }

    private static boolean usesSharedRules(EntityLivingBase attacked, DamageSource source) {
        return EntityHelper.isServerWorld(attacked) && Capabilities.getEntityProperties(attacked) != null;
    }

    /** Replaces vanilla's Fire Resistance check only when the Mixin and shared attack handling are active. */
    public static boolean hasManagedFireResistance(EntityLivingBase entity, DamageSource source) {
        return entity instanceof IManagedFireResistance && !Trinkets.MOD_COMPAT.FireResistanceTiers && !source.canHarmInCreative() && source.isFireDamage() && entity.isPotionActive(MobEffects.FIRE_RESISTANCE) && Capabilities.getEntityProperties(entity) != null;
    }

    /** Fire Resistance prevents burning independently of damage; otherwise use the Attack gate. */
    public static boolean isProtectedFromBurning(EntityProperties properties) {
        EntityLivingBase entity = properties.getEntity();
        if (entity.isPotionActive(MobEffects.FIRE_RESISTANCE)) {
            return true;
        }
        if (DDDCompat.isModEnabled(entity)) {
            return false;
        }
        DamageSource source = DamageSource.ON_FIRE;
        float amount = 1F;
        DamageRulePool.Result attack = DamageModifierPool.resolve(properties, 0, source, amount, collectBaseContributions(properties, source));
        return attack.cancelsAttack();
    }

    /** Preserve the existing ability order and short-circuit after an attack cancellation. */
    public static boolean applyAttackAbilities(EntityProperties properties, EntityLivingBase attacked, DamageSource source, float damage) {
        for (Entry<String, AbilityHolder> entry : properties.getAbilityHandler().getActiveAbilities().entrySet()) {
            String key = entry.getKey();
            AbilityHolder holder = entry.getValue();
            try {
                IAbilityInterface ability = holder.getAbility();
                if (ability instanceof IAttackAbility && !(ability instanceof IElementalImmunityAbility)) {
                    if (((IAttackAbility) ability).attacked(attacked, source, damage, false)) {
                        return true;
                    }
                }
            } catch (Exception e) {
                Trinkets.LOGGER.error("Trinkets had an Error with Ability:{}", key);
                e.printStackTrace();
            }
        }
        return false;
    }

    public static float applyHurtAbilities(EntityProperties properties, EntityLivingBase attacked, DamageSource source, float damage) {
        return applyDamageAbilities(properties, attacked, source, damage, false);
    }

    public static float applyDamagedAbilities(EntityProperties properties, EntityLivingBase attacked, DamageSource source, float damage) {
        return applyDamageAbilities(properties, attacked, source, damage, true);
    }

    private static float applyDamageAbilities(EntityProperties properties, EntityLivingBase attacked, DamageSource source, float damage, boolean damagedStage) {
        for (Entry<String, AbilityHolder> entry : properties.getAbilityHandler().getActiveAbilities().entrySet()) {
            String key = entry.getKey();
            AbilityHolder holder = entry.getValue();
            try {
                IAbilityInterface ability = holder.getAbility();
                if (ability instanceof IAttackAbility && !(ability instanceof IElementalImmunityAbility)) {
                    damage = damagedStage ? ((IAttackAbility) ability).damaged(attacked, source, damage) : ((IAttackAbility) ability).hurt(attacked, source, damage);
                    if (damage <= 0) {
                        break;
                    }
                }
            } catch (Exception e) {
                Trinkets.LOGGER.error("Trinkets had an Error with Ability:{}", key);
                e.printStackTrace();
            }
        }
        return damage;
    }

    /** Counts only the active provider of each ability, including abilities that maintain resistance potions. */
    private static DamageRulePool.Contributions collectBaseContributions(EntityProperties properties, DamageSource source) {
        DamageRulePool.Contributions contributions = new DamageRulePool.Contributions();
        if (DamageArmor.bypassesProtection(source)) {
            return contributions;
        }
        boolean abilityRepresentsFirePotion = false;
        boolean frtOwnsFirePotion = Trinkets.MOD_COMPAT.FireResistanceTiers && source.isFireDamage() && properties.getEntity()
                .isPotionActive(MobEffects.FIRE_RESISTANCE);
        for (AbilityHolder holder : properties.getAbilityHandler().getActiveAbilities().values()) {
            IAbilityInterface ability = holder.getAbility();
            if (!ability.isAbilityEnabled() || ability.shouldRemove() || !(ability instanceof IElementalImmunityAbility)) {
                continue;
            }
            IElementalImmunityAbility protection = (IElementalImmunityAbility) ability;
            if (protection.grantsResistance(source)) {
                if (frtOwnsFirePotion && protection.grantsFireResistancePotion()) {
                    continue;
                }
                String category = protection.getResistanceCategory();
                // Fire Resistance Tiers handles the active potion's native fire protection.
                // Apply this ability only to extra Fire sources configured in T&B.
                // Without that potion, the ability's resistance is already in the attributes.
                boolean addResistance = category == null || Trinkets.MOD_COMPAT.FireResistanceTiers && protection.grantsFireResistancePotion() && properties.getEntity()
                        .isPotionActive(MobEffects.FIRE_RESISTANCE);
                contributions.add(category == null ? "Any" : category, protection.getProtectionMode(), protection.getProtectionAmount(), addResistance, protection.getOverhealBasis());
                abilityRepresentsFirePotion |= protection.grantsFireResistancePotion();
            }
        }
        // Leave the potion's damage reduction to Fire Resistance Tiers.
        if (!abilityRepresentsFirePotion && hasManagedFireResistance(properties.getEntity(), source)) {
            // The potion protects native fire only, not every configured Fire source.
            contributions.add("Fire", DamageRulePool.ProtectionMode.RESISTANCE, 100D, true);
        }
        return contributions;
    }

    public static AttackDecision resolveAttack(EntityProperties properties, LivingAttackEvent event) {
        return resolveAttack(properties, event, null);
    }

    private static AttackDecision resolveAttack(EntityProperties properties, LivingAttackEvent event, DamageComposition composition) {
        float incoming = event.getAmount();
        DamageRulePool.Result rules = DamageModifierPool.resolve(properties, 0, event.getSource(), incoming, collectBaseContributions(properties, event.getSource()), true, composition);
        EntityLivingBase entity = properties.getEntity();
        DamageSource source = event.getSource();
        DebugHelper.info(() -> {
            // Events reuse this hit's selected rules; previews do not change the hit state.
            DamageComposition hit = composition == null ? DamageTypeConfigParser.composition(source, entity) : composition;
            return "[Damage/Attack] side=" + (EntityHelper.isClientWorld(entity) ? "client" : EntityHelper.isServerWorld(entity) ? "server" : "missing") + " target=" + entity.getEntityId() + " tick=" + entity.ticksExisted + " source=" + source.getDamageType() + " sourceInstance=" + System.identityHashCode(source) + " attacker=" + EntityHelper.entityId(source.getTrueSource()) + " direct=" + EntityHelper.entityId(source.getImmediateSource()) + " nativeFire=" + source.isFireDamage() + " firePotion=" + entity.isPotionActive(MobEffects.FIRE_RESISTANCE) + " frt=" + Trinkets.MOD_COMPAT.FireResistanceTiers + " labels=" + hit.labels + " shares=" + hit.shares + " bonusDamage=" + hit.bonusDamage + " bonuses=" + hit.bonuses + " resistance=" + ElementalAttributes.totals(entity) + " abilities=" + properties.getAbilityHandler()
                    .getActiveAbilities()
                    .keySet() + " immunityOverheal=" + TrinketsConfig.SERVER.DAMAGE.IMMUNITY_OVERHEAL + " incoming=" + incoming + " matched=" + rules.matched + " cancel=" + rules.cancelsAttack() + " multiplier=" + rules.multiplier + " healFraction=" + rules.healFraction;
        });
        // Attack is a gate only. A partial result never changes or consumes base resistance.
        return new AttackDecision(rules.cancelsAttack(), rules.multiplier, healAmount(incoming, rules, rules.cancelsAttack()));
    }

    public static DamageDecision resolveHurt(EntityProperties properties, LivingHurtEvent event) {
        return resolveDamage(properties, 1, event.getSource(), event.getAmount());
    }

    /** Start a fresh per-hit budget; only a blocked attack consumes it here. */
    public static boolean applyAttackRules(EntityProperties properties, LivingAttackEvent event) {
        DamageSource source = event.getSource();
        if (!EntityHelper.isServerWorld(properties.getEntity())) {
            return false;
        }

        properties.getDamageHitTracker().beginHit(source, properties.getEntity().ticksExisted);
        if (DDDCompat.isModEnabled(properties.getEntity())) {
            return false;
        }
        DamageComposition composition = DamageTypeConfigParser.composition(source, properties.getEntity());
        if (Float.isFinite(event.getAmount()) && event.getAmount() > 0F) {
            // Hurt replaces this with its actual input; a missing Hurt can still use Attack's basis.
            properties.getDamageHitTracker()
                    .setComposition(source, properties.getEntity().ticksExisted, composition.forAmount(event.getAmount()));
        }
        AttackDecision decision = resolveAttack(properties, event, composition);
        if (decision.cancelAttack) {
            properties.getDamageHitTracker().useResistance(source, properties.getEntity().ticksExisted);
            EntityLivingBase attacked = properties.getEntity();
            if (decision.healAmount > 0F && EntityHelper.isServerWorld(attacked) && attacked.isEntityAlive()) {
                attacked.heal(decision.healAmount);
                DebugHelper.info(() -> "[Damage/Heal] stage=attack target=" + attacked.getEntityId() + " tick=" + attacked.ticksExisted + " requested=" + decision.healAmount);
            }
            return true;
        }
        return false;
    }

    /** Resolve configured rules once, then allow race-specific behavior on a surviving hit. */
    public static float applyHurtRules(EntityProperties properties, DamageSource source, float incoming) {

        if (DDDCompat.isModEnabled(properties.getEntity())) {
            return incoming;
        }
        boolean useBase = properties.getDamageHitTracker().useResistance(source, properties.getEntity().ticksExisted);
        DamageComposition composition = useBase ? DamageTypeConfigParser.composition(source, properties.getEntity()) : null;
        if (useBase && Float.isFinite(incoming) && incoming > 0F) {
            properties.getDamageHitTracker()
                    .setComposition(source, properties.getEntity().ticksExisted, composition.forAmount(incoming));
        }
        DamageDecision decision = resolveDamage(properties, 1, source, incoming, useBase, composition);
        // Send only the remaining damage through armor. Subtract the earned healing
        // at Damage, before health changes, rather than healing the entity here.
        float remainder = decision.amount > 0F ? decision.remainingAmount : decision.amount;
        float amount = remainder > 0F && !DamageArmor.bypassesProtection(source) ? properties.getRaceHandler()
                .applyHurtRules(source, remainder) : remainder;
        if (amount > 0F && decision.earnedHealing > 0F) {
            properties.getDamageHitTracker()
                    .setHealingCredit(source, properties.getEntity().ticksExisted, decision.earnedHealing);
        }
        EntityLivingBase attacked = properties.getEntity();
        float healing = amount <= 0F ? (decision.amount <= 0F ? decision.healAmount : decision.earnedHealing) : 0F;
        if (healing > 0F && EntityHelper.isServerWorld(attacked) && attacked.isEntityAlive()) {
            attacked.heal(healing);
            DebugHelper.info(() -> "[Damage/Heal] stage=hurt target=" + attacked.getEntityId() + " tick=" + attacked.ticksExisted + " requested=" + healing);
        }
        return amount;
    }

    /** Use the amount after attacker-side hooks, not the event's original amount. */
    public static DamageDecision resolveDamage(EntityProperties properties, DamageSource source, float incoming) {
        return resolveDamage(properties, 2, source, incoming);
    }

    private static DamageDecision resolveDamage(EntityProperties properties, int stage, DamageSource source, float incoming) {
        return resolveDamage(properties, stage, source, incoming, stage <= 1, null);
    }

    private static DamageDecision resolveDamage(EntityProperties properties, int stage, DamageSource source, float incoming, boolean useBase, DamageComposition composition) {
        DamageRulePool.Contributions contributions = useBase && stage <= 1 ? collectBaseContributions(properties, source) : new DamageRulePool.Contributions();
        DamageRulePool.Result rules = DamageModifierPool.resolve(properties, stage, source, incoming, contributions, useBase, composition);
        DamageDecision decision = new DamageDecision(rules.damageAmount(incoming), healAmount(incoming, rules, rules.matched && rules.multiplier == 0F), (float) Math.min(Float.MAX_VALUE, (double) incoming * rules.remainingMultiplier), (float) Math.min(Float.MAX_VALUE, (double) incoming * rules.earnedHealFraction));
        EntityLivingBase entity = properties.getEntity();
        DebugHelper.info(() -> "[Damage/Rules] stage=" + stage + " side=" + (EntityHelper.isClientWorld(entity) ? "client" : EntityHelper.isServerWorld(entity) ? "server" : "missing") + " target=" + entity.getEntityId() + " tick=" + entity.ticksExisted + " source=" + source.getDamageType() + " sourceInstance=" + System.identityHashCode(source) + " incoming=" + incoming + " baseIncluded=" + useBase + " matched=" + rules.matched + " multiplier=" + rules.multiplier + " amount=" + decision.amount + " healRequested=" + decision.healAmount);
        return decision;
    }

    /** Absolute rules cancel damage; the configured immunity policy decides whether earned healing survives. */
    public static float applyDamageRules(EntityProperties properties, DamageSource source, float incoming) {

        if (DDDCompat.isModEnabled(properties.getEntity())) {
            properties.getDamageHitTracker().takeHealingCredit(source, properties.getEntity().ticksExisted);
            return incoming;
        }
        DamageDecision decision = resolveDamage(properties, source, incoming);
        float credit = properties.getDamageHitTracker().takeHealingCredit(source, properties.getEntity().ticksExisted);
        double net = (double) decision.amount - decision.healAmount - credit;
        float amount = (float) Math.max(0D, net);
        float healing = (float) Math.min(Float.MAX_VALUE, Math.max(0D, -net));
        EntityLivingBase attacked = properties.getEntity();
        if (healing > 0F && EntityHelper.isServerWorld(attacked) && attacked.isEntityAlive()) {
            attacked.heal(healing);
            DebugHelper.info(() -> "[Damage/Heal] stage=damage target=" + attacked.getEntityId() + " tick=" + attacked.ticksExisted + " requested=" + healing);
        }
        return amount;
    }

    private static float healAmount(float incoming, DamageRulePool.Result rules, boolean eligible) {
        if (!eligible || !Float.isFinite(incoming) || incoming <= 0F) {
            return 0F;
        }
        return (float) Math.min(Float.MAX_VALUE, (double) incoming * rules.healFraction);
    }

    public static final class AttackDecision {

        public final boolean cancelAttack;
        /** Gate calculation for inspection only; never applied to a later event. */
        public final float gateMultiplier;
        /** Healing in health points. */
        public final float healAmount;

        private AttackDecision(boolean cancelAttack, float gateMultiplier, float healAmount) {
            this.cancelAttack = cancelAttack;
            this.gateMultiplier = gateMultiplier;
            this.healAmount = healAmount;
        }
    }

    public static final class DamageDecision {

        /** Remaining damage in health points. */
        public final float amount;
        /** Healing in health points. */
        public final float healAmount;

        public final float remainingAmount;
        public final float earnedHealing;

        private DamageDecision(float amount, float healAmount, float remainingAmount, float earnedHealing) {
            this.remainingAmount = remainingAmount;
            this.earnedHealing = earnedHealing;
            this.amount = amount;
            this.healAmount = healAmount;
        }
    }
}
