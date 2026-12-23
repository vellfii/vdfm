package vellfii.vdfm.client.screen;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.contents.objects.PlayerSprite;
import net.minecraft.world.item.component.ResolvableProfile;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class MessengerScreen extends Screen {
    public static MessengerScreen instance;
    public MessengerScreen(Component title) {
        super(title);
    }

    private static final List<String> months = List.of(
            "Jan",
            "Feb",
            "Mar",
            "Apr",
            "May",
            "Jun",
            "Jul",
            "Aug",
            "Sep",
            "Oct",
            "Nov",
            "Dec"
    );

    public static MessageList messages;
    public static PlayerList players;
    public static String openPlayer = "";

    public static void updatePlayerList() {
        MessageData data = MessageHandler.instance.data;
        players.clearAllEntries();
        for (String player : data.pinnedOrder) {
            players.addEntry(player);
        }
        for (String player : data.playerOrder) {
            if (data.pinnedOrder.contains(player)) continue;
            players.addEntry(player);
        }
    }

    public static void updateMessages() {
        messages.clearAllEntries();
        lastParsedTime = 0;
        if (openPlayer.matches("")) {
            messages.addEntry(Component.literal("No player selected\nGo message your friends!").withColor(0x666666), MessageList.Entry.Alignment.CENTER);
        } else {
            for (String msg : MessageHandler.instance.data.messages.get(openPlayer)) {
                messages.addEntry(parse(msg));
            }
        }
        messages.setScrollAmount(messages.maxScrollAmount());
    }

    public void addMessage(String formattedMsg) {
        boolean scrollDown = messages.scrollAmount() >= messages.maxScrollAmount();
        messages.addEntry(parse(formattedMsg));
        if (scrollDown) messages.scrollToBottom();
    }

    private static long lastParsedTime = 0;
    private static boolean yourMessage;

    public static MessageList.Entry parse(String msg) {
        if (msg.split("§").length <= 2) {
            return legacyMessageParse(msg);
        } else {
            return messageParse(msg);
        }
    }

    public static MessageList.Entry messageParse(String msg) {
        MessageList.Entry entry = MessengerScreen.messages.new Entry(Component.literal(msg));

        List<String> split = List.of(msg.split("§"));

        Date oldDate = new Date(lastParsedTime);
        Date date = new Date(Long.parseLong(split.getFirst()));
        boolean lastWasYours = yourMessage;
        lastParsedTime = Long.parseLong(split.getFirst());
        yourMessage = split.get(1).equals("Y");

        Component line;
        if (split.get(1).equals("Y")) {
            entry.setAlignment(MessageList.Entry.Alignment.RIGHT);
            line = Component.literal(split.get(2)).withColor(0xFFb7fcff);
        } else {
            if (!split.get(2).endsWith("\u200C")) {
                line = Component.literal(split.get(2)).withColor(0xffADFFAF);
            } else {
                line = Component.literal(split.get(2)).withColor(0xFFb7fcff);
            }
        }

        List<String> oldDateDetails = List.of(oldDate.toString().split(" "));
        List<String> dateDetails = List.of(date.toString().split(" "));
        List<String> oldHourMinuteSecond = List.of(oldDateDetails.get(3).split(":"));
        List<String> hourMinuteSecond = List.of(dateDetails.get(3).split(":"));

        ArrayList<Component> lines = new ArrayList<>();

        if (Integer.parseInt(dateDetails.get(5)) > Integer.parseInt(oldDateDetails.get(5))
                || months.indexOf(dateDetails.get(1)) > months.indexOf(oldDateDetails.get(1))
                || Integer.parseInt(dateDetails.get(2)) > Integer.parseInt(oldDateDetails.get(2))) {
            MessengerScreen.messages.addEntry(
                    MessengerScreen.messages.new Entry(
                            Component.literal(new SimpleDateFormat("MMMM d, yyyy").format(date)).withColor(0xff666666),
                            MessageList.Entry.Alignment.CENTER
                    )
            );

            lines.add(Component.literal(
                    (yourMessage ? Minecraft.getInstance().player.getName().getString() : split.get(1)) + " at " +
                            new SimpleDateFormat("hh:mm a").format(date)).withColor(0xff888888));
        } else if (Integer.parseInt(hourMinuteSecond.getFirst()) > Integer.parseInt(oldHourMinuteSecond.getFirst())
                || Integer.parseInt(hourMinuteSecond.get(1)) > Integer.parseInt(oldHourMinuteSecond.get(1)) + 2
                || lastWasYours != yourMessage) {
            lines.add(Component.literal(
                    (yourMessage ? Minecraft.getInstance().player.getName().getString() : split.get(1)) + " at " +
                            new SimpleDateFormat("hh:mm a").format(date)).withColor(0xff888888));
        }

        lines.add(line);
        Component joined = Component.empty();
        for (Component join : lines) {
            joined = joined.copy().append(Component.literal("\n")).append(join);
        }
        entry.setContent(joined);
        return entry;
    }

    private static MessageList.Entry legacyMessageParse(String msg) {
        MessageList.Entry entry = MessengerScreen.messages.new Entry(Component.literal(msg));
        List<String> split = List.of(msg.split("§"));
        Component line;
        if (split.size() < 2) {
            line = Component.literal("");
            entry.setAlignment(MessageList.Entry.Alignment.CENTER);
        }
        else line = Component.literal(split.get(1));
        if (split.getFirst().equals("You")) {
            entry.setAlignment(MessageList.Entry.Alignment.RIGHT);
            line = Component.literal(split.get(1)).withColor(0xFFb7fcff);
        }
        entry.setContent(line);
        return entry;
    }

    public static MessageSenderBox messageBox;
    public static GuiEventListener setFocus;

    @Override
    protected void init() {
        instance = this;
        messages = new MessageList(minecraft, width-300, height-60, 20, 0);
        messages.setRectangle(width-325, height-80, 225, 40);
        updateMessages();
        this.addRenderableWidget(messages);

        players = new PlayerList(minecraft, width-200-messages.getWidth(), height-62, 20, 20);
        players.setRectangle(width-200-messages.getWidth(), height-62, 100, 40);
        updatePlayerList();
        this.addRenderableWidget(players);

        messageBox = new MessageSenderBox(minecraft.font,messages.getX(), messages.getHeight()+40, messages.getWidth(), 20, Component.literal("Message Box"));
        this.addRenderableWidget(messageBox);
        setInitialFocus(messageBox);
    }



    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        super.extractRenderState(graphics, mouseX, mouseY, a);
        if (MessageHandler.instance.data.hasUnreads.getOrDefault(openPlayer, 0) > 0) {
            MessageHandler.instance.data.hasUnreads.put(openPlayer, 0);
            MessageHandler.instance.data.saveMessages();
        }
        MutableComponent playerHead = Component.object(new PlayerSprite(ResolvableProfile.createUnresolved(openPlayer), true));
        Component header = playerHead.append(" " + openPlayer);
        if (openPlayer.matches("")) header = Component.empty();
        Font font = Minecraft.getInstance().font;
        graphics.text(font, header, messages.getX(), messages.getY() - font.lineHeight - 5, 0xFFFFFFFF);
        if (setFocus != null) {
            setFocused(setFocus);
            setFocus = null;
        }
    }
}
