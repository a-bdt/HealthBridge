// SPDX-FileCopyrightText: 2026 Andreas Behrendt (abdt)
// SPDX-License-Identifier: AGPL-3.0-or-later

package de.opennutrition.bridge

import android.content.Context
import android.os.Build
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.HydrationRecord
import androidx.health.connect.client.records.NutritionRecord
import androidx.health.connect.client.records.Record
import androidx.health.connect.client.records.metadata.DataOrigin
import androidx.health.connect.client.request.ReadRecordsRequest
import androidx.health.connect.client.time.TimeRangeFilter
import java.time.Instant
import java.time.temporal.ChronoUnit
import kotlin.reflect.KClass

internal class OwnRecordsStore(private val context: Context) {
    companion object {
        val usesLimitedHistory: Boolean get() = Build.VERSION.SDK_INT < 34
        fun isAvailable(context: Context) =
            HealthConnectClient.getSdkStatus(context) == HealthConnectClient.SDK_AVAILABLE
    }

    private val client = HealthConnectClient.getOrCreate(context)
    private val readPermissions = setOf(
        HealthPermission.getReadPermission(NutritionRecord::class),
        HealthPermission.getReadPermission(HydrationRecord::class)
    )

    suspend fun missingReadPermissions() = readPermissions - client.permissionController.getGrantedPermissions()

    suspend fun entries(): List<OwnEntry> {
        val now = Instant.now()
        val time = if (usesLimitedHistory) {
            TimeRangeFilter.between(now.minus(30, ChronoUnit.DAYS), now)
        } else {
            TimeRangeFilter.before(now)
        }
        return (read(client, NutritionRecord::class, time).map(::nutrition) +
            read(client, HydrationRecord::class, time).map(::hydration)).sortedByDescending { it.time }
    }

    suspend fun backupRecords(): List<Record> {
        check(!usesLimitedHistory) { "Full Health Connect history is unavailable." }
        check(missingReadPermissions().isEmpty()) { "Health Connect read permissions are required." }
        val time = TimeRangeFilter.before(Instant.now())
        return read(client, NutritionRecord::class, time) + read(client, HydrationRecord::class, time)
    }

    data class RestoreResult(val restored: Int, val skipped: Int, val incomplete: Boolean)

    suspend fun restoreRecords(records: List<Record>): RestoreResult {
        val existing = backupRecords().mapNotNull { it.metadata.clientRecordId }.toSet()
        val pending = records.filter { it.metadata.clientRecordId !in existing }
        val skipped = records.size - pending.size
        var restored = 0
        for (batch in pending.chunked(100)) {
            try {
                client.insertRecords(batch)
                restored += batch.size
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (_: Exception) {
                return RestoreResult(restored, skipped, incomplete = true)
            }
        }
        return RestoreResult(restored, skipped, incomplete = false)
    }

    suspend fun delete(entry: OwnEntry) {
        val type = if (entry.nutrition) NutritionRecord::class else HydrationRecord::class
        client.deleteRecords(type, listOf(entry.id), emptyList())
    }

    private suspend fun <T : Record> read(
        client: HealthConnectClient,
        type: KClass<T>,
        time: TimeRangeFilter
    ): List<T> = buildList {
        val ownOrigin = DataOrigin(context.packageName)
        var page: String? = null
        do {
            val result = client.readRecords(ReadRecordsRequest(type, time,
                dataOriginFilter = setOf(ownOrigin), pageToken = page))
            addAll(result.records.filter { it.metadata.dataOrigin == ownOrigin })
            page = result.pageToken?.takeIf(String::isNotEmpty)
        } while (page != null)
    }

    private fun nutrition(record: NutritionRecord) = OwnEntry(
        true, record.metadata.id, record.metadata.clientRecordId,
        record.startTime, record.endTime,
        record.name?.takeIf(String::isNotBlank) ?: "Ernährung",
        listOfNotNull(
            record.energy?.let { "${it.inKilocalories} kcal" },
            record.protein?.let { "Protein: ${it.inGrams} g" },
            record.totalCarbohydrate?.let { "Kohlenhydrate: ${it.inGrams} g" },
            record.totalFat?.let { "Fett: ${it.inGrams} g" },
            record.sugar?.let { "Zucker: ${it.inGrams} g" },
            record.dietaryFiber?.let { "Ballaststoffe: ${it.inGrams} g" },
            record.caffeine?.let { "Koffein: ${it.inMilligrams} mg" }
        ).joinToString(" · ")
    )

    private fun hydration(record: HydrationRecord) = OwnEntry(
        false, record.metadata.id, record.metadata.clientRecordId,
        record.startTime, record.endTime, "Hydrierung", "${record.volume.inMilliliters} ml"
    )
}

internal data class OwnEntry(
    val nutrition: Boolean,
    val id: String,
    val clientId: String?,
    val time: Instant,
    val end: Instant,
    val title: String,
    val values: String
) {
    val identity = OwnMealIdentity(nutrition, clientId, time, end)
    val pairKey = identity.pairKey

}
