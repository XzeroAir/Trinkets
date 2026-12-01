package xzeroair.trinkets.client.events;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.EntityRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraftforge.client.event.EntityViewRenderEvent.CameraSetup;
import net.minecraftforge.client.event.EntityViewRenderEvent.FogDensity;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.util.vector.Matrix4f;
import org.lwjgl.util.vector.Vector4f;
import xzeroair.trinkets.capabilities.Capabilities;
import xzeroair.trinkets.events.EventBaseHandler;
import xzeroair.trinkets.races.EntityRacePropertiesHandler;
import xzeroair.trinkets.util.TrinketsConfig;
import xzeroair.trinkets.util.helpers.DebugHelper;

import java.nio.FloatBuffer;
import java.util.Arrays;

public class PlayerCameraSetupEvents extends EventBaseHandler {

    public static final PlayerCameraSetupEvents instance = new PlayerCameraSetupEvents();

    private static Minecraft mc = Minecraft.getMinecraft();
    protected int cameraLogInterval = 20;
    private int lastCameraLogTick = -1;
    private FloatBuffer cameraProjectionBuffer = BufferUtils.createFloatBuffer(16);
    private Matrix4f cameraProjection = new Matrix4f();

    private float getFirstPersonCameraScale(EntityRenderer renderer, Entity entity) {
        if (!TrinketsConfig.CLIENT.CAMERA_HEIGHT || !TrinketsConfig.CLIENT.NEAR_PLANE_FIX || TrinketsConfig.compat.ARTEMIS_LIB
                || mc.gameSettings.debugCamEnable || mc.gameSettings.thirdPersonView != 0
                || !(entity instanceof EntityPlayer) || renderer instanceof IRaceFirstPersonCamera) {
            return 1F;
        }
        return Capabilities.getEntityProperties(entity, 1F, (properties, original) ->
                Math.min(entity.width / properties.getDefaultWidth(), entity.height / properties.getDefaultHeight()));
    }

    protected void firstPersonOffset(CameraSetup event) {
        final float scale = this.getFirstPersonCameraScale(event.getRenderer(), event.getEntity());
        if (scale != 1F) {
            // CameraSetup runs after vanilla moves the camera forward, but before it rotates the view.
            GlStateManager.translate(0F, 0F, (0.05F * scale) - 0.05F);
            // Correct the initial projection before vanilla captures active render info and culling planes.
            this.updateFirstPersonProjection(event.getRenderer(), event.getEntity());
        }
    }

