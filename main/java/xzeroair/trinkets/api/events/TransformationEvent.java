package xzeroair.trinkets.api.events;

import net.minecraft.entity.EntityLivingBase;
import net.minecraftforge.fml.common.eventhandler.Cancelable;
import net.minecraftforge.fml.common.eventhandler.Event;
import xzeroair.trinkets.capabilities.race.EntityProperties;
import xzeroair.trinkets.capabilities.race.RaceCache;

/**
 * Events fired on the Forge event bus when {@link EntityProperties#updateRace()} checks
 * or changes an entity's race on the server.
 * {@link RaceUpdateEvent} allows listeners to cancel the change before the current race ends.
 * If the race changes, {@link EndTransformation} fires before the old race is cleaned up and
 * {@link StartTransformation} fires after the new race is initialized.
 * <p>
 * To request a race, use the original, imbued or potion race setters on {@link EntityProperties}.
 * Requests made by listeners are checked on the next race update. They do not change which race
 * is being applied by this update. Do not call updateRace from inside a listener.
 */
public abstract class TransformationEvent extends Event {

    protected EntityLivingBase entity;
    protected EntityProperties properties;
    protected RaceCache previousRace;
    protected RaceCache newRace;

    /**
     * Creates an event without firing it or changing the entity's race.
     *
     * @param entity       entity whose race is being checked
     * @param properties   that entity's race capability
     * @param previousRace race the entity is changing from
     * @param newRace      race requested for the entity
     */
    public TransformationEvent(EntityLivingBase entity, EntityProperties properties, RaceCache previousRace, RaceCache newRace) {
        this.entity = entity;
        this.properties = properties;
        this.previousRace = previousRace;
        this.newRace = newRace;
    }

    /** @return the entity's race capability, not a copy */
    public EntityProperties getEntityProperties() {
        return this.properties;
    }

    /** @return the entity whose race is being checked */
    public EntityLivingBase getEntityLiving() {
        return this.entity;
    }

    /**
     * Gets the race the entity is changing from, even after the new race has been applied.
     * This returns the cache itself, not a copy. Listeners should not modify it.
     *
     * @return the race cache that was current at the start of this update
     */
    public RaceCache getPreviousRaceCache() {
        return this.previousRace;
    }

    /**
     * Gets the race requested for this update.
     * This returns the selected cache itself. Do not modify it to request a different race.
     *
     * @return the requested race cache, which can match the current race in RaceUpdateEvent
     */
    public RaceCache getNewRaceCache() {
        return this.newRace;
    }

    /**
     * Fired after Trinkets checks which race should apply, including when the race has not changed.
     * Cancel this event to keep the current race. Trinkets will not clean up the old race,
     * initialize a new race or fire End/Start events for this update.
     * The request can be checked again on the next update, so listeners must keep canceling
     * if they want to continue blocking it.
     * <p>
     * Canceling does not restore an expired transformation potion or undo changes made by listeners.
     * If the requested race already matches the current race, End/Start events are not fired
     * even when this event is allowed.
     */
    @Cancelable
    public static class RaceUpdateEvent extends TransformationEvent {

        public RaceUpdateEvent(EntityLivingBase entity, EntityProperties properties, RaceCache previousRace, RaceCache newRace) {
            super(entity, properties, previousRace, newRace);
        }
    }

    /**
     * Fired after the new race is set and its handler is initialized. This event cannot be canceled.
     * Size and attribute changes may still be in progress, so it does not mean the gradual
     * transformation has finished. Trinkets schedules a data sync after listeners return.
     */
    public static class StartTransformation extends TransformationEvent {

        public StartTransformation(EntityLivingBase entity, EntityProperties properties, RaceCache previousRace, RaceCache newRace) {
            super(entity, properties, previousRace, newRace);
        }
    }

    /**
     * Fired just before cleanup of the current race begins. This event cannot be canceled.
     * The entity still has its old race cache and handler. Use this event to remove effects
     * your mod added for the old race.
     */
    public static class EndTransformation extends TransformationEvent {

        public EndTransformation(EntityLivingBase entity, EntityProperties properties, RaceCache previousRace, RaceCache newRace) {
            super(entity, properties, previousRace, newRace);
        }
    }
}
