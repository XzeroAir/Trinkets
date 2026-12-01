package xzeroair.trinkets.util.interfaces;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.living.*;
import net.minecraftforge.event.entity.living.PotionEvent.PotionApplicableEvent;
import net.minecraftforge.event.entity.player.PlayerEvent.BreakSpeed;
import net.minecraftforge.event.world.BlockEvent.BreakEvent;
import net.minecraftforge.event.world.BlockEvent.HarvestDropsEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import xzeroair.trinkets.api.ITrinketInterface;

import javax.annotation.Nonnull;

public interface IAccessoryInterface extends ITrinketInterface {


    default void eventClientTick(ItemStack stack, EntityPlayer player) {
    }

    /** Called at the end of a player tick. */
    default void eventPlayerTick(ItemStack stack, EntityPlayer player) {
    }

    /** Called from LivingUpdate for non-player wearers. */
    default void eventLivingUpdateTick(ItemStack stack, EntityLivingBase entity) {
    }

    /** Called when the player joins the world. */
    default void eventPlayerLogin(ItemStack stack, EntityPlayer player) {
    }

    /** Called when the player disconnects. */
    default void eventPlayerLogout(ItemStack stack, EntityPlayer player) {
    }

    default void eventPlayerChangedDimension(ItemStack stack, EntityPlayer player, int fromDimension, int toDimension) {
    }

    /** Called when the wearer jumps. */
    default void eventLivingJump(ItemStack stack, EntityLivingBase entity) {
    }

    /** Called when the wearer lands. */
    default void eventLivingFall(ItemStack stack, EntityLivingBase entity, LivingFallEvent event) {
    }

    // Combat callbacks

    /**
     * Called when an entity chooses an attack target.
     *
     * @param target   the entity being targeted
     * @param attacker the entity choosing the target
     */
    default void eventSetAttackTarget(ItemStack stack, EntityLivingBase target, EntityLivingBase attacker) {
    }

    /**
     * Called for the wearer being attacked at {@link LivingAttackEvent}.
     *
     * @param attacked the damaged entity, from {@link LivingAttackEvent#getEntityLiving()}
     */
    default void eventLivingAttacked(@Nonnull ItemStack stack, @Nonnull EntityLivingBase attacked, @Nonnull LivingAttackEvent event) {
    }

    /**
     * Called for the attacking wearer at {@link LivingAttackEvent}.
     *
     * @param attacker the source's true source, from {@link DamageSource#getTrueSource()}
     */
    default void eventLivingAttacker(@Nonnull ItemStack stack, @Nonnull EntityLivingBase attacker, @Nonnull LivingAttackEvent event) {
    }

    /**
     * Called for the wearer being attacked at {@link LivingHurtEvent}.
     *
     * @param attacked the damaged entity, from {@link LivingHurtEvent#getEntityLiving()}
     */
    default void eventLivingHurtAttacked(@Nonnull ItemStack stack, @Nonnull EntityLivingBase attacked, @Nonnull LivingHurtEvent event) {
    }

    /**
     * Called for the attacking wearer at {@link LivingHurtEvent}.
     *
     * @param attacker the source's true source, from {@link DamageSource#getTrueSource()}
     */
    default void eventLivingHurtAttacker(@Nonnull ItemStack stack, @Nonnull EntityLivingBase attacker, @Nonnull LivingHurtEvent event) {
    }

    /**
     * Called for the wearer being attacked at {@link LivingDamageEvent}.
     *
     * @param attacked the damaged entity, from {@link LivingDamageEvent#getEntityLiving()}
     */
    default void eventLivingDamageAttacked(ItemStack stack, EntityLivingBase attacked, LivingDamageEvent event) {
    }

    /**
     * Called for the attacking wearer at {@link LivingDamageEvent}.
     *
     * @param attacker the source's true source, from {@link DamageSource#getTrueSource()}
     */
    default void eventLivingDamageAttacker(ItemStack stack, EntityLivingBase attacker, LivingDamageEvent event) {
    }

    /** Called when a player kill produces experience drops. */
    default void eventLivingExperienceDrops(ItemStack stack, EntityPlayer player, LivingExperienceDropEvent event) {
    }

    /**
     * Called for the killer when the victim produces drops at {@link LivingDropsEvent}.
     *
     * @param attacker the source's true source, from {@link DamageSource#getTrueSource()}
     */
    default void eventLivingDrops(ItemStack stack, EntityLivingBase attacker, LivingDropsEvent event) {
    }


    /** Called while calculating the player's block-breaking speed. */
    default void eventBreakSpeed(ItemStack stack, EntityPlayer player, BreakSpeed event) {
    }

    /** Called before a player breaks a block. */
    default void eventBlockBreak(ItemStack stack, EntityPlayer player, BreakEvent event) {
    }

    /** Called when a broken block produces drops. */
    default void eventBlockDrops(ItemStack stack, EntityLivingBase player, HarvestDropsEvent event) {
    }

    /** Called when checking whether a potion effect can be applied to the wearer. */
    default void eventPotionApplicable(ItemStack stack, EntityLivingBase entity, PotionApplicableEvent event) {
    }


    default void onEntityArmorTick(World world, EntityLivingBase entity, ItemStack stack) {

    }

    /** Called after the accessory is equipped. */
    default void onAccessoryEquipped(ItemStack stack, EntityLivingBase entity) {
    }

    /** Called after the accessory is unequipped. */
    default void onAccessoryUnequipped(ItemStack stack, EntityLivingBase entity) {
    }

    /** Returns whether the entity may equip this accessory. */
    default boolean canEquipAccessory(ItemStack stack, EntityLivingBase entity) {
        return true;
    }

    /** Returns whether the entity may unequip this accessory. */
    default boolean canUnequipAccessory(ItemStack stack, EntityLivingBase entity) {
        return true;
    }

    /** Returns the baked worn model; defaults to the item's normal mesh and overrides. */
    @SideOnly(Side.CLIENT)
    default IBakedModel getWornModel(ItemStack stack, EntityLivingBase entity) {
        return Minecraft.getMinecraft().getRenderItem().getItemModelWithOverrides(stack, null, null);
    }

    /**
     * Renders the accessory on the Trinkets player layer.
     *
     * @param isSlim true for the slim player model
     */
    default void playerRenderLayer(ItemStack stack, EntityLivingBase player, RenderPlayer renderer, boolean isSlim, float partialTicks, float scale) {
    }

    /** Returns whether this item should be registered. */
    default boolean ItemEnabled() {
        return true;
    }

}
