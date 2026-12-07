package xzeroair.trinkets.client.races;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.gui.GuiIngameMenu;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderLivingBase;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import xzeroair.trinkets.client.events.GuiScreenEvents;
import xzeroair.trinkets.client.gui.ITrinketGuiInterface;
import xzeroair.trinkets.races.EntityRacePropertiesHandler;
import xzeroair.trinkets.util.TrinketsConfig;
import xzeroair.trinkets.util.compat.mobends.MoBendsCompat;

public abstract class RaceDefaultRenderer<T extends RaceDefaultRenderer, H extends EntityRacePropertiesHandler> implements IRenderRaceHandler<T> {

    protected EntityLivingBase entity;
    protected int tick, lastTick = 0;
    protected H handler;
    protected float moBendsGlideRotation = 0.85F;
    protected float moBendsSwimOffset = 0.6F;
    private float previousLimbSwingAmount;
    private float limbSwingAmount;
    private boolean limbSwingAmountModified;

    public RaceDefaultRenderer(EntityLivingBase entity, H raceHandler) {
        this.entity = entity;
        this.handler = raceHandler;
    }

    protected H getHandler() {
        return this.handler;
    }

    @Override
    public void doRenderPlayerPre(EntityPlayer entity, double x, double y, double z, RenderPlayer renderer, float partialTick) {
        final GuiScreen screen = Minecraft.getMinecraft().currentScreen;
        if (GuiScreenEvents.instance.isDrawingGui() && (screen != null) && !((screen instanceof GuiChat) || screen instanceof GuiIngameMenu || (screen instanceof ITrinketGuiInterface))) {
            return;
        }
        // Mo'Bends owns swimming rotation; Trinkets still supplies its custom glide rotation.
        final boolean flatPose = (!MoBendsCompat.isEntityAnimated(entity) && !this.getHandler()
                .isGliding() && this.getHandler()
                .getSwimmingProgress(partialTick) > 0F && TrinketsConfig.CLIENT.SWIMMING_POSE) || (this.getHandler()
                .isGliding() && TrinketsConfig.CLIENT.GLIDING_POSE);
        if (flatPose && !MoBendsCompat.isEntityAnimated(entity)) {
            this.previousLimbSwingAmount = entity.prevLimbSwingAmount;
            this.limbSwingAmount = entity.limbSwingAmount;
            this.limbSwingAmountModified = true;
            entity.prevLimbSwingAmount = 0F;
            entity.limbSwingAmount = 0F;
        }
        if ((this.getHandler().isTransforming() || this.getHandler().isTransformed()) && !this.getHandler()
                .getProperties()
                .isNormalSize()) {
            final double hScale = this.getHandler().getProperties().getHeightValue() * 0.01D;
            final double wScale = this.getHandler().getProperties().getWidthValue() * 0.01D;
            final double xLoc = (x / wScale) - x;
            final double yLoc = (y / hScale) - y;
            final double zLoc = (z / wScale) - z;

            GlStateManager.translate(0D, this.getHandler().getMountedRenderOffset(), 0D);
            GlStateManager.scale(wScale, hScale, wScale);
            GlStateManager.translate(xLoc, yLoc, zLoc);
        }
        if (flatPose) {
            final float swimmingProgress = TrinketsConfig.CLIENT.SWIMMING_POSE && !this.getHandler()
                    .isGliding() ? this.getHandler().getSwimmingProgress(partialTick) : 0F;
            this.applyCustomGlidePose(entity, x, y, z, partialTick, swimmingProgress);
        } else if (MoBendsCompat.isEntityAnimated(entity) && TrinketsConfig.CLIENT.SWIMMING_POSE && !this.getHandler()
                .isGliding()) {
            final float swimmingProgress = this.getHandler().getSwimmingProgress(partialTick);
            if (swimmingProgress > 0F) {
                // Lower the upper body before Mo'Bends rotates it, without changing its animation.
                GlStateManager.translate(0F, -entity.getDefaultEyeHeight() * this.moBendsSwimOffset * swimmingProgress, 0F);
            }
        }
    }

    @Override
    public void doRenderPlayerPost(EntityPlayer entity, double x, double y, double z, RenderPlayer renderer, float partialTick) {
        if (this.limbSwingAmountModified) {
            entity.prevLimbSwingAmount = this.previousLimbSwingAmount;
            entity.limbSwingAmount = this.limbSwingAmount;
            this.limbSwingAmountModified = false;
        }
    }

