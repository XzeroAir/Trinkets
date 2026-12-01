package xzeroair.trinkets.util.helpers;

import net.minecraft.entity.Entity;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EntitySelectors;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraftforge.common.ForgeHooks;
import xzeroair.trinkets.util.TrinketsConfig;

/** Handles entity interactions beyond vanilla's normal reach. */
public final class ReachHelper {

    // Item fallback posts RightClickItem again. Do not intercept our own dispatch.
    private static final ThreadLocal<EntityPlayer> interacting = new ThreadLocal<>();

    private ReachHelper() {
    }

    public static RayTraceResult getReachTarget(EntityPlayer player) {
        final World world = player.getEntityWorld();
        if (interacting.get() == player || player.isSpectator()) {
            return null;
        }
        if (!(EntityHelper.isClientWorld(world) ? TrinketsConfig.getClientStore().REACH_FIX : EntityHelper.isServerWorld(world) && TrinketsConfig.SERVER.MISC.REACH)) {
            return null;
        }
        final IAttributeInstance reach = player.getEntityAttribute(EntityPlayer.REACH_DISTANCE);
        if (reach == null || reach.getAttributeValue() <= 5.0D) {
            return null;
        }
        final double distance = reach.getAttributeValue() * 0.8D;
        final Vec3d start = player.getPositionEyes(1F);
        final Vec3d end = start.add(player.getLookVec().scale(distance));
        // Ability targeting deliberately excludes decorations; normal clicks must include them.
        final RayTraceResult hit = RayTraceHelper.getRaytraceResult(world, player, start, end, distance, false, true, target -> EntitySelectors.NOT_SPECTATING.apply(target) && target.canBeCollidedWith());
        if (hit == null || hit.typeOfHit != RayTraceResult.Type.ENTITY || hit.entityHit == null || hit.entityHit == player || hit.entityHit.isDead) {
            return null;
        }
        // Do not add a second interaction where vanilla already handles the target.
        final double vanillaReach = player.capabilities.isCreativeMode ? 6.0D : 3.0D;
        return start.squareDistanceTo(hit.hitVec) > vanillaReach * vanillaReach ? hit : null;
    }

    public static EnumActionResult interact(EntityPlayerMP player, RayTraceResult hit) {
        final EntityPlayer previous = interacting.get();
        interacting.set(player);
        try {
            final Entity target = hit.entityHit;
            final Vec3d position = hit.hitVec.subtract(target.posX, target.posY, target.posZ);
            for (final EnumHand hand : EnumHand.values()) {
                EnumActionResult result = ForgeHooks.onInteractEntityAt(player, target, position, hand);
                if (result == null) {
                    result = target.applyPlayerInteraction(player, position, hand);
                }
                if (result != EnumActionResult.PASS) {
                    return result;
                }
                // Includes Forge's general interaction event and held-item fallback.
                result = player.interactOn(target, hand);
                if (result != EnumActionResult.PASS) {
                    return result;
                }
                final ItemStack stack = player.getHeldItem(hand);
                if (!stack.isEmpty()) {
                    result = player.interactionManager.processRightClick(player, player.world, stack, hand);
                    if (result != EnumActionResult.PASS) {
                        return result;
                    }
                }
            }
            return EnumActionResult.PASS;
        } finally {
            if (previous == null) {
                interacting.remove();
            } else {
                interacting.set(previous);
            }
        }
    }
}
