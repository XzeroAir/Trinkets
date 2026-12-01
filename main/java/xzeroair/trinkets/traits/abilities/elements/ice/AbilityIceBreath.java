package xzeroair.trinkets.traits.abilities.elements.ice;

import net.minecraft.entity.Entity;
import net.minecraft.util.SoundEvent;
import xzeroair.trinkets.init.ModSounds;
import xzeroair.trinkets.traits.abilities.elements.AbilityBreathBase;
import xzeroair.trinkets.util.TrinketsConfig;
import xzeroair.trinkets.util.TrinketsRegistryNames;
import xzeroair.trinkets.util.config.abilities.ConfigAbilityBreath;
import xzeroair.trinkets.util.helpers.EntityHelper;

public class AbilityIceBreath extends AbilityBreathBase {

    // The gusts sound better with a little overlap while holding ice breath.
    private static int WIND_SOUND_COOLDOWN_TICKS = 16;
    private int lastWindSoundTick = -1;

    public AbilityIceBreath() {
        this(TrinketsConfig.SERVER.ABILITIES.ICE_BREATH);
    }

    public AbilityIceBreath(ConfigAbilityBreath config) {
        super(TrinketsRegistryNames.ModAbilities.BREATH_ICE, config);
    }

    @Override
    protected SoundEvent getBreathSound() {
        return ModSounds.iceBreath;
    }

    @Override
    protected boolean shouldPlayBreathSound(Entity entity) {
        if (!EntityHelper.isServerWorld(entity)) {
            return false;
        }
        final int tick = entity.ticksExisted;
        if ((this.lastWindSoundTick >= 0) && (tick >= this.lastWindSoundTick) && ((tick - this.lastWindSoundTick) < WIND_SOUND_COOLDOWN_TICKS)) {
            return false;
        }
        this.lastWindSoundTick = tick;
        return true;
    }

    @Override
    protected float getBreathSoundPitch() {
        return this.CONFIG.SOUND_PITCH;
    }

    @Override
    protected float getBreathSoundVolume() {
        return this.CONFIG.SOUND_VOLUME * 0.4F;
    }
}
