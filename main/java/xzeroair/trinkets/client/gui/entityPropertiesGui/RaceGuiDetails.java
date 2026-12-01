package xzeroair.trinkets.client.gui.entityPropertiesGui;

import com.google.gson.JsonObject;
import net.minecraft.client.resources.I18n;
import net.minecraft.potion.Potion;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import xzeroair.trinkets.attributes.ElementalAttributes;
import xzeroair.trinkets.util.rules.RaceAttributeRules;
import xzeroair.trinkets.client.helpers.DamageRuleDisplay;
import xzeroair.trinkets.races.EntityRace;
import xzeroair.trinkets.races.EntityRacePropertiesHandler;
import xzeroair.trinkets.traits.AbilityHandler.AbilityHolder;
import xzeroair.trinkets.traits.abilities.interfaces.IAbilityInterface;
import xzeroair.trinkets.traits.abilities.interfaces.IElementalImmunityAbility;
import xzeroair.trinkets.util.ConstantsConfigLang;
import xzeroair.trinkets.util.ConstantsLang;
import xzeroair.trinkets.util.ConstantsTextTranslations;
import xzeroair.trinkets.util.compat.ddd.DDDCompat;
import xzeroair.trinkets.util.config.race.RaceSizeConfig;
import xzeroair.trinkets.util.damage.DamageModifierPool;
import xzeroair.trinkets.util.damage.DamageRulePool;
import xzeroair.trinkets.util.damage.DamageRulePool.ProtectionMode;
import xzeroair.trinkets.util.rules.RuleEffects;
import xzeroair.trinkets.util.rules.RuleJson;

import java.math.BigDecimal;
import java.util.*;

/** Displays race mechanics for either the selection preview or the active race. */
@SideOnly(Side.CLIENT)
final class RaceGuiDetails {

    private RaceGuiDetails() {
    }

    static void addStats(List<String> lines, EntityRacePropertiesHandler handler) {
        final EntityRace race = handler.getRace();
        final int sizeOffset = race.getRaceInformation().getGenderSizeOffset(handler.getGender());
        lines.add(ConstantsTextTranslations.GUI_HEIGHT.getUnformattedComponentText() + ": " + RaceSizeConfig.adjustSize(race.getRaceInformation()
                .getHeight(), sizeOffset) + "%");
        lines.add(ConstantsTextTranslations.GUI_WIDTH.getUnformattedComponentText() + ": " + RaceSizeConfig.adjustSize(race.getRaceInformation()
                .getWidth(), sizeOffset) + "%");
        if (race.canFly()) {
            lines.add(ConstantsTextTranslations.GUI_NATURAL_FLIGHT.getUnformattedComponentText() + ": " + ConstantsTextTranslations.MINECRAFT_YES.getUnformattedComponentText());
        }
        final List<String> attributes = new ArrayList<>();
        for (Map.Entry<String, BigDecimal[]> row : RaceAttributeRules.summarize(handler.getResolvedAttributes())
                .entrySet()) {
            attributes.add(formatAttribute(row.getKey(), row.getValue()));
        }
        addSection(lines, ConstantsConfigLang.CONFIG_ATTRIBUTES, attributes);
    }

    static void addProperties(List<String> lines, EntityRacePropertiesHandler handler) {
        addProperties(lines, handler, false);
    }

    static void addProperties(List<String> lines, EntityRacePropertiesHandler handler, boolean active) {
        final List<String> damageRules = new ArrayList<>();
        if (DDDCompat.isModEnabled()) {
            damageRules.add(TextFormatting.GRAY + ConstantsTextTranslations.GUI_DAMAGE_DELEGATED_DDD.getUnformattedComponentText());
        } else {
            addResistances(damageRules, handler, active);
            final String[] rules = handler.getActiveDamageTypesToIgnore();
            if (rules != null) {
                for (final String rule : rules) {
                    if (rule == null) {
                        continue;
                    }
                    final String cleaned = rule.trim();
                    if (!cleaned.isEmpty()) {
                        final DamageRulePool parsed = DamageRulePool.builder().add(new String[]{rule}, null).build();
                        if (parsed.getConversionTotals(-1).isEmpty() && parsed.getConversionTotals(1)
                                .isEmpty() && parsed.getConversionTotals(2).isEmpty() && parsed.getAttributeTotals()
                                .isEmpty() && parsed.getStageTotals(0).isEmpty() && parsed.getStageTotals(1)
                                .isEmpty() && parsed.getStageTotals(2).isEmpty()) {
                            damageRules.add(DamageRuleDisplay.format(rule));
                        }
                    }
                }
            }
        }
        addSection(lines, ConstantsConfigLang.CONFIG_DAMAGE_TYPES, damageRules);
        String description = RuleEffects.description(handler.getActiveEffectsToAdd());
        if (description != null) {
            lines.add(new TextComponentTranslation(description).getUnformattedComponentText());
        }
        addPotionEffects(lines, ConstantsLang.GUI_POTION_EFFECTS, handler.getActiveEffectsToAdd());
        addPotionEffects(lines, ConstantsLang.GUI_POTION_RESISTANCES, handler.getActiveEffectsToRemove());
        if (lines.isEmpty()) {
            lines.add(TextFormatting.GRAY + ConstantsTextTranslations.GUI_PROPERTIES_EMPTY.getUnformattedComponentText());
        }
    }

