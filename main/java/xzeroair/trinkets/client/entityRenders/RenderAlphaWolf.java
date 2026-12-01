package xzeroair.trinkets.client.entityRenders;

import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.RenderWolf;
import net.minecraft.client.renderer.entity.layers.LayerRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.client.registry.IRenderFactory;
import org.apache.logging.log4j.LogManager;
import xzeroair.trinkets.compatibility.wolfarmor.IStoredWolfArmor;
import xzeroair.trinkets.entity.EntityAlphaWolf;

public class RenderAlphaWolf extends RenderWolf {

    private static final ResourceLocation WOLF_TEXTURES = new ResourceLocation("textures/entity/wolf/wolf.png");
    private static final ResourceLocation TAMED_WOLF_TEXTURES = new ResourceLocation("textures/entity/wolf/wolf_tame.png");
    private static final ResourceLocation ANRGY_WOLF_TEXTURES = new ResourceLocation("textures/entity/wolf/wolf_angry.png");

    @SuppressWarnings("unchecked")
    public RenderAlphaWolf(RenderManager manager) {
        super(manager);
        if (IStoredWolfArmor.class.isAssignableFrom(EntityWolf.class)) {
            try {
                // Resolve once at renderer creation, never during frame rendering.
                final Class<?> layer = Class.forName("dev.satyrn.wolfarmor.client.renderer.entity.layer.LayerWolfArmor");
                if (IAlphaWolfArmorLayer.class.isAssignableFrom(layer)) {
                    this.addLayer((LayerRenderer<EntityWolf>) layer.getConstructor(RenderLiving.class)
                            .newInstance(this));
                }
                final Class<?> backpack = Class.forName("dev.satyrn.wolfarmor.client.renderer.entity.layer.LayerWolfBackpack");
                if (IAlphaWolfBackpackLayer.class.isAssignableFrom(backpack)) {
                    this.addLayer((LayerRenderer<EntityWolf>) backpack.getConstructor(RenderLiving.class)
                            .newInstance(this));
                }
            } catch (Exception | LinkageError e) {
                LogManager.getLogger("XAT")
                        .warn("Some Alpha Wolf equipment visuals unavailable; armor protection is unchanged.", e);
            }
        }
    }

    @Override
    public float prepareScale(EntityWolf entity, float partialTicks) {
        GlStateManager.enableRescaleNormal();
        GlStateManager.scale(-1.0F, -1.0F, 1.0F);
        this.preRenderCallback(entity, partialTicks);

        float h = entity.height;
        float w = entity.width;
        float scale = h / 0.85F;
        GlStateManager.scale(scale, scale, scale);
        float f = 0.0625F;
        GlStateManager.translate(0.0F, -1.501F, 0.0F);
        return f;
    }

    @Override
    protected void renderModel(EntityWolf entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scaleFactor) {
        super.renderModel(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scaleFactor);
    }

    @Override
    protected float handleRotationFloat(EntityWolf entity, float partialTicks) {
        return super.handleRotationFloat(entity, partialTicks);
    }

    @Override
    public void doRender(EntityWolf entity, double x, double y, double z, float entityYaw, float partialTicks) {
        super.doRender(entity, x, y, z, entityYaw, partialTicks);
    }

    @Override
    public void doRenderShadowAndFire(Entity entity, double x, double y, double z, float yaw, float partialTicks) {
        super.doRenderShadowAndFire(entity, x, y, z, yaw, partialTicks);
    }

    @Override
    protected ResourceLocation getEntityTexture(EntityWolf entity) {
        if (entity.isTamed()) {
            return ANRGY_WOLF_TEXTURES;
        } else {
            return entity.isAngry() ? ANRGY_WOLF_TEXTURES : WOLF_TEXTURES;
        }
    }

    public static final Factory FACTORY = new Factory();

    public static class Factory implements IRenderFactory<EntityAlphaWolf> {

        @Override
        public Render<? super EntityAlphaWolf> createRenderFor(RenderManager manager) {
            return new RenderAlphaWolf(manager);
        }

    }
}
