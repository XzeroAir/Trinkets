package xzeroair.trinkets.client.model;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.ModelBakeEvent;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.client.model.IModel;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.client.model.ModelLoaderRegistry;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import xzeroair.trinkets.util.Reference;

/** Static wing sections; the race renderer owns their joint transforms. */
@SideOnly(Side.CLIENT)
public class DragonWingModel extends BipedJsonModel {

    public static DragonWingModel ROOT = new DragonWingModel("root");
    public static DragonWingModel MIDDLE = new DragonWingModel("middle");
    public static DragonWingModel TIP = new DragonWingModel("tip");
    public static DragonWingModel ROOT_COMBINED = new DragonWingModel("root_combined");
    public static DragonWingModel MIDDLE_COMBINED = new DragonWingModel("middle_combined");
    public static DragonWingModel TIP_COMBINED = new DragonWingModel("tip_combined");

    protected ResourceLocation source;

    public DragonWingModel(String section) {
        super(new ResourceLocation(Reference.MODID, "race/dragon/wings/" + section));
        this.source = new ResourceLocation(Reference.MODID, "race/dragon/wings/" + section);
    }

    public static void stitchTextures(TextureStitchEvent.Pre event) {
        if (event.getMap() != Minecraft.getMinecraft().getTextureMapBlocks()) {
            return;
        }
        for (DragonWingModel model : new DragonWingModel[]{
                ROOT,
                MIDDLE,
                TIP,
                ROOT_COMBINED,
                MIDDLE_COMBINED,
                TIP_COMBINED
        }) {
            IModel unbaked = ModelLoaderRegistry.getModelOrLogError(model.source, "Unable to load dragon wing model " + model.source);
            for (ResourceLocation texture : unbaked.getTextures()) {
                event.getMap().registerSprite(texture);
            }
        }
    }

    public static void bakeModels(ModelBakeEvent event) {
        for (DragonWingModel model : new DragonWingModel[]{
                ROOT,
                MIDDLE,
                TIP,
                ROOT_COMBINED,
                MIDDLE_COMBINED,
                TIP_COMBINED
        }) {
            IModel unbaked = ModelLoaderRegistry.getModelOrLogError(model.source, "Unable to bake dragon wing model " + model.source);
            event.getModelRegistry().putObject(model.modelResourceLocation,
                    unbaked.bake(unbaked.getDefaultState(), DefaultVertexFormats.ITEM, ModelLoader.defaultTextureGetter()));
        }
    }

    public void renderSection(EntityLivingBase entity, double x, double y, double z, float partialTicks, int primary, int secondary) {
        GlStateManager.pushMatrix();
        try {
            GlStateManager.translate(x, y + 32D, z);
            // The caller already applies entity render scale; JSON quads are baked in blocks.
            GlStateManager.scale(16F, -16F, 16F);
            // Y reflection reverses winding. Keep exterior faces, including pack-made solids.
            GlStateManager.enableCull();
            GlStateManager.cullFace(GlStateManager.CullFace.FRONT);
            this.render(entity, 0F, 0F, entity.ticksExisted + partialTicks, 0F, 0F, 1F, primary, secondary);
        } finally {
            GlStateManager.cullFace(GlStateManager.CullFace.BACK);
            GlStateManager.disableCull();
            GlStateManager.popMatrix();
        }
    }
}
