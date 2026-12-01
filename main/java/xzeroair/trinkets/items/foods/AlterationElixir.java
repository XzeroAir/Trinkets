package xzeroair.trinkets.items.foods;

import net.minecraft.client.renderer.block.model.ModelBakery;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumAction;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.NonNullList;
import net.minecraft.world.World;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import xzeroair.trinkets.capabilities.Capabilities;
import xzeroair.trinkets.items.base.FoodBase;
import xzeroair.trinkets.races.EntityRacePropertiesHandler;
import xzeroair.trinkets.util.Reference;

import javax.annotation.Nonnull;

public class AlterationElixir extends FoodBase {

    public AlterationElixir(String name) {
        super(name, 0, 0F);
        this.setAlwaysEdible();
        this.setHasSubtypes(true);
        this.setMaxDamage(0);
        this.setUUID("9d012018-b737-4368-b942-b196c0cc2687");
    }

    @Override
    public int getMaxItemUseDuration(@Nonnull ItemStack stack) {
        return 16;
    }

    @Override
    public EnumAction getItemUseAction(@Nonnull ItemStack stack) {
        return EnumAction.DRINK;
    }

    @Override
    public String getTranslationKey(@Nonnull ItemStack stack) {
        return super.getTranslationKey(stack) + "." + this.getColorName(stack.getMetadata());
    }

    protected String getColorName(int gender) {
        switch (gender) {
            case 1:
                return "blue";
            case 2:
                return "pink";
            default:
                return "grey";
        }
    }

    @Override
    public void getSubItems(@Nonnull CreativeTabs tab, @Nonnull NonNullList<ItemStack> items) {
        if (this.isInCreativeTab(tab)) {
            for (int gender = 0; gender <= 2; gender++) {
                items.add(new ItemStack(this, 1, gender));
            }
        }
    }

    protected boolean canChangeGender(@Nonnull ItemStack stack, @Nonnull EntityLivingBase entity) {
        final int gender = stack.getMetadata();
        if ((gender < 0) || (gender > 2)) {
            return false;
        }
        return Capabilities.getEntityProperties(entity, false, (properties, result) -> properties.getRaceHandler()
                .getGender() != gender);
    }

    @Override
    public ActionResult<ItemStack> onItemRightClick(@Nonnull World world, @Nonnull EntityPlayer player, @Nonnull EnumHand hand) {
        final ItemStack stack = player.getHeldItem(hand);
        if (!this.canChangeGender(stack, player)) {
            return new ActionResult<>(EnumActionResult.FAIL, stack);
        }
        return super.onItemRightClick(world, player, hand);
    }

    @Override
    public ItemStack onItemUseFinish(@Nonnull ItemStack stack, @Nonnull World world, @Nonnull EntityLivingBase entity) {
        if (!(entity instanceof EntityPlayer) || !this.canChangeGender(stack, entity)) {
            return stack;
        }
        final EntityPlayer player = (EntityPlayer) entity;
        final ItemStack original = player.capabilities.isCreativeMode ? stack.copy() : ItemStack.EMPTY;
        if (!world.isRemote) {
            Capabilities.getEntityProperties(player, properties -> {
                final EntityRacePropertiesHandler handler = properties.getRaceHandler();
                handler.setGender(stack.getMetadata());
                handler.savedNBTData(properties.getTag());
                properties.scheduleResync();
            });
        }
        final ItemStack result = super.onItemUseFinish(stack, world, entity);
        return original.isEmpty() ? result : original;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerModels() {
        final ModelResourceLocation[] models = new ModelResourceLocation[3];
        for (int gender = 0; gender <= 2; gender++) {
            final String name = Reference.RESOURCE_PREFIX + "gender_elixir_" + this.getColorName(gender);
            models[gender] = new ModelResourceLocation(name, "inventory");
        }
        ModelBakery.registerItemVariants(this, models);
        ModelLoader.setCustomMeshDefinition(this, stack -> {
            final int gender = stack.getMetadata();
            return models[gender >= 0 && gender <= 2 ? gender : 0];
        });
    }
}
