package xzeroair.trinkets.util.compat.iceandfire.crafting.conditions;

import com.google.gson.JsonObject;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.crafting.IIngredientFactory;
import net.minecraftforge.common.crafting.JsonContext;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import xzeroair.trinkets.Trinkets;
import xzeroair.trinkets.util.recipes.IngredientNever;
import xzeroair.trinkets.util.recipes.NBTIngredient;

public class DragonSkullIngredientFactory implements IIngredientFactory {

    @Override
    public Ingredient parse(final JsonContext context, final JsonObject json) {
        final String itemName = context.appendModId(JsonUtils.getString(json, "item", "iceandfire:dragon_skull"));
        final Item item = ForgeRegistries.ITEMS.getValue(new ResourceLocation(itemName));
        // Fire Dragon skull
        ItemStack stack = new ItemStack(item);
        return Trinkets.MOD_COMPAT.IceAndFire ? NBTIngredient.fromStacks(stack) : IngredientNever.EMPTY;
    }
}
