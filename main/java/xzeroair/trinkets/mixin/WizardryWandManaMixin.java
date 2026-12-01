package xzeroair.trinkets.mixin;

import electroblob.wizardry.data.WizardData;
import electroblob.wizardry.item.ItemWand;
import electroblob.wizardry.spell.Spell;
import electroblob.wizardry.util.SpellModifiers;
import electroblob.wizardry.util.WandHelper;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumHand;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import xzeroair.trinkets.util.compat.wizardry.IWizardryMana;
import xzeroair.trinkets.util.compat.wizardry.WizardryWandManaCompat;

@Pseudo
@Mixin(targets = "electroblob.wizardry.item.ItemWand", remap = false)
public abstract class WizardryWandManaMixin implements IWizardryMana {

    @Shadow(remap = false)
    protected static int getDistributedCost(int cost, int count) {
        throw new AssertionError();
    }

    @Unique
    private int trinkets_manaCost(Spell spell, int count, SpellModifiers modifiers) {
        int cost = (int) (spell.getCost() * modifiers.get(SpellModifiers.COST) + 0.1F);
        return spell.isContinuous ? getDistributedCost(cost, count) : cost;
    }

    // Bypass only stored-wand affordability; the original tier, cooldown and event checks still run.
    @Redirect(method = "canCast", at = @At(value = "INVOKE", target = "Lelectroblob/wizardry/item/ItemWand;getMana(Lnet/minecraft/item/ItemStack;)I"), remap = false)
    private int trinkets_castingMana(ItemWand wand, ItemStack stack, ItemStack castingStack, Spell spell,
            EntityPlayer player, EnumHand hand, int count, SpellModifiers modifiers) {
        return WizardryWandManaCompat.usesPlayerMana(player, stack) ? Integer.MAX_VALUE : wand.getMana(stack);
    }

    @Inject(method = "canCast", at = @At("RETURN"), cancellable = true, remap = false)
    private void trinkets_canPay(ItemStack stack, Spell spell, EntityPlayer player, EnumHand hand,
            int count, SpellModifiers modifiers, CallbackInfoReturnable<Boolean> result) {
        if (result.getReturnValueZ() && WizardryWandManaCompat.usesPlayerMana(player, stack)
                && !WizardryWandManaCompat.canSpend(player, this.trinkets_manaCost(spell, count, modifiers))) {
            result.setReturnValue(false);
        }
    }

    @Redirect(method = "cast", at = @At(value = "INVOKE", target = "Lelectroblob/wizardry/spell/Spell;cast(Lnet/minecraft/world/World;Lnet/minecraft/entity/player/EntityPlayer;Lnet/minecraft/util/EnumHand;ILelectroblob/wizardry/util/SpellModifiers;)Z"), remap = false)
    private boolean trinkets_payForSpell(Spell spell, World world, EntityPlayer player, EnumHand hand,
            int count, SpellModifiers modifiers, ItemStack stack, Spell castingSpell,
            EntityPlayer caster, EnumHand castingHand, int castingCount, SpellModifiers castingModifiers) {
        return WizardryWandManaCompat.cast(player, stack, this.trinkets_manaCost(spell, count, modifiers),
                () -> spell.cast(world, player, hand, count, modifiers));
    }

    @Redirect(method = "cast", at = @At(value = "INVOKE", target = "Lelectroblob/wizardry/item/ItemWand;consumeMana(Lnet/minecraft/item/ItemStack;ILnet/minecraft/entity/EntityLivingBase;)V"), remap = false)
    private void trinkets_keepWandCharge(ItemWand wand, ItemStack stack, int cost, EntityLivingBase caster) {
        if (!WizardryWandManaCompat.usesPlayerMana(caster, stack)) {
            wand.consumeMana(stack, cost, caster);
        }
    }

    @Redirect(method = {
            "onPlayerStoppedUsing",
            "func_77615_a"
    }, at = @At(value = "INVOKE", target = "Lelectroblob/wizardry/item/ItemWand;getMana(Lnet/minecraft/item/ItemStack;)I"), remap = false)
    private int trinkets_finishingMana(ItemWand wand, ItemStack stack, ItemStack castingStack,
            World world, EntityLivingBase caster, int timeLeft) {
        if (!WizardryWandManaCompat.usesPlayerMana(caster, stack)) {
            return wand.getMana(stack);
        }
        EntityPlayer player = (EntityPlayer) caster;
        Spell spell = WandHelper.getCurrentSpell(stack);
        WizardData data = WizardData.get(player);
        SpellModifiers modifiers = data != null ? data.itemCastingModifiers : wand.calculateModifiers(stack, player, spell);
        int count = stack.getMaxItemUseDuration() - timeLeft;
        return WizardryWandManaCompat.canSpend(player, this.trinkets_manaCost(spell, count, modifiers)) ? Integer.MAX_VALUE : -1;
    }
}
