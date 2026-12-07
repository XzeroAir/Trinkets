package xzeroair.trinkets.traits;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.util.NonNullList;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.util.Constants;
import xzeroair.trinkets.Trinkets;
import xzeroair.trinkets.api.TrinketHelper.SlotInformation;
import xzeroair.trinkets.api.TrinketHelper.SlotInformation.ItemHandlerType;
import xzeroair.trinkets.attributes.ElementalAttributes;
import xzeroair.trinkets.capabilities.Capabilities;
import xzeroair.trinkets.capabilities.race.EntityProperties;
import xzeroair.trinkets.capabilities.race.RaceCache;
import xzeroair.trinkets.network.AbilityCacheSyncPacket;
import xzeroair.trinkets.network.NetworkHandler;
import xzeroair.trinkets.traits.abilities.interfaces.*;
import xzeroair.trinkets.util.Reference;
import xzeroair.trinkets.util.helpers.DebugHelper;
import xzeroair.trinkets.util.helpers.EntityHelper;
import xzeroair.trinkets.util.helpers.NBTHelper;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.TreeMap;
import java.util.function.Consumer;

public class AbilityHandler {

    public static final String capKey = Reference.MODID + ":abilities";
    private static final String DISABLED_SOURCES = "DisabledSources";
    private static final String SYNC_ABILITIES = "AbilitySync";
    private final EntityProperties parentProperties;
    protected Map<String, AbilityHolder> active = new TreeMap<>();
    private final Map<String, NBTTagCompound> pendingSync = new HashMap<>();
    protected boolean hasChanged = false;

    public AbilityHandler(EntityProperties properties) {
        this.parentProperties = properties;
    }

    public EntityProperties getParentProperties() {
        return this.parentProperties;
    }

    public EntityLivingBase getOwner() {
        return this.parentProperties.getEntity();
    }

    public Map<String, AbilityHolder> getActiveAbilities() {
        return this.active;
    }

    private void lifeCycleAbility(Consumer<ILifecycleAbility> consumer) {
        for (AbilityHolder holder : this.active.values()) {
            if (holder.getAbility() instanceof ILifecycleAbility) {
                consumer.accept((ILifecycleAbility) holder.getAbility());
            }
        }
    }

    public void onJoinWorld(EntityLivingBase entity) {
        this.lifeCycleAbility(ability -> ability.onJoinWorld(entity));
    }

    public void onLogin(EntityLivingBase entity) {
        this.lifeCycleAbility(ability -> ability.onLogin(entity));
    }

    public void onLogout(EntityLivingBase entity) {
        this.lifeCycleAbility(ability -> ability.onLogout(entity));
    }

    public void onChangedDimension(EntityLivingBase entity, int fromDimension, int toDimension) {
        this.lifeCycleAbility(ability -> ability.onChangedDimension(entity, fromDimension, toDimension));
    }

    public void registerAbilities(EntityLivingBase entity, String source, @Nonnull List<? extends IAbilityInterface> abilities) {
        for (IAbilityInterface ability : abilities) {
            this.registerAbility(entity, source, new SlotInformation(ItemHandlerType.OTHER), ability);
        }
    }

    public void registerAbilities(EntityLivingBase entity, String source, SlotInformation info, @Nonnull List<? extends IAbilityInterface> abilities) {
        for (IAbilityInterface ability : abilities) {
            this.registerAbility(entity, source, info, ability);
        }
    }

    // Registers a race ability, replacing any lower-priority source already owning the same ability key.
    public IAbilityInterface registerRaceAbility(EntityLivingBase entity, String source, IAbilityInterface ability) {
        return this.replaceAbility(entity, source, new SlotInformation(ItemHandlerType.RACE), ability);
    }

