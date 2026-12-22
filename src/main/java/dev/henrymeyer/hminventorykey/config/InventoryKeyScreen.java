package dev.henrymeyer.hminventorykey.config;

import java.io.IOException;

import dev.henrymeyer.hminventorykey.HMInventoryKeyClient;
import net.minecraft.client.gui.components.AbstractCycleButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.screens.AlertScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import org.slf4j.LoggerFactory;

final class InventoryKeyScreen extends Screen {
    private final Screen parent;
    private HeaderAndFooterLayout layout;

    InventoryKeyScreen(Screen parent) {
        super(Component.literal("HM Inventory Key"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        layout = new HeaderAndFooterLayout(this);
        layout.addTitleHeader(title, font);
        layout.addToContents(CycleButton.onOffBuilder(HMInventoryKeyClient.preferHotbarSwap())
            .create(0, 0, 250, 20, Component.translatable("options.hm-inventory-key.preferHotbarSwap"),
                this::save));
        layout.addToFooter(Button.builder(CommonComponents.GUI_DONE, button -> onClose()).build());
        layout.visitWidgets(this::addRenderableWidget);
        repositionElements();
    }

    @Override
    protected void repositionElements() {
        layout.arrangeElements();
    }

    @Override
    public void onClose() {
        minecraft.gui.setScreen(parent);
    }

    private void save(AbstractCycleButton<Boolean> button, boolean enabled) {
        try {
            HMInventoryKeyClient.setPreferHotbarSwap(enabled);
        } catch (IOException error) {
            button.setValue(HMInventoryKeyClient.preferHotbarSwap());
            LoggerFactory.getLogger("HM Inventory Key").warn("Could not save the hotbar swap setting", error);
            minecraft.gui.setScreen(new AlertScreen(
                () -> minecraft.gui.setScreen(this),
                Component.translatable("options.hm-inventory-key.saveError.title"),
                Component.translatable("options.hm-inventory-key.saveError.message")
            ));
        }
    }
}
