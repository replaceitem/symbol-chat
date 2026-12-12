package net.replaceitem.symbolchat;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackType;
import net.replaceitem.symbolchat.config.Config;
import net.replaceitem.symbolchat.resource.FontManager;
import net.replaceitem.symbolchat.resource.SymbolManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jspecify.annotations.Nullable;

import java.util.Objects;

public class SymbolChat implements ClientModInitializer {
    public static final String NAMESPACE = "symbol-chat";
    public static final Logger LOGGER = LogManager.getLogger(NAMESPACE);

    public static boolean isPanelOpen = false;
    public static int selectedTab = 0;

    @Nullable
    private static Config config;

    private static final SymbolManager symbolManager = new SymbolManager();
    private static final FontManager fontManager = new FontManager();


    @Override
    public void onInitializeClient() {
        config = new Config();
        config.load();
        config.favoriteSymbols.observe(symbolManager::onCustomSymbolsChanged);
        config.customKaomojis.observe(symbolManager::onCustomKaomojisChanged);
        ResourceLoader resourceLoader = ResourceLoader.get(PackType.CLIENT_RESOURCES);
        resourceLoader.registerReloadListener(Identifier.fromNamespaceAndPath(NAMESPACE,"symbols"), symbolManager);
        resourceLoader.registerReloadListener(Identifier.fromNamespaceAndPath(NAMESPACE,"fonts"), fontManager);
    }

    public static Config getConfig() {
        return Objects.requireNonNull(config);
    }

    public static SymbolManager getSymbolManager() {
        return Objects.requireNonNull(symbolManager);
    }

    public static FontManager getFontManager() {
        return Objects.requireNonNull(fontManager);
    }
}
