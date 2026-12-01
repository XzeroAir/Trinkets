package xzeroair.trinkets.client.races.dwarf;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderLivingBase;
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
import xzeroair.trinkets.capabilities.Capabilities;
import xzeroair.trinkets.client.model.BipedJsonModel;
import xzeroair.trinkets.client.model.ModelAttachment;
import xzeroair.trinkets.client.races.IRenderModelInterface;
import xzeroair.trinkets.util.Reference;

public class RaceDwarfBeard implements IRenderModelInterface {

    public static RaceDwarfBeard INSTANCE = new RaceDwarfBeard();

    @SideOnly(Side.CLIENT)
    public static final BipedJsonModel BEARD = new BipedJsonModel(new ResourceLocation(Reference.MODID, "race/dwarf/beard"));

    protected static ResourceLocation source = new ResourceLocation(Reference.MODID, "race/dwarf/beard");
    protected ModelAttachment attachment = new ModelAttachment(ModelAttachment.Point.HEAD);

    @SideOnly(Side.CLIENT)
    public static void stitchTextures(TextureStitchEvent.Pre event) {
        if (event.getMap() != Minecraft.getMinecraft().getTextureMapBlocks()) {
            return;
        }
        IModel unbaked = ModelLoaderRegistry.getModelOrLogError(source, "Unable to load Dwarf beard model " + source);
        for (ResourceLocation texture : unbaked.getTextures()) {
            event.getMap().registerSprite(texture);
        }
    }

    @SideOnly(Side.CLIENT)
    public static void bakeModels(ModelBakeEvent event) {
        IModel unbaked = ModelLoaderRegistry.getModelOrLogError(source, "Unable to bake Dwarf beard model " + source);
        event.getModelRegistry().putObject(BEARD.modelResourceLocation,
                unbaked.bake(unbaked.getDefaultState(), DefaultVertexFormats.ITEM, ModelLoader.defaultTextureGetter()));
    }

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
        ModelBase model = renderer.getMainModel();
        ModelBiped biped = model instanceof ModelBiped ? (ModelBiped) model : null;
        if (!this.attachment.isVisible(biped)) {
            return;
        }
        GlStateManager.pushMatrix();
        try {
            this.attachment.apply(entity, biped, scale);
            // The authored head spans (4,4,4)..(12,12,12), with its pivot at (8,4,8).
            GlStateManager.scale(16F * scale, -16F * scale, 16F * scale);
            GlStateManager.translate(-0.5F, -0.25F, -0.5F);
            GlStateManager.enableCull();
            // Reflecting Y to entity coordinates reverses the baked face winding.
            GlStateManager.cullFace(GlStateManager.CullFace.FRONT);
            this.getModel()
                    .render(entity, 0F, 0F, entity.ticksExisted + partialTicks, 0F, 0F, scale, colorPrimary, colorSecondary);
        } finally {
            GlStateManager.cullFace(GlStateManager.CullFace.BACK);
            GlStateManager.enableCull();
            GlStateManager.color(1F, 1F, 1F, 1F);
            GlStateManager.popMatrix();
        }
    }

    @SideOnly(Side.CLIENT)
    public BipedJsonModel getModel() {
        return BEARD;
    }
}
