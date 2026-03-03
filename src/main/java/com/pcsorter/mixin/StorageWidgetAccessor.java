package com.pcsorter.mixin;

import com.cobblemon.mod.common.client.gui.pc.StorageWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(StorageWidget.class)
public interface StorageWidgetAccessor {
    @Invoker(value = "setupStorageSlots", remap = false)
    void invokeSetupStorageSlots();
}
