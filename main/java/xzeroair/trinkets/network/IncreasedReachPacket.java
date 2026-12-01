package xzeroair.trinkets.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.NetHandlerPlayServer;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import xzeroair.trinkets.util.helpers.DebugHelper;
import xzeroair.trinkets.util.helpers.ReachHelper;

public class IncreasedReachPacket extends ThreadSafePacket {

    public IncreasedReachPacket() {
    }

    private int targetEntityID;
    // Retain the wire values: 0 is attack, 1 is a complete right-click attempt.
    private int action;
    private double x;
    private double y;
    private double z;

    public IncreasedReachPacket(EntityLivingBase entity, EnumHand hand, Entity targetEntity, Vec3d vec) {
        this(entity, hand, targetEntity, vec.x, vec.y, vec.z);
    }

    public IncreasedReachPacket(EntityLivingBase entity, boolean attack, Entity targetEntity, Vec3d vec) {
        this(entity, attack ? EnumHand.MAIN_HAND : EnumHand.OFF_HAND, targetEntity, vec);
    }

    public IncreasedReachPacket(EntityLivingBase entity, EnumHand hand, Entity targetEntity, double x, double y, double z) {
        this.entityID = entity.getEntityId();
        this.targetEntityID = targetEntity.getEntityId();
        this.action = hand == EnumHand.MAIN_HAND ? 0 : 1;
        this.x = x;
        this.y = y;
        this.z = z;
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(this.entityID);
        buf.writeInt(this.action);
        buf.writeInt(this.targetEntityID);
        buf.writeDouble(this.x);
        buf.writeDouble(this.y);
        buf.writeDouble(this.z);
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.entityID = buf.readInt();
        this.action = buf.readInt();
        this.targetEntityID = buf.readInt();
        this.x = buf.readDouble();
        this.y = buf.readDouble();
        this.z = buf.readDouble();
    }

    @Override
    public void handleClientSafe(NetHandlerPlayClient client) {

    }

    @Override
    public void handleServerSafe(NetHandlerPlayServer server) {
        if (this.action != 0 && this.action != 1) {
            return;
        }
        final EntityPlayerMP player = server.player;
        final RayTraceResult hit = ReachHelper.getReachTarget(player);
        if (hit == null || hit.entityHit != player.world.getEntityByID(this.targetEntityID)) {
            return;
        }
        player.markPlayerActive();
        if (this.action == 1) {
            // Use the fresh server hit, not client-selected coordinates or actor identity.
            final EnumActionResult result = ReachHelper.interact(player, hit);
            DebugHelper.info(() -> "[Reach/Interact] player=" + player.getName() + ", target=" + hit.entityHit.getName() + ", result=" + result);
        } else {
            player.attackTargetEntityWithCurrentItem(hit.entityHit);
            DebugHelper.info(() -> "[Reach/Attack] player=" + player.getName() + ", target=" + hit.entityHit.getName());
        }
    }

}