    @SubscribeEvent(priority = EventPriority.LOW, receiveCanceled = true)
    public void onFogDensity(FogDensity event) {
        if (!this.isEventCanceled(event)) {
            ScreenOverlayEvents.instance.renderFogDensityEvent(event);
        }
        // Fog setup follows world projection resets. Do not change density or cancellation.
        this.updateFirstPersonProjection(event.getRenderer(), event.getEntity());
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public void firstPersonProjection(RenderWorldLastEvent event) {
        // The final cloud pass can restore vanilla projection before other world-last renderers.
        this.updateFirstPersonProjection(mc.entityRenderer, mc.getRenderViewEntity());
    }

    private void updateFirstPersonProjection(EntityRenderer renderer, Entity entity) {
        final float scale = this.getFirstPersonCameraScale(renderer, entity);
        if (scale == 1F) {
            return;
        }
        this.cameraProjectionBuffer.clear();
        GL11.glGetFloat(GL11.GL_PROJECTION_MATRIX, this.cameraProjectionBuffer);
        this.cameraProjection.load(this.cameraProjectionBuffer);
        if (this.setNearPlane(this.cameraProjection, 0.05F * scale)) {
            this.cameraProjectionBuffer.clear();
            this.cameraProjection.store(this.cameraProjectionBuffer);
            this.cameraProjectionBuffer.flip();
            final int mode = GL11.glGetInteger(GL11.GL_MATRIX_MODE);
            GlStateManager.matrixMode(GL11.GL_PROJECTION);
            GL11.glLoadMatrix(this.cameraProjectionBuffer);
            GlStateManager.matrixMode(mode);
        }
    }

    private boolean setNearPlane(Matrix4f projection, float near) {
        // Leave custom orthographic and oblique projections unchanged.
        if (projection.m23 != -1F || projection.m33 != 0F || projection.m02 != 0F || projection.m12 != 0F) {
            return false;
        }
        final float currentNear = projection.m32 / (projection.m22 - 1F);
        if (Math.abs(currentNear - near) <= near * 0.00001F) {
            return false;
        }
        final double far = projection.m32 / (projection.m22 + 1D);
        if (near <= 0F || !Double.isFinite(far) || far <= near) {
            return false;
        }
        // Only the depth coefficients change: preserve FOV, aspect and off-axis camera inputs.
        projection.m22 = (float) (-(far + near) / (far - near));
        projection.m32 = (float) (-2D * far * near / (far - near));
        return true;
    }

    private CameraTranslation getVanillaTranslation(EntityRenderer renderer, double partialTicks) {
        final Entity entity = mc.getRenderViewEntity();
        if (entity != null) {

        }
        float f = entity.getEyeHeight();
        final double d0 = entity.prevPosX + ((entity.posX - entity.prevPosX) * partialTicks);
        final double d1 = entity.prevPosY + ((entity.posY - entity.prevPosY) * partialTicks) + (f);
        final double d2 = entity.prevPosZ + ((entity.posZ - entity.prevPosZ) * partialTicks);
        final int perspective = mc.gameSettings.thirdPersonView;
        float x = 0;
        float y = 0;
        float z = 0;

        if (perspective > 0) {
            double d3 = 4F + ((4F - 4F) * partialTicks);

            final float f1 = entity.rotationYaw;
            float f2 = entity.rotationPitch;

            if (perspective == 2) {
                f2 += 180.0F;
            }
            final float sq = 0.017453292F;
            final double d4 = -MathHelper.sin(f1 * sq) * MathHelper.cos(f2 * sq) * d3;
            final double d5 = MathHelper.cos(f1 * sq) * MathHelper.cos(f2 * sq) * d3;
            final double d6 = -MathHelper.sin(f2 * sq) * d3;
            for (int i = 0; i < 8; ++i) {
                float f3 = ((i & 1) * 2) - 1;
                float f4 = (((i >> 1) & 1) * 2) - 1;
                float f5 = (((i >> 2) & 1) * 2) - 1;
                f3 = f3 * 0.1F;
                f4 = f4 * 0.1F;
                f5 = f5 * 0.1F;
                final double startX = d0 + f3;
                final double startY = d1 + f4;
                final double startZ = d2 + f5;
                final Vec3d start = new Vec3d(startX, startY, startZ);
                final double endX = ((d0 - d4) + f3 + f5);
                final double endY = ((d1 - d6) + f4);
                final double endZ = ((d2 - d5) + f5);
                final Vec3d end = new Vec3d(endX, endY, endZ);
                final RayTraceResult raytraceresult = mc.world.rayTraceBlocks(start, end);
                if (raytraceresult != null) {
                    final double d7 = raytraceresult.hitVec.distanceTo(new Vec3d(d0, d1, d2));
                    if (d7 < d3) {
                        d3 = d7;
                    }
                }
            }
            z = ((float) d3);
        } else {
            z = 0.05F;
        }
        return new CameraTranslation(x, y, perspective == 2 ? -z : z);
    }

    public CameraTranslation updatedOffset(EntityRenderer renderer, double multiplier, double partialTicks) {
        final Entity entity = mc.getRenderViewEntity();
        float f = entity.getEyeHeight();
        final double d0 = entity.prevPosX + ((entity.posX - entity.prevPosX) * partialTicks);
        final double d1 = entity.prevPosY + ((entity.posY - entity.prevPosY) * partialTicks) + f;
        final double d2 = entity.prevPosZ + ((entity.posZ - entity.prevPosZ) * partialTicks);
        final int perspective = mc.gameSettings.thirdPersonView;
        double d = 4F * multiplier;
        float x = 0;
        float y = 0;
        float z = 0;
        if (perspective > 0) {
            double d3 = d + ((d - d) * partialTicks);

            final float f1 = entity.rotationYaw;
            float f2 = entity.rotationPitch;

            if (perspective == 2) {
                f2 += 180.0F;
            }
            final float sq = 0.017453292F;
            final double d4 = -MathHelper.sin(f1 * sq) * MathHelper.cos(f2 * sq) * d3;
            final double d5 = MathHelper.cos(f1 * sq) * MathHelper.cos(f2 * sq) * d3;
            final double d6 = -MathHelper.sin(f2 * sq) * d3;
            for (int i = 0; i < 8; ++i) {
                float f3 = ((i & 1) * 2) - 1;
                float f4 = (((i >> 1) & 1) * 2) - 1;
                float f5 = (((i >> 2) & 1) * 2) - 1;
                f3 = f3 * 0.1F;
                f4 = f4 * 0.1F;
                f5 = f5 * 0.1F;
                final double startX = d0 + f3;
                final double startY = d1 + f4;
                final double startZ = d2 + f5;
                final Vec3d start = new Vec3d(startX, startY, startZ);
                final double endX = ((d0 - d4) + f3 + f5);
                final double endY = ((d1 - d6) + f4);
                final double endZ = ((d2 - d5) + f5);
                final Vec3d end = new Vec3d(endX, endY, endZ);
                final RayTraceResult raytraceresult = mc.world.rayTraceBlocks(start, end);
                if (raytraceresult != null) {
                    // Preserve the offset ray's clearance instead of measuring from the player's eye.
                    final double d7 = d * start.distanceTo(raytraceresult.hitVec) / start.distanceTo(end);
                    if (d7 < d3) {
                        // The desired distance was already scaled before tracing.
                        d3 = d7;
                    }
                }
            }
            if (perspective == 2) {
            }

            z = (float) (d3);
        } else {
            z = 0.05F;
        }
        return new CameraTranslation(x, y, perspective == 2 ? z : -z);
    }

    private void applyBobbing(float partialTicks) {
        if (mc.getRenderViewEntity() instanceof EntityPlayer) {
            final EntityPlayer entityplayer = (EntityPlayer) mc.getRenderViewEntity();
            final float f = entityplayer.distanceWalkedModified - entityplayer.prevDistanceWalkedModified;
            final float f1 = -(entityplayer.distanceWalkedModified + (f * partialTicks));
            final float f2 = entityplayer.prevCameraYaw + ((entityplayer.cameraYaw - entityplayer.prevCameraYaw) * partialTicks);
            final float f3 = entityplayer.prevCameraPitch + ((entityplayer.cameraPitch - entityplayer.prevCameraPitch) * partialTicks);
            GlStateManager.translate(MathHelper.sin(f1 * (float) Math.PI) * f2 * 0.15F, -Math.abs(MathHelper.cos(f1 * (float) Math.PI) * f2) * 0.0F, 0.0F);
            GlStateManager.rotate(MathHelper.sin(f1 * (float) Math.PI) * f2 * 3.0F, 0.0F, 0.0F, 1.0F);
            GlStateManager.rotate(Math.abs(MathHelper.cos((f1 * (float) Math.PI) - 0.2F) * f2) * 5.0F, 1.0F, 0.0F, 0.0F);
            GlStateManager.rotate(f3, 1.0F, 0.0F, 0.0F);
        }
    }

    protected void applyCamera(CameraSetup event) {
        if (!TrinketsConfig.CLIENT.CAMERA_HEIGHT || TrinketsConfig.compat.ARTEMIS_LIB) {
            return;
        }
        final Entity entity = event.getEntity();
        if (entity instanceof EntityPlayer) {
            final EntityPlayer player = (EntityPlayer) entity;
            Capabilities.getEntityProperties(player, prop -> {
                final EntityRacePropertiesHandler handler = prop.getRaceHandler();
                final int perspective = mc.gameSettings.thirdPersonView;
                if (perspective == 0 && TrinketsConfig.CLIENT.CAMERA_SMOOTHING) {
                    // CameraSetup runs before these rotations. Keep the height offset on world Y.
                    // Yaw does not change that axis, so only pitch and roll need compensation.
                    GlStateManager.rotate(event.getRoll(), 0.0F, 0.0F, 1.0F);
                    GlStateManager.rotate(event.getPitch(), 1.0F, 0.0F, 0.0F);
                    GlStateManager.translate(0.0F, handler.getClientEyeHeightOffset((float) event.getRenderPartialTicks()), 0.0F);
                    GlStateManager.rotate(-event.getPitch(), 1.0F, 0.0F, 0.0F);
                    GlStateManager.rotate(-event.getRoll(), 0.0F, 0.0F, 1.0F);
                } else if (perspective > 0 && !mc.gameSettings.debugCamEnable && !(event.getRenderer() instanceof IRaceCameraDistance)) {
                    final double scale = handler.getThirdPersonCameraScale();
                    if (scale != 1D) {
                        final CameraTranslation vanilla = this.getVanillaTranslation(event.getRenderer(), event.getRenderPartialTicks());
                        GlStateManager.translate(0.0F, 0.0F, vanilla.getZ());
                        final CameraTranslation offset = this.updatedOffset(event.getRenderer(), scale, event.getRenderPartialTicks());
                        GlStateManager.translate(0.0F, 0.0, offset.getZ());
                    }
                }
            });
        }
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public void logCamera(RenderWorldLastEvent event) {
        final Entity entity = mc.getRenderViewEntity();
        if (!(entity instanceof EntityPlayer) || mc.world == null || entity.ticksExisted == this.lastCameraLogTick || entity.ticksExisted % this.cameraLogInterval != 0) {
            return;
        }
        this.lastCameraLogTick = entity.ticksExisted;
        // Read matrices only when INFO/ALL is enabled, after world setup and before hand projection.
        DebugHelper.info(() -> this.getCameraSnapshot((EntityPlayer) entity, event.getPartialTicks()));
    }

    private String getCameraSnapshot(EntityPlayer player, float partialTicks) {
        final FloatBuffer modelBuffer = BufferUtils.createFloatBuffer(16);
        final FloatBuffer projectionBuffer = BufferUtils.createFloatBuffer(16);
        GL11.glGetFloat(GL11.GL_MODELVIEW_MATRIX, modelBuffer);
        GL11.glGetFloat(GL11.GL_PROJECTION_MATRIX, projectionBuffer);
        final Matrix4f modelView = new Matrix4f();
        final Matrix4f projection = new Matrix4f();
        modelView.load(modelBuffer);
        projection.load(projectionBuffer);
        // World render coordinates use RenderManager's lastTickPos interpolation, not prevPos.
        final Vec3d position = new Vec3d(mc.getRenderManager().viewerPosX, mc.getRenderManager().viewerPosY, mc.getRenderManager().viewerPosZ);
        final Vec3d[] points = this.getCameraPoints(modelView, projection, position);
        if (points.length == 0) {
            return "[Camera/Geometry] tick=" + player.ticksExisted + ", singular matrix; modelView=" + modelView.toString()
                    .replace('\n', ' ') + ", projection=" + projection.toString().replace('\n', ' ');
        }
        AxisAlignedBB sample = new AxisAlignedBB(points[0].x, points[0].y, points[0].z, points[0].x, points[0].y, points[0].z);
        for (int i = 1; i < points.length; i++) {
            sample = sample.union(new AxisAlignedBB(points[i].x, points[i].y, points[i].z, points[i].x, points[i].y, points[i].z));
        }
        final String size = Capabilities.getEntityProperties(player, "unavailable", (properties, original) ->
                "baseline=" + properties.getDefaultWidth() + "/" + properties.getDefaultHeight()
                        + ", progression=" + properties.getWidthValue() + "/" + properties.getHeightValue()
                        + ", visualEyeOffset=" + properties.getRaceHandler().getClientEyeHeightOffset(partialTicks));
        return "[Camera/Geometry] side=CLIENT, entity=" + player.getEntityId() + ", dimension=" + player.dimension + ", tick=" + player.ticksExisted
                + ", partial=" + partialTicks + ", view=" + mc.gameSettings.thirdPersonView + ", pitch=" + player.rotationPitch + ", yaw=" + player.rotationYaw
                + ", size=" + player.width + "/" + player.height + ", eye=" + player.getEyeHeight() + ", " + size
                + ", renderPosition=" + position + ", bodyAtTick=" + player.getEntityBoundingBox()
                + ", bodyAtRender=" + player.getEntityBoundingBox()
                .offset(position.x - player.posX, position.y - player.posY, position.z - player.posZ)
                + ", near=" + (projection.m32 / (projection.m22 - 1F)) + ", verticalFov=" + Math.toDegrees(2D * Math.atan(1D / projection.m11))
                + ", aspect=" + (projection.m11 / projection.m00) + ", origin/BL/BR/TL/TR=" + Arrays.toString(points)
                + ", nearbyCollisions=" + player.world.getCollisionBoxes(player, sample.grow(0.1D))
                + ", smoothing=" + TrinketsConfig.CLIENT.CAMERA_SMOOTHING + ", cameraHeight=" + TrinketsConfig.CLIENT.CAMERA_HEIGHT
                + ", bobbing=" + mc.gameSettings.viewBobbing + ", distanceMixin=" + (mc.entityRenderer instanceof IRaceCameraDistance)
                + ", firstPersonMixin=" + (mc.entityRenderer instanceof IRaceFirstPersonCamera)
                + ", firstPersonMixinConfigured=" + TrinketsConfig.EXPERIMENTAL_MIXINS.RACE_SCALED_FIRST_PERSON_CAMERA
                + ", bobbingMixinConfigured=" + TrinketsConfig.EXPERIMENTAL_MIXINS.RACE_SCALED_CAMERA_BOBBING
                + ", modelView=" + modelView.toString().replace('\n', ' ') + ", projection=" + projection.toString()
                .replace('\n', ' ');
    }

    private Vec3d[] getCameraPoints(Matrix4f modelView, Matrix4f projection, Vec3d position) {
        final Matrix4f inverseView = Matrix4f.invert(modelView, null);
        final Matrix4f inverseClip = Matrix4f.invert(Matrix4f.mul(projection, modelView, null), null);
        if (inverseView == null || inverseClip == null) {
            return new Vec3d[0];
        }
        final Vec3d[] points = new Vec3d[5];
        for (int i = 0; i < points.length; i++) {
            final Vector4f point = i == 0 ? Matrix4f.transform(inverseView, new Vector4f(0F, 0F, 0F, 1F), null)
                                          : Matrix4f.transform(inverseClip, new Vector4f(((i - 1) & 1) == 0 ? -1F : 1F, ((i - 1) & 2) == 0 ? -1F : 1F, -1F, 1F), null);
            points[i] = new Vec3d(position.x + point.x / point.w, position.y + point.y / point.w, position.z + point.z / point.w);
        }
        return points;
    }


    private static class CameraTranslation {

        private float x;
        private float y;
        private float z;

        public CameraTranslation(float x, float y, float z) {
            this.x = x;
            this.y = y;
            this.z = z;
        }

        public final float getX() {
            return x;
        }

        public final float getY() {
            return y;
        }

        public final float getZ() {
            return z;
        }
    }

    @SubscribeEvent
    public void onCameraSetup(CameraSetup event) {
        this.applyCamera(event);
        this.firstPersonOffset(event);
    }
}
