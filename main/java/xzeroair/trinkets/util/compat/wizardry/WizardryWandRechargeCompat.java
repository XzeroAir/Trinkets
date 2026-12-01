package xzeroair.trinkets.util.compat.wizardry;

import electroblob.wizardry.item.IManaStoringItem;
import electroblob.wizardry.item.ItemWand;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumHand;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;
import xzeroair.trinkets.Trinkets;
import xzeroair.trinkets.capabilities.Capabilities;
import xzeroair.trinkets.capabilities.magic.MagicStats;
import xzeroair.trinkets.util.TrinketsConfig;
import xzeroair.trinkets.util.config.compat.ConfigWizardryCompat;
import xzeroair.trinkets.util.helpers.DebugHelper;
import xzeroair.trinkets.util.helpers.EntityHelper;

/** Recharges held wands from player mana on the server when enabled. */
public final class WizardryWandRechargeCompat {

    private WizardryWandRechargeCompat() {
    }

    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        EntityPlayer player = event.player;
        if (!Trinkets.MOD_COMPAT.Wizardry || event.phase != TickEvent.Phase.END || event.side != Side.SERVER || !EntityHelper.isServerWorld(player)) {
            return;
        }
        ConfigWizardryCompat config = TrinketsConfig.SERVER.MAGIC.COMPATIBILITY.WIZARDRY;
        if (!TrinketsConfig.compat.WIZARDRY || !config.recharge_enabled || config.wand_mana_per_pulse <= 0 || config.ticks_per_pulse <= 0
                || player.ticksExisted % config.ticks_per_pulse != 0 || !player.isEntityAlive()) {
            return;
        }
        Bridge.pulse(player, config);
    }

    /** Optional API linkage stays behind the cached mod-presence check. */
    private static class Bridge {

        static void pulse(EntityPlayer player, ConfigWizardryCompat config) {
            MagicStats stats = Capabilities.getMagicStats(player);
            if (stats == null) {
                return;
            }
            if (!recharge(player, EnumHand.MAIN_HAND, stats, config)) {
                recharge(player, EnumHand.OFF_HAND, stats, config);
            }
        }

        private static boolean recharge(EntityPlayer player, EnumHand hand, MagicStats stats, ConfigWizardryCompat config) {
            ItemStack held = player.getHeldItem(hand);
            if (held.isEmpty() || !(held.getItem() instanceof ItemWand)
                    || (player.isHandActive() && player.getActiveHand() == hand)
                    || WizardryWandManaCompat.usesPlayerMana(player, held)) {
                return false;
            }
            IManaStoringItem wand = (IManaStoringItem) held.getItem();
            ItemStack snapshot = held.copy();
            ItemStack staged = held.copy();
            int accepted;
            int points;
            try {
                int before = wand.getMana(held);
                int capacity = wand.getManaCapacity(held);
                if (before < 0 || capacity <= before) {
                    return false;
                }
                points = affordablePoints(stats, Math.min(config.wand_mana_per_pulse, capacity - before));
                if (points <= 0) {
                    return false;
                }
                // Wizardry's recharge method returns void, so measure the change on a stack copy.
                wand.rechargeMana(staged, points);
                int after = wand.getMana(staged);
                if (after <= before) {
                    return false;
                }
                accepted = after - before;
                if (accepted > points || wand.getManaCapacity(staged) != capacity
                        || after > capacity || staged.getItem() != held.getItem()
                        || staged.getCount() != held.getCount()) {
                    return false;
                }
            } catch (RuntimeException rejected) {
                // An optional ItemWand implementation failed; the live stack and player mana are untouched.
                return false;
            }
            // Validate, spend mana once, and replace the held stack without dispatching events between them.
            float manaBefore = stats.getMana();
            if (player.getHeldItem(hand) != held || !ItemStack.areItemStacksEqual(held, snapshot)
                    || WizardryWandManaCompat.usesPlayerMana(player, held)
                    || !stats.spendMana(accepted, false)) {
                return false;
            }
            player.setHeldItem(hand, staged);
            player.inventory.markDirty();
            DebugHelper.info(() -> "Wizardry recharge: player=" + player.getName() + ", hand=" + hand + ", wandManaAdded=" + accepted
                    + ", MPbefore=" + manaBefore + ", MPafter=" + stats.getMana());
            return true;
        }

        private static int affordablePoints(MagicStats stats, int limit) {
            int low = 0;
            int high = limit;
            while (low < high) {
                int middle = low + (int) (((long) high - low + 1L) / 2L);
                if (stats.canSpendMana(middle, false)) {
                    low = middle;
                } else {
                    high = middle - 1;
                }
            }
            return low;
        }
    }
}
