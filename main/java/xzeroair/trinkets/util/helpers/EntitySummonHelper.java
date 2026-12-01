package xzeroair.trinkets.util.helpers;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import xzeroair.trinkets.entity.EntitySummonWrapper;

public class EntitySummonHelper {

    public static void ownerUnavailable(EntityPlayer player) {
        for (Entity entity : player.getEntityWorld().loadedEntityList) {
            if (entity instanceof EntitySummonWrapper) {
                final EntitySummonWrapper wrapper = (EntitySummonWrapper) entity;
                if (!wrapper.isTemporarySummon() && wrapper.isSummonedBy(player)) {
                    wrapper.ownerUnavailable(player);
                }
            }
        }
    }

    public static void ownerChangingDimension(EntityPlayer player) {
        for (Entity entity : player.getEntityWorld().loadedEntityList) {
            if (entity instanceof EntitySummonWrapper) {
                final EntitySummonWrapper wrapper = (EntitySummonWrapper) entity;
                if (!wrapper.isTemporarySummon() && wrapper.isSummonedBy(player)) {
                    wrapper.ownerChangingDimension(player);
                }
            }
        }
    }

    public static void onDeath(EntityLivingBase entity) {
        if (!EntityHelper.isServerWorld(entity)) {
            return;
        }
        if (entity instanceof EntityPlayer) {
            ownerUnavailable((EntityPlayer) entity);
        } else if (entity instanceof EntitySummonWrapper) {
            ((EntitySummonWrapper) entity).died();
        }
    }
}
