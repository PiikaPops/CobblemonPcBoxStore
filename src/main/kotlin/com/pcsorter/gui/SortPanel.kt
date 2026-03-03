package com.pcsorter.gui

import com.pcsorter.mixin.ScreenAccessor
import com.pcsorter.sorting.PCSortManager
import com.pcsorter.sorting.SortCriteria
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.screens.Screen

object SortPanel {
    private val buttons = mutableListOf<SortButton>()
    private var searchBar: SearchBar? = null
    private var visible = false

    // Sort criteria shown as buttons
    private val mainCriteria = listOf(
        SortCriteria.POKEDEX_NUMBER,
        SortCriteria.NAME,
        SortCriteria.LEVEL,
        SortCriteria.IV_TOTAL,
        SortCriteria.NATURE,
        SortCriteria.TYPE
    )

    fun init(screen: Screen, guiLeft: Int, guiTop: Int, onUpdate: () -> Unit) {
        buttons.clear()
        visible = true

        val accessor = screen as ScreenAccessor

        // Layout: horizontal row of buttons BELOW the PC GUI
        // PC GUI is roughly 315 wide, 200 tall from guiTop
        val pcGuiWidth = 315
        val pcGuiHeight = 200
        val bottomY = guiTop + pcGuiHeight + 4 // 4px gap below PC

        val buttonHeight = SortButton.HEIGHT // 20px (standard MC button)
        val buttonPadding = 2
        val totalButtons = mainCriteria.size
        val buttonWidth = 52

        // Center the button row under the PC
        val totalRowWidth = totalButtons * buttonWidth + (totalButtons - 1) * buttonPadding
        val rowStartX = guiLeft + (pcGuiWidth - totalRowWidth) / 2

        var currentX = rowStartX
        for (criteria in mainCriteria) {
            val button = SortButton(
                x = currentX,
                y = bottomY,
                width = buttonWidth,
                criteria = criteria,
                onSort = onUpdate
            )
            buttons.add(button)
            accessor.invokeAddRenderableWidget(button)
            currentX += buttonWidth + buttonPadding
        }

        // Search bar on the second row, below buttons
        val searchY = bottomY + buttonHeight + 4
        val searchWidth = totalRowWidth
        val bar = SearchBar(
            x = rowStartX,
            y = searchY,
            width = searchWidth,
            onSearch = { query ->
                PCSortManager.setSearchQuery(query)
                onUpdate()
            }
        )
        searchBar = bar
        accessor.invokeAddRenderableWidget(bar)
    }

    fun render(guiGraphics: GuiGraphics, mouseX: Int, mouseY: Int, delta: Float) {
        if (!visible) return

        // Status text below the search bar
        if (PCSortManager.isActive) {
            val font = Minecraft.getInstance().font
            val bar = searchBar ?: return
            val statusY = bar.y + SearchBar.HEIGHT + 3
            val statusText = when {
                PCSortManager.isSortActive && PCSortManager.isFilterActive -> "Sorted + Filtered"
                PCSortManager.isSortActive -> "Sorted"
                else -> "Filtered"
            }
            val textWidth = font.width(statusText)
            val textX = bar.x + (bar.width - textWidth) / 2
            guiGraphics.drawString(font, statusText, textX, statusY, 0x55FF55, true)
        }
    }

    fun cleanup() {
        buttons.clear()
        searchBar = null
        visible = false
    }
}
