package xzeroair.trinkets.mixin;

import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;
import xzeroair.trinkets.util.interfaces.IProjectileItem;

@Mixin(EntityArrow.class)
public interface ArrowStackMixin extends IProjectileItem {

    @Invoker("getArrowStack")
    @Override
    ItemStack getProjectileItem();
}
