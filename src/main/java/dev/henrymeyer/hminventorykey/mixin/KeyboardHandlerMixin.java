package dev.henrymeyer.hminventorykey.mixin;

import java.util.HashSet;
import java.util.Set;

import com.mojang.blaze3d.platform.InputConstants;
import dev.henrymeyer.hminventorykey.HMInventoryKeyClient;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardHandler.class)
abstract class KeyboardHandlerMixin {
    @Shadow @Final private Minecraft minecraft;
    @Unique private final Set<Integer> hmInventoryKey$handledKeys = new HashSet<>();

    // Vanilla switches away from mouse input here, which makes the hovered slot disappear.
    @Inject(method = "keyPress", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/gui/Gui;screen()Lnet/minecraft/client/gui/screens/Screen;",
        ordinal = 0), cancellable = true)
    private void hmInventoryKey$preferHotbarSwap(long window, int action, KeyEvent event, CallbackInfo ci) {
        if (action == InputConstants.RELEASE || event.repeat()) {
            boolean handled = action == InputConstants.RELEASE
                ? hmInventoryKey$handledKeys.remove(event.key())
                : hmInventoryKey$handledKeys.contains(event.key());
            if (handled) {
                ci.cancel();
            }
            return;
        }

        hmInventoryKey$handledKeys.remove(event.key());
        if (!HMInventoryKeyClient.preferHotbarSwap() || action != InputConstants.PRESS
            || !(event.isCycleFocus() || event.isSelection()
                || event.isLeft() || event.isRight() || event.isUp() || event.isDown())
            || !(minecraft.gui.screen() instanceof AbstractContainerScreen<?> screen)
            || screen.isInputCaptured() || !screen.getMenu().getCarried().isEmpty()
            || minecraft.player == null || minecraft.player.isSpectator()) {
            return;
        }

        if (screen instanceof CreativeModeInventoryScreen creative
                && (!creative.isInventoryOpen() || minecraft.options.keyChat.matches(event))) {
            return;
        }

        var focus = screen.getCurrentFocusPath();
        if (event.isSelection() && focus != null && !(focus.leafComponent() instanceof SlotWidget)) {
            return;
        }

        var options = minecraft.options;
        if (options.keyInventory.matches(event) || options.keySwapOffhand.matches(event)
            || options.keyRepeatRecipeOrTrade.matches(event)) {
            return;
        }

        var access = (ContainerScreenAccess) screen;
        var hovered = access.hmInventoryKey$getHoveredSlot();
        if (hovered == null) {
            return;
        }

        Slot slot = hovered.slot();
        if (screen instanceof CreativeModeInventoryScreen && slot.container != minecraft.player.getInventory()) {
            return;
        }

        for (int index = 0; index < options.keyHotbarSlots.length; index++) {
            if (options.keyHotbarSlots[index].matches(event)) {
                if (hmInventoryKey$canSwap(slot, minecraft.player, index)
                    && access.hmInventoryKey$checkHotbarKeyPressed(event)) {
                    // Ignore repeats and release for the key press that performed the swap.
                    hmInventoryKey$handledKeys.add(event.key());
                    ci.cancel();
                }
                return;
            }
        }
    }

    @Unique
    private static boolean hmInventoryKey$canSwap(Slot slot, LocalPlayer player, int index) {
        var inventory = player.getInventory();
        if (!slot.isActive() || slot.isFake()
            || (slot.container == inventory && slot.getContainerSlot() == index)) {
            return false;
        }

        var hotbar = inventory.getItem(index);
        var target = slot.getItem();
        return (!target.isEmpty() || !hotbar.isEmpty())
            && (target.isEmpty() || slot.mayPickup(player))
            && (hotbar.isEmpty() || (slot.mayPlace(hotbar) && slot.getMaxStackSize(hotbar) > 0));
    }
}
