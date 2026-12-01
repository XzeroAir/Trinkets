package xzeroair.trinkets.util.compat.enhancedvisuals;

import xzeroair.trinkets.Trinkets;
import xzeroair.trinkets.util.TrinketsConfig;

public class EnhancedVisualsCompat {

    private static final String MOD_LANG_NAME = "Enhanced Visuals";

    public static boolean isModEnabled() {
        return Trinkets.MOD_COMPAT.EnhancedVisuals && TrinketsConfig.compat.ENHANCED_VISUALS;
    }

    public static String getModName() {
        return MOD_LANG_NAME;
    }
}
