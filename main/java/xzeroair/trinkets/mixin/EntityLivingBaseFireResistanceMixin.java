package xzeroair.trinkets.mixin;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.DamageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import xzeroair.trinkets.events.DamageModifierEventHandler;
import xzeroair.trinkets.util.interfaces.IManagedFireResistance;

@Mixin(EntityLivingBase.class)
public abstract class EntityLivingBaseFireResistanceMixin implements IManagedFireResistance {

    // Skip only the early potion check; the attack still counts as fire damage.
    @Redirect(method = "attackEntityFrom", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/DamageSource;isFireDamage()Z", ordinal = 0))
    private boolean useManagedFireResistance(DamageSource source) {
        return source.isFireDamage() && !DamageModifierEventHandler.hasManagedFireResistance((EntityLivingBase) (Object) this, source);
    }
}
