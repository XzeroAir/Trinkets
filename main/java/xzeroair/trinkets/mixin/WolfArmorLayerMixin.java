package xzeroair.trinkets.mixin;

import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Redirect;
import xzeroair.trinkets.client.entityRenders.IAlphaWolfArmorLayer;
import xzeroair.trinkets.compatibility.wolfarmor.IStoredWolfArmor;
import xzeroair.trinkets.entity.EntityAlphaWolf;

@Pseudo
@Mixin(targets = "dev.satyrn.wolfarmor.client.renderer.entity.layer.LayerWolfArmor", remap = false)
public abstract class WolfArmorLayerMixin implements IAlphaWolfArmorLayer {

    @Redirect(method = "doRenderLayer(Lnet/minecraft/entity/passive/EntityWolf;FFFFFFF)V", at = @At(value = "INVOKE", target = "Ldev/satyrn/wolfarmor/api/entity/passive/IArmoredWolf;getArmorItemStack()Lnet/minecraft/item/ItemStack;"), remap = false)
    private ItemStack xat$armorAppearance(@Coerce Object wolf) {
        if (wolf instanceof EntityAlphaWolf) {
            return ((EntityAlphaWolf) wolf).getArmorAppearance();
        }
        return ((IStoredWolfArmor) wolf).getArmorItemStack();
    }
}