    /**
     * Adds the ability if its source can replace the current provider.
     * Returns the incoming ability if rejected, the displaced ability if replaced,
     * or null if the key was previously unused.
     */
    public IAbilityInterface replaceAbility(@Nonnull EntityLivingBase entity, String source, SlotInformation info, @Nonnull IAbilityInterface ability) {
        final String key = ability.getRegistryName().toString();
        if (EntityHelper.isServerWorld(entity)) {
            if (!ability.isAbilityEnabled()) {
                if (!this.hasKillOrder(source, key)) {
                    this.addKillOrder(source, key);
                    this.sendKillOrder(entity, source, key);
                }
                return ability;
            } else {
                if (this.hasKillOrder(source, key)) {
                    this.removeKillOrder(source, key);
                }
            }
        } else {
            if (this.hasKillOrder(source, key)) {
                return ability;
            }
        }
        if (ability.shouldRemove()) {
            return ability;
        }
        if (info == null) {
            info = new SlotInformation(ItemHandlerType.OTHER);
        }
        AbilityHolder value = this.active.get(key);
        if (value == null) {
            AbilityHolder holder = new AbilityHolder(this, source, info, ability);
            holder.getAbility().setFirstUpdate(true);
            this.active.put(key, holder);
            DebugHelper.info(() -> "[Ability/Owner] side=" + (EntityHelper.isClientWorld(entity) ? "client" : EntityHelper.isServerWorld(entity) ? "server" : "missing")
                    + " entity=" + entity.getEntityId() + " dimension=" + entity.dimension + " tick=" + entity.ticksExisted
                    + " action=added key=" + key + " source=" + holder.getSourceID()
                    + " handler=" + holder.getInfo().getHandler() + " slot=" + holder.getInfo().getSlot());
            this.applyPendingSync(holder);
            if (EntityHelper.isServerWorld(entity) && info.getHandlerType() != ItemHandlerType.RACE) {
                holder.getAbility().setChanged(true);
            }
            return null;
        } else {
            if (ability.shouldReplaceAbility(source, info, value)) {
                this.removeAbility(entity, value);
                AbilityHolder holder = new AbilityHolder(this, source, info, ability);
                holder.getAbility().setFirstUpdate(true);
                this.active.put(key, holder);
                DebugHelper.info(() -> "[Ability/Owner] side=" + (EntityHelper.isClientWorld(entity) ? "client" : EntityHelper.isServerWorld(entity) ? "server" : "missing")
                        + " entity=" + entity.getEntityId() + " dimension=" + entity.dimension + " tick=" + entity.ticksExisted
                        + " action=replaced key=" + key + " source=" + holder.getSourceID()
                        + " handler=" + holder.getInfo().getHandler() + " slot=" + holder.getInfo().getSlot()
                        + " previousSource=" + value.getSourceID() + " previousHandler=" + value.getInfo().getHandler()
                        + " previousSlot=" + value.getInfo().getSlot());
                this.applyPendingSync(holder);
                if (EntityHelper.isServerWorld(entity) && info.getHandlerType() != ItemHandlerType.RACE) {
                    holder.getAbility().setChanged(true);
                }
                return value.getAbility();
            }
        }
        return ability;
    }

    @Nullable
    public IAbilityInterface registerAbility(EntityLivingBase entity, String source, IAbilityInterface ability) {
        return this.registerAbility(entity, source, new SlotInformation(ItemHandlerType.OTHER), ability);
    }

    @Nullable
    public IAbilityInterface registerAbility(@Nonnull EntityLivingBase entity, String source, SlotInformation info, @Nonnull IAbilityInterface ability) {
        final String key = ability.getRegistryName().toString();
        if (EntityHelper.isServerWorld(entity)) {
            if (!ability.isAbilityEnabled()) {
                if (!this.hasKillOrder(source, key)) {
                    this.addKillOrder(source, key);
                    this.sendKillOrder(entity, source, key);
                }
                return ability;
            } else {
                if (this.hasKillOrder(source, key)) {
                    this.removeKillOrder(source, key);
                }
            }
        } else {
            if (this.hasKillOrder(source, key)) {
                return ability;
            }
        }
        if (ability.shouldRemove()) {
            return ability;
        }
        if (info == null) {
            info = new SlotInformation(ItemHandlerType.OTHER);
        }
        if (!this.active.containsKey(key)) {
            AbilityHolder holder = new AbilityHolder(this, source, info, ability);
            holder.getAbility().setFirstUpdate(true);
            this.active.put(key, holder);
            DebugHelper.info(() -> "[Ability/Owner] side=" + (EntityHelper.isClientWorld(entity) ? "client" : EntityHelper.isServerWorld(entity) ? "server" : "missing")
                    + " entity=" + entity.getEntityId() + " dimension=" + entity.dimension + " tick=" + entity.ticksExisted
                    + " action=added key=" + key + " source=" + holder.getSourceID()
                    + " handler=" + holder.getInfo().getHandler() + " slot=" + holder.getInfo().getSlot());
            this.applyPendingSync(holder);
            if (EntityHelper.isServerWorld(entity) && info.getHandlerType() != ItemHandlerType.RACE) {
                holder.getAbility().setChanged(true);
            }
            return null;
        }
        return ability;
    }

    @Nullable
    public IAbilityInterface removeAbility(String ability) {
        if (this.active.containsKey(ability)) {
            AbilityHolder oldHolder = this.active.remove(ability);
            IAbilityInterface oldAbility = oldHolder.getAbility();
            this.removeAbility(this.parentProperties.getEntity(), oldHolder);
            DebugHelper.info(() -> "[Ability/Remove] side=" + (EntityHelper.isClientWorld(this.getOwner()) ? "client" : EntityHelper.isServerWorld(this.getOwner()) ? "server" : "missing")
                    + " entity=" + this.getOwner().getEntityId() + " dimension=" + this.getOwner().dimension
                    + " key=" + ability + " source=" + oldHolder.getSourceID() + " reason=explicit");
            return oldAbility;
        }
        return null;
    }

    @Nullable
    public AbilityHolder getAbilityHolder(String ability) {
        if (this.active.containsKey(ability)) {
            return this.active.get(ability);
        }
        return null;
    }

