package vellfii.vdfm.client.screen;

import net.fabricmc.fabric.api.util.EventResult;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import vellfii.vdfm.client.Ticker;
import vellfii.vdfm.client.config.Config;
import vellfii.vdfm.client.packets.PacketListener;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MessageHandler implements PacketListener, Ticker {

    public static MessageHandler instance = new MessageHandler();
    public MessageData data = new MessageData();

    public static final Pattern INC_MSG = Pattern.compile("^\\[(.+) → You] (.+)");
    public static final Pattern OUT_MSG = Pattern.compile("^\\[You → (.+)] (.+)");

    public MessageHandler() {
        data.loadMessages();
    }

    @Override
    public EventResult onPacket(Packet<?> packet) {
        if (!(packet instanceof ClientboundSystemChatPacket(Component content, boolean overlay))) return EventResult.PASS;
        Matcher matcher = INC_MSG.matcher(content.getString());
        if (matcher.find()) {
            data.addMessage(matcher.group(1), matcher.group(2), matcher.group(1));
            MessagePopup.lastNotif = System.currentTimeMillis();
            MessagePopup.lastNotifName = matcher.group(1);
            MessagePopup.lastNotifMessage = matcher.group(2);
            return hidingChat();
        }
        matcher = OUT_MSG.matcher(content.getString());
        if (matcher.find()) {
            data.addMessage(matcher.group(1), matcher.group(2), "Y");
            return hidingChat();
        }
        return EventResult.PASS;
    }

    private EventResult hidingChat() {
        if (Config.HANDLER.instance().hideMessages()) return EventResult.DENY;
        else return EventResult.PASS;
    }

    @Override
    public void tick() {

    }
}
