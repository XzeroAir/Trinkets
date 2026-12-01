package xzeroair.trinkets.races;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import xzeroair.trinkets.capabilities.race.EntityProperties;
import xzeroair.trinkets.capabilities.race.RaceCache;
import xzeroair.trinkets.init.Elements;
import xzeroair.trinkets.init.EntityRaces;

public class EmptyHandler extends EntityRacePropertiesHandler {

    public EmptyHandler(EntityLivingBase e, EntityProperties properties) {
        super(e, properties, new RaceCache(EntityRaces.none, Elements.NEUTRAL));
    }

    @Override
    public void registerRaceAbilities() {
    }

    @Override
    public void endTransformation() {
    }

    @Override
    public String[] getAttributes() {
        return new String[0];
    }

    @Override
    public void onTick() {
        if (this.getEntity() instanceof EntityPlayer) {
            if (this.isTransforming() || this.sizeShortfall > 0.0001F) {
                this.addNewAttributes();
            } else {
                this.addAttributes(1D);
                this.firstTransformUpdate = false;
            }
        }
    }

    @Override
    public void interact(PlayerInteractEvent event) {

    }

    @Override
    public boolean isTransformed() {
        return false;
    }
}
