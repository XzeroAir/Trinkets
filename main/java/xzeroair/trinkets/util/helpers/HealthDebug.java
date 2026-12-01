package xzeroair.trinkets.util.helpers;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.world.World;
import xzeroair.trinkets.capabilities.Capabilities;
import xzeroair.trinkets.capabilities.race.EntityProperties;

import java.util.*;

/** Logs player health and attribute values for diagnostics. */
public final class HealthDebug {

    // Weak keys do not retain disconnected players. Values contain strings only.
    private static final Map<EntityLivingBase, Map<String, String>> observations = new WeakHashMap<>();

    private HealthDebug() {
    }

    /** Resolves the world only when INFO diagnostics are enabled. */
    public static void log(EntityLivingBase entity, String stage) {
        try {
            if (entity instanceof EntityPlayer && DebugHelper.isEnabled(DebugHelper.Mode.INFO)) {
                log(entity, EntityHelper.getWorld(entity), stage, null, "");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /** Reuses the caller's world instead of looking it up again for diagnostics. */
    public static void log(EntityLivingBase entity, World world, String stage, UUID modifier, String details) {
        try {
            if (!(entity instanceof EntityPlayer) || !DebugHelper.isEnabled(DebugHelper.Mode.INFO)) {
                return;
            }
            IAttributeInstance attribute = entity.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH);
            List<String> modifiers = new ArrayList<>();
            if (attribute != null) {
                for (AttributeModifier entry : attribute.getModifiers()) {
                    modifiers.add("{uuid=" + entry.getID() + ", name=" + entry.getName()
                            + ", amount=" + entry.getAmount() + ", operation=" + entry.getOperation()
                            + ", saved=" + entry.isSaved() + "}");
                }
            }
            Collections.sort(modifiers);
            EntityProperties properties = Capabilities.getEntityProperties(entity);
            String state = " player=" + entity.getName() + " uuid=" + entity.getUniqueID()
                    + " entity=" + entity.getEntityId() + " type=" + entity.getClass().getSimpleName()
                    + " side=" + (world == null ? "missing" : world.isRemote ? "client" : "server")
                    + " dimension=" + entity.dimension
                    + " race=" + (properties == null ? "unavailable" : properties.getCurrentRace().getRegistryName())
                    + " previousRace=" + (properties == null ? "unavailable" : properties.getPreviousRace()
                    .getRegistryName())
                    + " health=" + entity.getHealth() + " maxHealth=" + entity.getMaxHealth()
                    + " absorption=" + entity.getAbsorptionAmount() + " dead=" + entity.isDead
                    + " connected=" + (entity instanceof EntityPlayerMP ? ((EntityPlayerMP) entity).connection != null : "n/a")
                    + " base=" + (attribute == null ? "missing" : attribute.getBaseValue())
                    + " value=" + (attribute == null ? "missing" : attribute.getAttributeValue())
                    + " modifier=" + modifier + " " + details + " modifiers=" + modifiers;
            String key = stage + ":" + modifier;
            synchronized (observations) {
                Map<String, String> previous = observations.computeIfAbsent(entity, ignored -> new HashMap<>());
                if (state.equals(previous.put(key, state))) {
                    return;
                }
            }
            DebugHelper.info("[Health/" + stage + "]" + state + " tick=" + entity.ticksExisted
                    + " entityObject=" + System.identityHashCode(entity));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
