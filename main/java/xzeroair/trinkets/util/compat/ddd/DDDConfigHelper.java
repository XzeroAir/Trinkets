package xzeroair.trinkets.util.compat.ddd;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.DamageSource;
import xzeroair.trinkets.util.config.compat.ConfigDDD;
import yeelp.distinctdamagedescriptions.registries.DDDRegistries;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/** Config application used only by the installed DDD integration. */
public class DDDConfigHelper {

    public static boolean isAttackEligible(ConfigDDD config, EntityLivingBase attacker, DamageSource source) {
        if (config == null) {
            return false;
        }
        boolean melee = source.getTrueSource() == attacker && source.getImmediateSource() == attacker && !source.isProjectile() && !source.isMagicDamage() && !source.isExplosion();
        if ((config.MELEE_ONLY || config.BASIC_ATTACKS_ONLY) && !melee) {
            return false;
        }
        return !config.BASIC_ATTACKS_ONLY || (attacker.getHeldItemMainhand().isEmpty() && attacker.getHeldItemOffhand()
                .isEmpty());
    }


    public static void applyAttack(ConfigDDD config, float baseDamage, Map<String, Float> damage) {
        if (config == null || config.ATTACK_DAMAGE.length == 0) {
            return;
        }
        Map<String, Float> values = parseValues(config.ATTACK_DAMAGE, baseDamage, true);
        if (values == null || config.ATTACK_MODE == null) {
            return;
        }
        Map<String, Float> result = new LinkedHashMap<>();
        if (config.ATTACK_MODE == ConfigDDD.AttackMode.ADD) {
            result.putAll(damage);
        }
        for (Map.Entry<String, Float> entry : values.entrySet()) {
            result.merge(entry.getKey(), entry.getValue(), Float::sum);
        }
        if (!validValues(result, true)) {
            return;
        }
        if (!damage.isEmpty()) {
            damage.clear();
        }
        damage.putAll(result);
    }

    public static void applyDefense(ConfigDDD config, Map<String, Float> resistances, Set<String> immunities) {
        if (config == null || (config.RESISTANCES.length == 0 && config.IMMUNITIES.length == 0)) {
            return;
        }
        Map<String, Float> values = parseValues(config.RESISTANCES, 1F, false);
        if (values == null) {
            return;
        }
        for (String type : config.IMMUNITIES) {
            if (type == null || DDDRegistries.damageTypes.get(type) == null) {
                return;
            }
        }
        Map<String, Float> result = new LinkedHashMap<>(resistances);
        for (Map.Entry<String, Float> entry : values.entrySet()) {
            result.merge(entry.getKey(), entry.getValue(), Float::sum);
        }
        if (!validValues(result, false)) {
            return;
        }
        if (!resistances.isEmpty()) {
            resistances.clear();
        }
        resistances.putAll(result);
        for (String type : config.IMMUNITIES) {
            immunities.add(type);
        }
    }

    /** Validate the complete owner contribution before changing the event maps. */
    protected static Map<String, Float> parseValues(String[] entries, float base, boolean damage) {
        Map<String, Float> values = new LinkedHashMap<>();
        for (String entry : entries) {
            if (entry == null) {
                return null;
            }
            String[] parts = entry.split("=", -1);
            if (parts.length != 2 || DDDRegistries.damageTypes.get(parts[0]) == null) {
                return null;
            }
            String amount = parts[1];
            boolean percent = amount.endsWith("%");
            try {
                float value = Float.parseFloat(percent ? amount.substring(0, amount.length() - 1) : amount);
                if (percent) {
                    value = base * (value / 100F);
                }
                if (!Float.isFinite(value) || (damage && value < 0F)) {
                    return null;
                }
                values.merge(parts[0], value, Float::sum);
            } catch (NumberFormatException exception) {
                return null;
            }
        }
        return validValues(values, damage) ? values : null;
    }

    protected static boolean validValues(Map<String, Float> values, boolean damage) {
        for (Float value : values.values()) {
            if (value == null || !Float.isFinite(value) || (damage && value < 0F)) {
                return false;
            }
        }
        return true;
    }
}
