package xzeroair.trinkets.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.renderer.EntityRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Redirect;
import xzeroair.trinkets.capabilities.Capabilities;
import xzeroair.trinkets.client.events.IRaceCameraDistance;
import xzeroair.trinkets.util.TrinketsConfig;

@Mixin(EntityRenderer.class)
public abstract class CameraDistanceMixin implements IRaceCameraDistance {

    @Unique
    private double trinkets_desiredCameraDistance = Double.NaN;
    @Unique
    private double trinkets_cameraHitDistance = Double.NaN;

    @ModifyVariable(method = "orientCamera", at = @At(value = "STORE", ordinal = 0), ordinal = 3)
    private double scaleCameraDistance(double distance) {
        this.trinkets_desiredCameraDistance = Double.NaN;
        this.trinkets_cameraHitDistance = Double.NaN;
        final Minecraft mc = Minecraft.getMinecraft();
        final Entity entity = mc.getRenderViewEntity();
        if (!TrinketsConfig.CLIENT.CAMERA_HEIGHT || TrinketsConfig.compat.ARTEMIS_LIB || mc.gameSettings.debugCamEnable || !(entity instanceof EntityPlayer)) {
            return distance;
        }
        // Scale the desired distance once, before vanilla tests camera obstruction.
        return Capabilities.getEntityProperties(entity, distance, (properties, original) -> {
            this.trinkets_desiredCameraDistance = original * properties.getRaceHandler().getThirdPersonCameraScale();
            return this.trinkets_desiredCameraDistance;
        });
    }

    @Redirect(method = "orientCamera", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/WorldClient;rayTraceBlocks(Lnet/minecraft/util/math/Vec3d;Lnet/minecraft/util/math/Vec3d;)Lnet/minecraft/util/math/RayTraceResult;"))
    private RayTraceResult traceCameraCollision(WorldClient world, Vec3d start, Vec3d end) {
        final RayTraceResult hit = world.rayTraceBlocks(start, end);
        this.trinkets_cameraHitDistance = Double.NaN;
        if (hit != null && !Double.isNaN(this.trinkets_desiredCameraDistance)) {
            // Keep the offset probe's clearance; centre-to-hit distance counts its sideways offset.
            this.trinkets_cameraHitDistance = this.trinkets_desiredCameraDistance * start.distanceTo(hit.hitVec) / start.distanceTo(end);
        }
        return hit;
    }

    @Redirect(method = "orientCamera", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/math/Vec3d;distanceTo(Lnet/minecraft/util/math/Vec3d;)D"))
    private double cameraCollisionDistance(Vec3d hit, Vec3d eye) {
        return Double.isNaN(this.trinkets_cameraHitDistance) ? hit.distanceTo(eye) : this.trinkets_cameraHitDistance;
    }
}
