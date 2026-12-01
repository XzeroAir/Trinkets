package xzeroair.trinkets.client.races.fairy;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderLivingBase;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import xzeroair.trinkets.Trinkets;
import xzeroair.trinkets.capabilities.Capabilities;
import xzeroair.trinkets.client.model.FairyWingModel;
import xzeroair.trinkets.client.races.IRenderModelInterface;
import xzeroair.trinkets.util.Reference;
import xzeroair.trinkets.util.TrinketsConfig;

public class RaceFairyWings implements IRenderModelInterface {

    public static RaceFairyWings INSTANCE = new RaceFairyWings();

    public static final ResourceLocation TEXTURE = new ResourceLocation(Reference.MODID + ":" + "textures/races/fairy/fairy_wings.png");

    protected float wingAngle = 0F;
    protected double flapSpeed = 3D;
    protected float[] flapCycle = {64F, 48F, 32F, 16F, 1F, 1F, 16F, 32F, 48F, 64F};

    @Override
    @SideOnly(Side.CLIENT)
    public void render(EntityLivingBase entity, RenderLivingBase renderer, boolean isFake, boolean isSlim, float partialTicks, float scale) {
        int variant = Capabilities.getEntityProperties(entity, 0, (prop, rtn) -> prop.getRaceHandler()
                .getTraitVariant());
        int colorPrimary = Capabilities.getEntityProperties(entity, 0, (prop, rtn) -> prop.getRaceHandler()
                                                                                              .getColorOption() == 1 ? prop.getRaceHandler()
                                                                                              .getSecondaryTraitColor() : prop.getRaceHandler()
                                                                                              .getPrimaryTraitColor());
        int colorSecondary = Capabilities.getEntityProperties(entity, 0, (prop, rtn) -> prop.getRaceHandler()
                                                                                                .getColorOption() > 0 ? prop.getRaceHandler()
                                                                                                .getPrimaryTraitColor() : prop.getRaceHandler()
                                                                                                .getSecondaryTraitColor());
        this.render(entity, renderer, isFake, isSlim, partialTicks, scale, variant, colorPrimary, colorSecondary);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void render(EntityLivingBase entity, RenderLivingBase renderer, boolean isFake, boolean isSlim, float partialTicks, float scale, int variant, int colorPrimary, int colorSecondary) {
        GlStateManager.pushMatrix();
        if (isFake ? variant == 0 : (variant == 1)) {
            GlStateManager.pushMatrix();
            if (entity.isSneaking()) {
                GlStateManager.translate(0F, 0.2F, 0F);
            }
            if (Trinkets.MOD_COMPAT.MoBends && TrinketsConfig.compat.MO_BENDS) {
                ModelBase model = renderer.getMainModel();
                if (model instanceof ModelBiped) {
                    ((ModelBiped) model).bipedBody.postRender(scale);
                }
            }
            if (entity.hasItemInSlot(EntityEquipmentSlot.CHEST)) {
                GlStateManager.translate(0F, -0.1F, 0.06F);
                GlStateManager.scale(1.1F, 1.1F, 1.1F);
            }
            float swing = entity.limbSwing - entity.limbSwingAmount * (1.0F - partialTicks);
            this.renderAlternateWings(entity, swing, Math.min(entity.limbSwingAmount, 1.0F), (float) entity.ticksExisted + partialTicks, scale);
            GlStateManager.popMatrix();
        } else {
            int frames = 60;
            int angleTick = 0;
            if (!entity.onGround) {
                angleTick = (int) (((entity.ticksExisted + partialTicks) * 24) % frames);
            }
            if (angleTick >= (frames)) {
                angleTick = frames - 1;
            }
            float angle = Math.max(50F - angleTick, 0F);

            if (entity.isSneaking()) {
                GlStateManager.translate(0F, 0.2F, 0F);
            }
            if (renderer instanceof RenderPlayer) {
                final RenderPlayer rend = (RenderPlayer) renderer;
                rend.getMainModel().bipedBody.postRender(scale);
            }
            GlStateManager.scale(scale, scale, scale);
            GlStateManager.rotate(90, 0, 1, 0);
            GlStateManager.translate(0, -2F, 0);
            if (entity.hasItemInSlot(EntityEquipmentSlot.CHEST)) {
                GlStateManager.translate(-0.4F, -1F, 0F);
            }

            final double x = 18;
            final double y = 0;
            final double z = -1;

            GlStateManager.tryBlendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
            GlStateManager.enableBlend();
            GlStateManager.disableLighting();
            GlStateManager.disableCull();
            GlStateManager.pushMatrix();
            GlStateManager.rotate(angle, 0, 1, 0);
            GlStateManager.translate(-1, 0, 0);
            FairyWingModel.FLAT.renderSection(entity, -x, y, z, 1F, partialTicks, colorPrimary);
            GlStateManager.popMatrix();

            GlStateManager.pushMatrix();
            GlStateManager.rotate(-angle, 0, 1, 0);
            GlStateManager.translate(-1, 0, 0);
            FairyWingModel.FLAT.renderSection(entity, -x, y, -z, 1F, partialTicks, colorPrimary);
            GlStateManager.popMatrix();
            GlStateManager.disableBlend();
            GlStateManager.enableLighting();
            GlStateManager.enableCull();
        }
        GlStateManager.color(1, 1, 1, 1);
        GlStateManager.popMatrix();
    }

    @SideOnly(Side.CLIENT)
    protected void renderAlternateWings(EntityLivingBase entity, float limbSwing, float limbSwingAmount, float ageInTicks, float scale) {
        final float v = 0.08f;
        final float flap = MathHelper.cos((limbSwing * 0.6662F) + (float) Math.PI) * 1.4F * limbSwingAmount;

        if (((entity.motionX >= v) || (entity.motionZ >= v)) || (((entity.motionX <= -v) || (entity.motionZ <= -v))) || !entity.onGround) {
            if (!entity.onGround && !entity.isRiding()) {
                final double time = entity.world.getWorldTime() + ageInTicks;
                int cycleIndex = (int) ((time * this.flapSpeed) % this.flapCycle.length);
                this.wingAngle = (this.flapCycle[cycleIndex] * (float) Math.PI) / 180;
            }
            if (entity.onGround) {
                this.wingAngle = flap;
            }
        } else {
            this.wingAngle = 0.5f;
        }

        GlStateManager.pushMatrix();
        GlStateManager.disableCull();
        this.renderAlternateWing(entity, -2F, -this.wingAngle, scale);
        this.renderAlternateWing(entity, 1F, this.wingAngle, scale);
        GlStateManager.enableCull();
        GlStateManager.popMatrix();
    }

    @SideOnly(Side.CLIENT)
    protected void renderAlternateWing(EntityLivingBase entity, float x, float angle, float scale) {
        GlStateManager.pushMatrix();
        try {
            GlStateManager.translate(x * scale, scale, 2F * scale);
            if (angle != 0F) {
                GlStateManager.rotate(angle * (180F / (float) Math.PI), 0F, 1F, 0F);
            }
            // Keep the alternate artwork untinted, with its original two-sided overlay.
            FairyWingModel.ALTERNATE.renderSection(entity, 0D, 0D, 0D, scale, 0F, -1);
        } finally {
            GlStateManager.popMatrix();
        }
    }
}