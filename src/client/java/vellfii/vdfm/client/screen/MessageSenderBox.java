package vellfii.vdfm.client.screen;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import vellfii.vdfm.client.VDFMClient;
import vellfii.vdfm.client.config.Config;

public class MessageSenderBox extends EditBox {
    public MessageSenderBox(Font font, Component narration) {
        super(font, narration);
    }

    public MessageSenderBox(Font font, int x, int y, int width, int height, Component narration) {
        super(font, x, y, width, height, narration);
        this.setMaxLength(230);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        String msg = getValue().stripTrailing();
        if (event.key() == InputConstants.KEY_RETURN && !MessengerScreen.openPlayer.matches("") && !msg.matches("")) {
            VDFMClient.sendCommand("msg " + MessengerScreen.openPlayer + " " + msg + (Config.HANDLER.instance().tagMessages() ? "\u200C" : ""));
            setValue("");
            return true;
        }
        return super.keyPressed(event);
    }
}
