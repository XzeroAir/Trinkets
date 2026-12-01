package xzeroair.trinkets.traits.abilities.interfaces;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import xzeroair.trinkets.api.TrinketHelper.SlotInformation;
import xzeroair.trinkets.traits.AbilityHandler.AbilityHolder;
import xzeroair.trinkets.traits.elements.Element;

import javax.annotation.Nullable;
import java.util.List;

public interface IAbilityInterface {

    boolean isAbilityEnabled();

    IAbilityInterface setAbilityEnabled(boolean enabled);

    boolean isFirstUpdate();

    IAbilityInterface setFirstUpdate(boolean firstUpdate);

    ResourceLocation getRegistryName();

    String getDisplayName();

    String getTranslationKey();

    String getUUID();

    @SideOnly(Side.CLIENT)
    void getDescription(List<String> tooltips, int rendModifier, int rendID);

    /** Called when the ability is added to an entity. */
    default void onAbilityAdded(EntityLivingBase entity) {

    }

    /** Called when the ability is removed from an entity. */
    default void onAbilityRemoved(EntityLivingBase entity) {

    }

    IAbilityInterface setRequiredElement(Element requiredElement);

    @Nullable
    Element getRequiredElement();

    default boolean shouldRemove() {
        return false;
    }

    boolean hasChanged();

    IAbilityInterface setChanged(boolean bool);

    default IAbilityInterface scheduleRemoval() {
        return this;
    }

    default AbilityHolder getAbilityHolder() {
        return null;
    }

    default IAbilityInterface cacheAbilityHolder(AbilityHolder holder) {
        return this;
    }

    // Called on the incoming ability when an eligible provider competes for an occupied key.
    // Returning true permits replacement; the default preserves the handler's ownership rules.
    default boolean shouldReplaceAbility(String source, SlotInformation info, AbilityHolder current) {
        return !current.sameAbilityOrigin(source, info, this);
    }

    default void loadStorage(NBTTagCompound compound) {
    }

    default NBTTagCompound saveStorage(NBTTagCompound compound) {
        return compound;
    }

    /** Returns temporary ability data to send when the ability changes. */
    @Nullable
    NBTTagCompound sendAbilityData();

    /** Loads temporary ability data received from a sync packet. */
    default void loadDataCache(NBTTagCompound tag) {

    }

}
