// SPDX-FileCopyrightText: 2026 Andreas Behrendt (abdt)
// SPDX-License-Identifier: AGPL-3.0-or-later

package de.opennutrition.bridge

import java.math.BigDecimal

internal data class MealComponent(val name: String, val values: Map<String, String>, val amount: String? = null) {
    val label: String get() = amount?.let { "$name · $it" } ?: name
}

internal class MealComponents {
    val items = mutableListOf<MealComponent>()

    fun incomplete(keys: Set<String>): Set<String> = keys.filterTo(linkedSetOf()) { key ->
        val known = items.count { it.values.containsKey(key) }
        known in 1 until items.size
    }

    fun totals(keys: Set<String>): Map<String, String> = keys.mapNotNull { key ->
        val values = items.mapNotNull { it.values[key]?.toBigDecimalOrNull() }
        if (values.isEmpty()) null else key to values.reduce(BigDecimal::add).stripTrailingZeros().toPlainString()
    }.toMap()
}
