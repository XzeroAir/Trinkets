package xzeroair.trinkets.client.races.goblin;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderLivingBase;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import xzeroair.trinkets.capabilities.Capabilities;
import xzeroair.trinkets.client.model.RaceEarModel;
import xzeroair.trinkets.client.races.IRenderModelInterface;
import xzeroair.trinkets.util.Reference;

import javax.annotation.Nonnull;

public class RaceGoblinEars implements IRenderModelInterface {

    public static final ResourceLocation TEXTURE = new ResourceLocation(Reference.MODID + ":" + "textures/races/goblin/ears.png");

    public static RaceGoblinEars INSTANCE = new RaceGoblinEars();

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
    public void render(@Nonnull EntityLivingBase entity, RenderLivingBase renderer, boolean isFake, boolean isSlim, float partialTicks, float scale, int variant, int colorPrimary, int colorSecondary) {
        GlStateManager.pushMatrix();
        if (entity.isSneaking()) {
            GlStateManager.translate(0, 0.2, 0);
        }
        ModelBase model = renderer.getMainModel();
        if (model instanceof ModelBiped) {
            ((ModelBiped) model).bipedHead.postRender(scale);
        }
        if (entity.hasItemInSlot(EntityEquipmentSlot.HEAD)) {
            GlStateManager.translate(0.0F, -0.02F, -0.045F);
            GlStateManager.scale(1.1F, 1.1F, 1.1F);
        }
        final float fscale = 0.34F;
        GlStateManager.scale(fscale, fscale, fscale);
        final double y = -1.2;
        final double z = -0.6;
        final double xR = 0.50;
        final double xL = -xR;
        float rot = 30F;
        GlStateManager.disableLighting();
        GlStateManager.disableCull();
        GlStateManager.tryBlendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);

        GlStateManager.pushMatrix();
        GlStateManager.rotate(-rot, 0, 1, 0);
        GlStateManager.rotate(-10, 1, 0, 0);
        RaceEarModel.GOBLIN.renderEar(entity, xR, y, z, false, partialTicks, scale, colorPrimary, colorSecondary);
        GlStateManager.popMatrix();

        GlStateManager.pushMatrix();
        GlStateManager.rotate(rot, 0, 1, 0);
        GlStateManager.rotate(-10, 1, 0, 0);
        RaceEarModel.GOBLIN.renderEar(entity, xL, y, z, true, partialTicks, scale, colorPrimary, colorSecondary);
        GlStateManager.popMatrix();

        GlStateManager.enableLighting();
        GlStateManager.enableCull();
        GlStateManager.color(1, 1, 1, 1);
        GlStateManager.popMatrix();
    }
}
