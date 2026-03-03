package com.pcsorter.mixin;

import com.cobblemon.mod.common.client.gui.pc.StorageWidget;
import com.pcsorter.sorting.PCSortManager;
import net.minecraft.client.gui.components.Button;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(StorageWidget.class)
public abstract class StorageWidgetMixin {

    /**
     * When sort/filter is active, disable slot clicks (drag & drop)
     * to prevent sending incorrect swap packets to the server.
     */
    @Inject(method = "onStorageSlotClicked", at = @At("HEAD"), cancellable = true, remap = false)
    private void pcsorter$blockClickWhenSorted(Button button, CallbackInfo ci) {
        if (PCSortManager.INSTANCE.isActive()) {
            ci.cancel();
        }
    }
}
