package vellfii.vdfm.client.packets;

import net.fabricmc.fabric.api.util.EventResult;
import net.minecraft.network.protocol.Packet;

import java.util.ArrayList;
import java.util.List;

public class PacketListeners {
    public static List<PacketListener> listeners = new ArrayList<>();

    public static EventResult onPacket(Packet<?> packet) {
        for (PacketListener listener : listeners) {
            if (listener.onPacket(packet) == EventResult.DENY) return EventResult.DENY;
        }
        return EventResult.PASS;
    }
}
