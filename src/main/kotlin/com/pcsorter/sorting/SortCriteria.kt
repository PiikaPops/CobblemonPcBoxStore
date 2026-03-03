package com.pcsorter.sorting

import com.cobblemon.mod.common.api.pokemon.stats.Stats
import com.cobblemon.mod.common.pokemon.Pokemon

enum class SortCriteria(
    val displayName: String,
    val comparator: Comparator<Pokemon>
) {
    POKEDEX_NUMBER("Pokédex #", compareBy { it.species.nationalPokedexNumber }),
    NAME("Name", compareBy { it.species.name.lowercase() }),
    LEVEL("Level", compareBy { it.level }),
    IV_TOTAL("IV Total", compareBy { totalIVs(it) }),
    IV_HP("IV HP", compareBy { it.ivs[Stats.HP] ?: 0 }),
    IV_ATK("IV Atk", compareBy { it.ivs[Stats.ATTACK] ?: 0 }),
    IV_DEF("IV Def", compareBy { it.ivs[Stats.DEFENCE] ?: 0 }),
    IV_SPATK("IV SpA", compareBy { it.ivs[Stats.SPECIAL_ATTACK] ?: 0 }),
    IV_SPDEF("IV SpD", compareBy { it.ivs[Stats.SPECIAL_DEFENCE] ?: 0 }),
    IV_SPEED("IV Spe", compareBy { it.ivs[Stats.SPEED] ?: 0 }),
    NATURE("Nature", compareBy { it.nature.name.toString().lowercase() }),
    TYPE("Type", compareBy { it.primaryType.name.lowercase() });

    companion object {
        private val PERMANENT_STATS = listOf(
            Stats.HP, Stats.ATTACK, Stats.DEFENCE,
            Stats.SPECIAL_ATTACK, Stats.SPECIAL_DEFENCE, Stats.SPEED
        )

        fun totalIVs(pokemon: Pokemon): Int {
            return PERMANENT_STATS.sumOf { pokemon.ivs[it] ?: 0 }
        }
    }
}

enum class SortDirection {
    ASCENDING,
    DESCENDING;

    fun next(): SortDirection = when (this) {
        ASCENDING -> DESCENDING
        DESCENDING -> ASCENDING
    }

    fun symbol(): String = when (this) {
        ASCENDING -> "▲"
        DESCENDING -> "▼"
    }
}
