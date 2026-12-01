package xzeroair.trinkets.util.damage;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.potion.Potion;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EntityDamageSourceIndirect;
import xzeroair.trinkets.Trinkets;
import xzeroair.trinkets.init.Elements;
import xzeroair.trinkets.init.TrinketsDamageSource;
import xzeroair.trinkets.traits.elements.Element;
import xzeroair.trinkets.util.TrinketsConfig;
import xzeroair.trinkets.util.Utils;
import xzeroair.trinkets.util.compat.wizardry.WizardryDamageCompat;
import xzeroair.trinkets.util.config.damage.DamageTypeConfig;
import xzeroair.trinkets.util.helpers.DebugHelper;
import xzeroair.trinkets.util.helpers.EntityHelper;
import xzeroair.trinkets.util.helpers.StringUtils;
import xzeroair.trinkets.util.interfaces.IElementalDamageSource;
import xzeroair.trinkets.util.rules.ActionRules;
import xzeroair.trinkets.util.rules.RuleActions;
import xzeroair.trinkets.util.rules.RuleElements;
import xzeroair.trinkets.util.rules.RuleEntity;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class DamageTypeConfigParser {

    public static boolean parseDamageTypeConfig(DamageSource source, @Nonnull String... configs) {
        return parseDamageTypeConfig(source, 0F, configs);
    }

    public static boolean parseDamageTypeConfig(DamageSource source, float dmg, @Nonnull String... configs) {
        for (String config : configs) {
            if (parseDamageType(source, dmg, config)) {
                return true;
            }
        }
        return false;
    }

    public static Utils.TempCache<Boolean, Float> parseDamageTypeConfig(int event, DamageSource source, float dmg, Element element, @Nonnull String... configs) {
        return parseDamageTypeConfig(event, null, source, dmg, element, configs);
    }

    public static Utils.TempCache<Boolean, Float> parseDamageTypeConfig(int event, @Nullable EntityLivingBase attacked, DamageSource source, float dmg, Element element, @Nonnull String... configs) {
        if (source == null) {
            return fail();
        }
        DamageRulePool.Builder builder = DamageRulePool.builder();
        String ownerElement = element == null ? null : "ele" + element.getName();
        builder.add(configs, ownerElement);
        DamageComposition composition = composition(source, attacked);
        DamageRulePool.Result result = builder.build()
                .resolve(event, source.getDamageType(), dmg, EntityHelper.entityId(source.getTrueSource()), EntityHelper.entityId(source.getImmediateSource()), composition::matchesTag, new DamageRulePool.Contributions(), new RuleEntity(attacked, source), DamageArmor.bypassesProtection(source));
        if (!result.matched) {
            return fail();
        }
        if (EntityHelper.isServerWorld(attacked) && attacked.isEntityAlive() && (event == 0 ? DamageRule.eligibleAttackHealing(dmg) : Float.isFinite(dmg) && dmg > 0F) && result.healFraction > 0F) {
            attacked.heal((float) Math.min(Float.MAX_VALUE, (double) dmg * result.healFraction));
        }
        return new Utils.TempCache<>(event != 0 || result.cancelsAttack(), result.multiplier);
    }

    public static boolean parseDamageType(DamageSource source, String config) {
        return parseDamageType(source, 0F, config);
    }

    public static boolean parseDamageType(DamageSource source, float dmg, String config) {
        DamageRule rule = DamageRule.parseCached(config);
        return rule != null && matchesNamedRule(rule, rule.stage, source, dmg, null);
    }

    public static boolean canApplyAttackHealing(float damage) {
        return DamageRule.eligibleAttackHealing(damage);
    }

    public static boolean hasNumericAttackRule(DamageSource source, float dmg, Element element, @Nonnull String... configs) {
        for (String config : configs) {
            if (config == null) {
                continue;
            }
            DamageRule rule = DamageRule.parseCached(config);
            if (rule != null && (rule.stage == 0 || rule.isBaseRule()) && !rule.cancel && matchesNamedRule(rule, 0, source, dmg, element)) {
                return true;
            }
        }
        return false;
    }

    private static boolean matchesNamedRule(DamageRule rule, int event, DamageSource source, float dmg, @Nullable Element element) {
        if (source == null) {
            return false;
        }
        return Double.isFinite(rule.strength(null)) && rule.matches(event, source.getDamageType(), dmg, EntityHelper.entityId(source.getTrueSource()), EntityHelper.entityId(source.getImmediateSource()), tag -> parseDamageTypeMatchesType(source, tag), element == null ? null : "ele" + element.getName());
    }

    public static Utils.TempCache<Boolean, Float> parseDamageTypeMultiplier(DamageSource source, float dmg, String config) {
        if (source == null || config == null || config.isEmpty()) {
            return fail();
        }
        DamageRule rule = DamageRule.parseCached(config);
        if (rule == null || !matchesNamedRule(rule, rule.stage, source, dmg, null)) {
            return fail();
        }
        return new Utils.TempCache<>(true, rule.immune || rule.cancel ? 0F : DamageRule.combine(rule.adjustment));
    }

    public static boolean parseEntityByRegName(@Nullable Entity entity, String entityid) {
        if (entity != null) {
            return StringUtils.parseResourceLocationSafely(EntityList.getKey(entity), entityid.replace("isTrue:", ""));
        }
        return false;
    }

    private static Utils.TempCache<Boolean, Float> fail() {
        return new Utils.TempCache<>(false, 1.0F);
    }

    public static boolean compareElement(@Nonnull String configElement, Element element) {
        switch (configElement) {
            case "eleFire":
                return element.equals(Elements.FIRE);
            case "eleIce":
                return element.equals(Elements.ICE);
            case "eleLightning":
                return element.equals(Elements.LIGHTNING);
            case "eleLight":
                return element.equals(Elements.LIGHT);
            case "eleDark":
                return element.equals(Elements.DARK);
            case "eleWater":
                return element.equals(Elements.WATER);
            case "eleEarth":
                return element.equals(Elements.EARTH);
            case "eleAir":
                return element.equals(Elements.AIR);
            case "elePoison":
                return element.equals(Elements.POISON);
            case "eleVoid":
                return element.equals(Elements.VOID);
            case "eleWood":
                return element.equals(Elements.WOOD);
            default:
                return false;
        }
    }

    public static <D extends DamageSource> boolean parseDamageTypeMatchesType(D source, String type) {
        if (source == null || type == null || !type.startsWith("is")) {
            return false;
        }
        return composition(source).matchesTag(type);
    }

    // Default fallback; configured rules are prepared at startup and config reload.
    private static volatile DamageClassification classification = new DamageClassification(new DamageTypeConfig().CLASSIFICATIONS);


    public static DamageClassification classification() {
        return classification;
    }

    public static void refreshClassification() {
        try {
            RuleElements.current = new RuleElements(TrinketsConfig.SERVER.DAMAGE.ENTITY_ELEMENTS);
        } catch (IllegalArgumentException e) {
            Trinkets.LOGGER.warn("Invalid ENTITY_ELEMENTS; keeping last valid mappings: {}", e.getMessage());
        }
        try {
            String[] requested = TrinketsConfig.SERVER.DAMAGE.CLASSIFICATIONS.clone();
            DamageClassification prepared = new DamageClassification(requested);
            prepared.validatePotions(id -> Potion.getPotionFromResourceLocation(id) != null);
            prepared.prepareActions(ActionRules::prepare);
            // Publish the whole list together; both logical sides share this cache.
            synchronized (DamageTypeConfigParser.class) {
                classification = prepared;
            }
            DebugHelper.info(() -> "[Damage/Classification] accepted Sources=" + Arrays.toString(requested));
        } catch (RuntimeException e) {
            Trinkets.LOGGER.warn("Invalid Damage Classification Sources; keeping the last valid list: {}", e.getMessage());
        }
    }

    public static List<RuleActions.Node> sourceActions(DamageSource source, EntityLivingBase receiver) {
        DamageComposition wizardry = WizardryDamageCompat.classification(source);
        return classification().actions(source.getDamageType(), EntityHelper.entityId(source.getTrueSource()), EntityHelper.entityId(source.getImmediateSource()), type -> nativeMatchesType(source, type) || wizardry.matchesTag(type), new RuleEntity(receiver, source));
    }

    public static List<DamageClassification.PotionAction> sourcePotions(DamageSource source) {
        return sourcePotions(source, null);
    }

    public static List<DamageClassification.PotionAction> sourcePotions(DamageSource source, EntityLivingBase receiver) {
        DamageComposition wizardry = WizardryDamageCompat.classification(source);
        return classification().potions(source.getDamageType(), EntityHelper.entityId(source.getTrueSource()), EntityHelper.entityId(source.getImmediateSource()), type -> nativeMatchesType(source, type) || wizardry.matchesTag(type), new RuleEntity(receiver, source));
    }

    public static DamageComposition composition(DamageSource source) {
        return composition(source, null);
    }

    public static DamageComposition composition(DamageSource source, EntityLivingBase receiver) {
        if (source == null) {
            return new DamageComposition(Collections.emptySet(), Collections.emptyMap(), 0D, Collections.emptyMap());
        }
        DamageComposition wizardry = WizardryDamageCompat.classification(source);
        DamageComposition result = classification().classify(source.getDamageType(), EntityHelper.entityId(source.getTrueSource()), EntityHelper.entityId(source.getImmediateSource()), type -> nativeMatchesType(source, type) || wizardry.matchesTag(type), new RuleEntity(receiver, source));
        result = DamageClassification.withEquipment(result, wizardry);
        return DamageEquipment.get().classify(source, result);
    }

    private static boolean nativeMatchesType(DamageSource source, String type) {
        switch (type) {
            case "isFire":
                return source.isFireDamage();
            case "isMagic":
                return source.isMagicDamage();
            case "isIndirect":
                return source instanceof EntityDamageSourceIndirect;
            case "isExplosion":
                return source.isExplosion();
            case "isProjectile":
                return source.isProjectile();
            case "isAbsolute":
                return source.isDamageAbsolute();
            case "isUnblockable":
                return source.isUnblockable();
            case "isCreativePlayer":
                return source.isCreativePlayer();
            case "isBleed":
                return source instanceof TrinketsDamageSource && source.getDamageType()
                        .equals(TrinketsDamageSource.bleeding.getDamageType());
            case "isPoison":
                return source instanceof IElementalDamageSource && ((IElementalDamageSource) source).isPoisonDamage();
            case "isWater":
                return source instanceof IElementalDamageSource && ((IElementalDamageSource) source).isWaterDamage();
            case "isIce":
                return source instanceof IElementalDamageSource && ((IElementalDamageSource) source).isIceDamage();
            case "isLightning":
                return source instanceof IElementalDamageSource && ((IElementalDamageSource) source).isLightningDamage();
            case "isLight":
                return source instanceof IElementalDamageSource && ((IElementalDamageSource) source).isLightDamage();
            case "isDark":
                return source instanceof IElementalDamageSource && ((IElementalDamageSource) source).isDarkDamage();
            case "isEarth":
                return source instanceof IElementalDamageSource && ((IElementalDamageSource) source).isEarthDamage();
            case "isAir":
                return source instanceof IElementalDamageSource && ((IElementalDamageSource) source).isAirDamage();
            case "isVoid":
                return source instanceof IElementalDamageSource && ((IElementalDamageSource) source).isVoidDamage();
            case "isWood":
                return source instanceof IElementalDamageSource && ((IElementalDamageSource) source).isWoodDamage();
            default:
                return false;
        }
    }

    private static boolean classifiedId(String id, String category) {
        return classification().classify(id, null, null, tag -> false).getPositiveLabels().contains(category);
    }

    public static boolean isFireDamage(String string) {
        return classifiedId(string, "Fire");
    }

    public static boolean isIceDamage(String string) {
        return classifiedId(string, "Ice");
    }

    public static boolean isLightningDamage(String string) {
        return classifiedId(string, "Lightning");
    }

    public static boolean isLightDamage(String string) {
        return classifiedId(string, "Light");
    }

    public static boolean isDarkDamage(String string) {
        return classifiedId(string, "Dark");
    }

    public static boolean isVoidDamage(String string) {
        return classifiedId(string, "Void");
    }

    public static boolean isPoisonDamage(String string) {
        return classifiedId(string, "Poison");
    }

    public static boolean isWaterDamage(String string) {
        return classifiedId(string, "Water");
    }

    public static boolean isEarthDamage(String string) {
        return classifiedId(string, "Earth");
    }

    public static boolean isWoodDamage(String string) {
        return classifiedId(string, "Wood");
    }

    public static boolean isAirDamage(String string) {
        return classifiedId(string, "Air");
    }
}
