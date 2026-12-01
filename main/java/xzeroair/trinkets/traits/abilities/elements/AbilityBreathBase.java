package xzeroair.trinkets.traits.abilities.elements;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import xzeroair.trinkets.capabilities.Capabilities;
import xzeroair.trinkets.capabilities.magic.MagicStats;
import xzeroair.trinkets.client.keybinds.ModKeyBindings;
import xzeroair.trinkets.entity.EntityRangedAttack;
import xzeroair.trinkets.traits.abilities.Ability;
import xzeroair.trinkets.traits.abilities.interfaces.IKeyBindInterface;
import xzeroair.trinkets.traits.abilities.interfaces.ITickableAbility;
import xzeroair.trinkets.util.Reference;
import xzeroair.trinkets.util.config.abilities.ConfigAbilityBreath;
import xzeroair.trinkets.util.helpers.EntityHelper;
import xzeroair.trinkets.util.helpers.TranslationHelper;

import javax.annotation.Nullable;

public abstract class AbilityBreathBase extends Ability implements IKeyBindInterface, ITickableAbility {

    // Occasional held-key updates stop breath after a lost release packet, without sending every tick.
    protected static final int HELD_HEARTBEAT_TICKS = 20;
    protected static final int HELD_TIMEOUT_TICKS = 45;

    protected final ConfigAbilityBreath CONFIG;
    protected boolean USE_AFFINITY;

    protected int BREATH_STAGE, BREATH_FREQUENCY;
    protected float COST, DAMAGE;
    protected String[] EFFECTS;
    protected boolean INTERACT_WITH_TERRAIN;
    protected boolean breathHeld;
    protected int lastHeldInputTick;

    public AbilityBreathBase(String registryName, ConfigAbilityBreath config) {
        super(registryName);
        this.USE_AFFINITY = config.USE_AFFINITY;
        this.CONFIG = config;
        this.setAbilityEnabled(config.ENABLED);
        this.COST = config.COST;
        this.DAMAGE = config.DAMAGE;
        this.EFFECTS = config.EFFECTS;
        this.BREATH_FREQUENCY = config.FREQUENCY;
        this.INTERACT_WITH_TERRAIN = config.TERRAIN;
        this.BREATH_STAGE = 0;
    }

    @Override
    @SideOnly(Side.CLIENT)
    protected String addCustomDescriptionTags(TranslationHelper helper, String key, int rendMod, int renderID, int compatID) {
        final TranslationHelper.KeyEntry key1 = new TranslationHelper.OptionEntry("fbcost", true, COST);
        final TranslationHelper.KeyEntry keybind1 = new TranslationHelper.KeyBindEntry("breathkb", ModKeyBindings.RACE_ABILITY.getDisplayName());
        return helper.formatAddVariables(key, renderID, key1, keybind1);
    }

    protected boolean DragonBreath(Entity entity) {
        if (this.isSpectator(entity)) {
            return false;
        }
        if (this.BREATH_STAGE > BREATH_FREQUENCY) {
            this.BREATH_STAGE = 0;
        }
        if (this.BREATH_STAGE == 0) {
            final MagicStats magic = Capabilities.getMagicStats(entity);
            if (magic != null) {
                if (!magic.spendMana(this.COST, this.USE_AFFINITY)) {
                    return false;
                }
            }
            int bcolor = this.getBreathColor(entity);
            final World world = entity.getEntityWorld();
            if (world == null) {
                return false;
            }
            final Vec3d breathOrigin = this.getBreathOrigin(entity);
            final float soundVolume = this.getBreathSoundVolume();
            if ((soundVolume > 0F) && this.shouldPlayBreathSound(entity)) {
                world.playSound((EntityPlayer) null, entity.posX, entity.posY, entity.posZ, this.getBreathSound(), SoundCategory.PLAYERS, soundVolume, this.getBreathSoundPitch());
            }
            if (EntityHelper.isServerWorld(world)) {
                // TODO: Tie the projectile's lifetime to its visual fade.
                final EntityRangedAttack breath = this.configureBreathProjectile(new EntityRangedAttack(entity.getEntityWorld(), (EntityLivingBase) entity, bcolor).setElement(this.getRequiredElement())
                        .setEffects(this.EFFECTS)
                        .setAllowTerrainInteraction(this.INTERACT_WITH_TERRAIN));
                breath.setDamage(this.DAMAGE);
                breath.setPosition(breathOrigin.x, breathOrigin.y, breathOrigin.z);
                breath.shoot(entity, entity.rotationPitch, entity.rotationYaw, 0.0F, 1.5F, 0.0F);
                world.spawnEntity(breath.setColor(bcolor));
            }
        }
        BREATH_STAGE += 1;
        return true;
    }

