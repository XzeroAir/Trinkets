package xzeroair.trinkets.util.compat.wizardry;

import electroblob.wizardry.item.ItemWand;
import electroblob.wizardry.util.WandHelper;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumHand;
import xzeroair.trinkets.Trinkets;
import xzeroair.trinkets.capabilities.Capabilities;
import xzeroair.trinkets.capabilities.magic.MagicStats;
import xzeroair.trinkets.util.TrinketsConfig;
import xzeroair.trinkets.util.helpers.DebugHelper;
import xzeroair.trinkets.util.helpers.EntityHelper;

/** Observe wand use even when the optional payment Mixin did not apply. */
public class WizardryCompatDiagnostics {

    public static void onWandUse(EntityLivingBase entity, ItemStack stack, EnumHand hand) {
        if (!Trinkets.MOD_COMPAT.Wizardry || stack.isEmpty() || !DebugHelper.isEnabled(DebugHelper.Mode.INFO)) {
            return;
        }
        Bridge.onWandUse(entity, stack, hand);
    }

    private static class Bridge {

        private static void onWandUse(EntityLivingBase entity, ItemStack stack, EnumHand hand) {
            if (!(stack.getItem() instanceof ItemWand)) {
                return;
            }
            DebugHelper.info(() -> {
                ItemWand wand = (ItemWand) stack.getItem();
                MagicStats magic = Capabilities.getMagicStats(entity);
                boolean client = EntityHelper.isClientWorld(entity);
                String policy = client ? "syncedPlayerMana=" + TrinketsConfig.getClientStore().WIZARDRY_PLAYER_MANA
                                       : "compat=" + TrinketsConfig.compat.WIZARDRY + ", hooks=" + TrinketsConfig.EXPERIMENTAL_MIXINS.WIZARDRY
                                        + ", playerMana=" + TrinketsConfig.SERVER.MAGIC.COMPATIBILITY.WIZARDRY.PLAYER_MANA;
                return "Wizardry wand use [" + (client ? "client" : "server") + "]: player=" + entity.getName()
                        + ", hand=" + hand + ", item=" + stack.getItem().getRegistryName()
                        + ", spell=" + WandHelper.getCurrentSpell(stack).getRegistryName()
                        + ", hookApplied=" + (stack.getItem() instanceof IWizardryMana) + ", " + policy
                        + ", magicCapability=" + (magic != null) + ", usesPlayerMana=" + WizardryWandManaCompat.usesPlayerMana(entity, stack)
                        + ", MP=" + (magic == null ? "unavailable" : magic.getMana() + "/" + magic.getMaxMana())
                        + ", MPperBaseCost=" + (magic == null ? "unavailable" : magic.getManaCost(1F))
                        + ", wandMana=" + wand.getMana(stack) + "/" + wand.getManaCapacity(stack);
            });
        }
    }
}
