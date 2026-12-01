package xzeroair.trinkets.util.damage;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.World;
import xzeroair.trinkets.Trinkets;
import xzeroair.trinkets.api.TrinketHelper;
import xzeroair.trinkets.attributes.ElementalAttributes;
import xzeroair.trinkets.capabilities.race.EntityProperties;
import xzeroair.trinkets.items.base.AccessoryBase;
import xzeroair.trinkets.races.EntityRacePropertiesHandler;
import xzeroair.trinkets.traits.elements.Element;
import xzeroair.trinkets.traits.elements.IElementProvider;
import xzeroair.trinkets.util.ConstantsLang;
import xzeroair.trinkets.util.TrinketsConfig;
import xzeroair.trinkets.util.compat.baubles.BaublesHelper;
import xzeroair.trinkets.util.helpers.EntityHelper;
import xzeroair.trinkets.util.interfaces.IImmunityProvider;
import xzeroair.trinkets.util.rules.RuleEntity;

import java.util.Collections;

/** Rebuilds the ordered rule snapshot only after a race or equipment change. */
public final class DamageModifierPool {

    private static final DamageRulePool EMPTY_POOL = DamageRulePool.builder().build();
    public static int revision;

    private DamageModifierPool() {
    }

    /** Matches the cached contributors against this hit's source and stage. No effects are applied here. */
    public static DamageRulePool.Result resolve(EntityProperties properties, int stage, DamageSource source, float amount) {
        return resolve(properties, stage, source, amount, 0D);
    }

    /** Uses the entity's elemental calculation unless an extra whole-hit adjustment is supplied. */
    public static DamageRulePool.Result resolve(EntityProperties properties, int stage, DamageSource source, float amount, double extraAdjustment) {
        DamageRulePool.Contributions contributions = new DamageRulePool.Contributions();
        if (extraAdjustment != 0D) {
            return resolve(properties.getDamageRuleCache().getPool(), stage, source, amount, extraAdjustment);
        }
        return resolve(properties, stage, source, amount, contributions);
    }

    /** Attack checks base resistance, Hurt may consume it, and Damage uses only its own rules. */
    public static DamageRulePool.Result resolve(EntityProperties properties, int stage, DamageSource source, float amount, DamageRulePool.Contributions contributions) {
        return resolve(properties, stage, source, amount, contributions, stage <= 1);
    }

    public static DamageRulePool.Result resolve(EntityProperties properties, int stage, DamageSource source, float amount, DamageRulePool.Contributions contributions, boolean useBase) {
        return resolve(properties, stage, source, amount, contributions, useBase, null);
    }

    /**
     * Uses the event composition at Attack and first Hurt, or the original-hit profile at later stages.
     * A null profile uses the live or retained one. Does not change the stored hit state.
     */
    public static DamageRulePool.Result resolve(EntityProperties properties, int stage, DamageSource source, float amount, DamageRulePool.Contributions contributions, boolean useBase, DamageComposition composition) {
        final World world = EntityHelper.getWorld(properties.getEntity());
        if (world == null) {
            return EMPTY_POOL.resolve(stage, source.getDamageType(), amount, null, null, tag -> false);
        }
        boolean bypass = DamageArmor.bypassesProtection(source);
        DamageRulePool pool = EntityHelper.isClientWorld(world) ? collectPresentationRules(properties) : properties.getDamageRuleCache()
                .getPool();
        if (!bypass) {
            ElementalAttributes.refresh(properties, pool);
        }
        pool = DamageEquipment.get().defenses(properties.getEntity(), pool);
        if (composition == null && (stage == 2 || !useBase)) {
            composition = properties.getDamageHitTracker().getComposition(source, properties.getEntity().ticksExisted);
        }
        if (composition == null) {
            composition = DamageTypeConfigParser.composition(source, properties.getEntity());
            if (stage == 2 || !useBase) {
                // A replaced/missing Hurt event cannot supply an original flat-bonus basis.
                // Never add those points again; retain only the known percentage profile.
                composition = composition.withoutExact();
            }
        }
        return pool.resolveElemental(stage, source.getDamageType(), amount, EntityHelper.entityId(source.getTrueSource()), EntityHelper.entityId(source.getImmediateSource()), composition::matchesTag, composition, !bypass && useBase && stage <= 1 ? ElementalAttributes.totals(properties.getEntity()) : Collections.emptyMap(), contributions, true, TrinketsConfig.SERVER.DAMAGE.IMMUNITY_OVERHEAL, useBase, value -> stage < 2 ? DamageArmor.estimate(properties.getEntity(), source, value) : value, new RuleEntity(properties.getEntity(), source), bypass);
    }