    protected SoundEvent getBreathSound() {
        return SoundEvents.ENTITY_ENDERDRAGON_SHOOT;
    }

    protected boolean shouldPlayBreathSound(Entity entity) {
        return true;
    }

    protected float getBreathSoundPitch() {
        return this.CONFIG.SOUND_PITCH / ((Reference.random.nextFloat() * 0.4F) + 0.8F);
    }

    protected float getBreathSoundVolume() {
        return this.CONFIG.SOUND_VOLUME;
    }

    protected int getBreathColor(Entity entity) {
        return Capabilities.getEntityProperties(entity, 16711680, (prop, color) -> prop.getRaceHandler()
                .getSecondaryTraitColor());
    }

    protected Vec3d getBreathOrigin(Entity entity) {
        final EntityLivingBase caster = (EntityLivingBase) entity;
        return caster.getPositionEyes(1.0F).add(caster.getLookVec().scale(0.55D)).add(0.0D, -0.15D, 0.0D);
    }

    protected EntityRangedAttack configureBreathProjectile(EntityRangedAttack breath) {
        return breath.setRenderImpactAreaCircle(false);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public String getKey() {
        return ModKeyBindings.RACE_ABILITY.getDisplayName();
    }

    @Override
    @SideOnly(Side.CLIENT)
    public String getAuxKey() {
        return ModKeyBindings.AUX_KEY.getDisplayName();
    }

    @Override
    public boolean onKeyPress(Entity entity, boolean Aux) {
        final MagicStats magic = Capabilities.getMagicStats(entity);
        if ((magic != null) && !magic.canSpendMana(this.COST, this.USE_AFFINITY)) {
            return false;
        }
        if (EntityHelper.isServerWorld(entity)) {
            this.breathHeld = true;
            this.lastHeldInputTick = entity.ticksExisted;
        }
        return true;
    }

    @Override
    public boolean shouldSendHeldInput(int heldDuration) {
        return heldDuration % HELD_HEARTBEAT_TICKS == 0;
    }

    @Override
    public boolean onKeyDown(Entity entity, boolean Aux) {
        final World world = entity.getEntityWorld();
        if (world == null) {
            return false;
        }
        if (EntityHelper.isServerWorld(world)) {
            if (!this.breathHeld) {
                return false;
            }
            this.lastHeldInputTick = entity.ticksExisted;
            return true;
        }
        return this.DragonBreath(entity);
    }

    @Override
    public void tickAbility(EntityLivingBase entity) {
        if (!EntityHelper.isServerWorld(entity) || !this.breathHeld) {
            return;
        }
        if ((entity.ticksExisted - this.lastHeldInputTick > HELD_TIMEOUT_TICKS) || !this.DragonBreath(entity)) {
            this.breathHeld = false;
            this.BREATH_STAGE = 0;
        }
    }

    @Override
    public boolean onKeyRelease(Entity entity, boolean Aux) {
        this.breathHeld = false;
        if (this.BREATH_STAGE != 0) {
            this.BREATH_STAGE = 0;
        }
        return true;
    }

    @Override
    public void loadStorage(NBTTagCompound compound) {
        if (compound.hasKey("COST")) {
            this.COST = compound.getFloat("COST");
        }
        if (compound.hasKey("DAMAGE")) {
            this.DAMAGE = compound.getFloat("DAMAGE");
        }
    }

    @Override
    public void loadDataCache(NBTTagCompound tag) {
        if (tag != null && tag.hasKey("USE_AFFINITY", 1)) {
            this.USE_AFFINITY = tag.getBoolean("USE_AFFINITY");
        }
        if (tag.hasKey("COST")) {
            this.COST = tag.getFloat("COST");
        }
        if (tag.hasKey("DAMAGE")) {
            this.DAMAGE = tag.getFloat("DAMAGE");
        }
    }

    @Nullable
    @Override
    public NBTTagCompound sendAbilityData() {
        NBTTagCompound tag = new NBTTagCompound();
        tag.setFloat("COST", this.COST);
        tag.setFloat("DAMAGE", this.DAMAGE);
        tag.setBoolean("USE_AFFINITY", this.USE_AFFINITY);
        return tag;
    }
}
