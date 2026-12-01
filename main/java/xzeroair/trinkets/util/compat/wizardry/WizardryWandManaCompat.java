package xzeroair.trinkets.util.compat.wizardry;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import xzeroair.trinkets.capabilities.Capabilities;
import xzeroair.trinkets.capabilities.magic.MagicStats;
import xzeroair.trinkets.util.TrinketsConfig;
import xzeroair.trinkets.util.helpers.DebugHelper;
import xzeroair.trinkets.util.helpers.EntityHelper;

import java.util.function.BooleanSupplier;

/** Pays Wizardry wand costs from player mana. */
public class WizardryWandManaCompat {

    public static boolean usesPlayerMana(EntityLivingBase entity, ItemStack stack) {
        if (!(entity instanceof EntityPlayer) || stack.isEmpty()
                || !(stack.getItem() instanceof IWizardryMana)) {
            return false;
        }
        boolean enabled = EntityHelper.isClientWorld(entity) ? TrinketsConfig.getClientStore().WIZARDRY_PLAYER_MANA
                                                             : EntityHelper.isServerWorld(entity) && TrinketsConfig.compat.WIZARDRY && TrinketsConfig.EXPERIMENTAL_MIXINS.WIZARDRY
                                  && TrinketsConfig.SERVER.MAGIC.COMPATIBILITY.WIZARDRY.PLAYER_MANA;
        return enabled && Capabilities.getMagicStats(entity) != null;
    }

    public static boolean canSpend(EntityLivingBase entity, float cost) {
        MagicStats magic = Capabilities.getMagicStats(entity);
        boolean affordable = magic != null && magic.canSpendMana(cost);
        if (!affordable && EntityHelper.isServerWorld(entity)) {
            DebugHelper.info(() -> "Wizardry affordability refused: player=" + entity.getName() + ", baseCost=" + cost
                    + ", MP=" + (magic == null ? "unavailable" : magic.getMana()));
        }
        return affordable;
    }

    /** Reserve before effects run; failed casts return only this invocation's payment. */
    public static boolean cast(EntityLivingBase entity, ItemStack stack, float cost, BooleanSupplier cast) {
        if (!usesPlayerMana(entity, stack) || !EntityHelper.isServerWorld(entity)) {
            return cast.getAsBoolean();
        }
        MagicStats magic = Capabilities.getMagicStats(entity);
        float before = magic.getMana();
        int timeout = (int) magic.getManaRegenTimeout();
        if (!magic.spendMana(cost)) {
            DebugHelper.info(() -> "Wizardry payment refused: player=" + entity.getName() + ", baseCost=" + cost + ", MP=" + before);
            return false;
        }
        float reserved = magic.getMana();
        double reservedTimeout = magic.getManaRegenTimeout();
        boolean success = false;
        try {
            success = cast.getAsBoolean();
            return success;
        } finally {
            if (!success) {
                // Do not erase a successful nested payment or an explicit cooldown change.
                boolean unchanged = magic.getMana() == reserved && magic.getManaRegenTimeout() == reservedTimeout;
                magic.addMana(before - reserved);
                if (unchanged) {
                    magic.setManaRegenTimeout(timeout);
                }
            }
            if (cost > 0F) {
                String result = success ? "committed" : "refunded";
                DebugHelper.info(() -> "Wizardry payment " + result + ": player=" + entity.getName() + ", baseCost=" + cost + ", reservedMP=" + (before - reserved)
                        + ", MPbefore=" + before + ", MPafter=" + magic.getMana());
            }
        }
    }
}
