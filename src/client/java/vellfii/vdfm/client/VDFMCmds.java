package vellfii.vdfm.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import vellfii.vdfm.VDFM;
import vellfii.vdfm.client.screen.MessengerScreen;
import vellfii.vdfm.client.screen.ScreenHandler;

public class VDFMCmds implements Ticker {

    public static VDFMCmds instance = new VDFMCmds();

    KeyMapping.Category CATEGORY = KeyMapping.Category.register(
            VDFM.id("vdfm")
    );

    KeyMapping openMessengerKey = KeyMappingHelper.registerKeyMapping(
            new KeyMapping(
                    "key.vdfm.open_messenger",
                    InputConstants.Type.KEYSYM,
                    InputConstants.KEY_Z,
                    this.CATEGORY
            )
    );


    @Override
    public void tick() {
        while (openMessengerKey.consumeClick()) {
            if (Minecraft.getInstance().gui.screen() == null) ScreenHandler.instance.openScreen(new MessengerScreen(Component.empty()));
        }
    }
}