    @Nullable
    // Returns the active ability instance for a full registry key or this mod's ability path.
    public IAbilityInterface getAbility(String ability) {
        if ((ability == null) || ability.isEmpty()) {
            return null;
        }
        final String registryName = ability.contains(":") ? ability : Reference.MODID + ":" + ability;
        final AbilityHolder holder = this.getAbilityHolder(registryName);
        return holder == null ? null : holder.getAbility();
    }

    public void onUpdatePre(EntityLivingBase entity) {
        this.active.values().removeIf(cache -> {
            if (!cache.removed && !cache.getAbility().shouldRemove()) {
                return false;
            }
            this.removeAbility(entity, cache);
            DebugHelper.info(() -> "[Ability/Remove] side=" + (EntityHelper.isClientWorld(entity) ? "client" : EntityHelper.isServerWorld(entity) ? "server" : "missing")
                    + " entity=" + entity.getEntityId() + " dimension=" + entity.dimension + " tick=" + entity.ticksExisted
                    + " key=" + cache.getAbility()
                    .getRegistryName() + " source=" + cache.getSourceID() + " reason=scheduled");
            return true;
        });
        ElementalAttributes.refresh(this.parentProperties, this.parentProperties.getDamageRuleCache().getPool());
        for (Entry<String, AbilityHolder> entry : this.active.entrySet()) {
            if (!entry.getValue().prepared || entry.getValue().removed) {
                continue;
            }
            final IAbilityInterface ability = entry.getValue().getAbility();
            if (ability instanceof ITickableAbility) {
                try {
                    ((ITickableAbility) ability).tickAbilityPre(entity);
                } catch (final Exception e) {
                    Trinkets.LOGGER.error("Error with ability:{}", entry.getKey());
                    e.printStackTrace();
                }
            }
        }
    }

    /** Restore and initialize new instances, then flush changed state without ticking them. */
    public void prepareAbilities(EntityLivingBase entity) {
        for (Entry<String, AbilityHolder> entry : this.active.entrySet()) {
            final AbilityHolder cache = entry.getValue();
            final IAbilityInterface ability = cache.getAbility();
            if (cache.removed) {
                continue;
            }
            if (ability.shouldRemove()) {
                this.removeAbility(entity, cache);
            } else {
                if (!cache.prepared) {
                    if (EntityHelper.isServerWorld(entity)) {
                        this.loadAbilityFromEntity(entity, ability);
                    }
                    if (ability.shouldRemove() || !ability.isAbilityEnabled()) {
                        this.removeAbility(entity, cache);
                        ability.setFirstUpdate(false);
                        DebugHelper.info(() -> "[Ability/Initialize] side=" + (EntityHelper.isClientWorld(entity) ? "client" : EntityHelper.isServerWorld(entity) ? "server" : "missing")
                                + " entity=" + entity.getEntityId() + " dimension=" + entity.dimension + " key=" + entry.getKey()
                                + " source=" + cache.getSourceID() + " result=skipped enabled=" + ability.isAbilityEnabled()
                                + " removal=" + ability.shouldRemove());
                        continue;
                    }
                    ability.onAbilityAdded(this.parentProperties.getEntity());
                    cache.prepared = true;
                    DebugHelper.info(() -> "[Ability/Initialize] side=" + (EntityHelper.isClientWorld(entity) ? "client" : EntityHelper.isServerWorld(entity) ? "server" : "missing")
                            + " entity=" + entity.getEntityId() + " dimension=" + entity.dimension + " key=" + entry.getKey()
                            + " source=" + cache.getSourceID() + " result=added enabled=" + ability.isAbilityEnabled());
                }
                if (this.active.get(entry.getKey()) == cache && !cache.removed) {
                    this.saveChanges(entity, ability);
                }
            }
        }
    }

    /** Execute only prepared instances; registration and restoration belong to prepareAbilities. */
    public void onUpdate(EntityLivingBase entity) {
        for (Entry<String, AbilityHolder> entry : this.active.entrySet()) {
            final AbilityHolder cache = entry.getValue();
            final IAbilityInterface ability = cache.getAbility();
            if (!cache.prepared || cache.removed) {
                continue;
            }
            if (!ability.shouldRemove()) {
                this.processAbility(ability, entity);
                if (this.active.get(entry.getKey()) != cache) {
                    continue;
                }
                this.saveChanges(entity, ability);
                ability.setFirstUpdate(false);
                if (this.shouldRemove(entry, entity)) {
                    ability.scheduleRemoval();
                }
            }
            if (ability.shouldRemove()) {
                this.removeAbility(entity, cache);
            }
        }
    }

    protected void saveChanges(EntityLivingBase entity, IAbilityInterface ability) {
        if (ability.hasChanged()) {
            this.saveInfoOnChange(entity, ability);
            this.sendNBTToPlayer(entity, ability);
            ability.setChanged(false);
        }
    }

