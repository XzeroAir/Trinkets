package xzeroair.trinkets.util.helpers;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.world.World;
import xzeroair.trinkets.util.compat.lycanitesmobs.LycanitesCompat;

import javax.annotation.Nullable;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

public class EntityHelper {

    protected static double GROUND_PROBE_DISTANCE = 0.0625D;

    /** Resolves the world once; a missing world matches neither logical side. */
    @Nullable
    public static World getWorld(@Nullable Entity entity) {
        return entity == null ? null : entity.getEntityWorld();
    }

    public static <T extends Entity> void onWorld(@Nullable T entity, BiConsumer<T, World> action) {
        World world = getWorld(entity);
        if (world != null) {
            action.accept(entity, world);
        }
    }

    public static void onWorld(@Nullable World world, Consumer<World> action) {
        if (world != null) {
            action.accept(world);
        }
    }

    public static boolean isServerWorld(@Nullable Entity entity) {
        return isServerWorld(getWorld(entity));
    }

    public static boolean isServerWorld(@Nullable World world) {
        return (world != null) && !world.isRemote;
    }

    /** Resolves the world once and passes it to the operation if available. */
    public static <T extends Entity> void onServerWorld(@Nullable T entity, BiConsumer<T, World> action) {
        World world = getWorld(entity);
        if (isServerWorld(world)) {
            action.accept(entity, world);
        }
    }

    public static void onServerWorld(@Nullable World world, Consumer<World> action) {
        if (isServerWorld(world)) {
            action.accept(world);
        }
    }

    public static boolean isClientWorld(@Nullable Entity entity) {
        return isClientWorld(getWorld(entity));
    }

    public static boolean isClientWorld(@Nullable World world) {
        return (world != null) && world.isRemote;
    }

    public static <T extends Entity> void onClientWorld(@Nullable T entity, BiConsumer<T, World> action) {
        World world = getWorld(entity);
        if (isClientWorld(world)) {
            action.accept(entity, world);
        }
    }

    public static void onClientWorld(@Nullable World world, Consumer<World> action) {
        if (isClientWorld(world)) {
            action.accept(world);
        }
    }

    @Nullable
    public static String entityId(@Nullable Entity entity) {
        ResourceLocation id = entity == null ? null : EntityList.getKey(entity);
        return LycanitesCompat.getProjectileId(entity, id == null ? null : id.toString());
    }

    public static boolean isCreative(Entity entity) {
        if (entity instanceof EntityPlayer) {
            return ((EntityPlayer) entity).isCreative();
        }
        return false;
    }

    public static boolean canFly(Entity entity) {
        if (entity instanceof EntityPlayer) {
            return ((EntityPlayer) entity).capabilities.allowFlying;
        }
        return false;
    }

    public static boolean isFlying(Entity entity) {
        if (entity instanceof EntityPlayer) {
            return ((EntityPlayer) entity).capabilities.isFlying;
        }
        return false;
    }

    public static boolean canFlyIsFlying(Entity entity) {
        if (entity instanceof EntityPlayer) {
            return ((EntityPlayer) entity).capabilities.allowFlying && ((EntityPlayer) entity).capabilities.isFlying;
        }
        return false;
    }

    public static boolean isSpectator(Entity entity) {
        if (entity instanceof EntityPlayer) {
            return ((EntityPlayer) entity).isSpectator();
        }
        return false;
    }

    public static boolean isGrounded(Entity entity) {
        return isGrounded(entity, GROUND_PROBE_DISTANCE);
    }

    public static boolean isGrounded(Entity entity, double probeDistance) {
        if (entity == null) {
            return false;
        }
        if (entity.onGround) {
            return true;
        }
        if (entity.world == null) {
            return false;
        }
        final AxisAlignedBB bounds = entity.getEntityBoundingBox();
        if (bounds == null) {
            return false;
        }
        final AxisAlignedBB probe = bounds.grow(-1.0E-7D, 0.0D, -1.0E-7D)
                .offset(0.0D, -Math.max(0.0D, probeDistance), 0.0D);
        return !entity.world.getCollisionBoxes(entity, probe).isEmpty();
    }

    public static boolean isGrounded(Entity entity, AxisAlignedBB bounds) {
        return isGrounded(entity, bounds, GROUND_PROBE_DISTANCE);
    }

    public static boolean isGrounded(Entity entity, AxisAlignedBB bounds, double probeDistance) {
        if (entity == null) {
            return false;
        }
        if (entity.onGround) {
            return true;
        }
        if ((entity.world == null) || (bounds == null)) {
            return false;
        }
        final AxisAlignedBB probe = bounds.grow(-1.0E-7D, 0.0D, -1.0E-7D)
                .offset(0.0D, -Math.max(0.0D, probeDistance), 0.0D);
        return !entity.world.getCollisionBoxes(entity, probe).isEmpty();
    }

}
