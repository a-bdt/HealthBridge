// SPDX-FileCopyrightText: 2026 Andreas Behrendt (abdt)
// SPDX-License-Identifier: AGPL-3.0-or-later

package de.opennutrition.bridge

import androidx.health.connect.client.records.HydrationRecord
import androidx.health.connect.client.records.MealType
import androidx.health.connect.client.records.NutritionRecord
import androidx.health.connect.client.records.Record
import androidx.health.connect.client.records.metadata.Metadata
import androidx.health.connect.client.units.Energy
import androidx.health.connect.client.units.Mass
import androidx.health.connect.client.units.Volume
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest
import java.time.Instant
import java.time.ZoneOffset

internal object OwnRecordsBackup {
    const val maxBytes = 2_000_000
    private const val schema = "healthbridge-own-entries/1"
    private const val maxRecords = 5000
    private val idPattern = Regex("(food|water)-[0-9a-f]{64}")
    private val mealTypes = setOf(MealType.MEAL_TYPE_UNKNOWN, MealType.MEAL_TYPE_BREAKFAST,
        MealType.MEAL_TYPE_LUNCH, MealType.MEAL_TYPE_DINNER, MealType.MEAL_TYPE_SNACK)

    fun encode(records: List<Record>, packageName: String): ByteArray {
        require(records.size <= maxRecords)
        val rows = JSONArray()
        records.forEach { record ->
            require(record.metadata.dataOrigin.packageName == packageName)
            val id = requireNotNull(record.metadata.clientRecordId)
            require(idPattern.matches(id))
            val row = JSONObject().put("id", id)
            when (record) {
                is NutritionRecord -> {
                    require(id.startsWith("food-"))
                    putInterval(row, record.startTime, record.endTime, record.startZoneOffset, record.endZoneOffset)
                    row.put("name", record.name).put("meal", record.mealType)
                    row.put("energy", record.energy?.inKilocalories)
                    row.put("protein", record.protein?.inGrams)
                    row.put("carbs", record.totalCarbohydrate?.inGrams)
                    row.put("fat", record.totalFat?.inGrams)
                    row.put("sugar", record.sugar?.inGrams)
                    row.put("fiber", record.dietaryFiber?.inGrams)
                    row.put("caffeine", record.caffeine?.inMilligrams)
                }
                is HydrationRecord -> {
                    require(id.startsWith("water-"))
                    putInterval(row, record.startTime, record.endTime, record.startZoneOffset, record.endZoneOffset)
                    row.put("water", record.volume.inMilliliters)
                }
                else -> error("Unsupported Health Connect record")
            }
            rows.put(row)
        }
        val payload = rows.toString()
        return JSONObject().put("schema", schema).put("origin", packageName)
            .put("payload", payload).put("sha256", digest(payload)).toString().toByteArray()
            .also { require(it.size <= maxBytes) }
    }

    fun decode(bytes: ByteArray, packageName: String): List<Record> {
        require(bytes.size in 1..maxBytes)
        val envelope = JSONObject(bytes.decodeToString(throwOnInvalidSequence = true))
        require(envelope.getString("schema") == schema && envelope.getString("origin") == packageName)
        val payload = envelope.getString("payload")
        require(digest(payload) == envelope.getString("sha256"))
        val rows = JSONArray(payload)
        require(rows.length() <= maxRecords)
        val seen = mutableSetOf<String>()
        val now = Instant.now()
        return List(rows.length()) { index ->
            val row = rows.getJSONObject(index)
            val id = row.getString("id")
            require(idPattern.matches(id) && seen.add(id))
            val start = Instant.parse(row.getString("start"))
            val end = Instant.parse(row.getString("end"))
            require(start < end && start <= now)
            val startOffset = offset(row, "startOffset")
            val endOffset = offset(row, "endOffset")
            val metadata = Metadata.manualEntry(clientRecordId = id)
            if (id.startsWith("water-")) {
                val volume = requireNotNull(number(row, "water"))
                require(volume > 0)
                HydrationRecord(start, startOffset, end, endOffset, Volume.milliliters(volume), metadata)
            } else {
                val meal = row.getInt("meal")
                require(meal in mealTypes)
                NutritionRecord(
                    startTime = start, startZoneOffset = startOffset, endTime = end, endZoneOffset = endOffset,
                    metadata = metadata, name = row.optString("name").takeIf(String::isNotEmpty), mealType = meal,
                    energy = number(row, "energy")?.let { Energy.kilocalories(it) },
                    protein = number(row, "protein")?.let { Mass.grams(it) },
                    totalCarbohydrate = number(row, "carbs")?.let { Mass.grams(it) },
                    totalFat = number(row, "fat")?.let { Mass.grams(it) },
                    sugar = number(row, "sugar")?.let { Mass.grams(it) },
                    dietaryFiber = number(row, "fiber")?.let { Mass.grams(it) },
                    caffeine = number(row, "caffeine")?.let { Mass.milligrams(it) },
                )
            }
        }
    }

    private fun putInterval(row: JSONObject, start: Instant, end: Instant, from: ZoneOffset?, to: ZoneOffset?) {
        row.put("start", start.toString()).put("end", end.toString())
        row.put("startOffset", from?.totalSeconds).put("endOffset", to?.totalSeconds)
    }

    private fun offset(row: JSONObject, key: String) =
        if (row.isNull(key)) null else ZoneOffset.ofTotalSeconds(row.getInt(key))

    private fun number(row: JSONObject, key: String): Double? {
        if (row.isNull(key)) return null
        return (row.get(key) as? Number)?.toDouble()
            ?.also { require(it.isFinite() && it >= 0.0) } ?: error("Invalid numeric value")
    }

    private fun digest(payload: String) = MessageDigest.getInstance("SHA-256")
        .digest(payload.toByteArray()).joinToString("") { "%02x".format(it) }
}
