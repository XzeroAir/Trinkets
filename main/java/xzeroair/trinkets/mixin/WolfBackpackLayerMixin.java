package xzeroair.trinkets.mixin;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Redirect;
import xzeroair.trinkets.client.entityRenders.IAlphaWolfBackpackLayer;
import xzeroair.trinkets.compatibility.wolfarmor.IStoredWolfArmor;
import xzeroair.trinkets.entity.EntityAlphaWolf;

@Pseudo
@Mixin(targets = "dev.satyrn.wolfarmor.client.renderer.entity.layer.LayerWolfBackpack", remap = false)
public abstract class WolfBackpackLayerMixin implements IAlphaWolfBackpackLayer {

    @Redirect(method = "doRenderLayer(Lnet/minecraft/entity/passive/EntityWolf;FFFFFFF)V", at = @At(value = "INVOKE", target = "Ldev/satyrn/wolfarmor/api/entity/passive/IArmoredWolf;getHasChest()Z"), remap = false)
    private boolean xat$hasChestAppearance(@Coerce Object wolf) {
        if (wolf instanceof EntityAlphaWolf) {
            return !((EntityAlphaWolf) wolf).getChestAppearance().isEmpty();
        }
        return ((IStoredWolfArmor) wolf).getHasChest();
    }

    @Redirect(method = "doRenderLayer(Lnet/minecraft/entity/passive/EntityWolf;FFFFFFF)V", at = @At(value = "INVOKE", target = "Ldev/satyrn/wolfarmor/api/entity/passive/IArmoredWolf;getChestType()Lnet/minecraft/item/Item;"), remap = false)
    private Item xat$chestAppearance(@Coerce Object wolf) {
        if (wolf instanceof EntityAlphaWolf) {
            final ItemStack chest = ((EntityAlphaWolf) wolf).getChestAppearance();
            return chest.isEmpty() ? null : chest.getItem();
        }
        return ((IStoredWolfArmor) wolf).getChestType();
    }
}