    protected void removeAbility(EntityLivingBase entity, AbilityHolder holder) {
        if (!holder.removed) {
            holder.removed = true;
            if (holder.prepared) {
                this.saveChanges(entity, holder.getAbility());
            }
            holder.getAbility().onAbilityRemoved(entity);
        }
    }

    public void onUpdatePost(EntityLivingBase entity) {
        if (this.hasChanged) {
            this.hasChanged = false;
        }
    }

    public boolean hasChanged() {
        return this.hasChanged;
    }

    private void processAbility(IAbilityInterface ability, EntityLivingBase entity) {
        try {
            final AbilityHolder holder = this.getAbilityHolder(ability.getRegistryName().toString());
            final SlotInformation info = holder != null ? holder.getInfo() : null;
            if (ability instanceof ITickableAbility) {
                ((ITickableAbility) ability).tickAbility(entity);
            }
            if (ability instanceof IEquippedAbility) {
                final IEquippedAbility a = ((IEquippedAbility) ability);
                a.head(entity.getItemStackFromSlot(EntityEquipmentSlot.HEAD), entity);
                a.chest(entity.getItemStackFromSlot(EntityEquipmentSlot.CHEST), entity);
                a.legs(entity.getItemStackFromSlot(EntityEquipmentSlot.LEGS), entity);
                a.feet(entity.getItemStackFromSlot(EntityEquipmentSlot.FEET), entity);
            }
            if (ability instanceof IHeldAbility) {
                final IHeldAbility a = ((IHeldAbility) ability);
                a.heldMainHand(entity.getHeldItemMainhand(), entity);
                a.heldOffhand(entity.getHeldItemOffhand(), entity);
            }
            if (entity instanceof EntityPlayer) {
                final EntityPlayer player = (EntityPlayer) entity;
                if (ability instanceof IContainerAbility) {
                    final IContainerAbility a = ((IContainerAbility) ability);
                    a.inventoryContainer(player.inventoryContainer);
                    a.openContainer(player.openContainer);
                    a.playerInventory(player.inventory);
                }
                if (ability instanceof ITickableInventoryAbility) {
                    final ITickableInventoryAbility a = ((ITickableInventoryAbility) ability);
                    final int inHand = player.inventory.currentItem;
                    if (info != null) {
                        final ItemStack stack = info.getStackFromHandler(player);
                        if (!stack.isEmpty()) {
                            final int slot = info.getSlot();
                            final boolean selected = info.getHandlerType()
                                    .equals(ItemHandlerType.MAINHAND) && (inHand == slot);
                            a.onUpdate(stack, player.world, player, slot, selected);
                        } else {
                            final NonNullList<ItemStack> inventory = player.inventory.mainInventory;
                            for (int index = 0; index < inventory.size(); index++) {
                                final ItemStack IStack = inventory.get(index);
                                if (!IStack.isEmpty()) {
                                    a.onUpdate(IStack, player.world, player, index, inHand == index);
                                }
                            }
                        }
                    }
                }
            }
        } catch (final Exception e) {
            Trinkets.LOGGER.error("Error with ability:{}", ability.getRegistryName().toString());
            e.printStackTrace();
        }
    }

    private boolean shouldRemove(@Nonnull Entry<String, AbilityHolder> entry, EntityLivingBase entity) {
        final String key = entry.getKey();
        final AbilityHolder cache = entry.getValue();
        final String source = cache.getSourceID();
        if (this.hasKillOrder(source, key)) {
            return true;
        }
        final SlotInformation sourceInfo = cache.getInfo();
        final IAbilityInterface ability = cache.getAbility();
        switch (sourceInfo.getHandlerType()) {
            case NONE:
                return true;
            case OTHER:
                return false;
            case RACE:
                RaceCache raceCache = this.parentProperties.getCurrentRaceCache();
                boolean eleReq = (ability.getRequiredElement() != null && !(raceCache.comparePrimaryElement(ability.getRequiredElement())));
                boolean race = raceCache.getRace().getRegistryName().toString().contentEquals(source);
                return !race || raceCache.getRace().isNone() || eleReq;
            case POTION:
                Potion potion = Potion.getPotionFromResourceLocation(source);
                return potion == null || !entity.isPotionActive(potion);
            default:
                ItemStack s = sourceInfo.getStackFromHandler(entity);
                if (s.isEmpty()) {
                    return true;
                }
                boolean sameSource = s.getItem().getRegistryName().toString().contentEquals(sourceInfo.getItemID());
                if (!sameSource) {
                    return true;
                }
                boolean remove = Capabilities.getTrinketProperties(s, false, (prop, bool) -> {
                    return !sourceInfo.compare(prop.getSlotInfo());
                });
                return remove;
        }
    }

    public void copyFrom(AbilityHandler source, boolean wasDeath, boolean keepInv) {
        // Active runtime ability instances are rebuilt from their owning race/item/potion sources.
        // Do not copy them across entity ownership boundaries.
        if (!wasDeath && NBTHelper.hasTagCompound(source.parentProperties.getTag(), capKey)) {
            this.parentProperties.getTag()
                    .setTag(capKey, source.parentProperties.getTag().getCompoundTag(capKey).copy());
        }
    }


