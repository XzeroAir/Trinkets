package xzeroair.trinkets.attributes;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.attributes.IAttribute;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.ai.attributes.RangedAttribute;
import net.minecraft.init.MobEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextComponentTranslation;
import xzeroair.trinkets.Trinkets;
import xzeroair.trinkets.api.TrinketHelper.SlotInformation.ItemHandlerType;
import xzeroair.trinkets.capabilities.race.EntityProperties;
import xzeroair.trinkets.traits.AbilityHandler.AbilityHolder;
import xzeroair.trinkets.traits.abilities.interfaces.IElementalImmunityAbility;
import xzeroair.trinkets.util.ConstantsLang;
import xzeroair.trinkets.util.Reference;
import xzeroair.trinkets.util.damage.DamageClassification;
import xzeroair.trinkets.util.damage.DamageRulePool;
import xzeroair.trinkets.util.damage.DamageRulePool.ProtectionMode;
import xzeroair.trinkets.util.helpers.EntityHelper;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/** Stores rule and ability resistance as attributes, without counting those bonuses twice. */
public class ElementalAttributes {

    public static final Map<String, IAttribute> RESISTANCE = new LinkedHashMap<>();
    public static final UUID RULES = UUID.fromString("df71cd52-0a2b-3486-bc56-0d1b12cec964");
    public static final UUID ABILITIES = UUID.fromString("49f96667-4d58-3496-99b3-bb9d9e6c9dd8");

    protected static Map<IAttribute, UpdatingAttribute> ruleModifiers = new LinkedHashMap<>();
    protected static Map<IAttribute, UpdatingAttribute> abilityModifiers = new LinkedHashMap<>();

    static {
        for (String category : DamageClassification.CATEGORIES) {
            IAttribute attribute = new RangedAttribute(null, Reference.MODID + ".resistance." + category.toLowerCase(Locale.ROOT), 0D, -Double.MAX_VALUE, Double.MAX_VALUE).setDescription(category + " Resistance")
                    .setShouldWatch(true);
            RESISTANCE.put(category, attribute);
        }
    }

    public static void refresh(EntityProperties properties, DamageRulePool pool) {
        EntityLivingBase entity = properties.getEntity();
        if (!EntityHelper.isServerWorld(entity)) {
            return;
        }
        NBTTagCompound sources = new NBTTagCompound();
        sources.setTag("Conditions", properties.getRaceAttributeController().getSourceConditions());
        pool.getAttributeSources().forEach((category, contributions) -> contributions.forEach((source, amount) ->
                addSource(sources, category, RULES, source.isEmpty()
                                                    ? ITextComponent.Serializer.componentToJson(new TextComponentTranslation(ConstantsLang.STATS_RULE_SOURCE)) : source, amount)));
        Map<String, Double> abilities = new LinkedHashMap<>();
        for (AbilityHolder holder : properties.getAbilityHandler().getActiveAbilities().values()) {
            if (!(holder.getAbility() instanceof IElementalImmunityAbility) || !holder.getAbility()
                    .isAbilityEnabled() || holder.getAbility().shouldRemove()) {
                continue;
            }
            IElementalImmunityAbility ability = (IElementalImmunityAbility) holder.getAbility();
            if (ability.getResistanceCategory() == null) {
                continue;
            }
            if (ability.grantsFireResistancePotion() && Trinkets.MOD_COMPAT.FireResistanceTiers && entity.isPotionActive(MobEffects.FIRE_RESISTANCE)) {
                continue;
            }
            if (ability.getProtectionMode() != ProtectionMode.IMMUNITY && ability.getProtectionMode() != ProtectionMode.CONVERSION) {
                double amount = ability.getProtectionAmount() / 100D;
                abilities.merge(ability.getResistanceCategory(), amount, Double::sum);
                ITextComponent source = new TextComponentTranslation(ConstantsLang.STATS_NAMED_ABILITY,
                        new TextComponentTranslation(holder.getAbility().getTranslationKey() + ".name"));
                if (holder.getInfo().getHandlerType() == ItemHandlerType.RACE) {
                    source.appendText(" — ").appendSibling(new TextComponentTranslation(ConstantsLang.STATS_RACE_SOURCE,
                            new TextComponentTranslation(properties.getCurrentRace().getTranslationKey() + ".name")));
                } else {
                    ItemStack stack = holder.getInfo().getStackFromHandler(entity);
                    if (!stack.isEmpty()) {
                        source.appendText(" — ").appendSibling(new TextComponentString(stack.getDisplayName()));
                    }
                }
                addSource(sources, ability.getResistanceCategory(), ABILITIES, ITextComponent.Serializer.componentToJson(source), amount);
            }
        }

        for (Map.Entry<String, IAttribute> entry : RESISTANCE.entrySet()) {
            IAttributeInstance attribute = entity.getEntityAttribute(entry.getValue());
            if (attribute == null) {
                entity.getAttributeMap().registerAttribute(entry.getValue());
            }
            ruleModifiers.computeIfAbsent(entry.getValue(), type -> new UpdatingAttribute("Trinkets elemental protection", RULES, type).setSavedInNBT(false))
                    .addModifier(entity, pool.getAttributeTotals().getOrDefault(entry.getKey(), 0D), 0, false);
            abilityModifiers.computeIfAbsent(entry.getValue(), type -> new UpdatingAttribute("Trinkets elemental protection", ABILITIES, type).setSavedInNBT(false))
                    .addModifier(entity, abilities.getOrDefault(entry.getKey(), 0D), 0, false);
        }
        properties.setAttributeSources(sources);
    }

    private static void addSource(NBTTagCompound sources, String category, UUID modifier, String source, double amount) {
        IAttribute attribute = RESISTANCE.get(category);
        if (attribute == null || amount == 0D || !Double.isFinite(amount)) {
            return;
        }
        String id = attribute.getName();
        NBTTagList entries = sources.getTagList(id, 10);
        NBTTagCompound entry = new NBTTagCompound();
        entry.setString("Modifier", modifier.toString());
        entry.setString("Source", source);
        entry.setDouble("Amount", amount);
        entries.appendTag(entry);
        sources.setTag(id, entries);
    }

    public static Map<String, Double> totals(EntityLivingBase entity) {
        Map<String, Double> totals = new LinkedHashMap<>();
        for (Map.Entry<String, IAttribute> entry : RESISTANCE.entrySet()) {
            IAttributeInstance attribute = entity.getEntityAttribute(entry.getValue());
            if (attribute != null) {
                totals.put(entry.getKey(), attribute.getAttributeValue());
            }
        }
        return totals;
    }
}
