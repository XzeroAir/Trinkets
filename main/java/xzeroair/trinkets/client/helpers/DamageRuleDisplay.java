package xzeroair.trinkets.client.helpers;

import net.minecraft.client.resources.I18n;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import xzeroair.trinkets.init.Elements;
import xzeroair.trinkets.util.ConstantsLang;
import xzeroair.trinkets.util.damage.DamageClassification;
import xzeroair.trinkets.util.damage.DamageRulePool;
import xzeroair.trinkets.util.rules.RuleJson;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Formats damage rules and resistance values for display. */
@SideOnly(Side.CLIENT)
public final class DamageRuleDisplay {

    private DamageRuleDisplay() {
    }

    /** Shows resistance as a signed percentage, with the difference from the race's base resistance. */
    public static String formatResistance(String category, double base, double current) {
        String label = typeName("is" + category);
        if (label == null) {
            label = category;
        }
        return label + TextFormatting.RESET + ": " + formatResistance(base, current);
    }

    public static String formatResistance(String category, double[] base, double[] current, boolean[] present) {
        return formatResistance(category, base, current, present, new boolean[present.length]);
    }

    public static String formatResistance(String category, double[] base, double[] current, boolean[] present, boolean[] healing) {
        return formatResistance(category, base, current, present, healing, new double[present.length]);
    }

    public static String formatResistance(String category, double[] base, double[] current, boolean[] present, boolean[] healing, double[] conversion) {
        String label = typeName("is" + category);
        if (label == null) {
            label = category;
        }
        final List<String> stages = new ArrayList<>();
        for (int stage = 0; stage < present.length; stage++) {
            if (present[stage]) {
                String timing = stage == 0 ? "" : TextFormatting.GRAY + new TextComponentTranslation(ConstantsLang.GUI_DAMAGE_STAGE_PREFIX + (stage - 1)).getUnformattedComponentText() + " ";
                String value = timing + formatResistance(base[stage], current[stage]);
                boolean hasBase = stage == 1 || stage == 2;
                if (healing[stage] || hasBase && healing[0]) {
                    double protection = current[stage] + (hasBase ? current[0] : 0D);
                    String key = protection > 1D ? ConstantsLang.GUI_DAMAGE_OVERHEAL : ConstantsLang.GUI_DAMAGE_OVERHEAL_ENABLED;
                    value += " " + TextFormatting.GREEN + "[" + new TextComponentTranslation(key).getUnformattedComponentText() + "]" + TextFormatting.RESET;
                }
                if (conversion[stage] > 0D) {
                    String percentage = BigDecimal.valueOf(Math.min(1D, conversion[stage]))
                            .movePointRight(2)
                            .stripTrailingZeros()
                            .toPlainString();
                    value += " " + TextFormatting.GREEN + "[" + new TextComponentTranslation(ConstantsLang.GUI_DAMAGE_CONVERSION, percentage).getUnformattedComponentText() + "]" + TextFormatting.RESET;
                }
                stages.add(value);
            }
        }
        return label + TextFormatting.RESET + ": " + String.join(TextFormatting.GRAY + " | ", stages);
    }

    private static String formatResistance(double base, double current) {
        final BigDecimal value = BigDecimal.valueOf(current)
                .movePointRight(2)
                .setScale(4, RoundingMode.HALF_UP)
                .stripTrailingZeros();
        final BigDecimal adjustment = BigDecimal.valueOf(current)
                .subtract(BigDecimal.valueOf(base))
                .movePointRight(2)
                .setScale(4, RoundingMode.HALF_UP)
                .stripTrailingZeros();
        final TextFormatting color = value.signum() == 0 && adjustment.signum() > 0 ? TextFormatting.GRAY : value.signum() < 0 || adjustment.signum() < 0 ? TextFormatting.RED : value.signum() > 0 || adjustment.signum() > 0 ? TextFormatting.GREEN : TextFormatting.GRAY;
        String row = color + value.toPlainString() + "%" + TextFormatting.RESET;
        if (adjustment.signum() != 0) {
            row += " (" + (adjustment.signum() < 0 ? TextFormatting.RED : TextFormatting.GREEN) + (adjustment.signum() > 0 ? "+" : "") + adjustment.toPlainString() + "%" + TextFormatting.RESET + ")";
        }
        return row;
    }

