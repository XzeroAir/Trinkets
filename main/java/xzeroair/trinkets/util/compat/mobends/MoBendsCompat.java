package xzeroair.trinkets.util.compat.mobends;

import goblinbob.mobends.core.util.BenderHelper;
import net.minecraft.entity.EntityLivingBase;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import xzeroair.trinkets.Trinkets;
import xzeroair.trinkets.util.TrinketsConfig;

public class MoBendsCompat {

    public MoBendsCompat() {
    }

    public static final boolean isModEnabled() {
        return Trinkets.MOD_COMPAT.MoBends && TrinketsConfig.compat.MO_BENDS;
    }

    @SideOnly(Side.CLIENT)
    public static boolean isEntityAnimated(EntityLivingBase entity) {
        try {
            return isModEnabled() && BenderHelper.isEntityAnimated(entity);
        } catch (Exception | LinkageError e) {
            return false;
        }
    }
}
