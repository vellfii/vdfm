package vellfii.vdfm.client.screen;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

public class MessageData {
    private static final Path DATA_PATH = FabricLoader.getInstance().getConfigDir().resolve("df_messenger_data.json");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public HashMap<String, List<String>> messages = new HashMap<>();
    public List<String> playerOrder = new CopyOnWriteArrayList<>();
    public List<String> pinnedOrder = new CopyOnWriteArrayList<>();
    public ConcurrentHashMap<String, Integer> hasUnreads = new ConcurrentHashMap<>();

    public void addMessage(String player, String msg, String sender) {
        String formattedMsg = System.currentTimeMillis() + "§" + sender + "§" + msg;
        if (!messages.containsKey(player)) messages.put(player, new CopyOnWriteArrayList<>(List.of(formattedMsg)));
        else messages.get(player).add(formattedMsg);
        if (pinnedOrder.contains(player)) {
            pinnedOrder.remove(player);
            pinnedOrder.addFirst(player);
        }
        playerOrder.remove(player);
        playerOrder.addFirst(player);
        if ((!player.matches(MessengerScreen.openPlayer) || !(Minecraft.getInstance().gui.screen() instanceof MessengerScreen)) && !sender.matches("Y")) {
            hasUnreads.put(player, hasUnreads.getOrDefault(player, 0) + 1);
        }
        saveMessages();
        if (MessengerScreen.instance != null) {
            if (MessengerScreen.openPlayer.matches(player)) Minecraft.getInstance().execute(() -> MessengerScreen.instance.addMessage(formattedMsg));
            Minecraft.getInstance().execute(MessengerScreen::updatePlayerList);
        }
    }

    public void loadMessages() {
        if (Files.exists(DATA_PATH)) {
            try (Reader reader = Files.newBufferedReader(DATA_PATH)) {
                MessageData data = GSON.fromJson(reader, MessageData.class);
                this.messages = data.messages;
                this.playerOrder = data.playerOrder;
                this.pinnedOrder = data.pinnedOrder == null ? new CopyOnWriteArrayList<>() : data.pinnedOrder;
                this.hasUnreads = data.hasUnreads == null ? new ConcurrentHashMap<>() : data.hasUnreads;
                killUnseenUnreads();
            } catch (IOException e) {
                e.printStackTrace();
            }
        } else saveMessages();
    }

    public void killUnseenUnreads() {
        Iterator<String> it = this.hasUnreads.keySet().iterator();
        while (it.hasNext()) {
            String item = it.next();
            if (!this.playerOrder.contains(item)) {
                this.hasUnreads.remove(item);
            }
        }
    }

    public void saveMessages() {
        killUnseenUnreads();
        try (Writer writer = Files.newBufferedWriter(DATA_PATH)) {
            GSON.toJson(this, writer);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

}
