package xzeroair.trinkets.util.compat.aquaacrobatics;

import com.fuzs.aquaacrobatics.entity.EntitySize;
import com.fuzs.aquaacrobatics.entity.Pose;
import com.fuzs.aquaacrobatics.entity.player.IPlayerResizeable;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.fml.common.Optional;
import xzeroair.trinkets.Trinkets;
import xzeroair.trinkets.util.TrinketsConfig;

/**
 * Keeps Aqua Acrobatics in charge of player poses and collision dimensions.
 */
public final class AquaAcrobaticsCompat {

    private AquaAcrobaticsCompat() {
    }

    public static boolean isModEnabled() {
        return Trinkets.MOD_COMPAT.AquaAcrobatics && (Trinkets.proxy.getSide()
                                                              .isClient() ? TrinketsConfig.getClientStore().MOD_COMPAT_AQUA_ACROBATICS : TrinketsConfig.compat.AQUA_ACROBATICS);
    }

    public static boolean isSwimming(EntityLivingBase entity) {
        return entity != null && isModEnabled() && !entity.isRiding() && entity.isInWater() && entity.isSprinting();
    }

    public static boolean ownsSize(EntityLivingBase entity) {
        return entity instanceof EntityPlayer && isModEnabled();
    }

    @Optional.Method(modid = "aquaacrobatics")
    public static void updateSize(EntityPlayer player) {
        if (player instanceof IAquaSizedPlayer) {
            // The extension resolves posture eyes from an unscaled Forge baseline.
            player.eyeHeight = player.getDefaultEyeHeight();
            return;
        }
        if (!(player instanceof IPlayerResizeable)) {
            return;
        }
        // Basic compatibility remains available when our optional extension is off or unavailable.
        final IPlayerResizeable resizable = (IPlayerResizeable) player;
        final Pose pose = resizable.getPose();
        final EntitySize size = resizable.getSize(pose);
        final boolean allowed = resizable.isResizingAllowed();
        if (allowed && (size.width != resizable.getWidth() || size.height != resizable.getHeight())) {
            resizable.recalculateSize();
        }
        float eye = player.getDefaultEyeHeight();
        if (TrinketsConfig.CLIENT.CAMERA_HEIGHT && (pose == Pose.STANDING || pose == Pose.CROUCHING)) {
            final float height = pose == Pose.CROUCHING ? 1.5F : 1.8F;
            final float offset = pose == Pose.CROUCHING ? (allowed ? 0.35F : 0.08F) : 0F;
            // Compensate AA's fixed crouch subtraction rather than lowering the field twice.
            eye = ((eye - offset) * size.height / height) + offset;
        }
        // AA's fixed swimming/flying eye cannot be customized through this public API.
        player.eyeHeight = eye;
    }
}