    public boolean hasKillOrder(String source, String ability) {
        if (source == null || source.isEmpty() || ability == null || ability.isEmpty()) {
            return false;
        }

        NBTTagCompound playerCap = this.parentProperties.getTag().getCompoundTag(capKey);
        if (!NBTHelper.hasTagCompound(playerCap, ability)) {
            return false;
        }

        NBTTagCompound abilityTag = playerCap.getCompoundTag(ability);
        if (!NBTHelper.hasTagCompound(abilityTag, DISABLED_SOURCES)) {
            return false;
        }

        NBTTagCompound disabledSources = abilityTag.getCompoundTag(DISABLED_SOURCES);
        return NBTHelper.hasBoolean(disabledSources, source);
    }

    public void addKillOrder(String source, String ability) {
        if (source == null || source.isEmpty() || ability == null || ability.isEmpty()) {
            return;
        }

        NBTTagCompound rootTag = this.parentProperties.getTag();
        if (!rootTag.hasKey(capKey)) {
            rootTag.setTag(capKey, new NBTTagCompound());
        }

        NBTTagCompound playerCap = rootTag.getCompoundTag(capKey);
        if (!playerCap.hasKey(ability)) {
            playerCap.setTag(ability, new NBTTagCompound());
        }

        NBTTagCompound abilityTag = playerCap.getCompoundTag(ability);
        if (!abilityTag.hasKey(DISABLED_SOURCES)) {
            abilityTag.setTag(DISABLED_SOURCES, new NBTTagCompound());
        }

        abilityTag.getCompoundTag(DISABLED_SOURCES).setBoolean(source, true);
    }

    public void removeKillOrder(String source, String ability) {
        if (source == null || source.isEmpty() || ability == null || ability.isEmpty()) {
            return;
        }

        NBTTagCompound playerCap = this.parentProperties.getTag().getCompoundTag(capKey);
        if (!playerCap.hasKey(ability)) {
            return;
        }

        NBTTagCompound abilityTag = playerCap.getCompoundTag(ability);
        if (!abilityTag.hasKey(DISABLED_SOURCES)) {
            return;
        }

        NBTTagCompound disabledSources = abilityTag.getCompoundTag(DISABLED_SOURCES);
        if (!disabledSources.hasKey(source)) {
            return;
        }

        disabledSources.removeTag(source);

        if (disabledSources.isEmpty()) {
            abilityTag.removeTag(DISABLED_SOURCES);
        }
        if (abilityTag.isEmpty()) {
            playerCap.removeTag(ability);
        }

        EntityLivingBase entity = this.parentProperties.getEntity();
        World world = entity.getEntityWorld();
        if (world instanceof WorldServer && entity instanceof EntityPlayerMP) {
            NBTTagCompound syncTag = new NBTTagCompound();
            syncTag.setString("Ability", ability);
            syncTag.setString("Source", source);
            syncTag.setBoolean("ENABLED", true);
            NetworkHandler.sendToClients((WorldServer) world, entity.getPosition(), new AbilityCacheSyncPacket(entity, syncTag));
        }
    }

    public void sendKillOrder(EntityLivingBase entity, String source, String ability) {
        if (entity == null || source == null || source.isEmpty() || ability == null || ability.isEmpty()) {
            return;
        }

        World world = entity.getEntityWorld();
        if (world instanceof WorldServer && entity instanceof EntityPlayerMP) {
            NBTTagCompound syncTag = new NBTTagCompound();
            syncTag.setString("Ability", ability);
            syncTag.setString("Source", source);
            syncTag.setBoolean("DISABLED", true);
            NetworkHandler.sendToClients((WorldServer) world, entity.getPosition(), new AbilityCacheSyncPacket(entity, syncTag));
        }
    }

    private void sendNBTToPlayer(EntityLivingBase entity, IAbilityInterface ability) {
        World world = entity.getEntityWorld();
        if (world instanceof WorldServer && entity instanceof EntityPlayerMP) {
            String key = ability.getRegistryName().toString();
            AbilityHolder holder = this.getAbilityHolder(key);
            if (holder != null) {
                NBTTagCompound sync = this.createSyncData(holder);
                if (NBTHelper.hasTagCompound(sync, key) || NBTHelper.hasTagCompound(sync, "data")) {
                    AbilityCacheSyncPacket packet = new AbilityCacheSyncPacket(entity, sync);
                    NetworkHandler.sendTo(packet, (EntityPlayerMP) entity);
                    NetworkHandler.sendToClients((WorldServer) world, entity.getPosition(), packet);
                    if (ability.isFirstUpdate()) {
                        DebugHelper.info(() -> "[Sync/AbilityInitialSend] side=server entity=" + entity.getEntityId()
                                + " dimension=" + entity.dimension + " key=" + key + " source=" + holder.getSourceID()
                                + " handler=" + holder.getInfo().getHandler() + " slot=" + holder.getInfo().getSlot()
                                + " route=owner+chunk-watchers");
                    }
                }
            }
        }
    }

