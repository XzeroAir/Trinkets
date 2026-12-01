package xzeroair.trinkets.util.helpers;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import xzeroair.trinkets.attributes.UpdatingAttribute;

import javax.annotation.Nonnull;
import java.util.Collection;
import java.util.UUID;

public class AttributeHelper {

    public static void removeAttributes(@Nonnull EntityLivingBase entity, UUID uuid) {
        if (EntityHelper.isServerWorld(entity)) {
            removeAttributesByUUID(entity, uuid);
        }
    }

    public static void removeAttributesByUUID(@Nonnull EntityLivingBase entity, UUID uuid) {
        if (EntityHelper.isServerWorld(entity)) {
            final Collection<IAttributeInstance> attributes = entity.getAttributeMap().getAllAttributes();
            for (final IAttributeInstance attribute : attributes) {
                if (attribute.getModifier(uuid) != null) {
                    UpdatingAttribute.removeModifier(entity, attribute, uuid);
                }
            }
        }
    }

    public static void removeAttributesByUUID(@Nonnull EntityLivingBase entity, UUID... uuids) {
        if (EntityHelper.isServerWorld(entity)) {
            final Collection<IAttributeInstance> attributes = entity.getAttributeMap().getAllAttributes();
            for (final IAttributeInstance attribute : attributes) {
                for (UUID uuid : uuids) {
                    if (attribute.getModifier(uuid) != null) {
                        UpdatingAttribute.removeModifier(entity, attribute, uuid);
                    }
                }
            }
        }
    }
}