    private void applyCustomGlidePose(EntityPlayer entity, double x, double y, double z, float partialTick, float swimmingProgress) {
        final float bodyYaw = this.getRenderBodyYaw(entity, partialTick);
        final float vanillaRotation = 180F - bodyYaw;
        final float glideTicks = Math.max(entity.getTicksElytraFlying(), 10) + partialTick;
        final float glideProgress = swimmingProgress > 0F ? swimmingProgress : MathHelper.clamp((glideTicks * glideTicks) / 100F, 0F, 1F);
        final float pivot = swimmingProgress > 0F ? entity.getDefaultEyeHeight() : 0F;
        final float pitch = entity.prevRotationPitch + ((entity.rotationPitch - entity.prevRotationPitch) * partialTick);
        // Leave room for Mo'Bends' falling tilt without changing its limb animation.
        final float rotationScale = swimmingProgress <= 0F && MoBendsCompat.isEntityAnimated(entity) ? this.moBendsGlideRotation : 1F;

        // Pre runs before the renderer moves to the player, so pivot on the player, not the camera
        GlStateManager.translate(x, y, z);
        // Keep the head near the shrinking swim box instead of swinging it around the feet.
        GlStateManager.translate(0F, pivot * (1F - (0.8F * swimmingProgress)), 0F);
        GlStateManager.rotate(vanillaRotation, 0F, 1F, 0F);
        GlStateManager.rotate(glideProgress * rotationScale * (-90F - (swimmingProgress > 0F ? pitch : entity.rotationPitch)), 1F, 0F, 0F);

        final Vec3d look = entity.getLook(partialTick);
        final double horizontalSpeedSquared = (entity.motionX * entity.motionX) + (entity.motionZ * entity.motionZ);
        final double horizontalLookSquared = (look.x * look.x) + (look.z * look.z);
        if (horizontalSpeedSquared > 0D && horizontalLookSquared > 0D) {
            final double facingMotion = ((entity.motionX * look.x) + (entity.motionZ * look.z)) / (Math.sqrt(horizontalSpeedSquared) * Math.sqrt(horizontalLookSquared));
            final double strafeMotion = (entity.motionX * look.z) - (entity.motionZ * look.x);
            GlStateManager.rotate((float) (Math.signum(strafeMotion) * Math.acos(facingMotion) * (180D / Math.PI)) * (swimmingProgress > 0F ? swimmingProgress : 1F), 0F, 1F, 0F);
        }
        GlStateManager.rotate(-vanillaRotation, 0F, 1F, 0F);
        GlStateManager.translate(0F, -pivot, 0F);
        GlStateManager.translate(-x, -y, -z);
    }

    private float getRenderBodyYaw(EntityPlayer entity, float partialTick) {
        float bodyYaw = this.interpolateRotation(entity.prevRenderYawOffset, entity.renderYawOffset, partialTick);
        final float headYaw = this.interpolateRotation(entity.prevRotationYawHead, entity.rotationYawHead, partialTick);
        if (entity.isRiding() && entity.getRidingEntity() instanceof EntityLivingBase) {
            final EntityLivingBase mount = (EntityLivingBase) entity.getRidingEntity();
            bodyYaw = this.interpolateRotation(mount.prevRenderYawOffset, mount.renderYawOffset, partialTick);
            float headOffset = MathHelper.clamp(MathHelper.wrapDegrees(headYaw - bodyYaw), -85F, 85F);
            bodyYaw = headYaw - headOffset;
            if (headOffset * headOffset > 2500F) {
                bodyYaw += headOffset * 0.2F;
            }
        }
        return bodyYaw;
    }

    private float interpolateRotation(float previous, float current, float partialTick) {
        return previous + (partialTick * MathHelper.wrapDegrees(current - previous));
    }

    @Override
    public <E extends EntityLivingBase> void doRenderLivingSpecialsPre(EntityLivingBase entity, double x, double y, double z, RenderLivingBase<E> renderer, float partialTick) {
        if (entity instanceof EntityPlayer) {
            if ((this.getHandler().isTransforming() || this.getHandler().isTransformed()) && !this.getHandler()
                    .getProperties()
                    .isNormalSize()) {
                GlStateManager.pushMatrix();
                final float t2 = this.getHandler().getProperties().getDefaultHeight() - (entity.height);
                GlStateManager.translate(0, t2, 0);
            }
        }
    }

    @Override
    public <E extends EntityLivingBase> void doRenderLivingSpecialsPost(EntityLivingBase entity, double x, double y, double z, RenderLivingBase<E> renderer, float partialTick) {
        if (entity instanceof EntityPlayer) {
            if ((this.getHandler().isTransforming() || this.getHandler().isTransformed()) && !this.getHandler()
                    .getProperties()
                    .isNormalSize()) {
                GlStateManager.popMatrix();
            }
        }
    }

    @Override
    public <E extends EntityLivingBase> void doRenderLivingPre(EntityLivingBase entity, double x, double y, double z, RenderLivingBase<E> renderer, float partialTick) {
        if ((this.getHandler().isTransforming() || this.getHandler().isTransformed()) && !this.getHandler()
                .getProperties()
                .isNormalSize()) {
            GlStateManager.pushMatrix();
            final double hScale = this.getHandler().getProperties().getHeightValue() * 0.01D;
            final double wScale = this.getHandler().getProperties().getWidthValue() * 0.01D;
            final double xLoc = (x / wScale) - x;
            final double yLoc = (y / hScale) - y;
            final double zLoc = (z / wScale) - z;

            GlStateManager.translate(0D, this.getHandler().getMountedRenderOffset(), 0D);
            GlStateManager.scale(wScale, hScale, wScale);
            GlStateManager.translate(xLoc, yLoc, zLoc);
        }
    }

    @Override
    public <E extends EntityLivingBase> void doRenderLivingPost(EntityLivingBase entity, double x, double y, double z, RenderLivingBase<E> renderer, float partialTick) {
        if ((this.getHandler().isTransforming() || this.getHandler().isTransformed()) && !this.getHandler()
                .getProperties()
                .isNormalSize()) {
            GlStateManager.popMatrix();
        }
    }

    @Override
    public IRenderRaceHandler<T> getRaceRenderer() {
        return this;
    }
}
