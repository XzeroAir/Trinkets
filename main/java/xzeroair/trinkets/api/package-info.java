/**
 * Helpers for reading an entity's race and elements, managing mana and finding equipped items.
 *
 * <ul>
 *   <li>{@link xzeroair.trinkets.api.EntityApiHelper} gets current race and element names and registry IDs.</li>
 *   <li>{@link xzeroair.trinkets.api.MagicHelper} restores and spends an entity's mana.</li>
 *   <li>{@link xzeroair.trinkets.api.TrinketHelper} finds items and their slots in containers and equipment.</li>
 *   <li>{@link xzeroair.trinkets.api.ITrinketInterface} reports where an accessory stack is stored.</li>
 * </ul>
 *
 * <p>Use registry IDs, including their namespaces, when saving a race, element or item ID.
 * Returned capabilities, handlers and stacks are not copies unless the method says otherwise.
 * Changes to these objects affect the original data. Make inventory and mana changes on the server
 * thread. These helpers do not move work between the server and client.
 *
 * <p>Use {@link xzeroair.trinkets.api.events.TransformationEvent} to listen for race changes.
 */
package xzeroair.trinkets.api;
