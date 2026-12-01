package xzeroair.trinkets.client.model;

import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.util.EnumHandSide;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** Local placement relative to an already posed biped model. */
@SideOnly(Side.CLIENT)
public class ModelAttachment {

    public enum Point {
        NONE,
        HEAD,
        BODY,
        LEFT_ARM,
        RIGHT_ARM,
        LEFT_HAND,
        RIGHT_HAND,
        LEFT_LEG,
        RIGHT_LEG
    }

    public Point point;
    // Position uses model pixels; rotation uses degrees; scale is a multiplier.
    public float offsetX, offsetY, offsetZ;
    public float rotationX, rotationY, rotationZ;
    public float scaleX = 1F, scaleY = 1F, scaleZ = 1F;
    // Mesh-origin adjustment in pixels, applied inside the local rotation and scale.
    public float originX, originY, originZ;

    public ModelAttachment(Point point) {
        this.point = point;
    }

    protected ModelRenderer getPart(ModelBiped model) {
        if (model == null) {
            return null;
        }
        switch (this.point) {
            case HEAD:
                return model.bipedHead;
            case BODY:
                return model.bipedBody;
            case LEFT_ARM:
            case LEFT_HAND:
                return model.bipedLeftArm;
            case RIGHT_ARM:
            case RIGHT_HAND:
                return model.bipedRightArm;
            case LEFT_LEG:
                return model.bipedLeftLeg;
            case RIGHT_LEG:
                return model.bipedRightLeg;
            default:
                return null;
        }
    }

    public boolean isVisible(ModelBiped model) {
        ModelRenderer part = this.getPart(model);
        return part == null || (part.showModel && !part.isHidden);
    }

    /** Caller owns the matrix scope. Do not apply an existing limb attachment first. */
    public void apply(Entity entity, ModelBiped model, float scale) {
        if (this.point != Point.NONE) {
            // These outer transforms are separate from each part's pivot and rotation.
            if (model != null && model.isChild) {
                if (this.point == Point.HEAD) {
                    GlStateManager.scale(0.75F, 0.75F, 0.75F);
                    GlStateManager.translate(0F, 16F * scale, 0F);
                } else {
                    GlStateManager.scale(0.5F, 0.5F, 0.5F);
                    GlStateManager.translate(0F, 24F * scale, 0F);
                }
            } else if (entity.isSneaking()) {
                GlStateManager.translate(0F, 0.2F, 0F);
            }
            if (model != null) {
                if (this.point == Point.LEFT_HAND || this.point == Point.RIGHT_HAND) {
                    boolean left = this.point == Point.LEFT_HAND;
                    // ModelPlayer's override supplies vanilla's slim-arm correction.
                    model.postRenderArm(scale, left ? EnumHandSide.LEFT : EnumHandSide.RIGHT);
                    GlStateManager.rotate(-90F, 1F, 0F, 0F);
                    GlStateManager.rotate(180F, 0F, 1F, 0F);
                    GlStateManager.translate((left ? -1F : 1F) * scale, 2F * scale, -10F * scale);
                } else {
                    this.getPart(model).postRender(scale);
                }
            }
        }
        GlStateManager.translate(this.offsetX * scale, this.offsetY * scale, this.offsetZ * scale);
        GlStateManager.rotate(this.rotationZ, 0F, 0F, 1F);
        GlStateManager.rotate(this.rotationY, 0F, 1F, 0F);
        GlStateManager.rotate(this.rotationX, 1F, 0F, 0F);
        GlStateManager.scale(this.scaleX, this.scaleY, this.scaleZ);
        GlStateManager.translate(this.originX * scale, this.originY * scale, this.originZ * scale);
    }
}
