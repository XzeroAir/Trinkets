package xzeroair.trinkets.util.compat.ddd;

import net.minecraft.entity.EntityLivingBase;
import net.minecraftforge.common.MinecraftForge;
import xzeroair.trinkets.Trinkets;
import xzeroair.trinkets.util.TrinketsConfig;

/** Registers DDD combat hooks when DDD is installed. DDD API calls stay in DDDCombatHandler so this class can load without the mod. */
public class DDDCompat {

    public static final String MODID = "distinctdamagedescriptions";

    public static void init() {
        if (Trinkets.MOD_COMPAT.DistinctDamageDescriptions) {
            MinecraftForge.EVENT_BUS.register(DDDCombatHandler.INSTANCE);
        }
    }

    public static boolean isModEnabled() {
        return Trinkets.MOD_COMPAT.DistinctDamageDescriptions && TrinketsConfig.compat.DISTINCT_DAMAGE_DESCRIPTIONS;
    }

    /** Returns whether DDD compatibility is enabled. The entity argument is unused. */
    public static boolean isModEnabled(EntityLivingBase entity) {
        return Trinkets.MOD_COMPAT.DistinctDamageDescriptions && TrinketsConfig.compat.DISTINCT_DAMAGE_DESCRIPTIONS;
    }
}
