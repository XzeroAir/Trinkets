package xzeroair.trinkets;

import com.google.common.eventbus.EventBus;
import com.google.common.eventbus.Subscribe;
import net.minecraftforge.fml.common.DummyModContainer;
import net.minecraftforge.fml.common.LoadController;
import net.minecraftforge.fml.common.ModMetadata;
import net.minecraftforge.fml.common.event.FMLConstructionEvent;
import xzeroair.trinkets.util.Reference;

/** Forge lifecycle entry for the optional mod-target Mixins, not a separate dependency. */
public class XatMixinContainer extends DummyModContainer {

    public XatMixinContainer() {
        super(new ModMetadata());
        this.getMetadata().modId = Reference.MODID + "mixins";
        this.getMetadata().name = Reference.NAME + " Mixin Loader";
        this.getMetadata().version = Reference.VERSION;
    }

    @Override
    public boolean registerBus(EventBus bus, LoadController controller) {
        bus.register(this);
        return true;
    }

    @Subscribe
    public void onConstructing(FMLConstructionEvent event) {
        // Forge wraps injected containers as immutable and sorts them before ordinary mods.
        XatMixinsPlugin.initializeModMixins(event.getModClassLoader());
    }
}
