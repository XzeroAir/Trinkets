package xzeroair.trinkets.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.NetHandlerPlayServer;
import xzeroair.trinkets.capabilities.Capabilities;
import xzeroair.trinkets.capabilities.race.RaceCache;
import xzeroair.trinkets.races.EntityRace;
import xzeroair.trinkets.traits.elements.Element;
import xzeroair.trinkets.util.TrinketsConfig;
import xzeroair.trinkets.util.config.ConfigHelper;

public class SelectRacePacket extends ThreadSafePacket {

    private int raceId;
    private int primaryElementId;
    private int gender;
    private int colorOption;

    public SelectRacePacket() {
    }

    public SelectRacePacket(EntityRace race, Element primaryElement, int gender, int colorOption) {
        this.raceId = EntityRace.getIdFromRace(race);
        this.primaryElementId = Element.getIdFromElement(primaryElement);
        this.gender = gender;
        this.colorOption = colorOption;
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(this.raceId);
        buf.writeInt(this.primaryElementId);
        buf.writeInt(this.gender);
        buf.writeInt(this.colorOption);
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.raceId = buf.readInt();
        this.primaryElementId = buf.readInt();
        this.gender = buf.readInt();
        this.colorOption = buf.readInt();
    }

    @Override
    public void handleClientSafe(NetHandlerPlayClient client) {
        // Client to Server selection request; this handler is unreachable by registration.
    }

    @Override
    public void handleServerSafe(NetHandlerPlayServer server) {
        final EntityRace race = EntityRace.getRaceById(this.raceId);
        final Element primaryElement = Element.getById(this.primaryElementId);
        if (!this.isValidSelection(race, primaryElement, this.gender, this.colorOption)) {
            return;
        }
        final EntityPlayerMP player = server.player;
        Capabilities.getEntityProperties(player, properties -> {
            if (!properties.canSelectRace()) {
                return;
            }
            properties.setOriginalRaceProfile(new RaceCache(race, primaryElement), this.gender, this.colorOption);
            properties.setRaceSelectionAllowed(false);
            properties.scheduleResync();
        });
    }

    private boolean isValidSelection(EntityRace race, Element primaryElement, int gender, int colorOption) {
        if ((race == null) || race.isNone() || (primaryElement == null) || (gender < 0) || (gender > 2) || (colorOption < 0) || (colorOption > 2) || !ConfigHelper.isElementSelectable(race, primaryElement, TrinketsConfig.SERVER.RACES.ELEMENT_BLACKLIST)) {
            return false;
        }
        for (final String blockedRace : TrinketsConfig.SERVER.RACES.BLACKLIST) {
            if (race.getName().equalsIgnoreCase(blockedRace) || race.getRegistryName()
                    .toString()
                    .equalsIgnoreCase(blockedRace)) {
                return false;
            }
        }
        return true;
    }
}
