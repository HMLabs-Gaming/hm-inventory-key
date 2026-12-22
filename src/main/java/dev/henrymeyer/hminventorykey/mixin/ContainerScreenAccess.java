package dev.henrymeyer.hminventorykey.mixin;

import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.KeyEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(AbstractContainerScreen.class)
public interface ContainerScreenAccess {
    @Invoker("getHoveredSlot")
    SlotWidget hmInventoryKey$getHoveredSlot();

    @Invoker("checkHotbarKeyPressed")
    boolean hmInventoryKey$checkHotbarKeyPressed(KeyEvent event);
}
