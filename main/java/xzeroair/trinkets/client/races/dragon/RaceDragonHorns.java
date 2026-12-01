package xzeroair.trinkets.client.races.dragon;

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

public class RaceDragonHorns implements IRenderModelInterface {

    public static final BipedJsonModel HORNS = new BipedJsonModel(new ResourceLocation(Reference.MODID, "race/dragon/dragon_horns"));

    public static final RaceDragonHorns INSTANCE = new RaceDragonHorns();

    protected ModelAttachment attachment = new ModelAttachment(ModelAttachment.Point.HEAD);

    public RaceDragonHorns() {
        this.attachment.offsetX = 4.32F;
        this.attachment.offsetY = -7.68F;
        this.attachment.offsetZ = -4.8F;
        this.attachment.rotationZ = 180F;
        this.attachment.scaleX = this.attachment.scaleY = this.attachment.scaleZ = 0.54F;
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
