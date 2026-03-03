package com.pcsorter.mixin;

import com.cobblemon.mod.common.client.gui.pc.PCGUI;
import com.cobblemon.mod.common.client.gui.pc.StorageWidget;
import com.cobblemon.mod.common.client.storage.ClientPC;
import com.pcsorter.gui.SortPanel;
import com.pcsorter.sorting.PCSortManager;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PCGUI.class)
public abstract class PCGUIMixin extends Screen {

    protected PCGUIMixin(Component title) {
        super(title);
    }

    @Inject(method = "init", at = @At("TAIL"), remap = true)
    private void pcsorter$onInit(CallbackInfo ci) {
        PCGUIAccessor accessor = (PCGUIAccessor) this;
        ClientPC pc = accessor.getPc();

        // Capture original order before any sorting
        PCSortManager.INSTANCE.captureCurrentOrder(pc);

        // Calculate GUI position (center of screen)
        int guiWidth = 315;
        int guiLeft = (this.width - guiWidth) / 2;
        int guiTop = (this.height - 200) / 2;

        SortPanel.INSTANCE.init(
                this,
                guiLeft,
                guiTop,
                () -> {
                    // Force refresh of storage widget display after sorting
                    StorageWidget sw = accessor.getStorageWidget();
                    if (sw != null) {
                        ((StorageWidgetAccessor) (Object) sw).invokeSetupStorageSlots();
                    }
                    return null;
                }
        );
    }

    @Inject(method = "render", at = @At("TAIL"), remap = true)
    private void pcsorter$onRender(GuiGraphics guiGraphics, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        SortPanel.INSTANCE.render(guiGraphics, mouseX, mouseY, delta);
    }
}
