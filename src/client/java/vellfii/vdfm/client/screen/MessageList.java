package vellfii.vdfm.client.screen;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.FormattedCharSequence;
import org.spongepowered.asm.mixin.Mutable;
import vellfii.vdfm.client.VDFMClient;

import java.util.List;

public class MessageList extends ObjectSelectionList<MessageList.Entry> {

    public MessageList(Minecraft mc, int width, int height, int top, int itemHeight) {
        super(mc, width, height, top, itemHeight);

    }

    public void clearAllEntries() {
        this.clearEntries();
    }

    @Override
    protected int scrollBarX() {
        return this.getRowRight() + this.scrollbarWidth() - 2;
    }

    public void addEntries(Component... entries) {
        for (Component text : entries) addEntry(text, Entry.Alignment.LEFT);
    }

    public void addEntry(Component text, Entry.Alignment alignment) {
        Entry newEntry = new Entry(text, alignment);
        this.addEntry(newEntry);
    }

    @Override
    public int addEntry(Entry entry) {
        int totalLines = 0;
        for (MutableComponent line : VDFMClient.split(entry.content, "\n")) {
            for (FormattedCharSequence split : minecraft.font.split(line, 150)) {
                totalLines += 1;
            }
        }
        entry.setHeight(totalLines * (minecraft.font.lineHeight + 2) + 4);
        return this.addEntry(entry, entry.getHeight());
    }

    public void scrollToBottom() {
        this.setScrollAmount(50000000);
    }

    @Override
    public int getRowWidth() {
        return this.width - 20;
    }

    public class Entry extends ObjectSelectionList.Entry<Entry> {
        public Component content;
        public enum Alignment {
            LEFT, RIGHT, CENTER
        }
        private Alignment alignment;

        Entry(Component content) {
            this(content, Alignment.LEFT);
        }

        Entry(Component content, Alignment alignment) {
            this.content = content;
            this.alignment = alignment;
        }

        public void setContent(Component content) {
            this.content = content;
        }

        public void setAlignment(Alignment alignment) {
            this.alignment = alignment;
        }

        @Override
        public void extractContent(GuiGraphicsExtractor graphics, int mouseX, int mouseY, boolean hovered, float a) {
            List<MutableComponent> lines = VDFMClient.split(content, "\n");
            int i = 1;
            for (MutableComponent line : lines) {
                List<FormattedCharSequence> splitLine = minecraft.font.split(line, 150);
                for (FormattedCharSequence split : splitLine) {
                    int x = alignment == Alignment.LEFT ? getX() + 4 : getX() + getRowWidth() - minecraft.font.width(split) - 4;
                    if (alignment == Alignment.CENTER) x = getX() + getRowWidth() / 2 - minecraft.font.width(split) / 2 - 4;
                    graphics.text(minecraft.font, split, x, getY() + (i-1) * (minecraft.font.lineHeight + 2) + 4, 0xFFFFFFFF);
                    i++;
                }
            }
        }

        @Override
        public Component getNarration() { return content; }

    }
}
