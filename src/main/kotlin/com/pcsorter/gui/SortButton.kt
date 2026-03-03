package com.pcsorter.gui

import com.pcsorter.sorting.PCSortManager
import com.pcsorter.sorting.SortCriteria
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.components.Button
import net.minecraft.client.resources.sounds.SimpleSoundInstance
import net.minecraft.network.chat.Component
import net.minecraft.sounds.SoundEvents

class SortButton(
    x: Int,
    y: Int,
    width: Int,
    private val criteria: SortCriteria,
    private val onSort: () -> Unit
) : Button(
    x, y, width, HEIGHT,
    Component.literal(criteria.displayName),
    { _ -> },
    DEFAULT_NARRATION
) {

    companion object {
        const val HEIGHT = 20
    }

    private val isCurrentlyActive: Boolean
        get() = PCSortManager.activeCriteria == criteria

    override fun renderWidget(guiGraphics: GuiGraphics, mouseX: Int, mouseY: Int, delta: Float) {
        // Use vanilla button rendering for Minecraft style
        super.renderWidget(guiGraphics, mouseX, mouseY, delta)

        // Draw active indicator overlay
        if (isCurrentlyActive) {
            // Highlight border for active sort
            guiGraphics.renderOutline(x, y, width, height, 0xFF_55FF55.toInt())

            // Draw direction arrow on the right side
            val font = Minecraft.getInstance().font
            val arrow = PCSortManager.activeDirection.symbol()
            val arrowX = x + width - font.width(arrow) - 2
            val arrowY = y + (height - 8) / 2
            guiGraphics.drawString(font, arrow, arrowX, arrowY, 0x55FF55, true)
        }
    }

    override fun getMessage(): Component {
        return Component.literal(criteria.displayName)
    }

    override fun onPress() {
        Minecraft.getInstance().soundManager.play(
            SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0f)
        )
        PCSortManager.toggleSort(criteria)
        onSort()
    }
}