    private NBTTagCompound createSyncData(AbilityHolder holder) {
        IAbilityInterface ability = holder.getAbility();
        String key = ability.getRegistryName().toString();
        NBTTagCompound sync = new NBTTagCompound();
        sync.setString("Ability", key);
        sync.setString("Source", holder.getSourceID());
        sync.setString("Handler", holder.getInfo().getHandler());
        sync.setInteger("Slot", holder.getInfo().getSlot());
        NBTTagCompound storage = ability.saveStorage(new NBTTagCompound());
        NBTTagCompound data = ability.sendAbilityData();
        if (storage != null && !storage.isEmpty()) {
            sync.setTag(key, storage);
        }
        if (data != null && !data.isEmpty()) {
            sync.setTag("data", data);
        }
        return sync;
    }

    // Snapshots travel with race data, not in the persistent capability tag.
    public void addSyncData(NBTTagCompound tag) {
        NBTTagCompound abilities = new NBTTagCompound();
        for (Entry<String, AbilityHolder> entry : this.active.entrySet()) {
            abilities.setTag(entry.getKey(), this.createSyncData(entry.getValue()));
        }
        tag.setTag(SYNC_ABILITIES, abilities);
    }

    // Apply only to the server-selected holder; wait for a matching client owner if needed.
    public void applySyncData(NBTTagCompound sync) {
        String key = NBTHelper.getString(sync, "Ability", "");
        if (key.isEmpty() || !NBTHelper.hasKey(sync, "Source", Constants.NBT.TAG_STRING) || !NBTHelper.hasKey(sync, "Handler", Constants.NBT.TAG_STRING) || !NBTHelper.hasKey(sync, "Slot", Constants.NBT.TAG_INT)) {
            return;
        }
        AbilityHolder holder = this.getAbilityHolder(key);
        if (holder == null || !this.matchesSyncOwner(holder, sync)) {
            boolean firstPending = !this.pendingSync.containsKey(key);
            this.pendingSync.put(key, sync.copy());
            if (firstPending) {
                DebugHelper.info(() -> "[Sync/AbilityPending] side=" + (EntityHelper.isClientWorld(this.getOwner()) ? "client" : EntityHelper.isServerWorld(this.getOwner()) ? "server" : "missing")
                        + " entity=" + this.getOwner()
                        .getEntityId() + " dimension=" + this.getOwner().dimension + " key=" + key
                        + " incomingSource=" + sync.getString("Source") + " incomingHandler=" + sync.getString("Handler")
                        + " incomingSlot=" + sync.getInteger("Slot") + " heldSource=" + (holder == null ? "missing" : holder.getSourceID())
                        + " heldHandler=" + (holder == null ? "missing" : holder.getInfo().getHandler())
                        + " heldSlot=" + (holder == null ? -1 : holder.getInfo().getSlot()));
            }
            return;
        }
        NBTTagCompound pending = this.pendingSync.remove(key);
        this.loadSyncData(holder, sync);
        if (pending != null) {
            DebugHelper.info(() -> "[Sync/AbilityPendingApplied] side=" + (EntityHelper.isClientWorld(this.getOwner()) ? "client" : EntityHelper.isServerWorld(this.getOwner()) ? "server" : "missing")
                    + " entity=" + this.getOwner().getEntityId() + " dimension=" + this.getOwner().dimension
                    + " key=" + key + " source=" + holder.getSourceID() + " handler=" + holder.getInfo().getHandler()
                    + " slot=" + holder.getInfo().getSlot() + " path=matching-packet");
        }
    }

    private boolean matchesSyncOwner(AbilityHolder holder, NBTTagCompound sync) {
        return holder.getSourceID().equals(sync.getString("Source")) && holder.getInfo()
                .getHandler()
                .equals(sync.getString("Handler")) && holder.getInfo().getSlot() == sync.getInteger("Slot");
    }

    private void loadSyncData(AbilityHolder holder, NBTTagCompound sync) {
        IAbilityInterface ability = holder.getAbility();
        String key = ability.getRegistryName().toString();
        if (NBTHelper.hasTagCompound(sync, key)) {
            ability.loadStorage(sync.getCompoundTag(key));
        }
        if (NBTHelper.hasTagCompound(sync, "data")) {
            ability.loadDataCache(sync.getCompoundTag("data"));
        }
    }

