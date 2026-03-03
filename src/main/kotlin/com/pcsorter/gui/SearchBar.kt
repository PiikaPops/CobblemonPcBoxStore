package com.pcsorter.gui

import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.components.EditBox
import net.minecraft.network.chat.Component

class SearchBar(
    x: Int,
    y: Int,
    width: Int,
    private val onSearch: (String) -> Unit
) : EditBox(
    Minecraft.getInstance().font,
    x, y, width, HEIGHT,
    Component.literal("Search...")
) {

    companion object {
        const val HEIGHT = 20
    }

    init {
        setMaxLength(50)
        setHint(Component.literal("name, shiny, type:..."))
        setResponder { text ->
            onSearch(text)
        }
        // Use bordered style (vanilla EditBox look)
        setBordered(true)
    }
}
