package xzeroair.trinkets.client.renderLayers;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.client.renderer.entity.layers.LayerRenderer;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.MobEffects;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.ForgeHooksClient;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.lwjgl.opengl.GL11;
import xzeroair.trinkets.api.TrinketHelper;
import xzeroair.trinkets.capabilities.Capabilities;
import xzeroair.trinkets.races.EntityRacePropertiesHandler;
import xzeroair.trinkets.util.TrinketsConfig;
import xzeroair.trinkets.util.interfaces.IAccessoryInterface;

import javax.annotation.Nonnull;

@SideOnly(Side.CLIENT)
public class TrinketsRenderLayer implements LayerRenderer<EntityPlayer> {

    private final boolean isSlim;
    private final RenderPlayer renderer;

    public TrinketsRenderLayer(boolean slim, RenderPlayer render) {
        this.isSlim = slim;
        this.renderer = render;
    }

    @Override
    public void doRenderLayer(@Nonnull EntityPlayer player, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch, float scale) {
        if (player.isInvisible() || (player.getActivePotionEffect(MobEffects.INVISIBILITY) != null) || !TrinketsConfig.CLIENT.RENDERING) {
            return;
        }
        Minecraft.getMinecraft().profiler.startSection("Trinkets Render Layer");
        Minecraft.getMinecraft().profiler.startSection("Race Render Layer");
        final EntityRacePropertiesHandler previewHandler = RaceSelectionPreviewContext.getHandler(player);
        if (previewHandler != null) {
            GlStateManager.pushMatrix();
            GlStateManager.color(1F, 1F, 1F, 1F);
            // Preview properties are isolated, but the selected race should use its real appearance.
            previewHandler.getRaceRenderer()
                    .doRenderLayer(player, this.renderer, false, this.isSlim, limbSwing, limbSwingAmount, partialTicks, ageInTicks, netHeadYaw, headPitch, scale);
            GlStateManager.color(1F, 1F, 1F, 1F);
            GlStateManager.popMatrix();
        } else {
            Capabilities.getEntityProperties(player, prop -> {
                GlStateManager.pushMatrix();
                GlStateManager.color(1F, 1F, 1F, 1F);
                prop.getClientInfo().updateInfo(player, partialTicks);
                if (TrinketsConfig.EXPERIMENTAL_MIXINS.RACE_SCALED_PLAYER_SHADOWS && this.renderer instanceof IRenderShadowSize) {
                    ((IRenderShadowSize) this.renderer).setShadowSize(0.5F * (player.width / prop.getDefaultWidth()));
                }
                prop.getRaceHandler()
                        .getRaceRenderer()
                        .doRenderLayer(player, this.renderer, prop.isFake(), this.isSlim, limbSwing, limbSwingAmount, partialTicks, ageInTicks, netHeadYaw, headPitch, scale);
                GlStateManager.color(1F, 1F, 1F, 1F);
                GlStateManager.popMatrix();
            });
        }
        Minecraft.getMinecraft().profiler.endSection();

        if (previewHandler == null) {
            Minecraft.getMinecraft().profiler.startSection("Item Render Layer");
            TrinketHelper.applyToAccessories(player, stack -> {
                if (stack.getItem() instanceof IAccessoryInterface) {
                    final IAccessoryInterface trinket = (IAccessoryInterface) stack.getItem();
                    GlStateManager.pushMatrix();
                    GlStateManager.color(1F, 1F, 1F, 1F);
                    trinket.playerRenderLayer(stack, player, this.renderer, this.isSlim, partialTicks, scale);
                    GlStateManager.color(1F, 1F, 1F, 1F);
                    GlStateManager.popMatrix();
                }
            });
            Minecraft.getMinecraft().profiler.endSection();
        }
        Minecraft.getMinecraft().profiler.endSection();
    }

    /** Renders an explicitly selected worn model with the normal item atlas and camera setup. */
    public static void renderItem(ItemStack stack, IBakedModel model) {
        if (stack.isEmpty()) {
            return;
        }
        TextureManager textures = Minecraft.getMinecraft().getTextureManager();
        textures.bindTexture(TextureMap.LOCATION_BLOCKS_TEXTURE);
        textures.getTexture(TextureMap.LOCATION_BLOCKS_TEXTURE).setBlurMipmap(false, false);
        GlStateManager.pushMatrix();
        try {
            GlStateManager.color(1F, 1F, 1F, 1F);
            GlStateManager.enableRescaleNormal();
            GlStateManager.alphaFunc(GL11.GL_GREATER, 0.1F);
            GlStateManager.enableBlend();
            GlStateManager.tryBlendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
            model = ForgeHooksClient.handleCameraTransforms(model, ItemCameraTransforms.TransformType.NONE, false);
            Minecraft.getMinecraft().getRenderItem().renderItem(stack, model);
        } finally {
            GlStateManager.cullFace(GlStateManager.CullFace.BACK);
            GlStateManager.popMatrix();
            GlStateManager.disableRescaleNormal();
            GlStateManager.disableBlend();
            textures.bindTexture(TextureMap.LOCATION_BLOCKS_TEXTURE);
            textures.getTexture(TextureMap.LOCATION_BLOCKS_TEXTURE).restoreLastBlurMipmap();
        }
    }

    @Override
    public boolean shouldCombineTextures() {
        return false;
    }
}