    private void applyPendingSync(AbilityHolder holder) {
        String key = holder.getAbility().getRegistryName().toString();
        NBTTagCompound sync = this.pendingSync.get(key);
        if (sync != null && this.matchesSyncOwner(holder, sync)) {
            this.pendingSync.remove(key);
            this.loadSyncData(holder, sync);
            DebugHelper.info(() -> "[Sync/AbilityPendingApplied] side=" + (EntityHelper.isClientWorld(this.getOwner()) ? "client" : EntityHelper.isServerWorld(this.getOwner()) ? "server" : "missing")
                    + " entity=" + this.getOwner().getEntityId() + " dimension=" + this.getOwner().dimension
                    + " key=" + key + " source=" + holder.getSourceID() + " handler=" + holder.getInfo().getHandler()
                    + " slot=" + holder.getInfo().getSlot() + " path=owner-registration");
        }
    }

    private void saveInfoOnChange(EntityLivingBase entity, IAbilityInterface ability) {
        if (EntityHelper.isServerWorld(entity)) {
            this.saveInfoToEntity(entity, ability);
        }
    }

    private void saveInfoToEntity(EntityLivingBase entity, IAbilityInterface ability) {
        if (entity == null || ability == null || ability.getRegistryName() == null) {
            return;
        }

        World world = entity.getEntityWorld();
        if (!(world instanceof WorldServer) || !(entity instanceof EntityPlayerMP)) {
            return;
        }

        NBTTagCompound rootTag = this.parentProperties.getTag();
        if (!rootTag.hasKey(capKey)) {
            rootTag.setTag(capKey, new NBTTagCompound());
        }

        final String abilityName = ability.getRegistryName().toString();
        NBTTagCompound abilitiesTag = rootTag.getCompoundTag(capKey);
        if (!abilitiesTag.hasKey(abilityName)) {
            abilitiesTag.setTag(abilityName, new NBTTagCompound());
        }

        final String source = ability.getAbilityHolder().getSourceID();
        NBTTagCompound abilityTag = abilitiesTag.getCompoundTag(abilityName);
        if (!ability.isAbilityEnabled()) {
            if (!abilityTag.hasKey(DISABLED_SOURCES)) {
                abilityTag.setTag(DISABLED_SOURCES, new NBTTagCompound());
            }
            abilityTag.getCompoundTag(DISABLED_SOURCES).setBoolean(source, true);
            return;
        }
        if (abilityTag.hasKey(DISABLED_SOURCES)) {
            NBTTagCompound disabledSources = abilityTag.getCompoundTag(DISABLED_SOURCES);
            if (disabledSources.hasKey(source)) {
                disabledSources.removeTag(source);
            }
            if (disabledSources.isEmpty()) {
                abilityTag.removeTag(DISABLED_SOURCES);
            }
        }
        ability.saveStorage(abilityTag);
    }

    public void saveAbilityStorage(EntityLivingBase entity, IAbilityInterface ability) {
        this.saveInfoToEntity(entity, ability);
    }

    // Restore saved ability data, unless this source was disabled.
    public void loadAbilityFromEntity(EntityLivingBase entity, IAbilityInterface ability) {
        if (ability == null || ability.getRegistryName() == null) {
            return;
        }
        NBTTagCompound rootTag = this.parentProperties.getTag();
        if (!NBTHelper.hasTagCompound(rootTag, capKey)) {
            rootTag.setTag(capKey, new NBTTagCompound());
        }
        final String abilityName = ability.getRegistryName().toString();
        NBTTagCompound abilitiesTag = rootTag.getCompoundTag(capKey);
        if (!NBTHelper.hasTagCompound(abilitiesTag, abilityName)) {
            return;
        }
        final String source = ability.getAbilityHolder().getSourceID();
        NBTTagCompound abilityTag = abilitiesTag.getCompoundTag(abilityName);
        if (this.hasKillOrder(source, abilityName)) {
            ability.scheduleRemoval();
            ability.setAbilityEnabled(false);
            return;
        }
        if (!abilityTag.isEmpty()) {
            ability.loadStorage(abilityTag);
        }
    }

    public void loadAbilityFromNBT(@Nonnull IAbilityInterface ability, @Nonnull NBTTagCompound compound) {
        String key = ability.getRegistryName().toString();
        if (NBTHelper.hasTagCompound(compound, key)) {
            ability.loadStorage(compound.getCompoundTag(key));
        }
    }

    public NBTTagCompound saveAbilitiesToNBT(@Nonnull NBTTagCompound compound) {
        if (!compound.hasKey(capKey)) {
            compound.setTag(capKey, new NBTTagCompound());
        }
        for (Entry<String, AbilityHolder> entry : this.active.entrySet()) {
            String key = entry.getKey();
            AbilityHolder value = entry.getValue();
            NBTTagCompound tag = compound.getCompoundTag(capKey);
            if (!tag.hasKey(key)) {
                NBTTagCompound abilityTag = value.getAbility().saveStorage(new NBTTagCompound());
                if (!abilityTag.isEmpty()) {
                    tag.setTag(key, abilityTag);
                }
            } else {
                try {
                    NBTTagCompound ability = value.getAbility().saveStorage(new NBTTagCompound());
                    if (!ability.isEmpty()) {
                        tag.setTag(key, ability);
                    }
                } catch (final Exception e) {
                    Trinkets.LOGGER.error("Error when saving ability:{}", key);
                    e.printStackTrace();
                }
            }
        }
        return compound;
    }

