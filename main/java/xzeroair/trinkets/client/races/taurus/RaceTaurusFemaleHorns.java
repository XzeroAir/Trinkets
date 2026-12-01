package xzeroair.trinkets.client.races.taurus;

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

import javax.annotation.Nonnull;

public class RaceTaurusFemaleHorns implements IRenderModelInterface {

    public static final BipedJsonModel TUARIAN_HORNS_F = new BipedJsonModel(new ResourceLocation(Reference.MODID, "race/taurus/tuarian_horns_f"));

    public static RaceTaurusFemaleHorns INSTANCE = new RaceTaurusFemaleHorns();

    protected ModelAttachment attachment = new ModelAttachment(ModelAttachment.Point.HEAD);

    public RaceTaurusFemaleHorns() {
        this.attachment.rotationZ = 180F;
        this.attachment.scaleX = this.attachment.scaleY = this.attachment.scaleZ = 1.5F;
        this.attachment.originX = -8F;
        this.attachment.originY = -4.8F;
        this.attachment.originZ = -8F;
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
        int auxColor = Capabilities.getEntityProperties(entity, 0, (prop, rtn) -> prop.getRaceHandler()
                .getTraitAuxColor());
        this.render(entity, renderer, isFake, isSlim, partialTicks, scale, variant, colorPrimary, colorSecondary, auxColor);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void render(@Nonnull EntityLivingBase entity, RenderLivingBase renderer, boolean isFake, boolean isSlim, float partialTicks, float scale, int variant, int colorPrimary, int colorSecondary, int auxColor) {
        ModelBase model = renderer.getMainModel();
        this.getModel()
                .renderAttached(entity, model instanceof ModelBiped ? (ModelBiped) model : null, this.attachment, partialTicks, scale, colorPrimary, colorSecondary, auxColor, false);
    }

    public BipedJsonModel getModel() {
        return TUARIAN_HORNS_F;
    }
}
