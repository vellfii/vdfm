package vellfii.vdfm.client.packets;

import net.fabricmc.fabric.api.util.EventResult;
import net.minecraft.network.protocol.Packet;

public interface PacketListener {
    EventResult onPacket(Packet<?> packet);
}
