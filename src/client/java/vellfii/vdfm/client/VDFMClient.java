package vellfii.vdfm.client;

import com.mojang.brigadier.Command;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import vellfii.vdfm.VDFM;
import vellfii.vdfm.client.config.Config;
import vellfii.vdfm.client.packets.PacketListener;
import vellfii.vdfm.client.packets.PacketListeners;
import vellfii.vdfm.client.screen.MessageHandler;
import vellfii.vdfm.client.screen.MessagePopup;
import vellfii.vdfm.client.screen.MessengerScreen;
import vellfii.vdfm.client.screen.ScreenHandler;

import java.util.*;

public class VDFMClient implements ClientModInitializer {


	@Override
	public void onInitializeClient() {
//		registerSimpleClientCmd("vdfm", context -> {
//			ScreenHandler.instance.openScreen(new MessengerScreen(Component.empty()));
//			return 1;
//		});
		registerSimpleClientCmd("vdfm", context -> {
			ScreenHandler.instance.openScreen(Config.HANDLER.instance().createScreen(null));
			return 1;
		});
		addTickers(ScreenHandler.instance, MessageHandler.instance, VDFMCmds.instance);
		addPacketListeners(MessageHandler.instance);
		HudElementRegistry.attachElementAfter(VanillaHudElements.CHAT, VDFM.id("after_chat"), MessagePopup::extract);
		Config.HANDLER.load();
	}

	public static void sendCommand(String command) {
        Objects.requireNonNull(Minecraft.getInstance().getConnection()).sendCommand(command);
    }

	private void addTickers(Ticker... tickers) {
		for (Ticker ticker : tickers) {
			ClientTickEvents.END_CLIENT_TICK.register(client -> {
				ticker.tick();
			});
		}
	}

	private void addPacketListeners(PacketListener... listeners) {
        PacketListeners.listeners.addAll(Arrays.asList(listeners));
	}

	private void registerSimpleClientCmd(String cmd, Command<FabricClientCommandSource> context) {
		ClientCommandRegistrationCallback.EVENT.register((dispatcher, commandBuildContext) -> {
			dispatcher.register(ClientCommands.literal(cmd).executes(context));
		});
	}

	public static List<MutableComponent> split(Component input, String delimiter) {
		List<MutableComponent> out = new ArrayList<>();
		MutableComponent[] current = { Component.empty() };

		input.visit((style, text) -> {
			int start = 0, idx;
			while ((idx = text.indexOf(delimiter, start)) >= 0) {
				if (idx > start) {
					current[0].append(Component.literal(text.substring(start, idx)).withStyle(style));
				}
				out.add(current[0]);              // finish this piece
				current[0] = Component.empty();   // start the next one
				start = idx + delimiter.length();
			}
			if (start < text.length()) {
				current[0].append(Component.literal(text.substring(start)).withStyle(style));
			}
			return Optional.empty(); // empty = keep visiting
		}, Style.EMPTY);

		out.add(current[0]);
		return out;
	}
}