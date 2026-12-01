package xzeroair.trinkets.util.compat.ido;

import net.minecraft.entity.EntityLivingBase;
import xzeroair.trinkets.Trinkets;
import xzeroair.trinkets.util.TrinketsConfig;

public final class IdoCompat {

    private IdoCompat() {
    }

    public static boolean isModEnabled() {
        return Trinkets.MOD_COMPAT.Ido && (Trinkets.proxy.getSide()
                                                   .isClient() ? TrinketsConfig.getClientStore().MOD_COMPAT_IDO_SWIMMING : TrinketsConfig.compat.IDO_SWIMMING);
    }

    public static boolean isSwimming(EntityLivingBase entity) {
        return entity != null && isModEnabled() && !entity.isRiding() && entity.isInWater() && entity.isSprinting();
    }
}
