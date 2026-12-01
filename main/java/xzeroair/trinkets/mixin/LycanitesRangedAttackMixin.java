package xzeroair.trinkets.mixin;

import com.lycanitesmobs.core.entity.BaseCreatureEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.EntityThrowable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import xzeroair.trinkets.util.compat.lycanitesmobs.LycanitesCompat;
import xzeroair.trinkets.util.compat.lycanitesmobs.LycanitesSplitAttack;

@Pseudo
@Mixin(targets = {
        "com.lycanitesmobs.core.entity.BaseProjectileEntity",
        "com.lycanitesmobs.core.entity.EntityProjectileLaser",
        "com.lycanitesmobs.core.info.projectile.behaviours.ProjectileBehaviourLaser"
}, remap = false)
public abstract class LycanitesRangedAttackMixin {

    // Wrap the call, rather than HEAD/RETURN hooks, so thrown and nested attacks clean up correctly.
    @Redirect(method = {
            "onImpact(Lnet/minecraft/util/math/RayTraceResult;)V",
            "func_70184_a(Lnet/minecraft/util/math/RayTraceResult;)V",
            "updateDamage(Lnet/minecraft/entity/Entity;)Z",
            "updateDamage(Lcom/lycanitesmobs/core/entity/BaseProjectileEntity;Lnet/minecraft/entity/Entity;)Z"
    }, at = @At(value = "INVOKE", target = "Lcom/lycanitesmobs/core/entity/BaseCreatureEntity;doRangedDamage(Lnet/minecraft/entity/Entity;Lnet/minecraft/entity/projectile/EntityThrowable;FZ)Z"), remap = false)
    private boolean reactToRangedAttack(BaseCreatureEntity attacker, Entity target, EntityThrowable projectile, float damage, boolean noPierce) {
        if (!LycanitesCompat.isModEnabled()) {
            return attacker.doRangedDamage(target, projectile, damage, noPierce);
        }
        float totalDamage = (float) (damage * (attacker.creatureStats.getDamage() / 2));
        return LycanitesSplitAttack.run(target, attacker, projectile, totalDamage, () -> attacker.doRangedDamage(target, projectile, damage, noPierce));
    }
}
