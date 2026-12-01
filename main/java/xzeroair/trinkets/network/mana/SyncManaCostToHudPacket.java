package xzeroair.trinkets.network.mana;

import io.netty.buffer.ByteBuf;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.network.NetHandlerPlayServer;
import xzeroair.trinkets.client.events.ScreenOverlayEvents;
import xzeroair.trinkets.network.ThreadSafePacket;

public class SyncManaCostToHudPacket extends ThreadSafePacket {

    public SyncManaCostToHudPacket() {
    }

    private float cost;
    private boolean flashing;
    private boolean useAffinity = true;

    @Override
    public void fromBytes(ByteBuf buf) {
        this.cost = buf.readFloat();
        this.flashing = buf.readBoolean();
        this.useAffinity = buf.readBoolean();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeFloat(this.cost);
        buf.writeBoolean(this.flashing);
        buf.writeBoolean(this.useAffinity);
    }

    public SyncManaCostToHudPacket(float cost) {
        this(cost, false);
    }

    public SyncManaCostToHudPacket(float cost, boolean flashing) {
        this(cost, flashing, true);
    }

    public SyncManaCostToHudPacket(float cost, boolean flashing, boolean useAffinity) {
        this.cost = cost;
        this.flashing = flashing;
        this.useAffinity = useAffinity;
    }

    @Override
    public void handleClientSafe(NetHandlerPlayClient client) {
        ScreenOverlayEvents.instance.SyncCost(this.cost, this.flashing, this.useAffinity);
    }

    @Override
    public void handleServerSafe(NetHandlerPlayServer server) {

    }

}
