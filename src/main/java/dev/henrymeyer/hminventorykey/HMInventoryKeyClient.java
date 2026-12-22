package dev.henrymeyer.hminventorykey;

import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Properties;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.LoggerFactory;

public final class HMInventoryKeyClient implements ClientModInitializer {
    private static final String SETTING = "preferHotbarSwap";
    private static final Path CONFIG = FabricLoader.getInstance().getConfigDir().resolve("hm-inventory-key.properties");
    private static boolean preferHotbarSwap = true;

    @Override
    public void onInitializeClient() {
        try (var reader = Files.newBufferedReader(CONFIG)) {
            var properties = new Properties();
            properties.load(reader);
            preferHotbarSwap = !"false".equalsIgnoreCase(properties.getProperty(SETTING, "").strip());
        } catch (NoSuchFileException missing) {
            // The default applies until the player changes the setting.
        } catch (IOException | IllegalArgumentException error) {
            LoggerFactory.getLogger("HM Inventory Key").warn("Could not read {}", CONFIG, error);
        }
    }

    public static boolean preferHotbarSwap() {
        return preferHotbarSwap;
    }

    public static void setPreferHotbarSwap(boolean enabled) throws IOException {
        Path directory = Files.createDirectories(CONFIG.getParent());
        Path temporaryConfig = Files.createTempFile(directory, "hm-inventory-key-", ".tmp");
        try {
            Files.writeString(temporaryConfig, SETTING + "=" + enabled + "\n");
            try {
                Files.move(temporaryConfig, CONFIG, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException unsupported) {
                Files.move(temporaryConfig, CONFIG, StandardCopyOption.REPLACE_EXISTING);
            }
            preferHotbarSwap = enabled;
        } finally {
            Files.deleteIfExists(temporaryConfig);
        }
    }
}
