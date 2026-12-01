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

/** Two flat elements, with placement kept in the owning race renderer. */
@SideOnly(Side.CLIENT)
public class RaceEarModel extends BipedJsonModel {

    public static RaceEarModel ELF = new RaceEarModel("elf");
    public static RaceEarModel FAELIS = new RaceEarModel("faelis");
    public static RaceEarModel GOBLIN = new RaceEarModel("goblin");

    protected ResourceLocation source;

    public RaceEarModel(String race) {
        super(new ResourceLocation(Reference.MODID, "race/" + race + "/ears"));
        this.source = new ResourceLocation(Reference.MODID, "race/" + race + "/ears");
    }

    public static void stitchTextures(TextureStitchEvent.Pre event) {
        if (event.getMap() != Minecraft.getMinecraft().getTextureMapBlocks()) {
            return;
        }
        for (RaceEarModel model : new RaceEarModel[]{
                ELF,
                FAELIS,
                GOBLIN
        }) {
            IModel unbaked = ModelLoaderRegistry.getModelOrLogError(model.source, "Unable to load race ear model " + model.source);
            for (ResourceLocation texture : unbaked.getTextures()) {
                event.getMap().registerSprite(texture);
            }
        }
    }

    public static void bakeModels(ModelBakeEvent event) {
        // Resolve and bake on every resource reload; never retain stale atlas quads.
        for (RaceEarModel model : new RaceEarModel[]{
                ELF,
                FAELIS,
                GOBLIN
        }) {
            IModel unbaked = ModelLoaderRegistry.getModelOrLogError(model.source, "Unable to bake race ear model " + model.source);
            event.getModelRegistry().putObject(model.modelResourceLocation,
                    unbaked.bake(unbaked.getDefaultState(), DefaultVertexFormats.ITEM, ModelLoader.defaultTextureGetter()));
        }
    }

    public void renderEar(EntityLivingBase entity, double x, double y, double z, boolean mirrored, float partialTicks, float scale, int primary, int secondary) {
        GlStateManager.pushMatrix();
        try {
            GlStateManager.translate(x, y + 1D, z);
            // JSON uses Y-up and 16 model pixels; the original Draw uses Y-down.
            GlStateManager.scale(mirrored ? -1F : 1F, -1F, 1F);
            GlStateManager.enableCull();
            // Y reflection reverses winding; the mirrored ear reflects X as well.
            GlStateManager.cullFace(mirrored ? GlStateManager.CullFace.BACK : GlStateManager.CullFace.FRONT);
            this.render(entity, 0F, 0F, entity.ticksExisted + partialTicks, 0F, 0F, scale, primary, secondary);
        } finally {
            GlStateManager.cullFace(GlStateManager.CullFace.BACK);
            GlStateManager.disableCull();
            GlStateManager.popMatrix();
        }
    }
}
