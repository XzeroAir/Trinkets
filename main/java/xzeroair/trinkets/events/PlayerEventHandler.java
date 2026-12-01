package xzeroair.trinkets.events;

import net.minecraft.advancements.Advancement;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayer.SleepResult;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.EntityTravelToDimensionEvent;
import net.minecraftforge.event.entity.living.LivingEvent.LivingUpdateEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerPickupXpEvent;
import net.minecraftforge.event.entity.player.PlayerSleepInBedEvent;
import net.minecraftforge.event.entity.player.PlayerWakeUpEvent;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent.PlayerChangedDimensionEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent.PlayerLoggedInEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent.PlayerLoggedOutEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent.PlayerRespawnEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent.Phase;
import xzeroair.trinkets.Trinkets;
import xzeroair.trinkets.api.TrinketHelper;
import xzeroair.trinkets.attributes.MagicAttributes;
import xzeroair.trinkets.capabilities.Capabilities;
import xzeroair.trinkets.capabilities.Vip.VipStatus;
import xzeroair.trinkets.capabilities.magic.MagicStats;
import xzeroair.trinkets.capabilities.race.EntityProperties;
import xzeroair.trinkets.network.NetworkHandler;
import xzeroair.trinkets.network.configsync.PacketConfigSync;
import xzeroair.trinkets.traits.AbilityHandler.AbilityHolder;
import xzeroair.trinkets.traits.abilities.AbilitySummonSlime;
import xzeroair.trinkets.traits.abilities.interfaces.IAbilityInterface;
import xzeroair.trinkets.traits.abilities.interfaces.IPickupExpAbility;
import xzeroair.trinkets.traits.abilities.interfaces.ISleepAbility;
import xzeroair.trinkets.util.TrinketsConfig;
import xzeroair.trinkets.util.compat.wizardry.WizardryWandRechargeCompat;
import xzeroair.trinkets.util.helpers.*;

import javax.annotation.Nonnull;
import java.util.Map;
import java.util.Map.Entry;

public class PlayerEventHandler extends EventBaseHandler {

    private static final String PATCHOULI = "patchouli";
    private static final ResourceLocation REFINED_RADIANCE = new ResourceLocation("xat", "refined_radiance");
    private static final ResourceLocation PATCHOULI_GUIDE = new ResourceLocation("xat", "patchouli_guide");
    private static final String GUIDE_AVAILABLE = "guide_available";

    public static final PlayerEventHandler instance = new PlayerEventHandler();

    // Runs on the logical server after the player joins the world.
    protected void loginCapabilities(@Nonnull PlayerLoggedInEvent event) {
        final EntityPlayer player = event.player;
        HealthDebug.log(player, "login-before-capabilities");
        if ((player instanceof EntityPlayerMP)) {
            final EntityPlayerMP playerMP = (EntityPlayerMP) event.player;
            DebugHelper.info(() -> "[Sync/ConfigSend] preparing config for " + playerMP.getName());
            final NBTTagCompound config = TrinketsConfig.writeConfigMap();
            if (!config.isEmpty()) {
                NetworkHandler.sendTo(new PacketConfigSync(config), playerMP);
            }
            if (TrinketsConfig.SERVER.MISC.VIPS) {
                Capabilities.getVipStatus(player, VipStatus::onLogin);
            }
            Capabilities.getEntityProperties(playerMP, EntityProperties::onLogin);
            Capabilities.getMagicStats(playerMP, MagicStats::onLogin);

        }
        HealthDebug.log(player, "login-after-capabilities");
    }

    protected void logoutCapabilities(@Nonnull PlayerLoggedOutEvent event) {
        final EntityPlayer player = event.player;
        HealthDebug.log(player, "logout-before-capabilities");
        if ((player instanceof EntityPlayerMP)) {
            final EntityPlayerMP playerMP = (EntityPlayerMP) event.player;
            if (TrinketsConfig.SERVER.MISC.VIPS) {
                Capabilities.getVipStatus(playerMP, VipStatus::onLogoff);
            }
            Capabilities.getEntityProperties(playerMP, EntityProperties::onLogoff);
            Capabilities.getMagicStats(playerMP, MagicStats::onLogoff);

        }
        HealthDebug.log(player, "logout-after-capabilities");
    }

