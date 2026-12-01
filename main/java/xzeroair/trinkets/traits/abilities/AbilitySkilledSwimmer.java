package xzeroair.trinkets.traits.abilities;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import xzeroair.trinkets.capabilities.race.EntityProperties;
import xzeroair.trinkets.traits.abilities.interfaces.IMiningAbility;
import xzeroair.trinkets.traits.abilities.interfaces.ITickableAbility;
import xzeroair.trinkets.util.TrinketsConfig;
import xzeroair.trinkets.util.TrinketsRegistryNames;
import xzeroair.trinkets.util.compat.SwimmingSizeCompat;
import xzeroair.trinkets.util.config.abilities.ConfigAbilitySkilledSwimmer;
import xzeroair.trinkets.util.helpers.EntityHelper;
import xzeroair.trinkets.util.helpers.SwimmingMotionHelper;

public class AbilitySkilledSwimmer extends Ability implements ITickableAbility, IMiningAbility {

    protected ConfigAbilitySkilledSwimmer CONFIG;

    public AbilitySkilledSwimmer() {
        this(TrinketsConfig.SERVER.ABILITIES.SKILLED_SWIMMER);
    }

    public AbilitySkilledSwimmer(ConfigAbilitySkilledSwimmer config) {
        super(TrinketsRegistryNames.ModAbilities.SKILLED_SWIMMER);
        this.CONFIG = config;
        this.setAbilityEnabled(config.ENABLED);
    }

    @Override
    public void tickAbility(EntityLivingBase entity) {
        final World world = entity.getEntityWorld();
        if (world == null) {
            return;
        }
        if (SwimmingSizeCompat.hasExternalSwimmingMod() || this.isSpectator(entity) || this.isCreativeFlying(entity)) {
            return;
        }
        final BlockPos bodyPosition = entity.getPosition();
        final IBlockState bodyBlock = world.getBlockState(bodyPosition);
        final Block block = bodyBlock.getBlock();
        if ((entity.isInWater() || entity.isInLava()) && (block != Blocks.AIR)) {
            final EntityProperties properties = this.getAbilityHolder().getHandler().getParentProperties();
            final boolean globalSwimmingEnabled = EntityHelper.isClientWorld(world) ? TrinketsConfig.getClientStore().SWIMMING : EntityHelper.isServerWorld(world) && TrinketsConfig.SERVER.MISC.SWIMMING;
            // The global handler owns upright and sprint motion when enabled.
            if (!globalSwimmingEnabled) {
                if (!this.CONFIG.OLD_TWEAKS) {
                    SwimmingMotionHelper.applyDirectional(entity, properties);
                } else {
                    SwimmingMotionHelper.apply(entity, properties.getKeybindHandler(), this.CONFIG.OLD_TWEAKS);
                }
            }
        }
    }
}
