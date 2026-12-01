package xzeroair.trinkets.mixin;

import com.fuzs.aquaacrobatics.entity.EntitySize;
import com.fuzs.aquaacrobatics.entity.Pose;
import com.fuzs.aquaacrobatics.entity.player.IPlayerResizeable;
import com.fuzs.aquaacrobatics.integration.IntegrationManager;
import com.fuzs.aquaacrobatics.integration.trinketsandbaubles.TrinketsAndBaublesIntegration;
import net.minecraft.entity.player.EntityPlayer;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Dynamic;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import xzeroair.trinkets.capabilities.Capabilities;
import xzeroair.trinkets.capabilities.race.EntityProperties;
import xzeroair.trinkets.races.EntityRacePropertiesHandler;
import xzeroair.trinkets.util.TrinketsConfig;
import xzeroair.trinkets.util.compat.aquaacrobatics.AquaAcrobaticsCompat;
import xzeroair.trinkets.util.compat.aquaacrobatics.IAquaSizedPlayer;

import javax.annotation.Nullable;

// Injections resolve after methods merge. AA's priority-1000 methods require a higher-priority redirect.
@Mixin(value = EntityPlayer.class, priority = 1001)
public abstract class AquaAcrobaticsPlayerMixin implements IAquaSizedPlayer {

    @Dynamic("Added by Aqua Acrobatics")
    @Inject(method = "getSize", remap = false, at = @At("RETURN"), cancellable = true)
    private void useRaceDimensions(Pose pose, CallbackInfoReturnable<EntitySize> callback) {
        final EntityRacePropertiesHandler raceHandler = this.getAquaRaceHandler();
        final EntitySize size = callback.getReturnValue();
        if (raceHandler == null || size.fixed) {
            return;
        }
        // AA imports height as a uniform factor. Replace only that factor, preserving other integrations.
        final float factor = IntegrationManager.isTrinketsAndBaublesEnabled() ? TrinketsAndBaublesIntegration.getResizeFactor((EntityPlayer) (Object) this) : 1F;
        callback.setReturnValue(EntitySize.flexible(raceHandler.getWidth(size.width / factor), raceHandler.getHeight(size.height / factor)));
    }

    @Dynamic("Added by Aqua Acrobatics")
    @Inject(method = "getStandingEyeHeight", remap = false, at = @At("RETURN"), cancellable = true)
    private void useRaceEyeHeight(Pose pose, EntitySize size, CallbackInfoReturnable<Float> callback) {
        final EntityRacePropertiesHandler raceHandler = this.getAquaRaceHandler();
        if (raceHandler == null || !TrinketsConfig.CLIENT.CAMERA_HEIGHT) {
            return;
        }
        final float height;
        switch (pose) {
            case SLEEPING:
            case DYING:
                return;
            case CROUCHING:
                height = 1.5F;
                break;
            case SWIMMING:
            case FALL_FLYING:
            case SPIN_ATTACK:
                height = 0.6F;
                break;
            default:
                height = 1.8F;
        }
        // Scale AA's normal posture eye proportionally, rather than subtracting 0.35 from a tiny race eye.
        float eyeHeight = callback.getReturnValueF() * raceHandler.getHeight(height) / height;
        eyeHeight += raceHandler.getMountedRenderOffset();
        callback.setReturnValue(raceHandler.getMountedEyeHeight(eyeHeight));
    }

    @Dynamic("Added by Aqua Acrobatics")
    @Inject(method = "updateEyeHeight", remap = false, at = @At("HEAD"))
    private void refreshRaceSize(CallbackInfo callback) {
        if (this.getAquaRaceHandler() == null) {
            return;
        }
        final IPlayerResizeable player = (IPlayerResizeable) this;
        final EntitySize size = player.getSize(player.getPose());
        if (player.isResizingAllowed() && (size.width != player.getWidth() || size.height != player.getHeight())) {
            player.recalculateSize();
        }
    }

    @Dynamic("Added by Aqua Acrobatics")
    @Redirect(method = "updateEyeHeight", remap = false, at = @At(value = "FIELD", target = "Lnet/minecraft/entity/player/EntityPlayer;eyeHeight:F", opcode = Opcodes.GETFIELD))
    private float refreshRaceEyeHeight(EntityPlayer player) {
        // Refresh AA's eye height when only the race size has changed.
        // This value is used only for the comparison, not as the actual eye height.
        return AquaAcrobaticsCompat.ownsSize(player) ? Float.NaN : player.eyeHeight;
    }

    @Unique
    @Nullable
    private EntityRacePropertiesHandler getAquaRaceHandler() {
        final EntityPlayer player = (EntityPlayer) (Object) this;
        if (!AquaAcrobaticsCompat.ownsSize(player)) {
            return null;
        }
        final EntityProperties properties = Capabilities.getEntityProperties(player);
        return properties == null ? null : properties.getRaceHandler();
    }
}
