package xzeroair.trinkets.capabilities.race;

import com.google.common.base.Objects;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.FakePlayer;
import xzeroair.trinkets.api.TrinketHelper;
import xzeroair.trinkets.api.events.TransformationEvent.EndTransformation;
import xzeroair.trinkets.api.events.TransformationEvent.RaceUpdateEvent;
import xzeroair.trinkets.api.events.TransformationEvent.StartTransformation;
import xzeroair.trinkets.api.events.TransformationEvent;
import xzeroair.trinkets.attributes.UpdatingAttribute;
import xzeroair.trinkets.capabilities.Capabilities;
import xzeroair.trinkets.capabilities.CapabilityEntityBase;
import xzeroair.trinkets.events.DamageModifierEventHandler;
import xzeroair.trinkets.init.Elements;
import xzeroair.trinkets.init.EntityRaces;
import xzeroair.trinkets.network.NetworkHandler;
import xzeroair.trinkets.network.SyncRaceDataPacket;
import xzeroair.trinkets.network.trinketcontainer.OpenTrinketGui;
import xzeroair.trinkets.races.EntityRace;
import xzeroair.trinkets.races.EntityRacePropertiesHandler;
import xzeroair.trinkets.races.IRaceProvider;
import xzeroair.trinkets.traits.AbilityHandler;
import xzeroair.trinkets.util.Reference;
import xzeroair.trinkets.util.TrinketsConfig;
import xzeroair.trinkets.util.damage.DamageHitTracker;
import xzeroair.trinkets.util.handlers.Counter;
import xzeroair.trinkets.util.helpers.*;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class EntityProperties extends CapabilityEntityBase<EntityProperties, EntityLivingBase> {

    public static final String TAG_KEY = Reference.MODID + ":race";

    protected boolean first_login = true;
    protected boolean login = true;

    protected boolean sync = false;
    protected boolean syncTracking = false;
    protected NBTTagCompound attributeSources = new NBTTagCompound();
    protected int raceSelectionAuthorizationTicks = 0;

    protected RaceCache originalRace = new RaceCache();
    protected RaceCache imbuedRace = new RaceCache();
    protected RaceCache potionRace = new RaceCache();
    protected RaceCache currentRace = new RaceCache();
    protected RaceCache previousRace = new RaceCache();

    protected int widthValue = 100;
    protected int heightValue = 100;
    protected float defaultWidth = 1.8F;
    protected float defaultHeight = 0.6F;

    protected boolean isFake = false;

    protected KeybindHandler keybindHandler;
    protected EntityRacePropertiesHandler raceHandler;
    protected DamageRuleCache damageRules;
    protected EntityMovementHandler movement;
    protected RaceAttributeController raceAttributes;
    private DamageHitTracker damageHitTracker = new DamageHitTracker();
    protected AbilityHandler abilities;

    protected boolean isChild;
    protected BlockPos prevBlockpos;
    @Nullable
    protected World activePlayerWorld;

    protected ClientInfo clientInfo;

    public EntityProperties(EntityLivingBase e) {
        super(e);
        this.widthValue = 100;
        this.heightValue = 100;
        this.defaultHeight = e.height;
        this.defaultWidth = e.width;
        this.isChild = e.isChild();
        this.damageRules = new DamageRuleCache(this);
        this.movement = new EntityMovementHandler(this);
        this.abilities = new AbilityHandler(this);
        this.raceAttributes = new RaceAttributeController(e);
        this.raceHandler = this.currentRace.getRace().getRaceHandler(e, this, this.currentRace);
        this.clientInfo = new ClientInfo();
    }

    @Override
    public NBTTagCompound getTag() {
        final NBTTagCompound tag = NBTHelper.getEntityTag(this.getEntity());
        if (!NBTHelper.hasTagCompound(tag, TAG_KEY)) {
            tag.setTag(TAG_KEY, new NBTTagCompound());
        }
        return tag.getCompoundTag(TAG_KEY);
    }

    public AbilityHandler getAbilityHandler() {
        return this.abilities;
    }

    public DamageRuleCache getDamageRuleCache() {
        return this.damageRules;
    }

    public EntityMovementHandler getMovementHandler() {
        return this.movement;
    }

    public RaceAttributeController getRaceAttributeController() {
        return this.raceAttributes;
    }

    @Override
    public void onUpdatePre() {
        final EntityRacePropertiesHandler raceHandler = this.getRaceHandler();
        raceHandler.updateSwimming();
        raceHandler.updateSize();
        raceHandler.applySize();
        this.getAbilityHandler().onUpdatePre(this.getEntity());
    }

    @Override
    public void onUpdate() {
        final World world = this.getEntity().getEntityWorld();
        if (world == null) {
            return;
        }

        final boolean isClient = EntityHelper.isClientWorld(world);

        if (!(this.getEntity() instanceof FakePlayer) && (this.getEntity() instanceof EntityPlayer)) {
            if (!this.isReadyForPlayerUpdate(world, (EntityPlayer) this.getEntity())) {
                return;
            }
            this.onPlayerUpdate(world, (EntityPlayer) this.getEntity());
        } else {
            return;
        }

        if (!isClient && !this.getEntity().onGround && this.getEntity().motionY <= 0D && this.getRaceHandler()
                .canApplySize()) {
            final boolean groundProbe = this.isGrounded();
            if (groundProbe) {
                this.getEntity().onGround = true;
            }
        }

        if (isClient && TrinketsConfig.CLIENT.debug.showMovementSpeed) {
            StringUtils.sendStatusMessageToPlayer(this.getEntity(), "Bp/t:" + this.getMovementHandler()
                    .sampleSpeed(this.getEntity()), true);
        }
        this.getMovementHandler().updateStepHeight();
        this.getMovementHandler().updateFlightSpeed();
        if (!isClient && (this.raceSelectionAuthorizationTicks > 0)) {
            this.raceSelectionAuthorizationTicks--;
        }
        if (this.sync) {
            this.sync = false;
            this.sendInformationToPlayer(this.getEntity());
            this.syncHealthState();
            this.scheduleResyncTracking();
        }
        if (this.syncTracking) {
            this.sendInformationToTracking();
            this.syncTracking = false;
        }

        this.setLogin(false);
        this.setFirstLogin(false);
        if (!isClient) {
            BlockPos blockpos = new BlockPos(this.getEntity());

            if (!Objects.equal(this.prevBlockpos, blockpos)) {
                this.prevBlockpos = blockpos;
            }
        }
    }

    // On world entry, wait until the player is in a chunk and the world's player list.
    // Once registered, check chunk membership without searching the list again each tick.
    private boolean isReadyForPlayerUpdate(World world, EntityPlayer player) {
        if (this.activePlayerWorld == world && player.addedToChunk) {
            return true;
        }
        if (!player.addedToChunk || !world.playerEntities.contains(player)) {
            this.activePlayerWorld = null;
            return false;
        }
        this.activePlayerWorld = world;
        return true;
    }

    public void onPlayerUpdate(World world, EntityPlayer player) {
        // Clean up old race modifiers here, after vanilla has restored saved attributes.
        this.getRaceAttributeController().cleanLegacyAttributes();
        if (this.isLogin()) {
            this.getRaceHandler().setFirstUpdate(true);
        }

        // Restore and save outgoing owners before race registration can replace them.
        this.getAbilityHandler().prepareAbilities(player);
        this.updateRace();
        // Restore replacement state before resolving its requested body.
        this.getAbilityHandler().prepareAbilities(player);
        final EntityRacePropertiesHandler raceHandler = this.getRaceHandler();
        final float requestedWidth = raceHandler.getWidth();
        final float requestedHeight = raceHandler.getHeight();
        // Resolve vanilla's temporary body before any ability gameplay reads it.
        raceHandler.applySize();
        this.getAbilityHandler().onUpdate(player);
        // Gameplay can enter or leave a pose. Apply that change this tick too.
        if (requestedWidth != raceHandler.getWidth() || requestedHeight != raceHandler.getHeight()) {
            raceHandler.applySize();
        }
        raceHandler.updateEyeHeight();
        raceHandler.onTick();
        raceHandler.updateCrushing();
        raceHandler.applySwimmingMotion();
        this.getAbilityHandler().onUpdatePost(player);

        if (EntityHelper.isServerWorld(world) && player.isBurning() && DamageModifierEventHandler.isProtectedFromBurning(this)) {
            player.extinguish();
        }

    }

    public void updateRace() {
        if (!EntityHelper.isServerWorld(this.getEntity())) {
            return;
        }
        final Counter counter = this.getTickHandler().getCounter("TempRace");
        if (counter != null || !this.getPotionRaceCache().getRace().isNone()) {
            final Potion potion = Potion.getPotionFromResourceLocation(this.getPotionRaceCache().getPotion());
            if (potion == null || !this.getEntity().isPotionActive(potion) || (counter != null && counter.Tick())) {
                this.setPotionRaceCache(null);
                this.getTickHandler().removeCounter("TempRace");
            }
        }
        final RaceCache previousRace = this.getCurrentRaceCache();
        final RaceCache newRace = this.getPriorityRace();
        final TransformationEvent.RaceUpdateEvent updateEvent = new RaceUpdateEvent(this.getEntity(), this, previousRace, newRace);
        if (MinecraftForge.EVENT_BUS.post(updateEvent) || previousRace.compare(newRace)) {
            return;
        }
        final TransformationEvent.EndTransformation end = new EndTransformation(this.getEntity(), this, previousRace, newRace);
        MinecraftForge.EVENT_BUS.post(end);
        final EntityRacePropertiesHandler oldRaceHandler = this.getRaceHandler();
        this.getRaceAttributeController().beginTransition();
        // Remove the outgoing race's effects. The attribute controller fades its modifiers separately.
        oldRaceHandler.onTransformEnd();
        this.setPreviousRaceCache(previousRace);
        oldRaceHandler.dismountForRaceChange();
        this.getMovementHandler().resetStepHeight();
        this.raceHandler = newRace.getRace().getRaceHandler(this.getEntity(), this, newRace);
        this.raceHandler.loadNBTData(this.getTag());

        this.setCurrentRaceCache(newRace);
        DebugHelper.info(() -> "[Race/Transition] side=server entity=" + this.getEntity()
                .getEntityId() + " dimension=" + this.getEntity().dimension + " tick=" + this.getEntity().ticksExisted + " from=" + this.previousRace.getRace()
                .getRegistryName() + "/" + this.previousRace.getPrimaryElement()
                .getName() + " to=" + this.currentRace.getRace()
                .getRegistryName() + "/" + this.currentRace.getPrimaryElement()
                .getName() + " original=" + this.originalRace.getRace()
                .getRegistryName() + " imbued=" + this.imbuedRace.getRace()
                .getRegistryName() + " potion=" + this.potionRace.getRace().getRegistryName());
        this.raceHandler.onTransform();
        this.getRaceAttributeController().setTransitionStart(this.raceHandler.TransformationProgress());

        final TransformationEvent.StartTransformation start = new StartTransformation(this.getEntity(), this, previousRace, newRace);
        MinecraftForge.EVENT_BUS.post(start);
        this.scheduleResync();
    }

    public BlockPos getPrevBlockpos() {
        if (this.prevBlockpos == null) {
            this.prevBlockpos = this.getEntity().getPosition();
        }
        return this.prevBlockpos;
    }

    public KeybindHandler getKeybindHandler() {
        if (this.keybindHandler == null) {
            this.keybindHandler = new KeybindHandler(this);
        }
        return this.keybindHandler;
    }

    /** Selects the first available race: potion, worn item, imbued, then original. */
    private RaceCache getPriorityRace() {
        this.setFake(true);
        final RaceCache potionRace = this.getPotionRaceCache();
        if ((potionRace != null) && !potionRace.getRace().isNone()) {
            return potionRace;
        }
        ItemStack provider = this.getRaceProvider();
        if (!provider.isEmpty()) {
            return new RaceCache(((IRaceProvider) provider.getItem()).getRace(), Capabilities.getTrinketProperties(provider, Elements.NEUTRAL, (prop, ele) -> prop.getElementalAttributes()
                    .getPrimaryElement()));
        }
        this.setFake(false);
        final RaceCache imbuedRace = this.getImbuedRaceCache();
        if ((imbuedRace != null) && !imbuedRace.getRace().isNone()) {
            return imbuedRace;
        }
        return this.getOriginalRaceCache();
    }

    public ItemStack getRaceProvider() {
        final int count = TrinketHelper.countAccessories(this.getEntity(), stack -> stack.getItem() instanceof IRaceProvider);
        if (count != 1) {
            return ItemStack.EMPTY;
        } else {
            return TrinketHelper.getAccessory(this.getEntity(), stack -> stack.getItem() instanceof IRaceProvider);
        }
    }

    public boolean isGrounded() {
        return EntityHelper.isGrounded(this.getEntity());
    }

    /** Applies first-login defaults, opens race selection when enabled, and notifies abilities. */
    @Override
    public void onLogin() {
        if (EntityHelper.isServerWorld(this.getEntity()) && (this.getEntity() instanceof EntityPlayerMP)) {
            DebugHelper.info(() -> "[Entity/Login] side=server entity=" + this.getEntity()
                    .getEntityId() + " dimension=" + this.getEntity().dimension + " firstLogin=" + this.isFirstLogin() + " original=" + this.originalRace.getRace()
                    .getRegistryName() + " current=" + this.currentRace.getRace().getRegistryName());
            if (this.isFirstLogin()) {
                if (TrinketsConfig.SERVER.RACES.DEFAULT_HUMAN) {
                    this.setOriginalRaceCache(null);
                }
                if (TrinketsConfig.SERVER.RACES.SELECTION_MENU) {
                    this.setRaceSelectionAllowed(true);
                    NetworkHandler.sendTo(new OpenTrinketGui(Reference.GUI_RACE_SELECTION), (EntityPlayerMP) this.getEntity());
                }
            }
            this.getAbilityHandler().onLogin((EntityPlayer) this.getEntity());
        }
    }

    @Override
    public void onJoinWorld() {
        DebugHelper.info(() -> "[Entity/Join] side=" + (EntityHelper.isClientWorld(this.getEntity()) ? "client" : EntityHelper.isServerWorld(this.getEntity()) ? "server" : "missing") + " entity=" + this.getEntity()
                .getEntityId() + " dimension=" + this.getEntity().dimension + " current=" + this.currentRace.getRace()
                .getRegistryName());
        this.sendInformationToPlayer(this.getEntity(), this.saveToNBT(this.getTag()));
        this.syncHealthState();
        this.getAbilityHandler().onJoinWorld(this.getEntity());
        this.scheduleResync();
    }

    @Override
    public void onChangedDimension(int from, int to) {
        this.activePlayerWorld = null;
        DebugHelper.info(() -> "[Entity/Dimension] side=" + (EntityHelper.isClientWorld(this.getEntity()) ? "client" : EntityHelper.isServerWorld(this.getEntity()) ? "server" : "missing") + " entity=" + this.getEntity()
                .getEntityId() + " from=" + from + " to=" + to);
        this.scheduleResync();
        this.getAbilityHandler().onChangedDimension(this.getEntity(), from, to);
    }

    @Override
    public void onLogoff() {
        this.activePlayerWorld = null;
        DebugHelper.info(() -> "[Entity/Logout] side=" + (EntityHelper.isClientWorld(this.getEntity()) ? "client" : EntityHelper.isServerWorld(this.getEntity()) ? "server" : "missing") + " entity=" + this.getEntity()
                .getEntityId() + " dimension=" + this.getEntity().dimension);
        this.getRaceHandler().onLogout();
        this.getAbilityHandler().onLogout(this.getEntity());
    }

    public void sendInformationToPlayer() {
        this.sendInformationToPlayer(this.getEntity(), this.saveToNBT(this.getTag()));
    }

    public void sendInformationToPlayer(EntityLivingBase receiver) {
        if (EntityHelper.isServerWorld(this.getEntity())) {
            this.sendInformationToPlayer(receiver, this.saveToNBT(this.getTag()));
        }
    }

    public void sendInformationToPlayer(EntityLivingBase receiver, NBTTagCompound tag) {
        if (EntityHelper.isServerWorld(this.getEntity())) {
            NBTTagCompound sync = tag.copy();
            this.getAbilityHandler().addSyncData(sync);
            sync.setTag("AttributeSources", this.attributeSources.copy());
            NetworkHandler.sendTo(new SyncRaceDataPacket(this.getEntity(), sync), (EntityPlayerMP) receiver);
            DebugHelper.info(() -> "[Sync/RaceSend] side=server entity=" + this.getEntity()
                    .getEntityId() + " dimension=" + this.getEntity().dimension + " route=player receiver=" + receiver.getEntityId() + " race=" + this.currentRace.getRace()
                    .getRegistryName() + " abilities=" + this.getAbilityHandler().getActiveAbilities().size());
        }
    }

    public void sendInformationToTracking() {
        if (EntityHelper.isServerWorld(this.getEntity())) {
            this.sendInformationToTracking(this.saveToNBT(this.getTag()));
        }
    }

    public void sendInformationToTracking(NBTTagCompound tag) {
        EntityHelper.onServerWorld(this.getEntity(), (entity, world) -> {
            if (world instanceof WorldServer) {
                final WorldServer w = (WorldServer) world;
                NBTTagCompound sync = tag.copy();
                this.getAbilityHandler().addSyncData(sync);
                sync.setTag("AttributeSources", this.attributeSources.copy());
                NetworkHandler.sendToClients(w, entity
                        .getPosition(), new SyncRaceDataPacket(entity, sync));
                DebugHelper.info(() -> "[Sync/RaceSend] side=server entity=" + entity
                        .getEntityId() + " dimension=" + entity.dimension + " route=chunk-watchers" + " race=" + this.currentRace.getRace()
                        .getRegistryName() + " abilities=" + this.getAbilityHandler().getActiveAbilities().size());
            }
        });
    }


    /** Use {@link #getHeightValue()} for the height percentage. */
    @Deprecated
    public int getSize() {
        return this.getHeightValue();
    }

    /** Whether both width and height match the entity's default dimensions. */
    public boolean isNormalSize() {
        return (this.getEntity().height == this.getDefaultHeight()) && (this.getEntity().width == this.getDefaultWidth());
    }

    public boolean isBig() {
        return (this.getEntity().width > this.getDefaultWidth());
    }

    public boolean isSmall() {
        return (this.getEntity().height < this.getDefaultHeight());
    }

    public boolean hasRace() {
        return !this.currentRace.compareRace(EntityRaces.none);
    }


    public EntityRacePropertiesHandler getRaceHandler() {
        if (this.raceHandler == null) {
            this.raceHandler = this.currentRace.getRace().getRaceHandler(this.getEntity(), this, this.currentRace);
        }
        return this.raceHandler;
    }

    public EntityRace getPreviousRace() {
        return this.getPreviousRaceCache().getRace();
    }

    public RaceCache getPreviousRaceCache() {
        return this.previousRace;
    }

    public void setPreviousRaceCache(RaceCache cache) {
        if (cache == null) {
            cache = new RaceCache();
        }
        if (!this.previousRace.compare(cache)) {
            this.previousRace = cache;
        }
    }

    public RaceCache getCurrentRaceCache() {
        return this.currentRace;
    }

    public EntityRace getCurrentRace() {
        return this.getCurrentRaceCache().getRace();
    }

    public void setCurrentRaceCache(RaceCache cache) {
        if (cache == null) {
            cache = new RaceCache();
        }
        if (!this.currentRace.compare(cache)) {
            this.currentRace = cache;
            this.getDamageRuleCache().invalidate();
        }
    }

    /** Returns a copy of the Stats GUI's attribute breakdown. This data is synced but not saved. */
    public NBTTagCompound getAttributeSources() {
        return this.attributeSources.copy();
    }

    public void setAttributeSources(NBTTagCompound sources) {
        if (!this.attributeSources.equals(sources)) {
            this.attributeSources = sources.copy();
            if (EntityHelper.isServerWorld(this.getEntity())) {
                this.scheduleResync();
            }
        }
    }

    public DamageHitTracker getDamageHitTracker() {
        return this.damageHitTracker;
    }

    /** Returns the stored imbued race, normally set by transformation food. */
    public RaceCache getImbuedRaceCache() {
        return this.imbuedRace;
    }

    public void setImbuedRaceCache(@Nullable RaceCache cache) {
        if (cache == null) {
            cache = new RaceCache();
        }
        if (!this.imbuedRace.compare(cache)) {
            this.imbuedRace = cache;
        }
    }

    public RaceCache getPotionRaceCache() {
        return this.potionRace;
    }

    public void setPotionRaceCache(@Nullable RaceCache cache) {
        if (cache == null) {
            cache = new RaceCache();
        }
        if (!this.potionRace.compare(cache)) {
            this.potionRace = cache;
        }
    }

    public EntityRace getOriginalRace() {
        return this.getOriginalRaceCache().getRace();
    }

    /** Returns the entity's original race, used when no transformation source takes priority. */
    public RaceCache getOriginalRaceCache() {
        return this.originalRace;
    }

    /** Passing null resets the original race to the configured Human/None default. */
    public void setOriginalRaceCache(@Nullable RaceCache cache) {
        if (cache == null) {
            cache = TrinketsConfig.SERVER.RACES.DEFAULT_HUMAN ? new RaceCache(EntityRaces.human) : new RaceCache();
        }
        if (!this.originalRace.compare(cache)) {
            this.originalRace = cache;
        }
    }

    public void setOriginalRaceProfile(@Nonnull RaceCache cache, int gender, int colorOption) {
        this.setOriginalRaceCache(cache);
        final NBTTagCompound root = this.getTag();
        final String profileKey = cache.getRace().getRegistryName().toString();
        final NBTTagCompound profile = root.hasKey(profileKey, 10) ? root.getCompoundTag(profileKey) : new NBTTagCompound();
        final boolean selectTrait = cache.compareRace(EntityRaces.taurus) || cache.compareRace(EntityRaces.dwarf);
        final int traitVariant = gender == 1 ? 1 : 0;
        profile.setInteger("Gender", gender);
        profile.setInteger("ColorOption", colorOption);
        if (selectTrait) {
            profile.setInteger("TraitVariant", traitVariant);
        }
        root.setTag(profileKey, profile);
        if (this.getCurrentRaceCache().compare(cache)) {
            this.getRaceHandler().setGender(gender);
            this.getRaceHandler().setColorOption(colorOption);
            if (selectTrait) {
                this.getRaceHandler().setTraitVariant(traitVariant);
            }
        }
    }

    public float getDefaultWidth() {
        return this.defaultWidth;
    }

    private void setDefaultWidth(float defaultWidth) {
        if (this.defaultWidth != defaultWidth) {
            this.defaultWidth = defaultWidth;
        }
    }

    public float getDefaultHeight() {
        return this.defaultHeight;
    }

    private void setDefaultHeight(float defaultHeight) {
        if (this.defaultHeight != defaultHeight) {
            this.defaultHeight = defaultHeight;
        }
    }

    /** Current height as a percentage of the default height; 100 is unchanged. */
    public int getHeightValue() {
        return this.heightValue;
    }

    public void setHeightValue(int height) {
        if (this.heightValue != height) {
            this.heightValue = height;
        }
    }

    /** Current width as a percentage of the default width; 100 is unchanged. */
    public int getWidthValue() {
        return this.widthValue;
    }

    public void setWidthValue(int width) {
        if (this.widthValue != width) {
            this.widthValue = width;
        }
    }

    public boolean isLogin() {
        return this.login;
    }

    public void setLogin(boolean login) {
        if (this.login != login) {
            this.login = login;
        }
    }

    public boolean isFirstLogin() {
        return this.first_login;
    }

    public void setFirstLogin(boolean firstLogin) {
        if (this.first_login != firstLogin) {
            this.first_login = firstLogin;
        }
    }

    /** Whether the selected race comes from a potion or worn transformation item. */
    public boolean isFake() {
        return this.isFake;
    }

    public void setFake(boolean isFake) {
        if (this.isFake != isFake) {
            this.isFake = isFake;
        }
    }

    /** Whether size handling treats the entity as a child. */
    public boolean isChild() {
        return this.isChild;
    }

    public void setChild(boolean isChild) {
        if (this.isChild != isChild) {
            this.isChild = isChild;
        }
    }

    /** Schedules race, ability and health synchronization for the next update. */
    public void scheduleResync() {
        this.sync = true;
    }

    public void scheduleResyncTracking() {
        this.syncTracking = true;
    }

    public void setRaceSelectionAllowed(boolean allowed) {
        this.raceSelectionAuthorizationTicks = allowed ? 20 * 60 : 0;
    }

    public boolean canSelectRace() {
        return this.raceSelectionAuthorizationTicks > 0;
    }

    private void syncHealthState() {
        UpdatingAttribute.syncMaxHealthState(this.getEntity(), this.getEntity()
                .getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH));
    }

    @Override
    public void copyFrom(@Nonnull EntityProperties source, boolean wasDeath, boolean keepInv) {
        this.first_login = source.first_login;
        this.login = source.login;
        this.defaultWidth = source.defaultWidth;
        this.defaultHeight = source.defaultHeight;
        this.originalRace = source.originalRace;

        this.isChild = source.isChild;

        if (wasDeath && !keepInv) {
            if (TrinketsConfig.SERVER.FOOD.KEEP_EFFECTS) {
                this.imbuedRace = source.imbuedRace;
            }
            this.previousRace = source.currentRace;
            this.currentRace = this.imbuedRace.getRace().isNone() ? this.originalRace : this.imbuedRace;
            this.heightValue = this.currentRace.getRace().getRaceHeight();
            this.widthValue = this.currentRace.getRace().getRaceWidth();
            this.raceHandler = this.currentRace.getRace().getRaceHandler(this.getEntity(), this, this.currentRace);
        } else {
            this.currentRace = source.currentRace;
            this.previousRace = source.previousRace;
            this.imbuedRace = source.imbuedRace;
            this.potionRace = source.potionRace;
            this.heightValue = source.heightValue;
            this.widthValue = source.widthValue;
            this.raceHandler = this.currentRace.getRace().getRaceHandler(this.getEntity(), this, this.currentRace);
        }

        this.getRaceHandler().copyFrom(source.getRaceHandler(), wasDeath, keepInv);
        if (this.currentRace.compare(source.currentRace)) {
            this.getRaceAttributeController().copyFrom(source.getRaceAttributeController());
        } else {
            this.getRaceAttributeController().clear();
        }
        this.getRaceHandler().initializeState();
        // A respawning player may not have a connection yet. Apply restored race attributes on the next race tick.
        this.getAbilityHandler().copyFrom(source.getAbilityHandler(), wasDeath, keepInv);
        this.scheduleResync();
        DebugHelper.info(() -> "[Entity/Clone] side=" + (EntityHelper.isClientWorld(this.getEntity()) ? "client" : EntityHelper.isServerWorld(this.getEntity()) ? "server" : "missing") + " entity=" + this.getEntity()
                .getEntityId() + " previousEntity=" + source.getEntity()
                .getEntityId() + " dimension=" + this.getEntity().dimension + " death=" + wasDeath + " keepInventory=" + keepInv + " race=" + this.currentRace.getRace()
                .getRegistryName() + " element=" + this.currentRace.getPrimaryElement().getName());
    }

    @Override
    public NBTTagCompound saveToNBT(NBTTagCompound compound) {
        this.getClientInfo().saveInfo(compound);
        compound.setTag("OriginalRace", this.getOriginalRaceCache().saveToNBT(new NBTTagCompound()));
        compound.setTag("ImbuedRace", this.getImbuedRaceCache().saveToNBT(new NBTTagCompound()));
        compound.setTag("PreviousRace", this.getPreviousRaceCache().saveToNBT(new NBTTagCompound()));
        compound.setTag("CurrentRace", this.getCurrentRaceCache().saveToNBT(new NBTTagCompound()));
        compound.setInteger("heightValue", this.getHeightValue());
        compound.setInteger("widthValue", this.getWidthValue());
        compound.setFloat("default_height", this.getDefaultHeight());
        compound.setFloat("default_width", this.getDefaultWidth());
        compound.setBoolean("first_login", this.isFirstLogin());
        compound.setBoolean("fake", this.isFake());
        compound.setBoolean("child", this.isChild());
        this.getRaceHandler().savedNBTData(compound);
        compound.setTag("RaceAttributes", this.getRaceAttributeController().saveToNBT(new NBTTagCompound()));
        this.getAbilityHandler().saveToNBT(compound);
        return compound;
    }

    @Override
    public void loadFromNBT(NBTTagCompound compound) {
        this.getClientInfo().loadInfo(compound);
        boolean changed = false;
        NBTHelper.hasBoolean(compound, "first_login", value -> this.first_login = value);
        NBTHelper.hasTag(compound, "OriginalRace", tag -> this.originalRace = RaceCache.loadFromNBT(tag));
        NBTHelper.hasTag(compound, "ImbuedRace", tag -> this.imbuedRace = RaceCache.loadFromNBT(tag));
        NBTHelper.hasTag(compound, "PreviousRace", tag -> this.previousRace = RaceCache.loadFromNBT(tag));
        if (NBTHelper.hasTagCompound(compound, "CurrentRace")) {
            RaceCache restoredRace = RaceCache.loadFromNBT(compound.getCompoundTag("CurrentRace"));
            // Reuse an unchanged race handler so sync packets do not reset camera smoothing.
            if (this.raceHandler == null || !this.currentRace.compare(restoredRace)) {
                this.currentRace = restoredRace;
                this.raceHandler = this.currentRace.getRace().getRaceHandler(this.getEntity(), this, this.currentRace);
                DebugHelper.info(() -> "[Entity/RestoreHandler] side=" + (EntityHelper.isClientWorld(this.getEntity()) ? "client" : EntityHelper.isServerWorld(this.getEntity()) ? "server" : "missing") + " entity=" + this.getEntity()
                        .getEntityId() + " dimension=" + this.getEntity().dimension + " race=" + this.currentRace.getRace()
                        .getRegistryName() + " element=" + this.currentRace.getPrimaryElement().getName());
            }
            changed = true;
        }
        NBTHelper.hasInteger(compound, "heightValue", value -> this.heightValue = value);
        NBTHelper.hasInteger(compound, "widthValue", value -> this.widthValue = value);
        NBTHelper.hasFloat(compound, "default_height", value -> this.defaultHeight = value);
        NBTHelper.hasFloat(compound, "default_width", value -> this.defaultWidth = value);
        NBTHelper.hasBoolean(compound, "fake", value -> this.isFake = value);
        NBTHelper.hasBoolean(compound, "child", value -> this.isChild = value);
        this.getAbilityHandler().loadDisabledSources(compound);
        this.getRaceHandler().loadNBTData(compound);
        if (changed) {
            this.getRaceAttributeController().loadFromNBT(NBTHelper.getTag(compound, "RaceAttributes"));
            this.raceHandler.initializeState();
        }
        // On login, NBT can load before the player's connection and vanilla attributes are ready.
        // Leave race-modifier cleanup and application to the normal tick path.
        this.getAbilityHandler().loadFromNBT(compound);
    }

    public ClientInfo getClientInfo() {
        return this.clientInfo;
    }

    /** Keeps ClientInfo available to existing render integrations, including chained setter calls. */
    public static class ClientInfo extends RenderMotionInfo {

        @Override
        public ClientInfo setAmplitude(double amplitude) {
            super.setAmplitude(amplitude);
            return this;
        }

        @Override
        public ClientInfo setSmoothedMotion(double smoothedMotion) {
            super.setSmoothedMotion(smoothedMotion);
            return this;
        }

        @Override
        public ClientInfo setTiltX(double tiltX) {
            super.setTiltX(tiltX);
            return this;
        }

        @Override
        public ClientInfo setTiltY(double tiltY) {
            super.setTiltY(tiltY);
            return this;
        }

        @Override
        public ClientInfo setTiltZ(double tiltZ) {
            super.setTiltZ(tiltZ);
            return this;
        }
    }
}
