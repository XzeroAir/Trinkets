package xzeroair.trinkets.util.rules;

import xzeroair.trinkets.util.helpers.EntityHelper;

import net.minecraft.block.BlockSnow;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.common.util.BlockSnapshot;
import net.minecraftforge.event.ForgeEventFactory;

/** Ground placement for opt-in walking actions. The owner effect state tracks visited positions. */
public class RuleTrail {

    public static boolean isTrail(RuleActions.Node action) {
        return action.type != null && (action.type.equals("fireTrail") || action.type.equals("snowTrail"));
    }

    public static BlockPos position(EntityLivingBase entity) {
        return entity.onGround && !entity.isRiding() ? new BlockPos(entity.posX, entity.getEntityBoundingBox().minY + 0.01D, entity.posZ) : null;
    }

    public static IBlockState placement(RuleActions.Node action, EntityLivingBase entity) {
        BlockPos pos = position(entity);
        World world = entity.world;
        if (pos == null || !world.isBlockLoaded(pos) || !world.isBlockLoaded(pos.down()) || !world.getWorldBorder()
                .contains(pos)) {
            return null;
        }
        IBlockState current = world.getBlockState(pos);
        if (action.type.equals("snowTrail")) {
            if (!Blocks.SNOW_LAYER.canPlaceBlockAt(world, pos)) {
                return null;
            }
            if (current.getBlock() == Blocks.SNOW_LAYER) {
                int layers = current.getValue(BlockSnow.LAYERS);
                return action.accumulate && layers < 8 ? current.withProperty(BlockSnow.LAYERS, layers + 1) : null;
            }
            return world.isAirBlock(pos) ? Blocks.SNOW_LAYER.getDefaultState() : null;
        }
        return world.isAirBlock(pos) && world.isSideSolid(pos.down(), EnumFacing.UP) && Blocks.FIRE.canPlaceBlockAt(world, pos) ? Blocks.FIRE.getDefaultState() : null;
    }

    public static boolean available(RuleActions.Node action, EntityLivingBase entity) {
        return placement(action, entity) != null;
    }

    public static boolean execute(RuleActions.Node action, EntityLivingBase entity) {
        final World world = EntityHelper.getWorld(entity);
        if (!EntityHelper.isServerWorld(world)) {
            return false;
        }
        BlockPos pos = position(entity);
        IBlockState state = placement(action, entity);
        if (pos == null || state == null) {
            return false;
        }
        if (entity instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer) entity;
            if (!world.isBlockModifiable(player, pos) || !player.canPlayerEdit(pos, EnumFacing.UP, ItemStack.EMPTY)) {
                return false;
            }
        } else if (!ForgeEventFactory.getMobGriefingEvent(world, entity)) {
            return false;
        }
        BlockSnapshot before = BlockSnapshot.getBlockSnapshot(world, pos);
        if (!world.setBlockState(pos, state, 2)) {
            return false;
        }
        if (ForgeEventFactory.onBlockPlace(entity, before, EnumFacing.UP).isCanceled()) {
            before.restore(true, false);
            return false;
        }
        world.notifyNeighborsOfStateChange(pos, state.getBlock(), false);
        return true;
    }
}
