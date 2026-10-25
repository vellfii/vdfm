package vellfii.vdfm.client.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import dev.isxander.yacl3.api.*;
import dev.isxander.yacl3.api.controller.StringControllerBuilder;
import dev.isxander.yacl3.api.controller.TickBoxControllerBuilder;
import dev.isxander.yacl3.config.v2.api.ConfigClassHandler;
import dev.isxander.yacl3.config.v2.api.SerialEntry;
import dev.isxander.yacl3.config.v2.api.serializer.GsonConfigSerializerBuilder;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import vellfii.vdfm.VDFM;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class Config {
    @SerialEntry
    boolean useMinButtons = false;
    public boolean useMinButtons() {
        return useMinButtons;
    }

    @SerialEntry
    boolean hideMessages = true;
    public boolean hideMessages() {return hideMessages;}

    public Screen createScreen(Screen currentScreen) {
        return YetAnotherConfigLib.createBuilder()
                .title(Component.translatable("vdfm.config.title"))
                .save(() -> Config.HANDLER.save())
                .category(ConfigCategory.createBuilder()
                        .name(Component.translatable("vdfm.config.settings"))
                        .tooltip(Component.translatable("vdfm.config.settings.tooltip"))
                        .group(OptionGroup.createBuilder()
                                .name(Component.translatable("vdfm.config.style"))
                                .description(OptionDescription.of(Component.translatable("vdfm.config.style.desc")))
                                .option(Option.<Boolean>createBuilder()
                                        .name(Component.translatable("vdfm.config.useMinButtons"))
                                        .description(OptionDescription.of(Component.translatable("vdfm.config.useMinButtons.desc")))
                                        .binding(true, () -> this.useMinButtons, newVal -> useMinButtons = newVal)
                                        .controller(TickBoxControllerBuilder::create)
                                        .build())
                                .option(Option.<Boolean>createBuilder()
                                        .name(Component.translatable("vdfm.config.hideMessages"))
                                        .description(OptionDescription.of(Component.translatable("vdfm.config.hideMessages.desc")))
                                        .binding(true, () -> this.hideMessages, newVal -> hideMessages = newVal)
                                        .controller(TickBoxControllerBuilder::create)
                                        .build())
                                .build())
                        .build())
                .build()
                .generateScreen(currentScreen);
    }

    public static ConfigClassHandler<Config> HANDLER = ConfigClassHandler.<Config>createBuilder(Config.class)
            .id(Identifier.fromNamespaceAndPath(VDFM.MOD_ID, "config"))
            .serializer(config -> GsonConfigSerializerBuilder.create(config)
                    .setPath(FabricLoader.getInstance().getConfigDir().resolve("no_more_pads.json5"))
                    .appendGsonBuilder(GsonBuilder::setPrettyPrinting)
                    .setJson5(true)
                    .build())
            .build();
}
