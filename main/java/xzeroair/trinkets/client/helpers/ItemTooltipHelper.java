package xzeroair.trinkets.client.helpers;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.minecraftforge.oredict.OreDictionary;
import xzeroair.trinkets.capabilities.Capabilities;
import xzeroair.trinkets.races.EntityRacePropertiesHandler;
import xzeroair.trinkets.util.ConstantsLang;
import xzeroair.trinkets.util.TrinketsConfig;
import xzeroair.trinkets.util.config.ConfigHelper;
import xzeroair.trinkets.util.config.ConfigHelper.ConfigEquipmentObject;
import xzeroair.trinkets.util.config.ConfigHelper.MPRecoveryItem;
import xzeroair.trinkets.util.config.race.ConfigRaceEquipmentWeight;
import xzeroair.trinkets.util.helpers.EntityHelper;

import java.util.List;

@SideOnly(Side.CLIENT)
public class ItemTooltipHelper {

    public static void addTooltip(EntityPlayer player, ItemStack stack, List<String> tooltip) {
        if (player == null || EntityHelper.getWorld(player) == null || stack.isEmpty()) {
            return;
        }
        if (TrinketsConfig.CLIENT.debug.showOreDictEntries) {
            for (final int ore : OreDictionary.getOreIDs(stack)) {
                tooltip.add(OreDictionary.getOreName(ore));
            }
        }
        final boolean showMaterial = TrinketsConfig.CLIENT.debug.debugArmorMaterials;
        if (showMaterial) {
            final String itemType = ConfigEquipmentObject.getItemType(stack);
            if (!itemType.isEmpty()) {
                final String material = ConfigEquipmentObject.getItemMaterial(stack).toLowerCase();
                if (!material.isEmpty()) {
                    tooltip.add(material);
                }
            }
        }
        final EntityRacePropertiesHandler race = Capabilities.getEntityProperties(player, null, (prop, rtn) -> prop.getRaceHandler());
        if (race != null) {
            final ConfigRaceEquipmentWeight config = race.getEquipmentWeightConfig();
            if (config != null && config.ENABLED) {
                addEquipmentWeightTooltip(race, stack, tooltip);
            }
        }
        if (TrinketsConfig.SERVER.MAGIC.mana_enabled) {
            addManaRecoveryTooltip(stack, tooltip);
        }
    }

    protected static void addEquipmentWeightTooltip(EntityRacePropertiesHandler race, ItemStack stack, List<String> tooltip) {
        final Item item = stack.getItem();
        if (item instanceof ItemArmor) {
            final ConfigEquipmentObject entry = race.getEquipmentWeightEntry(stack, ((ItemArmor) item).armorType);
            if (entry != null) {
                final String color = entry.getEquipmentWeight() > 0 ? "" + TextFormatting.RED : "" + TextFormatting.BLUE;
                tooltip.add(new TextComponentTranslation(ConstantsLang.TOOLTIP_WEIGHT).getFormattedText() + " " + color + entry.getEquipmentWeight());
            }
            return;
        }
        final ConfigEquipmentObject main = race.getEquipmentWeightEntry(stack, EntityEquipmentSlot.MAINHAND);
        final ConfigEquipmentObject off = race.getEquipmentWeightEntry(stack, EntityEquipmentSlot.OFFHAND);
        final double mainWeight = main == null ? 0 : main.getEquipmentWeight();
        final double offWeight = off == null ? 0 : off.getEquipmentWeight();
        if (mainWeight == 0 && offWeight == 0) {
            return;
        }
        final String mainColor = mainWeight > 0 ? "" + TextFormatting.RED : "" + TextFormatting.BLUE;
        final String offColor = offWeight > 0 ? "" + TextFormatting.RED : "" + TextFormatting.BLUE;
        String weightLabel = new TextComponentTranslation(ConstantsLang.TOOLTIP_WEIGHT).getFormattedText();
        if (mainWeight == offWeight) {
            tooltip.add(weightLabel + " " + mainColor + mainWeight);
        } else {
            if (mainWeight != 0) {
                tooltip.add(weightLabel + " " + mainColor + mainWeight + " - " + new TextComponentTranslation(ConstantsLang.TOOLTIP_MAINHAND).getFormattedText());
            }
            if (offWeight != 0) {
                tooltip.add(weightLabel + " " + offColor + offWeight + " - " + new TextComponentTranslation(ConstantsLang.TOOLTIP_OFFHAND).getFormattedText());
            }
        }
    }

    protected static void addManaRecoveryTooltip(ItemStack stack, List<String> tooltip) {
        try {
            final MPRecoveryItem recoveryItem = ConfigHelper.TrinketConfigStorage.getRecoveryItem(stack);
            if ((recoveryItem != null) && (recoveryItem.getAmount() != 0F)) {
                final float amount = recoveryItem.getAmount();
                final float displayAmount = amount < 0 ? -amount : amount;
                final String additive = amount > 0 ? TextFormatting.DARK_AQUA + "+" : TextFormatting.DARK_RED + "-";
                if (recoveryItem.isMultiplied()) {
                    tooltip.add(additive + displayAmount + "% MP");
                } else {
                    tooltip.add(additive + displayAmount + " MP");
                }
            }
        } catch (final Exception e) {
            e.printStackTrace();
        }
    }
}
