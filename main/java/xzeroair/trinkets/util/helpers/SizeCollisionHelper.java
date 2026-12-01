package xzeroair.trinkets.util.helpers;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.math.AxisAlignedBB;

import java.util.List;
import java.util.function.Function;

/** Collision clearance shared by native race and posture resizing. */
public class SizeCollisionHelper {

    protected static int GROWTH_STEPS = 16;

    public static float apply(EntityLivingBase entity, float width, float height) {
        final AxisAlignedBB current = entity.getEntityBoundingBox();
        // Vanilla can resize from the old box minimum without moving the client position.
        // Keep the entity position as the horizontal anchor, as the native fallback did.
        final AxisAlignedBB centered = current.offset(entity.posX - ((current.minX + current.maxX) * 0.5D), 0D,
                entity.posZ - ((current.minZ + current.maxZ) * 0.5D));
        final AxisAlignedBB bounds = entity.noClip ? bounds(centered, width, height)
                                                   : resolve(centered, width, height, box -> entity.world.getCollisionBoxes(entity, box));
        entity.width = (float) (bounds.maxX - bounds.minX);
        entity.height = (float) (bounds.maxY - bounds.minY);
        entity.setEntityBoundingBox(bounds);
        entity.resetPositionToBB();
        return shortfall(width, height, entity.width, entity.height);
    }

    public static float shortfall(float width, float height, float actualWidth, float actualHeight) {
        return Math.max(0F, Math.max(1F - (actualWidth / width), 1F - (actualHeight / height)));
    }

    public static AxisAlignedBB resolve(AxisAlignedBB current, float width, float height, Function<AxisAlignedBB, List<AxisAlignedBB>> collisions) {
        // Shrinking is allowed only when the requested posture/profile asks for it.
        final double baseWidth = Math.min(width, current.maxX - current.minX);
        final double baseHeight = Math.min(height, current.maxY - current.minY);
        AxisAlignedBB base = bounds(current, baseWidth, baseHeight);
        if (!collisions.apply(base).isEmpty()) {
            // If the entity is already inside a block, leave recovery to its caller rather than forcing a smaller pose.
            return current;
        }
        final AxisAlignedBB target = bounds(base, width, height);
        final List<AxisAlignedBB> obstacles = collisions.apply(target);
        if (obstacles.isEmpty()) {
            return target;
        }

        double down = 0D;
        for (final AxisAlignedBB obstacle : obstacles) {
            if (obstacle.minY >= base.maxY) {
                down = Math.min(down, obstacle.minY - target.maxY);
            }
        }
        if (down < 0D) {
            // Sweep the existing fitting box down, never through its supporting floor.
            for (final AxisAlignedBB obstacle : collisions.apply(base.expand(0D, down, 0D))) {
                down = obstacle.calculateYOffset(base, down);
            }
            base = base.offset(0D, down, 0D);
            final AxisAlignedBB lowered = bounds(base, width, height);
            if (collisions.apply(lowered).isEmpty()) {
                return lowered;
            }
        }

        // Each accepted step must fit. Preserve the base if no growth is possible.
        AxisAlignedBB fitting = base;
        float low = 0F;
        float high = 1F;
        for (int step = 0; step < GROWTH_STEPS; step++) {
            final float fraction = (low + high) * 0.5F;
            final AxisAlignedBB candidate = bounds(base, baseWidth + ((width - baseWidth) * fraction), baseHeight + ((height - baseHeight) * fraction));
            if (collisions.apply(candidate).isEmpty()) {
                low = fraction;
                fitting = candidate;
            } else {
                high = fraction;
            }
        }
        return fitting;
    }

    protected static AxisAlignedBB bounds(AxisAlignedBB current, double width, double height) {
        final double x = (current.minX + current.maxX) * 0.5D;
        final double z = (current.minZ + current.maxZ) * 0.5D;
        final double halfWidth = width * 0.5D;
        return new AxisAlignedBB(x - halfWidth, current.minY, z - halfWidth, x + halfWidth, current.minY + height, z + halfWidth);
    }
}
