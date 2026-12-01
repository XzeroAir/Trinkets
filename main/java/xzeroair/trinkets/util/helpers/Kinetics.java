package xzeroair.trinkets.util.helpers;


import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class Kinetics {

    public static double getChargeCurve(int chargeTicks, int maxChargeTicks) {
        if (maxChargeTicks <= 0) {
            return 0D;
        }
        double charge = (double) MathHelper.clamp(chargeTicks, 0, maxChargeTicks) / maxChargeTicks;
        return charge * charge;
    }

    public static Vec3d getHorizontalDirection(@Nonnull Entity entity) {
        Vec3d look = entity.getLookVec();
        Vec3d direction = new Vec3d(look.x, 0D, look.z).normalize();
        if (direction.lengthSquared() == 0D) {
            float yaw = entity.rotationYaw * 0.017453292F;
            direction = new Vec3d(-MathHelper.sin(yaw), 0D, MathHelper.cos(yaw));
        }
        return direction;
    }

    public static void applyChargedPush(@Nonnull EntityPlayer player, int chargeTicks, int maxChargeTicks, double minVelocity, double maxVelocity) {
        applyChargedPush((Entity) player, chargeTicks, maxChargeTicks, minVelocity, maxVelocity);
    }

    public static void applyChargedPush(@Nonnull Entity entity, int chargeTicks, int maxChargeTicks, double minVelocity, double maxVelocity) {
        double curve = getChargeCurve(chargeTicks, maxChargeTicks);
        double velocity = minVelocity + (maxVelocity - minVelocity) * curve;
        applyImpulse(entity, getHorizontalDirection(entity), velocity, 0D);
    }

    public static void applyImpulse(@Nonnull Entity entity, @Nonnull Vec3d direction, double strength, double lift) {
        entity.motionX += direction.x * strength;
        entity.motionY += lift;
        entity.motionZ += direction.z * strength;
        entity.velocityChanged = true;
    }

    public static Vec3d getBoxCenter(AxisAlignedBB box) {
        // AxisAlignedBB.getCenter is client-only in 1.12.
        return new Vec3d((box.minX + box.maxX) * 0.5D, (box.minY + box.maxY) * 0.5D, (box.minZ + box.maxZ) * 0.5D);
    }

    /** Narrow-phase contact along an actual body-box movement, not its enclosing cuboid. */
    @Nullable
    public static Vec3d getSweptContactPoint(AxisAlignedBB from, AxisAlignedBB to, AxisAlignedBB target) {
        Vec3d start = getBoxCenter(from);
        Vec3d end = getBoxCenter(to);
        AxisAlignedBB expanded = target.grow(
                Math.max(from.maxX - from.minX, to.maxX - to.minX) * 0.5D,
                Math.max(from.maxY - from.minY, to.maxY - to.minY) * 0.5D,
                Math.max(from.maxZ - from.minZ, to.maxZ - to.minZ) * 0.5D);
        if (expanded.contains(start)) {
            return start;
        }
        RayTraceResult hit = expanded.calculateIntercept(start, end);
        return hit == null ? null : hit.hitVec;
    }

    public static void applyForce(@Nonnull Entity origin, @Nonnull Entity targetEntity, boolean isPull, double force, double maxSpeed, double damping) {
        Vec3d from = targetEntity.getPositionVector();
        Vec3d to = origin.getPositionVector();

        Vec3d delta = to.subtract(from);
        double distance = delta.length();

        if ((distance > 0.001D && (isPull ? distance < 10D : distance < (origin.width + 3D)))) {
            Vec3d dir = delta.normalize();

            if (isPull) {
                double scaledForce = force * Math.max(distance, 2.0D);

                targetEntity.motionX += dir.x * scaledForce;
                targetEntity.motionY += dir.y * scaledForce;
                targetEntity.motionZ += dir.z * scaledForce;

                targetEntity.motionX *= damping;
                targetEntity.motionY *= damping;
                targetEntity.motionZ *= damping;

            } else {
                Vec3d pushDir = from.subtract(to).normalize();

                double speed = Math.min(force * 4.0D, maxSpeed);

                // Overwrite motion to fully redirect
                targetEntity.motionX = pushDir.x * speed;
                targetEntity.motionY = pushDir.y * speed;
                targetEntity.motionZ = pushDir.z * speed;

                if (true) {
                    double horiz = MathHelper.sqrt(targetEntity.motionX * targetEntity.motionX + targetEntity.motionZ * targetEntity.motionZ);

                    if (horiz > 0.0001D) {
                        float yaw = (float) (MathHelper.atan2(targetEntity.motionX, targetEntity.motionZ) * (180D / Math.PI));
                        float pitch = (float) (MathHelper.atan2(targetEntity.motionY, horiz) * (180D / Math.PI));

                        targetEntity.rotationYaw = yaw;
                        targetEntity.rotationPitch = pitch;
                        targetEntity.prevRotationYaw = yaw;
                        targetEntity.prevRotationPitch = pitch;
                    }
                }
            }

            double speed = Math.sqrt(targetEntity.motionX * targetEntity.motionX + targetEntity.motionY * targetEntity.motionY + targetEntity.motionZ * targetEntity.motionZ);

            if (speed > maxSpeed) {
                double scale = maxSpeed / speed;
                targetEntity.motionX *= scale;
                targetEntity.motionY *= scale;
                targetEntity.motionZ *= scale;
            }

            targetEntity.velocityChanged = true;
        }
    }


    public static void pull(@Nonnull Entity ent, double x, double y, double z, double speed) {
        final double dX = (x - 0.5) - ent.posX;
        final double dY = y - ent.posY;
        final double dZ = (z - 0.5) - ent.posZ;
        final double dist = Math.sqrt((dX * dX) + (dY * dY) + (dZ * dZ));

        double vel = 1.0 - (dist / 15.0);
        if ((vel > 0.0D) && (vel < 0.95D)) {
            vel *= vel;
            ent.motionX += (dX / dist) * vel * (speed * MathHelper.clamp(dist - 0.5, 0, 1));
            ent.motionY += (dY / dist) * vel * ((speed * 1.25) * MathHelper.clamp(dist - 0.5, 0, 1));
            ent.motionZ += (dZ / dist) * vel * (speed * MathHelper.clamp(dist - 0.5, 0, 1));
            ent.velocityChanged = true;
        }
    }

    public static void push(@Nonnull Entity ent, double x, double y, double z, double speed) {
        final double dX = x - ent.posX;
        final double dY = y - ent.posY;
        final double dZ = z - ent.posZ;
        final double dist = Math.sqrt((dX * dX) + (dY * dY) + (dZ * dZ));

        double vel = 1.0 - (dist / 15.0);
        if (vel > 0.0D) {
            vel *= vel;
            ent.motionX -= (dX / dist) * vel * speed;
            ent.motionY -= (dY / dist) * vel * speed;
            ent.motionZ -= (dZ / dist) * vel * speed;
            ent.velocityChanged = true;
        }
    }
}
