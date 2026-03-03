package com.pcsorter.mixin;

import com.cobblemon.mod.common.client.gui.pc.PCGUI;
import com.cobblemon.mod.common.client.gui.pc.StorageWidget;
import com.cobblemon.mod.common.client.storage.ClientPC;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(PCGUI.class)
public interface PCGUIAccessor {
    @Accessor(value = "pc", remap = false)
    ClientPC getPc();

    @Accessor(value = "storageWidget", remap = false)
    StorageWidget getStorageWidget();
}