    /** Calculates whole-hit adjustments without entity attributes or elemental portions. */
    public static DamageRulePool.Result resolve(DamageRulePool pool, int stage, DamageSource source, float amount, double extraAdjustment) {
        if (DamageArmor.bypassesProtection(source)) {
            return EMPTY_POOL.resolve(stage, source.getDamageType(), amount, null, null, tag -> false);
        }
        return pool.resolve(stage, source.getDamageType(), amount, EntityHelper.entityId(source.getTrueSource()), EntityHelper.entityId(source.getImmediateSource()), tag -> DamageTypeConfigParser.parseDamageTypeMatchesType(source, tag), extraAdjustment);
    }

    /** Calculates elemental damage from an explicit pool, counting rule resistance here rather than in attributes. */
    public static DamageRulePool.Result resolve(DamageRulePool pool, int stage, DamageSource source, float amount, DamageRulePool.Contributions contributions) {
        return resolve(pool, stage, source, amount, contributions, 0D);
    }

    /** Lets callers without race properties supply the original pre-bonus hit amount. */
    public static DamageRulePool.Result resolve(DamageRulePool pool, int stage, DamageSource source, float amount, DamageRulePool.Contributions contributions, double originalAmount) {
        if (DamageArmor.bypassesProtection(source)) {
            return EMPTY_POOL.resolve(stage, source.getDamageType(), amount, null, null, tag -> false);
        }
        DamageComposition composition = DamageTypeConfigParser.composition(source);
        if (stage == 2) {
            composition = originalAmount > 0D && Double.isFinite(originalAmount) ? composition.forAmount(originalAmount) : composition.withoutExact();
        }
        return pool.resolveElemental(stage, source.getDamageType(), amount, EntityHelper.entityId(source.getTrueSource()), EntityHelper.entityId(source.getImmediateSource()), composition::matchesTag, composition, Collections.emptyMap(), contributions, false, TrinketsConfig.SERVER.DAMAGE.IMMUNITY_OVERHEAL);
    }

    public static DamageRulePool collect(EntityProperties properties) {
        EntityLivingBase entity = properties.getEntity();
        if (!EntityHelper.isServerWorld(entity)) {
            return EMPTY_POOL;
        }
        return collectPresentationRules(properties);
    }

    /** Collects race and accessory rules for the client display, separately from the combat cache. */
    public static DamageRulePool collectPresentationRules(EntityProperties properties) {
        EntityLivingBase entity = properties.getEntity();
        EntityRacePropertiesHandler race = properties.getRaceHandler();
        DamageRulePool.Builder builder = DamageRulePool.builder();
        Element element = race.getRaceCache().getPrimaryElement();
        builder.add(race.getActiveDamageTypesToIgnore(), element == null ? null : "ele" + element.getName(), true,
                ITextComponent.Serializer.componentToJson(new TextComponentTranslation(ConstantsLang.STATS_RACE_SOURCE,
                        new TextComponentTranslation(race.getRaceCache().getRace().getTranslationKey() + ".name"))));
        if (Trinkets.MOD_COMPAT.Baubles) {
            BaublesHelper.getBaublesHandler(entity, handler -> {
                for (int slot = 0; slot < handler.getSlots(); slot++) {
                    addItem(builder, handler.getStackInSlot(slot));
                }
            });
        }
        if (!Trinkets.MOD_COMPAT.Baubles || TrinketsConfig.SERVER.GUI.ENABLED) {
            TrinketHelper.getTrinketHandler(entity, handler -> {
                for (int slot = 0; slot < handler.getSlots(); slot++) {
                    addItem(builder, handler.getStackInSlot(slot));
                }
            });
        }
        return builder.build();
    }

    private static void addItem(DamageRulePool.Builder builder, ItemStack stack) {
        if (stack.isEmpty() || !(stack.getItem() instanceof IImmunityProvider)) {
            return;
        }
        if (stack.getItem() instanceof AccessoryBase && !((AccessoryBase) stack.getItem()).providesSharedDamageRules(stack)) {
            return;
        }
        IImmunityProvider item = (IImmunityProvider) stack.getItem();
        Element element = stack.getItem() instanceof IElementProvider ? ((IElementProvider) stack.getItem()).getPrimaryElement(stack) : null;
        builder.add(item.getDamageTypesToIgnoreConfig(stack), element == null ? null : "ele" + element.getName(), true,
                ITextComponent.Serializer.componentToJson(new TextComponentString(stack.getDisplayName())));
    }
}
