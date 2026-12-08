// SPDX-FileCopyrightText: 2026 Andreas Behrendt (abdt)
// SPDX-License-Identifier: AGPL-3.0-or-later

package de.opennutrition.bridge

import java.time.ZonedDateTime

internal const val JOURNAL_FOOD = 1
internal const val JOURNAL_WATER = 2

internal fun journalCompletion(
    time: ZonedDateTime, fingerprint: String, records: Int, source: String?
): String = "done|$time|$fingerprint|$records|${source.orEmpty()}"

internal fun hasCompletedSource(journal: Map<String, *>, source: String): Boolean =
    (journal[source] as? String)?.startsWith("done|") == true ||
        journal.any { (key, value) ->
            key.startsWith("new-") && (value as? String)?.let {
                it.startsWith("done|") && it.split('|').getOrNull(4) == source
            } == true
        }

internal fun journalChangesAfterDeletion(
    journal: Map<String, *>,
    deleted: List<OwnMealIdentity>
): Map<String, String?> = buildMap {
    val completed = journal.mapNotNull { (key, value) ->
        val fields = (value as? String)?.split('|') ?: return@mapNotNull null
        (key to fields).takeIf { fields.firstOrNull() == "done" }
    }.toMap()
    for ((fingerprint, records) in deleted.filter { it.pairKey != null }.groupBy(OwnMealIdentity::pairKey)) {
        val removed = records.fold(0) { bits, record ->
            bits or if (record.nutrition) JOURNAL_FOOD else JOURNAL_WATER
        }
        val matched = completed.filterValues { it.getOrNull(2) == fingerprint }
        for ((key, fields) in matched) {
            val expected = fields.getOrNull(3)?.toIntOrNull() ?: continue
            val remaining = expected and removed.inv()
            put(key, if (remaining == 0) null else fields.toMutableList().apply {
                this[3] = remaining.toString()
            }.joinToString("|"))
        }
        if (matched.isNotEmpty() || !isUnambiguousMealPair(records)) continue
        val legacyKey = "timed-$fingerprint"
        val legacy = completed[legacyKey]?.takeIf { it.size == 2 } ?: continue
        val time = legacy[1]
        if (runCatching { ZonedDateTime.parse(time).toInstant() }.getOrNull() != records.first().start) continue
        val sameTime = completed.filterValues { it.size == 2 && it[1] == time }
        put(legacyKey, null)
        if (sameTime.keys.count { it.startsWith("timed-") } == 1) {
            sameTime.keys.singleOrNull { it.startsWith("source-") }?.let { put(it, null) }
        }
    }
}

internal fun reviewedJournalKey(
    newMealId: String?,
    sourceKey: String?,
    sourceCompleted: Boolean,
    reviewed: Map<String, String>,
    originalImport: Map<String, String>?,
    fingerprint: String
): String {
    if (newMealId != null) return "new-$newMealId"
    val onlyFilledRequiredType = originalImport != null && originalImport["meal_type"].isNullOrBlank() &&
        reviewed["meal_type"].orEmpty().isNotBlank() &&
        reviewed.minus("meal_type") == originalImport.minus("meal_type")
    if (sourceKey != null && (!sourceCompleted || originalImport == null || reviewed == originalImport || onlyFilledRequiredType)) {
        return sourceKey
    }
    return "timed-$fingerprint"
}

internal fun reviewedNumber(raw: String, label: String): Double? {
    if (raw.isEmpty()) return null
    val number = raw.replace(',', '.').toDoubleOrNull()
    require(number != null && number.isFinite() && number >= 0) { "Ungültiger Wert für $label." }
    return if (number == 0.0) 0.0 else number
}
