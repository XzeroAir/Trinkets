package xzeroair.trinkets.mixin;

import goblinbob.mobends.core.client.model.IModelPart;
import goblinbob.mobends.core.client.model.ModelPart;
import goblinbob.mobends.core.client.model.ModelPartExtended;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets = "dev.satyrn.wolfarmor.compatibility.mobends.mutators.ArmoredWolfMutator", remap = false)
public abstract class WolfArmorBendsMixin {

    @Redirect(method = "syncUpWithData(Lgoblinbob/mobends/standard/data/WolfData;)V", at = @At(value = "INVOKE", target = "Lgoblinbob/mobends/core/client/model/ModelPart;syncUp(Lgoblinbob/mobends/core/client/model/IModelPart;)V"), remap = false)
    private void xat$syncPart(ModelPart part, IModelPart data) {
        // Custom wolf renderers need not contain every armor/backpack layer.
        if (part != null) {
            part.syncUp(data);
        }
    }

    @Redirect(method = "syncUpWithData(Lgoblinbob/mobends/standard/data/WolfData;)V", at = @At(value = "INVOKE", target = "Lgoblinbob/mobends/core/client/model/ModelPartExtended;syncUp(Lgoblinbob/mobends/core/client/model/IModelPart;)V"), remap = false)
    private void xat$syncExtendedPart(ModelPartExtended part, IModelPart data) {
        if (part != null) {
            part.syncUp(data);
        }
    }
}