    private static void addResistances(List<String> rows, EntityRacePropertiesHandler handler, boolean active) {
        final DamageRulePool raceRules = DamageRulePool.builder()
                .add(handler.getActiveDamageTypesToIgnore(), null)
                .build();
        final Map<String, Double> base = new LinkedHashMap<>(raceRules.getAttributeTotals());
        for (IAbilityInterface ability : handler.getRaceAbilities().values()) {
            if (!(ability instanceof IElementalImmunityAbility) || !ability.isAbilityEnabled() || ability.shouldRemove()) {
                continue;
            }
            final IElementalImmunityAbility protection = (IElementalImmunityAbility) ability;
            if (protection.getResistanceCategory() != null && protection.getProtectionMode() != ProtectionMode.IMMUNITY && protection.getProtectionMode() != ProtectionMode.CONVERSION) {
                base.merge(protection.getResistanceCategory(), protection.getProtectionAmount() / 100D, Double::sum);
            }
        }
        // Selection previews reuse the live player for rendering, never for their resistance totals.
        final Map<String, Double> current = active ? ElementalAttributes.totals(handler.getEntity()) : base;
        final DamageRulePool currentRules = active ? DamageModifierPool.collectPresentationRules(handler.getProperties()) : raceRules;
        final Map<String, Double> baseConversion = new LinkedHashMap<>(currentRules.getConversionTotals(-1));
        final Set<String> baseHealing = new LinkedHashSet<>(currentRules.getOverhealCategories(-1));
        final List<IAbilityInterface> abilities = new ArrayList<>();
        if (active) {
            for (AbilityHolder holder : handler.getProperties().getAbilityHandler().getActiveAbilities().values()) {
                abilities.add(holder.getAbility());
            }
        } else {
            abilities.addAll(handler.getRaceAbilities().values());
        }
        for (IAbilityInterface ability : abilities) {
            if (ability instanceof IElementalImmunityAbility && ability.isAbilityEnabled() && !ability.shouldRemove()) {
                IElementalImmunityAbility protection = (IElementalImmunityAbility) ability;
                if (protection.getProtectionMode() == ProtectionMode.RESISTANCE_WITH_OVERHEAL && protection.getResistanceCategory() != null) {
                    baseHealing.add(protection.getResistanceCategory());
                } else if (protection.getProtectionMode() == ProtectionMode.CONVERSION && protection.getResistanceCategory() != null) {
                    baseConversion.merge(protection.getResistanceCategory(), protection.getProtectionAmount() / 100D, Double::sum);
                }
            }
        }
        final List<Map<String, Double>> conversionStages = Arrays.asList(baseConversion, currentRules.getConversionTotals(0), currentRules.getConversionTotals(1), currentRules.getConversionTotals(2));
        final List<Set<String>> healingStages = Arrays.asList(baseHealing, currentRules.getOverhealCategories(0), currentRules.getOverhealCategories(1), currentRules.getOverhealCategories(2));
        final List<Map<String, Double>> baselineStages = Arrays.asList(base, raceRules.getStageTotals(0), raceRules.getStageTotals(1), raceRules.getStageTotals(2));
        final List<Map<String, Double>> currentStages = Arrays.asList(current, currentRules.getStageTotals(0), currentRules.getStageTotals(1), currentRules.getStageTotals(2));
        final LinkedHashSet<String> categories = new LinkedHashSet<>();
        for (int stage = 0; stage < baselineStages.size(); stage++) {
            categories.addAll(baselineStages.get(stage).keySet());
            categories.addAll(currentStages.get(stage).keySet());
            categories.addAll(healingStages.get(stage));
            categories.addAll(conversionStages.get(stage).keySet());
        }
        for (String category : categories) {
            final double[] baseline = new double[baselineStages.size()];
            final double[] values = new double[baselineStages.size()];
            final boolean[] present = new boolean[baselineStages.size()];
            final boolean[] healing = new boolean[baselineStages.size()];
            final double[] conversion = new double[baselineStages.size()];
            boolean visible = false;
            for (int stage = 0; stage < baselineStages.size(); stage++) {
                final Map<String, Double> race = baselineStages.get(stage);
                final Map<String, Double> sources = currentStages.get(stage);
                baseline[stage] = race.getOrDefault(category, 0D);
                values[stage] = sources.getOrDefault(category, stage == 0 ? baseline[stage] : 0D);
                healing[stage] = healingStages.get(stage).contains(category);
                conversion[stage] = conversionStages.get(stage).getOrDefault(category, 0D);
                present[stage] = conversion[stage] > 0D || healing[stage] || race.containsKey(category) || values[stage] != 0D || stage > 0 && sources.containsKey(category);
                visible |= present[stage];
            }
            if (visible) {
                rows.add(DamageRuleDisplay.formatResistance(category, baseline, values, present, healing, conversion));
            }
        }
    }