    /** Sends the server's capability state to the joining player. */
    protected void joinCapabilities(@Nonnull EntityJoinWorldEvent event) {
        final Entity entity = event.getEntity();
        if (entity instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer) entity;
            HealthDebug.log(player, event.getWorld(), "join-before-capabilities", null, "");
            if (TrinketsConfig.SERVER.MISC.VIPS) {
                Capabilities.getVipStatus(player, VipStatus::onJoinWorld);
            }
            Capabilities.getEntityProperties(player, EntityProperties::onJoinWorld);
            Capabilities.getMagicStats(player, MagicStats::onJoinWorld);
            HealthDebug.log(player, event.getWorld(), "join-after-capabilities", null, "");

        }
    }

    protected void changeDimensionCapabilities(PlayerChangedDimensionEvent event) {
        final EntityPlayer player = event.player;
        if (TrinketsConfig.SERVER.MISC.VIPS) {
            Capabilities.getVipStatus(player, (vip) -> vip.onChangedDimension(event.fromDim, event.toDim));
        }
        Capabilities.getEntityProperties(player, (prop) -> prop.onChangedDimension(event.fromDim, event.toDim));
        Capabilities.getMagicStats(player, (magic) -> magic.onChangedDimension(event.fromDim, event.toDim));

    }

    protected void syncCapabilities(PlayerEvent.StartTracking event) {
        final EntityPlayer player = event.getEntityPlayer();
        final Entity entity = event.getTarget();
        Capabilities.getEntityProperties(entity, cap -> {
            cap.sendInformationToPlayer(player);
        });
        if (TrinketsConfig.SERVER.MISC.VIPS) {
            Capabilities.getVipStatus(entity, cap -> cap.sendInformationToPlayer(player));
        }
    }

    protected void copyCapabilities(PlayerEvent.Clone event) {
        final EntityPlayer oldPlayer = event.getOriginal();
        final EntityPlayer newPlayer = event.getEntityPlayer();
        final boolean wasDeath = event.isWasDeath();
        final boolean keepInv = event.getOriginal().getEntityWorld().getGameRules().getBoolean("keepInventory");
        try {
            Capabilities.getVipStatus(oldPlayer, oldVIP -> {
                Capabilities.getVipStatus(newPlayer, newVIP -> {
                    newVIP.copyFrom(oldVIP, wasDeath, keepInv);
                });
            });
        } catch (final Exception e) {
            e.printStackTrace();
        }
        try {
            Capabilities.getEntityProperties(oldPlayer, oldProp -> {
                Capabilities.getEntityProperties(newPlayer, newProp -> {
                    newProp.copyFrom(oldProp, wasDeath, keepInv);
                });
            });
        } catch (final Exception e) {
            e.printStackTrace();
        }
        try {
            Capabilities.getMagicStats(oldPlayer, oldMagic -> {
                Capabilities.getMagicStats(newPlayer, newMagic -> {
                    newMagic.copyFrom(oldMagic, wasDeath, keepInv);
                });
            });
        } catch (final Exception e) {
            e.printStackTrace();
        }
    }

    @SubscribeEvent
    public void onPlayerRespawn(PlayerRespawnEvent event) {
        final EntityPlayer player = event.player;
        final boolean server = EntityHelper.isServerWorld(player);
        if (server && player.isEntityAlive()) {
            Capabilities.getMagicStats(player, MagicStats::sendInformationToPlayer);
            TrinketHelper.applyToAccessories(player, stack -> {
                Capabilities.getTrinketProperties(stack, prop -> {
                    prop.turnOff();
                    prop.sendInformationToPlayer(player);
                });
            });
        }
    }

    @SubscribeEvent
    public void onPlayerSleep(PlayerSleepInBedEvent event) {
        final EntityLivingBase entity = event.getEntityLiving();
        Capabilities.getEntityProperties(entity, prop -> {
            Map<String, AbilityHolder> activeAbilities = prop.getAbilityHandler().getActiveAbilities();
            for (Entry<String, AbilityHolder> abilityEntry : activeAbilities.entrySet()) {
                String abilityKey = abilityEntry.getKey();
                AbilityHolder abilityHolder = abilityEntry.getValue();
                try {
                    IAbilityInterface ability = abilityHolder.getAbility();
                    if ((ability instanceof ISleepAbility)) {
                        SleepResult currentResult = event.getResultStatus();
                        SleepResult abilityResult = ((ISleepAbility) ability).onStartSleeping(entity, event.getPos(), currentResult);
                        if (abilityResult != null && abilityResult != currentResult) {
                            event.setResult(abilityResult);
                        }
                    }
                } catch (Exception e) {
                    Trinkets.LOGGER.error("Trinkets had an Error with Ability:" + abilityKey);
                    e.printStackTrace();
                }
            }
        });
    }

    @SubscribeEvent
    public void onPlayerWakeUp(PlayerWakeUpEvent event) {
        final EntityLivingBase entity = event.getEntityLiving();
        Capabilities.getEntityProperties(entity, prop -> {
            Map<String, AbilityHolder> activeAbilities = prop.getAbilityHandler().getActiveAbilities();
            for (Entry<String, AbilityHolder> abilityEntry : activeAbilities.entrySet()) {
                String abilityKey = abilityEntry.getKey();
                AbilityHolder abilityHolder = abilityEntry.getValue();
                try {
                    IAbilityInterface ability = abilityHolder.getAbility();
                    if ((ability instanceof ISleepAbility)) {
                        ((ISleepAbility) ability).onWakeUp(entity, event.wakeImmediately(), event.updateWorld(), event.shouldSetSpawn());
                    }
                } catch (Exception e) {
                    Trinkets.LOGGER.error("Trinkets had an Error with Ability:" + abilityKey);
                    e.printStackTrace();
                }
            }
        });
    }

    @SubscribeEvent
    public void onExperiencePickup(PlayerPickupXpEvent event) {
        final EntityPlayer player = event.getEntityPlayer();
        Capabilities.getEntityProperties(player, prop -> {
            Map<String, AbilityHolder> abilities = prop.getAbilityHandler().getActiveAbilities();
            for (Entry<String, AbilityHolder> entry : abilities.entrySet()) {
                String key = entry.getKey();
                AbilityHolder value = entry.getValue();
                try {
                    IAbilityInterface ability = value.getAbility();
                    if ((ability instanceof IPickupExpAbility)) {
                        ((IPickupExpAbility) ability).onPickup(player, event.getOrb());
                    }
                } catch (Exception e) {
                    Trinkets.LOGGER.error("Trinkets had an Error with Ability:" + key);
                    e.printStackTrace();
                }
            }
        });
    }

    protected void updatePlayer(TickEvent.PlayerTickEvent event) {
        final EntityPlayer entity = event.player;
        if (!entity.isEntityAlive() || (EntityHelper.getWorld(entity) == null)) {
            return;
        }
        if ((event.phase == Phase.START)) {
            try {
                Capabilities.getEntityProperties(entity, EntityProperties::onUpdatePre);
            } catch (final Exception e) {
                Trinkets.LOGGER.fatal("Crash on Entity Capability Pre Update");
                e.printStackTrace();
            }
        } else {
            if (TrinketsConfig.SERVER.MISC.VIPS) {
                try {
                    Capabilities.getVipStatus(entity, VipStatus::onUpdate);
                } catch (final Exception e) {
                    Trinkets.LOGGER.fatal("Crash on VIP Capability Update");
                    e.printStackTrace();
                }
            }
            this.raceHandlerTick(entity);
            this.magicHandlerTick(entity);
        }
    }

    private void raceHandlerTick(EntityLivingBase entity) {
        try {

            Capabilities.getEntityProperties(entity, EntityProperties::onUpdate);

        } catch (final Exception e) {
            e.printStackTrace();
        }
    }

    private void magicHandlerTick(EntityLivingBase entity) {
        try {

            Capabilities.getMagicStats(entity, MagicStats::onUpdate);

        } catch (final Exception e) {
            e.printStackTrace();
        }
    }

    @SubscribeEvent
    public void onLivingUpdate(LivingUpdateEvent event) {
        final EntityLivingBase entity = event.getEntityLiving();
        if (!(entity instanceof EntityPlayer)) {
            TrinketHelper.forEachAccessory(entity, (stack, item) -> item.eventLivingUpdateTick(stack, entity));
        }
    }

    private void grantGuideAdvancement(EntityPlayerMP player) {
        if (!Loader.isModLoaded(PATCHOULI)) {
            return;
        }

        Advancement refinedRadiance = player.getServer().getAdvancementManager().getAdvancement(REFINED_RADIANCE);
        Advancement patchouliGuide = player.getServer().getAdvancementManager().getAdvancement(PATCHOULI_GUIDE);
        if (refinedRadiance == null || patchouliGuide == null || !player.getAdvancements()
                .getProgress(refinedRadiance)
                .isDone()) {
            return;
        }

        if (!player.getAdvancements().getProgress(patchouliGuide).isDone()) {
            player.getAdvancements().grantCriterion(patchouliGuide, GUIDE_AVAILABLE);
        }
    }

    @SubscribeEvent
    public void onPlayerLogin(PlayerLoggedInEvent event) {
        this.loginCapabilities(event);
        if (event.player instanceof EntityPlayerMP) {
            this.grantGuideAdvancement((EntityPlayerMP) event.player);
        }
        TrinketContainerHelper.onPlayerLogin(event);
    }

    @SubscribeEvent
    public void onPlayerLogout(PlayerLoggedOutEvent event) {
        this.logoutCapabilities(event);
        if (EntityHelper.isServerWorld(event.player)) {
            EntitySummonHelper.ownerUnavailable(event.player);
        }
        TrinketContainerHelper.onPlayerLogout(event);
    }

    @SubscribeEvent
    public void onEntityJoin(EntityJoinWorldEvent event) {
        if (EntityHelper.isServerWorld(event.getWorld()) && event.getEntity() instanceof EntityLivingBase) {
            EntityLivingBase entity = (EntityLivingBase) event.getEntity();
            // Set shared bases after vanilla restores attribute NBT, before capability join callbacks.
            IAttributeInstance maxMana = entity.getEntityAttribute(MagicAttributes.MAX_MANA);
            if (maxMana != null) {
                maxMana.setBaseValue(TrinketsConfig.SERVER.MAGIC.default_max_mana);
            }
            IAttributeInstance affinity = entity.getEntityAttribute(MagicAttributes.affinity);
            if (affinity != null) {
                affinity.setBaseValue(TrinketsConfig.SERVER.MAGIC.default_affinity);
            }
        }
        this.joinCapabilities(event);
        TrinketContainerHelper.onEntityJoin(event);
    }

    @SubscribeEvent
    public void onStartTracking(PlayerEvent.StartTracking event) {
        this.syncCapabilities(event);
        TrinketContainerHelper.onStartTracking(event);
    }

    @SubscribeEvent
    public void onPlayerClone(PlayerEvent.Clone event) {
        this.copyCapabilities(event);
        TrinketContainerHelper.onPlayerClone(event);
    }

    @SubscribeEvent
    public void onPlayerChangedDimension(PlayerChangedDimensionEvent event) {
        this.changeDimensionCapabilities(event);
        if (EntityHelper.isServerWorld(event.player)) {
            AbilitySummonSlime.restoreDimensionFollowingSummons(event.player);
        }
        TrinketContainerHelper.onPlayerChangedDimension(event);
    }

    @SubscribeEvent
    public void onPlayerTravel(EntityTravelToDimensionEvent event) {
        if (EntityHelper.isServerWorld(event.getEntity()) && event.getEntity() instanceof EntityPlayer) {
            EntitySummonHelper.ownerChangingDimension((EntityPlayer) event.getEntity());
        }
    }

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        this.updatePlayer(event);
        final EntityPlayer player = event.player;
        if (player.isEntityAlive() && event.phase == Phase.END) {
            TrinketHelper.forEachAccessory(player, (stack, item) -> item.eventPlayerTick(stack, player));
        }
        if (event.phase == Phase.END) {
            WizardryWandRechargeCompat.onPlayerTick(event);
            if (EntityHelper.isServerWorld(player) && player.ticksExisted % 20 == 0 && player instanceof EntityPlayerMP) {
                this.grantGuideAdvancement((EntityPlayerMP) player);
            }
        }
    }
}
