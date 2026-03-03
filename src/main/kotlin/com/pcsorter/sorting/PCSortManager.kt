package com.pcsorter.sorting

import com.cobblemon.mod.common.client.storage.ClientPC
import com.cobblemon.mod.common.pokemon.Pokemon
import com.pcsorter.mixin.ClientBoxAccessor

object PCSortManager {
    var activeCriteria: SortCriteria? = null
        private set
    var activeDirection: SortDirection = SortDirection.ASCENDING
        private set
    var activeSearchQuery: String = ""
        private set

    val isSortActive: Boolean get() = activeCriteria != null
    val isFilterActive: Boolean get() = activeSearchQuery.isNotBlank()
    val isActive: Boolean get() = isSortActive || isFilterActive

    private const val SLOTS_PER_BOX = 30

    // Saved original order for restoration
    private var baseOrder: Map<Int, List<Pokemon?>> = emptyMap()
    // Current sorted view per box
    var sortedView: Map<Int, List<Pokemon?>> = emptyMap()
        private set

    private var sourcePC: ClientPC? = null
    private var hasModifiedSlots = false

    fun captureCurrentOrder(pc: ClientPC) {
        sourcePC = pc
        hasModifiedSlots = false
        val order = mutableMapOf<Int, List<Pokemon?>>()
        for (i in pc.boxes.indices) {
            val box = pc.boxes[i]
            val slots = (box as ClientBoxAccessor).slots
            order[i] = ArrayList(slots)
        }
        baseOrder = order
    }

    fun toggleSort(criteria: SortCriteria) {
        if (activeCriteria == criteria) {
            activeDirection = activeDirection.next()
        } else {
            activeCriteria = criteria
            activeDirection = SortDirection.ASCENDING
        }
        refreshSortedView()
    }

    fun clearSort() {
        activeCriteria = null
        refreshSortedView()
    }

    fun setSearchQuery(query: String) {
        activeSearchQuery = query
        refreshSortedView()
    }

    fun refreshSortedView() {
        val pc = sourcePC ?: return

        // Collect all Pokemon from all boxes (from base order)
        val allPokemon = mutableListOf<Pokemon>()
        for (i in pc.boxes.indices) {
            val baseSlots = baseOrder[i] ?: continue
            for (pokemon in baseSlots) {
                if (pokemon != null) {
                    allPokemon.add(pokemon)
                }
            }
        }

        // Filter
        var filtered = if (activeSearchQuery.isNotBlank()) {
            allPokemon.filter { SearchFilter.matches(it, activeSearchQuery) }
        } else {
            allPokemon.toList()
        }

        // Sort
        val criteria = activeCriteria
        if (criteria != null) {
            val comparator = if (activeDirection == SortDirection.DESCENDING) {
                criteria.comparator.reversed()
            } else {
                criteria.comparator
            }
            filtered = filtered.sortedWith(comparator)
        }

        // Build sorted view per box
        val view = mutableMapOf<Int, List<Pokemon?>>()
        val totalBoxes = pc.boxes.size
        for (boxIndex in 0 until totalBoxes) {
            val boxPokemon = MutableList<Pokemon?>(SLOTS_PER_BOX) { null }
            for (slotIndex in 0 until SLOTS_PER_BOX) {
                val globalIndex = boxIndex * SLOTS_PER_BOX + slotIndex
                if (globalIndex < filtered.size) {
                    boxPokemon[slotIndex] = filtered[globalIndex]
                }
            }
            view[boxIndex] = boxPokemon
        }
        sortedView = view

        // Apply sorted order to ClientPC boxes directly
        applySortedOrder(pc)
    }

    private fun applySortedOrder(pc: ClientPC) {
        if (!isActive) return
        hasModifiedSlots = true
        for (i in pc.boxes.indices) {
            val box = pc.boxes[i]
            val slots = (box as ClientBoxAccessor).slots as MutableList<Pokemon?>
            val sorted = sortedView[i] ?: continue
            for (j in 0 until SLOTS_PER_BOX) {
                if (j < slots.size) {
                    slots[j] = sorted.getOrNull(j)
                }
            }
        }
    }

    fun restoreOrder(pc: ClientPC) {
        for (i in pc.boxes.indices) {
            val box = pc.boxes[i]
            val slots = (box as ClientBoxAccessor).slots as MutableList<Pokemon?>
            val original = baseOrder[i] ?: continue
            for (j in 0 until SLOTS_PER_BOX) {
                if (j < slots.size) {
                    slots[j] = original.getOrNull(j)
                }
            }
        }
    }

    fun reset() {
        val pc = sourcePC
        if (pc != null && baseOrder.isNotEmpty() && hasModifiedSlots) {
            restoreOrder(pc)
        }
        activeCriteria = null
        activeDirection = SortDirection.ASCENDING
        activeSearchQuery = ""
        sortedView = emptyMap()
        baseOrder = emptyMap()
        sourcePC = null
    }
}
