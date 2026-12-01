package xzeroair.trinkets.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.EntityRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import xzeroair.trinkets.capabilities.Capabilities;
import xzeroair.trinkets.client.events.IRaceFirstPersonCamera;
import xzeroair.trinkets.util.TrinketsConfig;

@Mixin(EntityRenderer.class)
public abstract class FirstPersonCameraMixin implements IRaceFirstPersonCamera {

    // Keep world projection rebuilds consistent with the original offset; leave hand projection alone.
    @ModifyConstant(method = {
            "orientCamera",
            "setupCameraTransform",
            "renderWorldPass",
            "renderCloudsCheck"
    }, constant = @Constant(floatValue = 0.05F))
    private float scaleFirstPersonCamera(float distance) {
        final Minecraft mc = Minecraft.getMinecraft();
        final Entity entity = mc.getRenderViewEntity();
        if (!TrinketsConfig.CLIENT.CAMERA_HEIGHT || TrinketsConfig.compat.ARTEMIS_LIB || mc.gameSettings.debugCamEnable || mc.gameSettings.thirdPersonView != 0 || !(entity instanceof EntityPlayer)) {
            return distance;
        }
        return Capabilities.getEntityProperties(entity, distance, (properties, original) -> {
            // Resolved dimensions include blocked growth and native posture, not just race targets.
            final float scale = Math.min(entity.width / properties.getDefaultWidth(), entity.height / properties.getDefaultHeight());
            return original * scale;
        });
    }
}
