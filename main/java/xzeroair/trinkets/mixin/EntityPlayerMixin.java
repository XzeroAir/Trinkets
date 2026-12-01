package xzeroair.trinkets.mixin;

import net.minecraft.entity.player.EntityPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import xzeroair.trinkets.capabilities.Capabilities;
import xzeroair.trinkets.capabilities.race.EntityProperties;
import xzeroair.trinkets.races.EntityRacePropertiesHandler;
import xzeroair.trinkets.races.IRaceSizedPlayer;

@Mixin(EntityPlayer.class)
public abstract class EntityPlayerMixin implements IRaceSizedPlayer {

    // Keep the resolved dimensions without canceling vanilla's remaining update or Forge's END tick.
    @ModifyVariable(method = "updateSize", at = @At("STORE"), index = 1)
    private float useRaceWidth(float vanillaWidth) {
        final EntityPlayer player = (EntityPlayer) (Object) this;
        final EntityProperties properties = Capabilities.getEntityProperties(player);
        if (properties == null) {
            return vanillaWidth;
        }
        final EntityRacePropertiesHandler raceHandler = properties.getRaceHandler();
        return raceHandler.canApplySize() ? player.width : vanillaWidth;
    }

    @ModifyVariable(method = "updateSize", at = @At("STORE"), index = 2)
    private float useRaceHeight(float vanillaHeight) {
        final EntityPlayer player = (EntityPlayer) (Object) this;
        final EntityProperties properties = Capabilities.getEntityProperties(player);
        if (properties == null) {
            return vanillaHeight;
        }
        final EntityRacePropertiesHandler raceHandler = properties.getRaceHandler();
        return raceHandler.canApplySize() ? player.height : vanillaHeight;
    }
}
