package xzeroair.trinkets.client.model;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.ModelBakeEvent;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.client.model.IModel;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.client.model.ModelLoaderRegistry;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import xzeroair.trinkets.util.Reference;

/** Loads and draws the baked geometry for both Fairy wing variants. */
@SideOnly(Side.CLIENT)
public class FairyWingModel extends BipedJsonModel {

    public static FairyWingModel FLAT = new FairyWingModel("flat");
    public static FairyWingModel ALTERNATE = new FairyWingModel("alternate");

    protected ResourceLocation source;

    public FairyWingModel(String variant) {
        super(new ResourceLocation(Reference.MODID, "race/fairy/wings/" + variant));
        this.source = new ResourceLocation(Reference.MODID, "race/fairy/wings/" + variant);
    }

    public static void stitchTextures(TextureStitchEvent.Pre event) {
        if (event.getMap() != Minecraft.getMinecraft().getTextureMapBlocks()) {
            return;
        }
        for (FairyWingModel model : new FairyWingModel[]{
                FLAT,
                ALTERNATE
        }) {
            IModel unbaked = ModelLoaderRegistry.getModelOrLogError(model.source, "Unable to load Fairy wing model " + model.source);
            for (ResourceLocation texture : unbaked.getTextures()) {
                event.getMap().registerSprite(texture);
            }
        }
    }

    public static void bakeModels(ModelBakeEvent event) {
        for (FairyWingModel model : new FairyWingModel[]{
                FLAT,
                ALTERNATE
        }) {
            IModel unbaked = ModelLoaderRegistry.getModelOrLogError(model.source, "Unable to bake Fairy wing model " + model.source);
            event.getModelRegistry().putObject(model.modelResourceLocation,
                    unbaked.bake(unbaked.getDefaultState(), DefaultVertexFormats.ITEM, ModelLoader.defaultTextureGetter()));
        }
    }

    public void renderSection(Entity entity, double x, double y, double z, float scale, float partialTicks, int color) {
        GlStateManager.pushMatrix();
        try {
            GlStateManager.translate(x, y, z);
            GlStateManager.scale(16F * scale, -16F * scale, 16F * scale);
            if (this == FLAT) {
                GlStateManager.enableCull();
                // Do not double-blend the translucent flat wing after reflecting Y.
                GlStateManager.cullFace(GlStateManager.CullFace.FRONT);
            } else {
                // The old ModelBox drew both differently textured sides, in order.
                GlStateManager.disableCull();
            }
            this.render(entity, 0F, 0F, entity.ticksExisted + partialTicks, 0F, 0F, 1F, color);
        } finally {
            GlStateManager.cullFace(GlStateManager.CullFace.BACK);
            GlStateManager.disableCull();
            GlStateManager.popMatrix();
        }
    }
}
