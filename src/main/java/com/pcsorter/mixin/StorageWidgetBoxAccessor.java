package com.pcsorter.mixin;

import com.cobblemon.mod.common.client.gui.pc.StorageWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(StorageWidget.class)
public interface StorageWidgetBoxAccessor {
    @Accessor(value = "box", remap = false)
    int getBox();
}
