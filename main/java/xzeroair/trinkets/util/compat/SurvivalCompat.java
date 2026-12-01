package xzeroair.trinkets.util.compat;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.potion.Potion;
import net.minecraftforge.common.util.FakePlayer;
import xzeroair.trinkets.Trinkets;
import xzeroair.trinkets.compatibility.ModCompat;
import xzeroair.trinkets.util.TrinketsConfig;
import xzeroair.trinkets.util.compat.simpledifficulty.SDCompat;
import xzeroair.trinkets.util.compat.toughasnails.TANCompat;
import xzeroair.trinkets.util.helpers.EntityHelper;

import java.util.ArrayList;
import java.util.List;

public class SurvivalCompat {

    public static boolean isSurvivalModsActive() {
        return isSimpleDifficulty() || isToughAsNails();
    }

    public static boolean isSimpleDifficulty() {
        final boolean sdEnabled = (Trinkets.MOD_COMPAT.SimpleDifficulty && TrinketsConfig.compat.SIMPLE_DIFFICULTY);
        return sdEnabled;
    }

    public static boolean isToughAsNails() {
        final boolean tanEnabled = (Trinkets.MOD_COMPAT.ToughAsNails && TrinketsConfig.compat.TOUGH_AS_NAILS);
        return tanEnabled;
    }

    public static String getSurvivalMod() {
        if (isSimpleDifficulty()) {
            return ModCompat.ModNames.LANG_NAME_SIMPLE_DIFFICULTY;
        }
        if (isToughAsNails()) {
            return ModCompat.ModNames.LANG_NAME_TOUGH_AS_NAILS;
        }
        return "";
    }

    /** Reads temperature from the preferred survival mod; missing data does not count as zero. */
    public static double getTemperature(EntityLivingBase entity) {
        if (!(entity instanceof EntityPlayer)) {
            return Double.NaN;
        }
        if (isSimpleDifficulty()) {
            return SDCompat.getTemperature((EntityPlayer) entity);
        }
        if (isToughAsNails()) {
            return TANCompat.getTemperature((EntityPlayer) entity);
        }
        return Double.NaN;
    }

    public static double getWater(EntityLivingBase entity) {
        if (!(entity instanceof EntityPlayer)) {
            return Double.NaN;
        }
        if (isSimpleDifficulty()) {
            return SDCompat.getWater((EntityPlayer) entity);
        }
        if (isToughAsNails()) {
            return TANCompat.getWater((EntityPlayer) entity);
        }
        return Double.NaN;
    }

    /** Changes temperature in the provider's units. Simulation checks availability without changing it or spending mana. */
    public static boolean changeTemperature(EntityLivingBase entity, int amount, boolean simulate) {
        if (!(entity instanceof EntityPlayer) || !EntityHelper.isServerWorld(entity) || amount == 0) {
            return false;
        }
        if (isSimpleDifficulty()) {
            return SDCompat.changeTemperature((EntityPlayer) entity, amount, simulate);
        }
        if (isToughAsNails()) {
            return TANCompat.changeTemperature((EntityPlayer) entity, amount, simulate);
        }
        return false;
    }

    /** Restores water through the same provider used by getWater. */
    public static void restoreWater(EntityLivingBase entity, int amount) {
        if (!(entity instanceof EntityPlayer)) {
            return;
        }
        if (isSimpleDifficulty()) {
            SDCompat.addThirst((EntityPlayer) entity, amount, 0);
        } else if (isToughAsNails()) {
            TANCompat.addThirst((EntityPlayer) entity, amount, 0);
        }
    }

    public static void addThirst(EntityLivingBase player, int amount, int saturation) {
        if (!(player instanceof EntityPlayer || player instanceof FakePlayer)) {
            return;
        }
        if (isSimpleDifficulty()) {
            try {
                SDCompat.addThirst((EntityPlayer) player, amount, saturation);
            } catch (final Exception e) {
                e.printStackTrace();
            }
        }
        if (isToughAsNails()) {
            try {
                TANCompat.addThirst((EntityPlayer) player, amount, saturation);
            } catch (final Exception e) {
                e.printStackTrace();
            }
        }
    }

    public static void ClearTemperature(EntityLivingBase player) {
        if (!(player instanceof EntityPlayer || player instanceof FakePlayer)) {
            return;
        }
        if (isSimpleDifficulty()) {
            try {
                SDCompat.ClearTemperature((EntityPlayer) player);
            } catch (final Exception e) {
                e.printStackTrace();
            }
        }
        if (isToughAsNails()) {
            try {
                TANCompat.ClearTemperature((EntityPlayer) player);
            } catch (final Exception e) {
                e.printStackTrace();
            }
        }
    }

