package xzeroair.trinkets.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.EntityRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;
import xzeroair.trinkets.capabilities.Capabilities;
import xzeroair.trinkets.util.TrinketsConfig;

@Mixin(EntityRenderer.class)
public abstract class CameraBobbingMixin {

    private EntityPlayer trinkets_bobbingPlayer;
    private int trinkets_bobbingTick = -1;
    private float trinkets_bobbingPhase;
    private float trinkets_bobbingStep;

    @ModifyVariable(method = "applyBobbing", at = @At("STORE"), ordinal = 2)
    private float scaleBobbingPhase(float phase, float partialTicks) {
        final Entity entity = Minecraft.getMinecraft().getRenderViewEntity();
        if (TrinketsConfig.compat.ARTEMIS_LIB || !(entity instanceof EntityPlayer)) {
            this.trinkets_bobbingPlayer = null;
            return phase;
        }
        final EntityPlayer player = (EntityPlayer) entity;
        return Capabilities.getEntityProperties(entity, phase, (properties, original) -> {
            final float stride = Math.max(1F, player.height / properties.getDefaultHeight());
            if (this.trinkets_bobbingPlayer != player || player.ticksExisted < this.trinkets_bobbingTick) {
                this.trinkets_bobbingPlayer = player;
                this.trinkets_bobbingTick = -1;
                this.trinkets_bobbingPhase = player.prevDistanceWalkedModified / stride;
            }
            if (this.trinkets_bobbingTick != player.ticksExisted) {
                this.trinkets_bobbingTick = player.ticksExisted;
                this.trinkets_bobbingStep = (player.distanceWalkedModified - player.prevDistanceWalkedModified) / stride;
                // Scale new steps, not accumulated walk distance, so resizing cannot spin the phase.
                this.trinkets_bobbingPhase += this.trinkets_bobbingStep;
            }
            // World and hand renders share the same tick phase without advancing it again.
            return -(this.trinkets_bobbingPhase + this.trinkets_bobbingStep * partialTicks);
        });
    }

    @ModifyArgs(method = "applyBobbing", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/GlStateManager;translate(FFF)V"))
    private void scaleBobbingTranslation(Args args) {
        final Entity entity = Minecraft.getMinecraft().getRenderViewEntity();
        if (TrinketsConfig.compat.ARTEMIS_LIB || !(entity instanceof EntityPlayer)) {
            return;
        }
        Capabilities.getEntityProperties(entity, properties -> {
            args.set(0, (float) args.get(0) * entity.width / properties.getDefaultWidth());
            args.set(1, (float) args.get(1) * entity.height / properties.getDefaultHeight());
        });
    }
}
