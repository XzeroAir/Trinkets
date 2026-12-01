package xzeroair.trinkets.util.compat.toughasnails;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.potion.Potion;
import toughasnails.api.TANPotions;
import toughasnails.api.config.GameplayOption;
import toughasnails.api.config.SyncedConfig;
import toughasnails.api.stat.capability.ITemperature;
import toughasnails.api.stat.capability.IThirst;
import toughasnails.api.temperature.Temperature;
import toughasnails.api.temperature.TemperatureHelper;
import toughasnails.api.temperature.TemperatureScale;
import toughasnails.api.temperature.TemperatureScale.TemperatureRange;
import toughasnails.api.thirst.ThirstHelper;
import xzeroair.trinkets.Trinkets;
import xzeroair.trinkets.util.TrinketsConfig;
import xzeroair.trinkets.util.helpers.DebugHelper;

public class TANCompat {

    private static boolean getTanEnabled() {
        final boolean tanEnabled = (Trinkets.MOD_COMPAT.ToughAsNails && TrinketsConfig.compat.TOUGH_AS_NAILS);
        return tanEnabled;
    }

    public static void addThirst(EntityPlayer player, int amount, int saturation) {
        if (getTanEnabled()) {
            final IThirst thirst = ThirstHelper.getThirstData(player);
            thirst.addStats(amount, saturation);
        }
    }

    public static double getTemperature(EntityPlayer player) {
        if (!getTanEnabled()) {
            return Double.NaN;
        }
        ITemperature temperature = TemperatureHelper.getTemperatureData(player);
        if (temperature == null || temperature.getTemperature() == null) {
            return Double.NaN;
        }
        return temperature.getTemperature().getRawValue();
    }

    public static boolean changeTemperature(EntityPlayer player, int amount, boolean simulate) {
        if (!getTanEnabled() || !SyncedConfig.getBooleanValue(GameplayOption.ENABLE_TEMPERATURE)) {
            return false;
        }
        ITemperature temperature = TemperatureHelper.getTemperatureData(player);
        if (temperature == null || temperature.getTemperature() == null) {
            return false;
        }
        int current = temperature.getTemperature().getRawValue();
        int next = (int) Math.max(0L, Math.min(TemperatureScale.getScaleTotal(), (long) current + amount));
        if (next == current) {
            return false;
        }
        if (!simulate) {
            temperature.setTemperature(new Temperature(next));
            DebugHelper.info(() -> "[Actions/Temperature] provider=ToughAsNails target=" + player.getEntityId() + " delta=" + amount + " before=" + current + " after=" + next);
        }
        return true;
    }

    public static double getWater(EntityPlayer player) {
        if (!getTanEnabled()) {
            return Double.NaN;
        }
        IThirst thirst = ThirstHelper.getThirstData(player);
        return thirst == null ? Double.NaN : thirst.getThirst();
    }

    public static void ClearTemperature(EntityPlayer player) {
        if (getTanEnabled()) {
            final ITemperature temp = TemperatureHelper.getTemperatureData(player);
            temp.setTemperature(new Temperature(TemperatureScale.getScaleMidpoint()));
        }
    }

    public static void immuneToHeat(EntityPlayer player) {
        if (getTanEnabled()) {
            final ITemperature temp = TemperatureHelper.getTemperatureData(player);
            if (temp.getTemperature().getRange() == TemperatureRange.HOT) {
                temp.setTemperature(new Temperature(19));
            }
        }
    }

    public static void immuneToCold(EntityPlayer player) {
        if (getTanEnabled()) {
            final ITemperature temp = TemperatureHelper.getTemperatureData(player);
            if (temp.getTemperature().getRange() == TemperatureRange.ICY) {
                temp.setTemperature(new Temperature(6));
            }

        }
    }

    public static void clearThirst(EntityLivingBase entity) {
        if (getTanEnabled()) {
            if (entity.isPotionActive(TANPotions.thirst)) {
                entity.removePotionEffect(TANPotions.thirst);
            }
        }
    }

    public static Potion getTANThirst() {
        return TANPotions.thirst;
    }

    public static Potion getTANHypothermia() {
        return TANPotions.hypothermia;
    }

    public static Potion getTANHyperthermia() {
        return TANPotions.hyperthermia;
    }

}
