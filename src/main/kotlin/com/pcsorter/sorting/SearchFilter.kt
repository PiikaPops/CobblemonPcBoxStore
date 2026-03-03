package com.pcsorter.sorting

import com.cobblemon.mod.common.pokemon.Pokemon

object SearchFilter {

    fun matches(pokemon: Pokemon, query: String): Boolean {
        if (query.isBlank()) return true

        val tokens = tokenize(query)
        return tokens.all { token -> matchesToken(pokemon, token) }
    }

    private fun tokenize(query: String): List<String> {
        return query.trim().split("\\s+".toRegex())
    }

    private fun matchesToken(pokemon: Pokemon, token: String): Boolean {
        val lower = token.lowercase()

        // Prefix-based filters
        if (lower.startsWith("type:")) {
            val typeQuery = lower.removePrefix("type:")
            return pokemon.primaryType.name.lowercase().contains(typeQuery) ||
                    pokemon.secondaryType?.name?.lowercase()?.contains(typeQuery) == true
        }

        if (lower.startsWith("nature:")) {
            val natureQuery = lower.removePrefix("nature:")
            return pokemon.nature.name.toString().lowercase().contains(natureQuery)
        }

        if (lower.startsWith("ability:")) {
            val abilityQuery = lower.removePrefix("ability:")
            return pokemon.ability.name.lowercase().contains(abilityQuery)
        }

        if (lower.startsWith("move:")) {
            val moveQuery = lower.removePrefix("move:")
            return pokemon.moveSet.any { it.name.lowercase().contains(moveQuery) }
        }

        // IV filter: iv>100, iv<50, iv=186
        val ivMatch = Regex("^iv([><=])(\\d+)$").find(lower)
        if (ivMatch != null) {
            val op = ivMatch.groupValues[1]
            val value = ivMatch.groupValues[2].toIntOrNull() ?: return false
            val total = SortCriteria.totalIVs(pokemon)
            return when (op) {
                ">" -> total > value
                "<" -> total < value
                "=" -> total == value
                else -> false
            }
        }

        // Level filter: lv>50, lv<10, lv=100
        val lvMatch = Regex("^lv([><=])(\\d+)$").find(lower)
        if (lvMatch != null) {
            val op = lvMatch.groupValues[1]
            val value = lvMatch.groupValues[2].toIntOrNull() ?: return false
            return when (op) {
                ">" -> pokemon.level > value
                "<" -> pokemon.level < value
                "=" -> pokemon.level == value
                else -> false
            }
        }

        // Keyword: shiny
        if (lower == "shiny") {
            return pokemon.shiny
        }

        // Pokédex number (pure digit)
        val dexNumber = lower.toIntOrNull()
        if (dexNumber != null) {
            return pokemon.species.nationalPokedexNumber == dexNumber
        }

        // Default: match against species name or nickname
        val speciesName = pokemon.species.name.lowercase()
        val nickname = pokemon.nickname?.string?.lowercase() ?: ""
        return speciesName.contains(lower) || nickname.contains(lower)
    }
}