    private static void addPotionEffects(List<String> lines, String headingKey, String[] effects) {
        final List<String> rows = new ArrayList<>();
        if (effects != null) {
            for (final String effect : effects) {
                if (effect == null) {
                    continue;
                }
                final String cleaned = effect.trim();
                if (cleaned.isEmpty()) {
                    continue;
                }
                Potion potion = null;
                try {
                    JsonObject rule = RuleJson.read(cleaned);
                    if (rule.has("potion")) {
                        JsonObject selector = RuleJson.object(rule.get("potion"), "potion");
                        potion = Potion.getPotionFromResourceLocation(RuleJson.string(selector.get("id"), "potion.id"));
                    }
                } catch (IllegalArgumentException ignored) {
                    // Preserve the full rule below when it has no simple potion name.
                }
                String name = potion == null ? cleaned : potion.getRegistryName().toString();
                if (potion != null && I18n.hasKey(potion.getName())) {
                    name = new TextComponentTranslation(potion.getName()).getUnformattedComponentText() + TextFormatting.GRAY + " (" + name + ")";
                } else {
                    name = TextFormatting.GRAY + name;
                }
                rows.add(name);
            }
        }
        addSection(lines, headingKey, rows);
    }

    private static void addSection(List<String> lines, String headingKey, List<String> rows) {
        if (rows.isEmpty()) {
            return;
        }
        if (!lines.isEmpty()) {
            lines.add(null);
        }
        lines.add(TextFormatting.GOLD + new TextComponentTranslation(headingKey).getUnformattedComponentText());
        lines.addAll(rows);
    }

    private static String formatAttribute(String attribute, BigDecimal[] values) {
        final String translationKey = "attribute.name." + attribute;
        String name = I18n.hasKey(translationKey) ? new TextComponentTranslation(translationKey).getUnformattedComponentText() : attribute;
        if (!I18n.hasKey(translationKey)) {
            final int namespace = name.lastIndexOf('.');
            if (namespace >= 0) {
                name = name.substring(namespace + 1);
            }
            name = name.replaceAll("([a-z])([A-Z])", "$1 $2");
            if (!name.isEmpty()) {
                name = Character.toUpperCase(name.charAt(0)) + name.substring(1);
            }
        }
        final List<String> amounts = new ArrayList<>();
        for (int operation = 0; operation < values.length; operation++) {
            if (values[operation].signum() == 0) {
                continue;
            }
            final BigDecimal value = operation == 0 ? values[operation] : values[operation].movePointRight(2);
            final TextFormatting color = value.signum() >= 0 ? TextFormatting.GREEN : TextFormatting.RED;
            amounts.add(color + (value.signum() >= 0 ? "+" : "") + value.stripTrailingZeros().toPlainString()
                    + (operation == 0 ? "" : "%") + TextFormatting.DARK_GRAY + " (OP:" + operation + ")");
        }
        return TextFormatting.GRAY + name + TextFormatting.WHITE + ": " + String.join(TextFormatting.GRAY + ", ", amounts);
    }
}
