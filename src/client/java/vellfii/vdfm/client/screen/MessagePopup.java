package vellfii.vdfm.client.screen;

import com.mojang.authlib.GameProfile;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.contents.objects.PlayerSprite;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.component.ResolvableProfile;
import vellfii.vdfm.VDFM;
import vellfii.vdfm.client.config.Config;

public class MessagePopup {
    public static float x = 0;
    public static int tX = 0, y = 45, width = 125, height = 50;
    public static float uX = 0;
    public static int tUX = 0, uY = 20, uWidth = 20, uHeight = 20;

    public static double lastNotif = 0;
    public static String lastNotifName = "";
    public static String lastNotifMessage = "";

    private static double lastRender = System.currentTimeMillis();
    public static void extract(GuiGraphicsExtractor graphics, DeltaTracker tickCounter) {
        if (Config.HANDLER.instance().disabled()) return;
        float delta = (float) (System.currentTimeMillis() - lastRender) / 1000;
        float timeSinceLastNotif = (float) (System.currentTimeMillis() - lastNotif) / 1000;
        tX = Minecraft.getInstance().getWindow().getGuiScaledWidth();
        tUX = tX;
        if (timeSinceLastNotif < 7) tX -= width;
        int totalUnreads = 0;
        for (int i : MessageHandler.instance.data.hasUnreads.values()) {
            if (i > 0) tUX = Minecraft.getInstance().getWindow().getGuiScaledWidth() - uWidth;
            totalUnreads += i;
        }
        x = lerp(x, tX, 15 * delta);
        uX = lerp(uX, tUX, 15 * delta);

        Font font = Minecraft.getInstance().font;

        if (!Config.HANDLER.instance().hideUnreads()) {
            graphics.fill(Math.round(uX), uY, Math.round(uX+uWidth), uY+uHeight, 0x66000000);
            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, Identifier.fromNamespaceAndPath(VDFM.MOD_ID, "unread"), Math.round(uX+5), uY+5, 11, 11);
            String total = String.valueOf(totalUnreads);
            graphics.text(font, Component.literal(total), Math.round(uX+5)+5-(font.width(total)/2), uY+6, 0xFFFFFFFF);
        }

        if (!Config.HANDLER.instance().hideNotifications()) {
            graphics.fill(Math.round(x), y, Math.round(x+width), y+height, 0x66000000);
            MutableComponent playerHead = Component.object(new PlayerSprite(ResolvableProfile.createUnresolved(lastNotifName), true));
            Component playerName = playerHead.append(" " + lastNotifName + ":");

            graphics.text(font, playerName, Math.round(x)+5, y+5, 0xFFFFFFFF);
            height = font.lineHeight + 7;
            for (FormattedCharSequence line : font.split(Component.literal(lastNotifMessage), 100)) {
                graphics.text(font, line, Math.round(x)+5, y+height, 0xFFFFFFFF);
                height += font.lineHeight + 2;
            }
            height += 3;
        }
        lastRender = System.currentTimeMillis();
    }

    private static float lerp(float a, float b, float t) {
        t = Math.clamp(t, 0, 1);
        return a + t * (b - a);
    }

}
