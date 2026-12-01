package xzeroair.trinkets.traits.abilities.interfaces;

import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.List;

public interface IMiningAbility extends IAbilityInterface {


    // BreakSpeed can be canceled or have its mining speed changed.
    default float breakingBlock(EntityLivingBase entity, IBlockState state, BlockPos pos, float originalSpeed, float newSpeed) {
        return newSpeed;
    }

    // BreakEvent can be canceled or have its experience drop changed.
    default int brokeBlock(EntityLivingBase entity, World world, IBlockState state, BlockPos pos, int expToDrop) {
        return expToDrop;
    }

    // HarvestDropsEvent allows changing drop chance, but cannot be canceled.
    default float blockDrops(EntityLivingBase entity, World world, IBlockState state, BlockPos pos, List<ItemStack> drops, float dropChance, boolean silkTouching, int fortuneLevel) {
        return dropChance;
    }

}
