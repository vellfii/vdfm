package vellfii.vdfm.client.screen;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.Window;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import org.apache.logging.log4j.core.tools.picocli.CommandLine;
import org.lwjgl.glfw.GLFW;
import vellfii.vdfm.VDFM;
import vellfii.vdfm.client.config.Config;

public class PlayerList extends ObjectSelectionList<PlayerList.Entry> {
    public PlayerList(Minecraft minecraft, int width, int height, int y, int itemHeight) {
        super(minecraft, width, height, y, itemHeight);
    }

    @Override
    protected int scrollBarX() {
        return this.getRowRight() + this.scrollbarWidth() - 2;
    }

    @Override
    public int getRowWidth() {
        return this.width - 20;
    }

    public void addEntry(String name) {
        addEntry(new Entry(Component.literal(name)));
    }

    public void clearAllEntries() {
        this.clearEntries();
    }

    public class Entry extends ObjectSelectionList.Entry<PlayerList.Entry> {
        private static final WidgetSprites SPRITES = new WidgetSprites(Identifier.withDefaultNamespace("widget/button"), Identifier.withDefaultNamespace("widget/button_disabled"), Identifier.withDefaultNamespace("widget/button_highlighted"));
        private static final WidgetSprites MIN_SPRITES = new WidgetSprites(Identifier.fromNamespaceAndPath(VDFM.MOD_ID, "widget/button"), Identifier.fromNamespaceAndPath(VDFM.MOD_ID, "widget/button_disabled"), Identifier.fromNamespaceAndPath(VDFM.MOD_ID, "widget/button_highlighted"));
        private final Component content;

        Entry(Component content) {
            this.content = content;
        }

        @Override
        public void extractContent(GuiGraphicsExtractor graphics, int mouseX, int mouseY, boolean hovered, float a) {
            int x = getX() + getRowWidth() / 2 - minecraft.font.width(content) / 2;
            if (Config.HANDLER.instance().useMinButtons()) {
                int bgOff = 1;
                if (hovered || content.getString().matches(MessengerScreen.openPlayer)) bgOff = 0;
                graphics.fill(getX() + bgOff, getY() + bgOff, getX() + getWidth() - bgOff, getY() + getHeight() - bgOff, 0xAA000000);
                if (content.getString().matches(MessengerScreen.openPlayer)) {
                    graphics.outline(getX(), getY(), getWidth(), getHeight(), 0xFFFFFFFF);
                }
            } else {
                graphics.blitSprite(RenderPipelines.GUI_TEXTURED, SPRITES.get(!content.getString().matches(MessengerScreen.openPlayer), hovered), getX(), getY(), this.getWidth(), this.getHeight(), 0xFFFFFFFF);
            }

            MutableComponent draw = content.copy().withColor(0xFFFFFFFF);
            Window window = Minecraft.getInstance().getWindow();
            String icon = "";
            if (MessageHandler.instance.data.hasUnreads.getOrDefault(content.getString(), 0) > 0) {
                icon = " ⏺";
            }
            if (InputConstants.isKeyDown(window, GLFW.GLFW_KEY_LEFT_SHIFT)) {
                icon = " ✘";
            }
            draw.append(Component.literal(icon).withColor(0xFFFF0000));
            if (MessageHandler.instance.data.pinnedOrder.contains(content.getString())) {
                draw = Component.literal("\uE000 ").append(draw);
                x -= minecraft.font.width("\uE000 ");
            }
            int y = getY() + this.getHeight() / 2 - minecraft.font.lineHeight / 2;
            graphics.text(minecraft.font, draw, x, y, 0xFFFFFFFF);
        }

        @Override
        public Component getNarration() { return content; }

        @Override
        public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
            String player = content.getString();
            MessageData data = MessageHandler.instance.data;
            Window window = Minecraft.getInstance().getWindow();
            if (InputConstants.isKeyDown(window, GLFW.GLFW_KEY_LEFT_SHIFT)) {
                data.playerOrder.remove(player);
                data.pinnedOrder.remove(player);
                Minecraft.getInstance().execute(MessengerScreen::updatePlayerList);
                data.saveMessages();
            } else {
                if (event.button() == 0) {

                    MessengerScreen.openPlayer = player;
                    Minecraft.getInstance().execute(MessengerScreen::updateMessages);
                } else if (event.button() == 1) {
                    if (data.pinnedOrder.contains(player)) data.pinnedOrder.remove(player);
                    else data.pinnedOrder.addFirst(player);
                    data.playerOrder.remove(player);
                    data.playerOrder.addFirst(player);
                    MessengerScreen.updatePlayerList();
                    data.saveMessages();
                }
            }
            return super.mouseClicked(event, doubleClick);
        }
    }
}
