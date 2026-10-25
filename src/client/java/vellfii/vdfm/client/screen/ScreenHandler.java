package vellfii.vdfm.client.screen;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import vellfii.vdfm.client.Ticker;

public class ScreenHandler implements Ticker {

    private Screen queued = null;
    public static final ScreenHandler instance = new ScreenHandler();

    public void openScreen(Screen screen) {
        queued = screen;
    }

    public void tick() {
        if (queued != null) {
            Minecraft.getInstance().gui.setScreen(queued);
            queued = null;
        }
    }

}
