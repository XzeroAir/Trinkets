package xzeroair.trinkets.client.races.generic;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.renderer.entity.RenderLivingBase;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import xzeroair.trinkets.capabilities.Capabilities;
import xzeroair.trinkets.client.model.BipedJsonModel;
import xzeroair.trinkets.client.model.ModelAttachment;
import xzeroair.trinkets.client.races.IRenderModelInterface;
import xzeroair.trinkets.util.Reference;

public class RaceHorns implements IRenderModelInterface {

    public static final BipedJsonModel HORNS = new BipedJsonModel(new ResourceLocation(Reference.MODID, "race/generic/horns"));

    public static final RaceHorns INSTANCE = new RaceHorns();

    protected ModelAttachment attachment = new ModelAttachment(ModelAttachment.Point.HEAD);

    public RaceHorns() {
        this.attachment.offsetY = -19.2F;
        this.attachment.offsetZ = 6.72F;
        this.attachment.rotationZ = 180F;
        this.attachment.rotationX = 135F;
        this.attachment.originX = -8F;
        this.attachment.originY = -8F;
        this.attachment.originZ = 8F;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void render(EntityLivingBase entity, RenderLivingBase renderer, boolean isFake, boolean isSlim, float partialTicks, float scale) {
        int variant = Capabilities.getEntityProperties(entity, 0, (prop, rtn) -> prop.getRaceHandler()
                .getTraitAuxVariant());
        int colorPrimary = Capabilities.getEntityProperties(entity, 0, (prop, rtn) -> prop.getRaceHandler()
                .getTraitAuxColor());
        this.render(entity, renderer, isFake, isSlim, partialTicks, scale, variant, colorPrimary);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void render(EntityLivingBase entity, RenderLivingBase renderer, boolean isFake, boolean isSlim, float partialTicks, float scale, int variant, int colorPrimary) {
        ModelBase model = renderer.getMainModel();
        this.getModel()
                .renderAttached(entity, model instanceof ModelBiped ? (ModelBiped) model : null, this.attachment, partialTicks, scale, colorPrimary);
    }


    public BipedJsonModel getModel() {
        return HORNS;
    }
}
