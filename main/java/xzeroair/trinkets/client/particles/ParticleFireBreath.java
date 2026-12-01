package xzeroair.trinkets.client.particles;

import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.ParticleFlame;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import xzeroair.trinkets.util.Reference;

import javax.annotation.Nonnull;

@SideOnly(Side.CLIENT)
public class ParticleFireBreath extends ParticleFlame {


    public ParticleFireBreath(World worldIn, double xCoordIn, double yCoordIn, double zCoordIn, double xSpeedIn, double ySpeedIn, double zSpeedIn, int color, float scale) {
        super(worldIn, xCoordIn, yCoordIn, zCoordIn, xSpeedIn, ySpeedIn, zSpeedIn);
        final int r = (color & 16711680) >> 16;
        final int g = (color & 65280) >> 8;
        final int b = (color & 255) >> 0;
        this.particleRed = r / 255.0F;
        this.particleGreen = g / 255.0F;
        this.particleBlue = b / 255.0F;
        this.particleAlpha = 1F;
        this.particleAge = 0;
        this.particleMaxAge = 31;
        this.particleScale = scale;
    }

    @Override
    public void renderParticle(@Nonnull BufferBuilder buffer, @Nonnull Entity entityIn, float partialTicks, float rotationX, float rotationZ, float rotationYZ, float rotationXY, float rotationXZ) {
        final float fT = (this.particleAge + partialTicks) / this.particleMaxAge;
        final float flameScale = this.particleScale;
        final int i = (int) (((this.particleAge + partialTicks) * 30.0F) / this.particleMaxAge);
        this.particleScale = flameScale * (1.0F - (fT * fT * 0.5F));
        if (i <= (this.particleMaxAge - 1)) {
            GlStateManager.pushMatrix();
            Minecraft.getMinecraft()
                    .getTextureManager()
                    .bindTexture(new ResourceLocation(Reference.MODID, "textures/particle/dragon_breath.png"));
            GlStateManager.tryBlendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
            final boolean flipU = false;
            final boolean flipUV = false;

            final int width = 16;
            final int height = 16;
            final float tileWidth = 1F / 256;
            final float tileHeight = 1F / 32;
            final int x = i < 16 ? i * 16 : (i + 1) * 16;
            final int y = i < 16 ? 16 : 0;

            final float uF = flipU ? x + width : x;
            final float uF2 = flipU ? x : x + width;
            final float vF = flipUV ? y + height : y;
            final float vF2 = flipUV ? y : y + height;

            final int offset = this.particleMaxAge;
            final float f4 = this.particleScale;


            final int b = this.getBrightnessForRender(partialTicks);
            final int j = (b >> 16) & 65535;
            final int k = b & 65535;
            final float f5 = (float) ((this.prevPosX + ((this.posX - this.prevPosX) * partialTicks)) - interpPosX);
            final float f6 = (float) ((this.prevPosY + ((this.posY - this.prevPosY) * partialTicks)) - interpPosY);
            final float f7 = (float) ((this.prevPosZ + ((this.posZ - this.prevPosZ) * partialTicks)) - interpPosZ);
            final Vec3d[] avec3d = new Vec3d[]{
                    new Vec3d((-rotationX * f4) - (rotationXY * f4), -rotationZ * f4, (-rotationYZ * f4) - (rotationXZ * f4)),
                    new Vec3d((-rotationX * f4) + (rotationXY * f4), rotationZ * f4, (-rotationYZ * f4) + (rotationXZ * f4)),
                    new Vec3d((rotationX * f4) + (rotationXY * f4), rotationZ * f4, (rotationYZ * f4) + (rotationXZ * f4)),
                    new Vec3d((rotationX * f4) - (rotationXY * f4), -rotationZ * f4, (rotationYZ * f4) - (rotationXZ * f4))
            };

            if (this.particleAngle != 0.0F) {
                final float f8 = this.particleAngle + ((this.particleAngle - this.prevParticleAngle) * partialTicks);
                final float f9 = MathHelper.cos(f8 * 0.5F);
                final float f10 = MathHelper.sin(f8 * 0.5F) * (float) cameraViewDir.x;
                final float f11 = MathHelper.sin(f8 * 0.5F) * (float) cameraViewDir.y;
                final float f12 = MathHelper.sin(f8 * 0.5F) * (float) cameraViewDir.z;
                final Vec3d vec3d = new Vec3d(f10, f11, f12);

                for (int l = 0; l < 4; ++l) {
                    avec3d[l] = vec3d.scale(2.0D * avec3d[l].dotProduct(vec3d))
                            .add(avec3d[l].scale((f9 * f9) - vec3d.dotProduct(vec3d)))
                            .add(vec3d.crossProduct(avec3d[l]).scale(2.0F * f9));
                }
            }
            buffer.pos(f5 + avec3d[0].x, f6 + avec3d[0].y, f7 + avec3d[0].z)
                    .tex(uF * tileWidth, vF2 * tileHeight)
                    .color(this.particleRed, this.particleGreen, this.particleBlue, this.particleAlpha)
                    .lightmap(j, k)
                    .endVertex();
            buffer.pos(f5 + avec3d[1].x, f6 + avec3d[1].y, f7 + avec3d[1].z)
                    .tex(uF2 * tileWidth, vF2 * tileHeight)
                    .color(this.particleRed, this.particleGreen, this.particleBlue, this.particleAlpha)
                    .lightmap(j, k)
                    .endVertex();
            buffer.pos(f5 + avec3d[2].x, f6 + avec3d[2].y, f7 + avec3d[2].z)
                    .tex(uF2 * tileWidth, vF * tileHeight)
                    .color(this.particleRed, this.particleGreen, this.particleBlue, this.particleAlpha)
                    .lightmap(j, k)
                    .endVertex();
            buffer.pos(f5 + avec3d[3].x, f6 + avec3d[3].y, f7 + avec3d[3].z)
                    .tex(uF * tileWidth, vF * tileHeight)
                    .color(this.particleRed, this.particleGreen, this.particleBlue, this.particleAlpha)
                    .lightmap(j, k)
                    .endVertex();
            GlStateManager.popMatrix();
        }
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
    }

}
