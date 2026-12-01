package xzeroair.trinkets.capabilities.race;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.math.Vec3d;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import xzeroair.trinkets.util.helpers.NBTHelper;

import javax.annotation.Nonnull;

/** Per-entity movement samples and animation state used by race render attachments. */
public class RenderMotionInfo {

    private boolean onGround = true;
    private double smoothedMotion, amplitude, tiltX, tiltY, tiltZ, motion, forwardMotion, motionX, motionY, motionZ, lookVecX, lookVecY, lookVecZ = 0;

    public RenderMotionInfo() {
    }

    @SideOnly(Side.CLIENT)
    public void updateInfo(@Nonnull EntityLivingBase entity, float partialTicks) {
        double dx = entity.posX - entity.prevPosX;
        double dy = entity.posY - entity.prevPosY;
        double dz = entity.posZ - entity.prevPosZ;
        this.onGround = entity.onGround;
        this.motionX = dx;
        this.motionY = dy;
        this.motionZ = dz;
        this.motion = Math.sqrt(dx * dx + dz * dz);
        Vec3d look = entity.getLook(partialTicks);
        this.forwardMotion = dx * look.x + dz * look.z;
        this.lookVecX = look.x;
        this.lookVecY = look.y;
        this.lookVecZ = look.z;
    }

    public NBTTagCompound saveInfo() {
        NBTTagCompound tag = new NBTTagCompound();
        tag.setTag(EntityProperties.TAG_KEY, new NBTTagCompound());
        return this.saveInfo(tag.getCompoundTag(EntityProperties.TAG_KEY));
    }

    public NBTTagCompound saveInfo(@Nonnull NBTTagCompound tag) {
        NBTTagCompound info = new NBTTagCompound();
        info.setBoolean("onGround", this.onGround);
        info.setDouble("amplitude", this.amplitude);
        info.setDouble("motX", this.motionX);
        info.setDouble("motY", this.motionY);
        info.setDouble("motZ", this.motionZ);
        info.setDouble("lookX", this.lookVecX);
        info.setDouble("lookY", this.lookVecY);
        info.setDouble("lookZ", this.lookVecZ);
        info.setDouble("motion", this.motion);
        info.setDouble("forwardMotion", this.forwardMotion);
        tag.setTag("ClientInfo", info);
        return tag;
    }

    protected void loadInfo(NBTTagCompound tag) {
        NBTHelper.hasTag(tag, "ClientInfo", (info) -> {
            NBTHelper.hasBoolean(info, "onGround", (bool) -> this.onGround = bool);
            NBTHelper.hasDouble(info, "amplitude", (value) -> this.amplitude = value);
            NBTHelper.hasDouble(info, "motion", (value) -> this.motion = value);
            NBTHelper.hasDouble(info, "forwardMotion", (value) -> this.forwardMotion = value);
            NBTHelper.hasDouble(info, "motX", (value) -> this.motionX = value);
            NBTHelper.hasDouble(info, "motY", (value) -> this.motionY = value);
            NBTHelper.hasDouble(info, "motZ", (value) -> this.motionZ = value);
            NBTHelper.hasDouble(info, "lookX", (value) -> this.lookVecX = value);
            NBTHelper.hasDouble(info, "lookY", (value) -> this.lookVecY = value);
            NBTHelper.hasDouble(info, "lookZ", (value) -> this.lookVecZ = value);
        });
    }

    public void resetInfo() {
        this.onGround = true;
        this.amplitude = 0D;
        this.motion = 0D;
        this.motionX = 0D;
        this.motionY = 0D;
        this.motionZ = 0D;
        this.forwardMotion = 0D;
        this.lookVecX = 0D;
        this.lookVecY = 0D;
        this.lookVecZ = 0D;
        this.tiltX = 0D;
        this.tiltY = 0D;
        this.tiltZ = 0D;
        this.smoothedMotion = 0D;
    }

    public boolean onGround() {
        return this.onGround;
    }

    public double getMotion() {
        return this.motion;
    }

    public double getMotionX() {
        return this.motionX;
    }

    public double getMotionY() {
        return this.motionY;
    }

    public double getMotionZ() {
        return this.motionZ;
    }

    public double getForwardMotion() {
        return this.forwardMotion;
    }

    public double getAmplitude() {
        return this.amplitude;
    }

    public double getTiltX() {
        return this.tiltX;
    }

    public double getTiltY() {
        return this.tiltY;
    }

    public double getTiltZ() {
        return this.tiltZ;
    }

    public double getLookVecX() {
        return this.lookVecX;
    }

    public double getLookVecY() {
        return this.lookVecY;
    }

    public double getLookVecZ() {
        return this.lookVecZ;
    }

    public RenderMotionInfo setAmplitude(double amplitude) {
        this.amplitude = amplitude;
        return this;
    }

    public RenderMotionInfo setSmoothedMotion(double smoothedMotion) {
        this.smoothedMotion = smoothedMotion;
        return this;
    }

    public RenderMotionInfo setTiltX(double tiltX) {
        this.tiltX = tiltX;
        return this;
    }

    public RenderMotionInfo setTiltY(double tiltY) {
        this.tiltY = tiltY;
        return this;
    }

    public RenderMotionInfo setTiltZ(double tiltZ) {
        this.tiltZ = tiltZ;
        return this;
    }

    @Override
    public String toString() {
        return "OnGround:" + this.onGround() + ", motX:" + this.getMotionX() + ", motY:" + this.getMotionY() + ", motZ:" + this.getMotionZ() + ", Motion:" + this.getMotion();
    }
}
