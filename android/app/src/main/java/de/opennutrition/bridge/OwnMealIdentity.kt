// SPDX-FileCopyrightText: 2026 Andreas Behrendt (abdt)
// SPDX-License-Identifier: AGPL-3.0-or-later

package de.opennutrition.bridge

import java.time.Instant

internal data class OwnMealIdentity(
    val nutrition: Boolean,
    val clientId: String?,
    val start: Instant,
    val end: Instant
) {
    val pairKey: String?
        get() {
            val prefix = if (nutrition) "food-" else "water-"
            return clientId?.takeIf { it.startsWith(prefix) }?.removePrefix(prefix)
                ?.takeIf { it.length == 64 && it.all { char -> char in "0123456789abcdef" } }
        }
}

internal fun isUnambiguousMealPair(candidates: List<OwnMealIdentity>): Boolean {
    if (candidates.size != 2) return false
    val (first, second) = candidates
    return first.nutrition != second.nutrition && first.pairKey != null &&
        first.pairKey == second.pairKey && first.start == second.start && first.end == second.end
}
