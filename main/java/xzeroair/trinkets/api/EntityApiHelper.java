package xzeroair.trinkets.api;

import net.minecraft.entity.Entity;
import xzeroair.trinkets.capabilities.Capabilities;

/**
 * Gets the names and registry IDs of an entity's current race and primary element.
 * Use the registry-ID methods when saving a race or element ID for later use.
 * These methods return an empty string if the entity has no race capability or the lookup fails.
 *
 * @see xzeroair.trinkets.capabilities.race.EntityProperties#getCurrentRaceCache()
 */
public class EntityApiHelper {

    /**
     * Gets the name of the entity's current race.
     *
     * @param entity entity to check, or null to return an empty string
     * @return the race's name, or an empty string if the lookup fails
     *
     * @see #getEntityRaceRegistryName(Entity)
     */
    public static String getEntityRace(Entity entity) {
        return Capabilities.getEntityProperties(entity, "", (prop, name) -> prop.getCurrentRaceCache()
                .getRace()
                .getName());
    }

    /**
     * Gets the registry ID of the entity's current race, including its namespace.
     *
     * @param entity entity to check, or null to return an empty string
     * @return the race registry ID, or an empty string if the lookup fails
     */
    public static String getEntityRaceRegistryName(Entity entity) {
        return Capabilities.getEntityProperties(entity, "", (prop, name) -> prop.getCurrentRaceCache()
                .getRace()
                .getRegistryName()
                .toString());
    }

    /**
     * Gets the name of the primary element associated with the entity's current race.
     *
     * @param entity entity to check, or null to return an empty string
     * @return the primary element's name, or an empty string if the lookup fails
     *
     * @see #getEntityPrimaryElementRegistryName(Entity)
     */
    public static String getEntityPrimaryElement(Entity entity) {
        return Capabilities.getEntityProperties(entity, "", (prop, name) -> prop.getCurrentRaceCache()
                .getPrimaryElement()
                .getName());
    }

    /**
     * Gets the registry ID of the current race's primary element, including its namespace.
     *
     * @param entity entity to check, or null to return an empty string
     * @return the primary element registry ID, or an empty string if the lookup fails
     */
    public static String getEntityPrimaryElementRegistryName(Entity entity) {
        return Capabilities.getEntityProperties(entity, "", (prop, name) -> prop.getCurrentRaceCache()
                .getPrimaryElement()
                .getRegistryName()
                .toString());
    }

}