    public static String format(String rule) {
        if (rule == null || rule.trim().isEmpty()) {
            return "";
        }
        final String raw = rule.trim();
        if (RuleJson.isObjectEntry(raw)) {
            // Keep the full text when a rule needs more than a category and percentage.
            final Map<String, Double> totals = DamageRulePool.builder()
                    .add(new String[]{raw}, null)
                    .build()
                    .getAttributeTotals();
            if (totals.size() == 1) {
                final Map.Entry<String, Double> entry = totals.entrySet().iterator().next();
                final String label = typeName("is" + entry.getKey());
                if (label != null) {
                    final BigDecimal percentage = BigDecimal.valueOf(-entry.getValue())
                            .movePointRight(2)
                            .stripTrailingZeros();
                    final TextFormatting color = percentage.signum() < 0 ? TextFormatting.GREEN : percentage.signum() > 0 ? TextFormatting.RED : TextFormatting.GRAY;
                    return color + (percentage.signum() > 0 ? "+" : "") + percentage.toPlainString() + "%" + TextFormatting.RESET + " " + label + TextFormatting.GRAY + " (" + rule.trim() + ")";
                }
            }
            return TextFormatting.GRAY + raw;
        }
        return TextFormatting.GRAY + raw;
    }

    private static String damageName(String id) {
        if (id.equals("*")) {
            return new TextComponentTranslation(ConstantsLang.TOOLTIP_DAMAGE_ALL).getUnformattedComponentText();
        }
        if (!id.matches("[A-Za-z0-9_.:-]+")) {
            return null;
        }
        final String key = id.startsWith(ConstantsLang.DAMAGE_TYPE + ".") ? id : ConstantsLang.DAMAGE_TYPE + "." + id;
        return I18n.hasKey(key) ? new TextComponentTranslation(key).getUnformattedComponentText() : id;
    }

    public static String typeName(String flag) {
        switch (flag) {
            case "*":
                return new TextComponentTranslation(ConstantsLang.TOOLTIP_DAMAGE_ALL).getUnformattedComponentText();
            case "isFire":
                return Elements.FIRE.getDisplayName();
            case "isIce":
                return Elements.ICE.getDisplayName();
            case "isLightning":
                return Elements.LIGHTNING.getDisplayName();
            case "isLight":
                return Elements.LIGHT.getDisplayName();
            case "isDark":
                return Elements.DARK.getDisplayName();
            case "isWater":
                return Elements.WATER.getDisplayName();
            case "isEarth":
                return Elements.EARTH.getDisplayName();
            case "isAir":
                return Elements.AIR.getDisplayName();
            case "isPoison":
                return Elements.POISON.getDisplayName();
            case "isVoid":
                return Elements.VOID.getDisplayName();
            case "isWood":
                return Elements.WOOD.getDisplayName();
            case "isNeutral":
                return Elements.NEUTRAL.getDisplayName();
            case "isMelee":
                return new TextComponentTranslation(ConstantsLang.TOOLTIP_MELEE).getUnformattedComponentText();
            case "isMagic":
                return new TextComponentTranslation(ConstantsLang.TOOLTIP_MAGIC).getUnformattedComponentText();
            case "isProjectile":
                return new TextComponentTranslation(ConstantsLang.TOOLTIP_PROJECTILE).getUnformattedComponentText();
            case "isExplosion":
                return new TextComponentTranslation(ConstantsLang.TOOLTIP_EXPLOSION).getUnformattedComponentText();
            default:
                if (flag.startsWith("is") && DamageClassification.isCategory(flag.substring(2))) {
                    String key = "xat.damage_label." + flag.substring(2);
                    String label = new TextComponentTranslation(key).getUnformattedComponentText();
                    return label.equals(key) ? flag.substring(2) : label;
                }
                return null;
        }
    }
}
