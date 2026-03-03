package com.pcsorter.mixin;

import com.cobblemon.mod.common.client.gui.pc.PCGUI;
import com.pcsorter.gui.SortPanel;
import com.pcsorter.sorting.PCSortManager;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Screen.class)
public abstract class PCGUICloseMixin {

    @Inject(method = "removed", at = @At("HEAD"))
    private void pcsorter$onRemoved(CallbackInfo ci) {
        // Only act when the PCGUI screen is closing
        if ((Object) this instanceof PCGUI) {
            PCSortManager.INSTANCE.reset();
            SortPanel.INSTANCE.cleanup();
        }
    }
}