    public static void immuneToHeat(EntityLivingBase player) {
        if (!(player instanceof EntityPlayer || player instanceof FakePlayer)) {
            return;
        }
        if (isSimpleDifficulty()) {
            try {
                SDCompat.immuneToHeat((EntityPlayer) player);
            } catch (final Exception e) {
                e.printStackTrace();
            }
        }
        if (isToughAsNails()) {
            try {
                TANCompat.immuneToHeat((EntityPlayer) player);
            } catch (final Exception e) {
                e.printStackTrace();
            }
        }
    }

    public static void immuneToCold(EntityLivingBase player) {
        if (!(player instanceof EntityPlayer || player instanceof FakePlayer)) {
            return;
        }
        if (isSimpleDifficulty()) {
            try {
                SDCompat.immuneToCold((EntityPlayer) player);
            } catch (final Exception e) {
                e.printStackTrace();
            }
        }
        if (isToughAsNails()) {
            try {
                TANCompat.immuneToCold((EntityPlayer) player);
            } catch (final Exception e) {
                e.printStackTrace();
            }
        }
    }

    public static void clearThirst(EntityLivingBase entity) {
        if (isSimpleDifficulty()) {
            try {
                SDCompat.clearThirst(entity);
            } catch (final Exception e) {
                e.printStackTrace();
            }
        }
        if (isToughAsNails()) {
            try {
                TANCompat.clearThirst(entity);
            } catch (final Exception e) {
                e.printStackTrace();
            }
        }
    }

    public static void clearParasites(EntityLivingBase entity) {
        if (isSimpleDifficulty()) {
            try {
                SDCompat.clearParasites(entity);
            } catch (final Exception e) {
                e.printStackTrace();
            }
        }
    }

    static List<Potion> thirsts = new ArrayList();
    static List<Potion> cold = new ArrayList();
    static List<Potion> hot = new ArrayList();

    public static List<Potion> getThirstEffects() {
        if (isSimpleDifficulty()) {
            try {
                final Potion SDThirst = SDCompat.getSDThirst();
                if (!thirsts.contains(SDThirst)) {
                    thirsts.add(SDCompat.getSDThirst());
                }
            } catch (final Exception e) {
                e.printStackTrace();
            }
        }
        if (isToughAsNails()) {
            try {
                final Potion TANThirst = TANCompat.getTANThirst();
                if (!thirsts.contains(TANThirst)) {
                    thirsts.add(TANCompat.getTANThirst());
                }
            } catch (final Exception e) {
                e.printStackTrace();
            }
        }
        return thirsts;
    }

    public static List<Potion> getHypothermiaEffects() {
        if (isSimpleDifficulty()) {
            try {
                final Potion SDHypo = SDCompat.getSDHypothermia();
                if (!cold.contains(SDHypo)) {
                    cold.add(SDCompat.getSDHypothermia());
                }
            } catch (final Exception e) {
                e.printStackTrace();
            }
        }
        if (isToughAsNails()) {
            try {
                final Potion TANHypo = TANCompat.getTANHypothermia();
                if (!cold.contains(TANHypo)) {
                    cold.add(TANCompat.getTANHypothermia());
                }
            } catch (final Exception e) {
                e.printStackTrace();
            }
        }
        return cold;
    }

    public static List<Potion> getHyperthermiaEffects() {
        if (isSimpleDifficulty()) {
            try {
                final Potion SDHyper = SDCompat.getSDHyperthermia();
                if (!hot.contains(SDHyper)) {
                    hot.add(SDCompat.getSDHyperthermia());
                }
            } catch (final Exception e) {
                e.printStackTrace();
            }
        }
        if (isToughAsNails()) {
            try {
                final Potion TANHyper = TANCompat.getTANHyperthermia();
                if (!hot.contains(TANHyper)) {
                    hot.add(TANCompat.getTANHyperthermia());
                }
            } catch (final Exception e) {
                e.printStackTrace();
            }
        }
        return hot;
    }

    public static Potion getSDParasitesPotionEffect() {
        if (isSimpleDifficulty()) {
            try {
                return SDCompat.getSDParasites();
            } catch (final Exception e) {
                e.printStackTrace();
            }
        }
        return null;
    }

}
