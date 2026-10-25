package vellfii.vdfm.client.mixin;

import io.netty.channel.ChannelHandlerContext;
import net.fabricmc.fabric.api.util.EventResult;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.Packet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vellfii.vdfm.client.packets.PacketListeners;

@Mixin(Connection.class)
public class ConnectionMixin {

	// Incoming (server -> client)
	@Inject(method = "channelRead0", at = @At("HEAD"), cancellable = true)
	private void onReceive(ChannelHandlerContext ctx, Packet<?> packet, CallbackInfo ci) {
		if (PacketListeners.onPacket(packet) == EventResult.DENY) ci.cancel();
	}


}