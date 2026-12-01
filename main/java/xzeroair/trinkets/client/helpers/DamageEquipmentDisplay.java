package xzeroair.trinkets.client.helpers;

import net.minecraft.item.ItemStack;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import xzeroair.trinkets.util.ConstantsLang;
import xzeroair.trinkets.util.compat.ddd.DDDCompat;
import xzeroair.trinkets.util.damage.DamageComposition;
import xzeroair.trinkets.util.damage.DamageEquipment;

import java.math.BigDecimal;
import java.util.*;

/** Shows the item's configured rules, not the wearer's combined combat stats. */
@SideOnly(Side.CLIENT)
public class DamageEquipmentDisplay {

    public static void addTooltip(ItemStack stack, List<String> tooltip) {
        if (stack.isEmpty() || DDDCompat.isModEnabled()) {
            return;
        }
        List<String> rows = new ArrayList<>();
        for (DamageEquipment.ItemRule entry : DamageEquipment.get().describe(stack)) {
            List<String> values = entry.classification == null ? Collections.singletonList(defense(entry.rule)) : classification(entry.classification);
            if (values.isEmpty() || values.size() == 1 && values.get(0).isEmpty()) {
                continue;
            }
            String key = ConstantsLang.TOOLTIP_DAMAGE_PREFIX + entry.kind;
            String slot = entry.slot == null ? "" : text(ConstantsLang.TOOLTIP_SLOT_PREFIX + entry.slot);
            String value = values.size() == 1 ? values.get(0) : "";
            String row = entry.slot == null ? text(key, value) : text(key, slot, value);
            if (entry.projectile != null) {
                row += TextFormatting.GRAY + " [" + entry.projectile + "]";
            }
            rows.add(TextFormatting.AQUA + row.trim() + TextFormatting.RESET);
            if (values.size() > 1) {
                for (String component : values) {
                    rows.add(" " + TextFormatting.GRAY + "- " + TextFormatting.RESET + component);
                }
            }
        }
        if (rows.isEmpty()) {
            return;
        }
        int index = Math.min(1, tooltip.size());
        if (index < tooltip.size() && !tooltip.get(index).isEmpty()) {
            rows.add("");
        }
        tooltip.addAll(index, rows);
    }


    protected static List<String> classification(DamageComposition composition) {
        List<String> values = new ArrayList<>();
        for (String category : composition.labels) {
            values.add(label(category));
        }
        for (Map.Entry<String, Double> entry : composition.shares.entrySet()) {
            values.add(text(ConstantsLang.TOOLTIP_DAMAGE_PORTION, percentage(entry.getValue()), label(entry.getKey())));
        }
        if (composition.bonusDamage != 0D) {
            values.add(text(ConstantsLang.TOOLTIP_DAMAGE_BONUS_DAMAGE, percentage(composition.bonusDamage)));
        }
        for (Map.Entry<String, Double> entry : composition.bonuses.entrySet()) {
            if (entry.getValue() != 0D) {
                values.add(text(ConstantsLang.TOOLTIP_DAMAGE_BONUS, percentage(entry.getValue()), label(entry.getKey())));
            }
        }
        if (composition.baseExact != 0D) {
            values.add(text(ConstantsLang.TOOLTIP_DAMAGE_FLAT_BONUS_DAMAGE, BigDecimal.valueOf(composition.baseExact)
                    .stripTrailingZeros()
                    .toPlainString()));
        }
        for (Map.Entry<String, Double> entry : composition.bonusExact.entrySet()) {
            if (entry.getValue() != 0D) {
                values.add(text(ConstantsLang.TOOLTIP_DAMAGE_FLAT_BONUS, BigDecimal.valueOf(entry.getValue())
                        .stripTrailingZeros()
                        .toPlainString(), label(entry.getKey())));
            }
        }
        return values;
    }

    protected static String defense(String rule) {
        Map<String, String> fields = new LinkedHashMap<>();
        for (String part : rule.split(";")) {
            String[] pair = part.trim().split("=", 2);
            if (pair.length != 2) {
                return DamageRuleDisplay.format(rule);
            }
            fields.put(pair[0].trim(), pair[1].trim());
        }
        // Only unconditional rules can be shortened to a protection percentage.
        if (fields.size() == 3 && fields.getOrDefault("damage", "").equals("*") && fields.containsKey("tag")) {
            String category = DamageRuleDisplay.typeName(fields.get("tag"));
            String effect = fields.containsKey("resist") ? "resist" : fields.containsKey("weak") ? "weak" : null;
            if (category != null && effect != null) {
                String amount = fields.get(effect);
                String number = new BigDecimal(amount.substring(0, amount.length() - 1)).stripTrailingZeros()
                        .toPlainString();
                return text(ConstantsLang.TOOLTIP_DAMAGE_PREFIX + effect, category, number);
            }
        }
        return DamageRuleDisplay.format(rule);
    }

    protected static String percentage(double amount) {
        return BigDecimal.valueOf(amount).movePointRight(2).stripTrailingZeros().toPlainString();
    }

    protected static String label(String category) {
        String name = DamageRuleDisplay.typeName("is" + category);
        return name == null ? category : name;
    }

    protected static String text(String key, Object... arguments) {
        return new TextComponentTranslation(key, arguments).getUnformattedComponentText();
    }
}
