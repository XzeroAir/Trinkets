package xzeroair.trinkets.util.config;

import net.minecraft.client.Minecraft;
import net.minecraftforge.fml.client.event.ConfigChangedEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.network.FMLNetworkEvent.ClientDisconnectionFromServerEvent;
import xzeroair.trinkets.events.EventBaseHandler;
import xzeroair.trinkets.util.Reference;
import xzeroair.trinkets.util.TrinketsConfig;

public class TrinketsConfigEvent extends EventBaseHandler {

    public static TrinketsConfigEvent instance = new TrinketsConfigEvent();

    @SubscribeEvent
    public void onConfigChanged(ConfigChangedEvent.OnConfigChangedEvent event) {
        if (event.getModID().equals(Reference.MODID)) {
            ConfigHelper.refreshAttributeCacheMap();
            TrinketsConfig.Save();
            ConfigHelper.TrinketConfigStorage.init();
        }
    }

    @SubscribeEvent
    public void onDisconnect(ClientDisconnectionFromServerEvent event) {
        Minecraft.getMinecraft().addScheduledTask(() -> TrinketsConfig.getClientStore().reset());
    }
}