    public void loadAbilitiesFromNBT(@Nonnull NBTTagCompound compound) {
        if (NBTHelper.hasTagCompound(compound, capKey)) {
            final NBTTagCompound tag = compound.getCompoundTag(capKey);
            for (Entry<String, AbilityHolder> entry : this.active.entrySet()) {
                String key = entry.getKey();
                if (NBTHelper.hasTagCompound(tag, key)) {
                    AbilityHolder value = entry.getValue();
                    try {
                        this.loadAbilityFromNBT(value.getAbility(), tag);
                    } catch (final Exception e) {
                        Trinkets.LOGGER.error("Error when loading ability:{}", key);
                        e.printStackTrace();
                    }
                }
            }
        }
    }

    public NBTTagCompound saveToNBT(@Nonnull NBTTagCompound compound) {
        if (!compound.hasKey(capKey)) {
            compound.setTag(capKey, new NBTTagCompound());
        }
        NBTTagCompound tag = compound.getCompoundTag(capKey);
        return compound;
    }

    // The client rebuilds race abilities before loading this live snapshot.
    public void loadFromNBT(@Nonnull NBTTagCompound compound) {
        if (EntityHelper.isClientWorld(this.getOwner()) && NBTHelper.hasTagCompound(compound, SYNC_ABILITIES)) {
            if (!this.pendingSync.isEmpty()) {
                this.pendingSync.clear();
            }
            NBTTagCompound abilities = compound.getCompoundTag(SYNC_ABILITIES);
            for (String key : abilities.getKeySet()) {
                if (NBTHelper.hasTagCompound(abilities, key)) {
                    this.applySyncData(abilities.getCompoundTag(key));
                }
            }
            DebugHelper.info(() -> "[Sync/AbilitySnapshot] side=client entity=" + this.getOwner().getEntityId()
                    + " dimension=" + this.getOwner().dimension + " incoming=" + abilities.getKeySet().size()
                    + " active=" + this.active.size() + " pending=" + this.pendingSync.size());
        }
    }

    // Registration checks kill orders, so load them before rebuilding client race abilities.
    public void loadDisabledSources(@Nonnull NBTTagCompound compound) {
        if (EntityHelper.isClientWorld(this.getOwner()) && NBTHelper.hasTagCompound(compound, capKey)) {
            this.parentProperties.getTag().setTag(capKey, compound.getCompoundTag(capKey).copy());
        }
    }


    public static class AbilityHolder {

        protected AbilityHandler handler;
        protected String source;
        protected SlotInformation info;
        protected IAbilityInterface ability;
        protected boolean prepared;
        protected boolean removed;

        public AbilityHolder(AbilityHandler handler, String source, SlotInformation info, @Nonnull IAbilityInterface ability) {
            this.handler = handler;
            this.source = source;
            this.info = info;
            this.ability = ability.cacheAbilityHolder(this);
        }

        public final AbilityHandler getHandler() {
            return this.handler;
        }

        public final EntityLivingBase getOwner() {
            return this.handler.getOwner();
        }

        public final String getSourceID() {
            return this.source;
        }

        public final SlotInformation getInfo() {
            return this.info;
        }

        public final IAbilityInterface getAbility() {
            return this.ability;
        }

        public final boolean sameAbilityOrigin(@Nonnull AbilityHolder other) {
            return this.sameAbilityOrigin(other.getSourceID(), other.getInfo(), other.getAbility());
        }

        public final boolean sameAbilityOrigin(String otherSource, @Nonnull SlotInformation otherInfo, @Nonnull IAbilityInterface otherAbility) {
            final ItemHandlerType handlerType = this.getInfo().getHandlerType();
            final ItemHandlerType otherHandlerType = otherInfo.getHandlerType();
            final boolean isRaceAbility = handlerType == ItemHandlerType.RACE;
            final boolean isOtherRaceAbility = otherHandlerType == ItemHandlerType.RACE;
            boolean sameSource = this.getSourceID().contentEquals(otherSource);
            boolean sameElementRequired = this.getAbility().getRequiredElement() == otherAbility.getRequiredElement();

            if (isRaceAbility && !isOtherRaceAbility) {
                return true;
            }
            if (!isRaceAbility && isOtherRaceAbility) {
                return false;
            }
            if (handlerType != otherHandlerType) {
                return true;
            }

            switch (handlerType) {
                case RACE:
                    return sameSource && sameElementRequired;
                case POTION:
                    return sameSource;
                case NONE:
                case OTHER:
                    return sameSource && sameElementRequired;
                default:
                    // Competing items do not evict the incumbent; shouldRemove handles lost owners.
                    // The owning source/slot can still replace its ability when its element changes.
                    return !sameSource || this.getInfo().getSlot() != otherInfo.getSlot() || sameElementRequired;
            }
        }
    }
}
