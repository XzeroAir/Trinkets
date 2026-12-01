package xzeroair.trinkets.util.rules;

import xzeroair.trinkets.util.helpers.EntityHelper;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.common.DimensionManager;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.EnderTeleportEvent;

/** Runs teleport and dimension-change actions using vanilla checks and cancelable events. Mounted entities cannot travel. */
public class RuleTravel {

    public static boolean available(RuleActions.Node action, EntityLivingBase target) {
        if (!EntityHelper.isServerWorld(target) || target.isRiding() || target.isBeingRidden()) {
            return false;
        }
        switch (action.type) {
            case "randomTeleport":
                return true;
            case "teleportToBed":
                return bed(target) != null;
            case "changeDimension":
                return target instanceof EntityPlayerMP && target.getServer() != null && target.dimension != action.count && DimensionManager.isDimensionRegistered(action.count);
            default:
                return false;
        }
    }

    protected static BlockPos bed(EntityLivingBase target) {
        if (!(target instanceof EntityPlayer)) {
            return null;
        }
        EntityPlayer player = (EntityPlayer) target;
        BlockPos bed = player.getBedLocation(target.dimension);
        if (bed == null || !target.world.isBlockLoaded(bed)) {
            return null;
        }
        // Require a valid bed exit in this dimension instead of falling back to the world spawn.
        return EntityPlayer.getBedSpawnLocation(target.world, bed, false);
    }

    public static boolean execute(RuleActions.Node action, EntityLivingBase target) {
        if (!available(action, target)) {
            return false;
        }
        if (action.type.equals("changeDimension")) {
            Entity moved = target.changeDimension(action.count);
            return moved != null && moved.dimension == action.count;
        }
        double x, y, z;
        if (action.type.equals("teleportToBed")) {
            BlockPos bed = bed(target);
            if (bed == null) {
                return false;
            }
            x = bed.getX() + 0.5D;
            y = bed.getY();
            z = bed.getZ() + 0.5D;
        } else {
            x = target.posX + (target.getRNG().nextDouble() * 2D - 1D) * action.range;
            y = target.posY + (target.getRNG().nextDouble() * 2D - 1D) * action.verticalRange;
            z = target.posZ + (target.getRNG().nextDouble() * 2D - 1D) * action.range;
        }
        if (!Double.isFinite(x) || !Double.isFinite(y) || !Double.isFinite(z)) {
            return false;
        }
        EnderTeleportEvent event = new EnderTeleportEvent(target, x, y, z, 0F);
        if (MinecraftForge.EVENT_BUS.post(event)) {
            return false;
        }
        x = event.getTargetX();
        y = event.getTargetY();
        z = event.getTargetZ();
        if (!Double.isFinite(x) || !Double.isFinite(y) || !Double.isFinite(z) || !target.world.isBlockLoaded(new BlockPos(x, y, z)) || !target.world.getWorldBorder()
                .contains(new BlockPos(x, y, z))) {
            return false;
        }
        double oldX = target.posX, oldY = target.posY, oldZ = target.posZ;
        if (!target.attemptTeleport(x, y, z)) {
            return false;
        }
        boolean moved = oldX != target.posX || oldY != target.posY || oldZ != target.posZ;
        if (moved) {
            target.fallDistance = 0F;
        }
        return moved;
    }
}
