package xzeroair.trinkets.client.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.ModelBakeEvent;
import net.minecraftforge.client.model.BakedModelWrapper;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.apache.commons.lang3.tuple.Pair;
import xzeroair.trinkets.util.TrinketsConfig;

import javax.annotation.Nonnull;
import javax.vecmath.Matrix4f;

/** Shared placement for a baked item worn as a helmet or head accessory. */
@SideOnly(Side.CLIENT)
public class HeadItemModel {

    protected ResourceLocation itemLocation, modelLocation;
    protected BipedJsonModel accessory, helmet;
    // Model-pixel offsets after rotating the baked geometry into head space.
    protected float offsetX, offsetY, offsetZ;
    // Accessory clearance when another item occupies the helmet slot, in world units.
    protected double helmetOffsetY, helmetOffsetZ;

    public HeadItemModel(ResourceLocation itemLocation, ResourceLocation modelLocation) {
        this.itemLocation = itemLocation;
        this.modelLocation = modelLocation;
        this.accessory = new BipedJsonModel(modelLocation);
        this.helmet = new HelmetModel(modelLocation);
    }

    public BipedJsonModel getAccessory() {
        return this.accessory;
    }

    public BipedJsonModel getHelmet() {
        return this.helmet;
    }

    public BipedJsonModel getHelmet(ModelBiped original) {
        this.helmet.setModelAttributes(original);
        this.helmet.isSneak = original.isSneak;
        this.helmet.isRiding = original.isRiding;
        this.helmet.isChild = original.isChild;
        this.helmet.rightArmPose = original.rightArmPose;
        this.helmet.leftArmPose = original.leftArmPose;
        return this.helmet;
    }

    public boolean shouldRenderHelmet() {
        return TrinketsConfig.CLIENT.RENDERING;
    }

    protected void applyPlacement(float scale, boolean hasHelmet) {
        GlStateManager.rotate(180F, 0F, 0F, 1F);
        GlStateManager.translate(this.offsetX * scale, this.offsetY * scale, this.offsetZ * scale);
        if (hasHelmet) {
            GlStateManager.translate(0D, this.helmetOffsetY, this.helmetOffsetZ);
        }
    }

    public void renderAccessory(EntityLivingBase entity, ModelBase playerModel, float partialTicks, float scale) {
        GlStateManager.pushMatrix();
        try {
            GlStateManager.translate(0D, entity.isSneaking() ? 0.2D : 0D, 0D);
            if (playerModel instanceof ModelBiped) {
                ((ModelBiped) playerModel).bipedHead.postRender(scale);
            }
            this.applyPlacement(scale, entity.hasItemInSlot(EntityEquipmentSlot.HEAD));
            float yaw = entity.prevRotationYaw + (entity.rotationYaw - entity.prevRotationYaw) * partialTicks;
            float pitch = entity.prevRotationPitch + (entity.rotationPitch - entity.prevRotationPitch) * partialTicks;
            float swing = entity.limbSwing - entity.limbSwingAmount * (1.0F - partialTicks);
            this.accessory.render(entity, swing, Math.min(entity.limbSwingAmount, 1.0F), (float) entity.ticksExisted + partialTicks, yaw, pitch, scale, -1);
        } finally {
            GlStateManager.popMatrix();
        }
    }

    /** Convert the same placement to vanilla LayerCustomHead's item coordinate space. */
    protected Matrix4f getHeadTransform() {
        Matrix4f transform = new Matrix4f();
        // Undo the native 0.625 head-item scale; ItemRenderer centers geometry afterward.
        transform.set(1.6F);
        transform.m03 = (this.offsetX / 16F + 0.5F) * 1.6F;
        transform.m13 = (this.offsetY / 16F + 0.25F) * 1.6F;
        transform.m23 = (this.offsetZ / 16F + 0.5F) * 1.6F;
        return transform;
    }

    public void bake(ModelBakeEvent event) {
        ModelResourceLocation normal = new ModelResourceLocation(this.itemLocation, "inventory");
        ModelResourceLocation worn = new ModelResourceLocation(this.modelLocation, "inventory");
        IBakedModel itemModel = event.getModelRegistry().getObject(normal);
        IBakedModel wornModel = event.getModelRegistry().getObject(worn);
        if (itemModel != null && wornModel != null) {
            event.getModelRegistry().putObject(normal, new HeadBakedModel(itemModel, itemModel, wornModel));
            event.getModelRegistry().putObject(worn, new HeadBakedModel(wornModel, itemModel, wornModel));
        }
    }

    protected class HeadBakedModel extends BakedModelWrapper<IBakedModel> {

        protected IBakedModel itemModel, wornModel;

        public HeadBakedModel(IBakedModel original, IBakedModel itemModel, IBakedModel wornModel) {
            super(original);
            this.itemModel = itemModel;
            this.wornModel = wornModel;
        }

        @Override
        public Pair<? extends IBakedModel, Matrix4f> handlePerspective(ItemCameraTransforms.TransformType type) {
            // Non-armor head equipment uses LayerCustomHead, not the armor-model hook.
            if (type == ItemCameraTransforms.TransformType.HEAD) {
                if (HeadItemModel.this.shouldRenderHelmet()) {
                    return Pair.of(this.wornModel, HeadItemModel.this.getHeadTransform());
                }
                return this.itemModel.handlePerspective(type);
            }
            return this.originalModel.handlePerspective(type);
        }
    }

    protected class HelmetModel extends BipedJsonModel {

        public HelmetModel(ResourceLocation modelLocation) {
            super(modelLocation);
        }

        @Override
        public void render(@Nonnull Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float yaw, float pitch, float scale) {
            this.setRotationAngles(limbSwing, limbSwingAmount, ageInTicks, yaw, pitch, scale, entity);
            GlStateManager.pushMatrix();
            try {
                if (this.isChild) {
                    GlStateManager.scale(0.75F, 0.75F, 0.75F);
                    GlStateManager.translate(0F, 16F * scale, 0F);
                } else if (entity.isSneaking()) {
                    GlStateManager.translate(0F, 0.2F, 0F);
                }
                this.bipedHead.postRender(scale);
                HeadItemModel.this.applyPlacement(scale, false);
                super.render(entity, limbSwing, limbSwingAmount, ageInTicks, yaw, pitch, scale);
            } finally {
                GlStateManager.popMatrix();
            }
        }
    }
}
