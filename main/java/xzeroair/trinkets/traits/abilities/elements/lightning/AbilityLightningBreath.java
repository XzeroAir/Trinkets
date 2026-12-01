package xzeroair.trinkets.traits.abilities.elements.lightning;

import net.minecraft.init.SoundEvents;
import net.minecraft.util.SoundEvent;
import xzeroair.trinkets.traits.abilities.elements.AbilityBreathBase;
import xzeroair.trinkets.util.TrinketsConfig;
import xzeroair.trinkets.util.TrinketsRegistryNames;
import xzeroair.trinkets.util.config.abilities.ConfigAbilityBreath;

public class AbilityLightningBreath extends AbilityBreathBase {

    public AbilityLightningBreath() {
        this(TrinketsConfig.SERVER.ABILITIES.LIGHTNING_BREATH);
    }

    public AbilityLightningBreath(ConfigAbilityBreath config) {
        super(TrinketsRegistryNames.ModAbilities.BREATH_LIGHTNING, config);
    }

    @Override
    protected SoundEvent getBreathSound() {
        return SoundEvents.BLOCK_REDSTONE_TORCH_BURNOUT;
    }

    @Override
    protected float getBreathSoundPitch() {
        return this.CONFIG.SOUND_PITCH;
    }
}
