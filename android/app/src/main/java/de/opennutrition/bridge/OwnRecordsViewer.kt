// SPDX-FileCopyrightText: 2026 Andreas Behrendt (abdt)
// SPDX-License-Identifier: AGPL-3.0-or-later

package de.opennutrition.bridge

import android.app.AlertDialog
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.activity.ComponentActivity
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.time.ZoneId
import java.time.format.DateTimeFormatter

internal class OwnRecordsViewer(
    private val activity: ComponentActivity,
    private val scope: CoroutineScope,
    private val requestPermissions: (Set<String>) -> Unit,
    private val writeLock: Mutex,
    private val onDeleted: (List<OwnMealIdentity>) -> Unit
) {
    private fun tr(de: String, en: String) = if (activity.resources.configuration.locales[0].language == "de") de else en
    private var loading = false

    fun show() {
        if (loading) return
        if (!OwnRecordsStore.isAvailable(activity)) {
            message(tr("Health Connect fehlt oder benötigt ein Update.", "Health Connect is missing or needs an update."))
            return
        }
        loading = true
        scope.launch {
            try {
                val store = OwnRecordsStore(activity)
                val missing = store.missingReadPermissions()
                if (missing.isNotEmpty()) {
                    AlertDialog.Builder(activity)
                        .setTitle(tr("Eigene Datensätze", "Own records"))
                        .setMessage(tr("Zum Anzeigen eigener Ernährungs- und Hydrierungseinträge sind Leseberechtigungen erforderlich.", "Viewing your nutrition and hydration records requires read access."))
                        .setNegativeButton(tr("Schließen", "Close"), null)
                        .setPositiveButton(tr("Berechtigungen öffnen", "Open permissions")) { _, _ -> requestPermissions(missing) }
                        .show()
                    return@launch
                }
                showList(store, store.entries())
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                message(tr("Eigene Datensätze konnten nicht geladen werden. Prüfe die Health-Connect-Berechtigungen.", "Could not load your records. Check Health Connect permissions."))
            } finally {
                loading = false
            }
        }
    }

    private fun showList(store: OwnRecordsStore, items: List<OwnEntry>) {
        val body = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            val padding = (16 * resources.displayMetrics.density).toInt()
            setPadding(padding, padding, padding, padding)
        }
        if (OwnRecordsStore.usesLimitedHistory) {
            body.addView(TextView(activity).apply { text = tr("Anzeige der letzten 30 Tage.", "Showing the last 30 days.") })
        }
        if (items.isEmpty()) {
            body.addView(TextView(activity).apply { text = tr("Keine eigenen Einträge im verfügbaren Zeitraum.", "No records in the available period.") })
        }
        val dialog = AlertDialog.Builder(activity)
            .setTitle(tr("Eigene Datensätze", "Own records"))
            .setView(ScrollView(activity).apply { addView(body) })
            .setPositiveButton(tr("Schließen", "Close"), null)
            .create()
        val byKey = items.filter { it.pairKey != null }.groupBy(OwnEntry::pairKey)
        val displayedPairs = mutableSetOf<String>()
        items.forEach { entry ->
            val candidates = byKey[entry.pairKey].orEmpty()
            val pair = candidates.takeIf {
                isUnambiguousMealPair(it.map(OwnEntry::identity))
            }
            if (pair == null) {
                body.addView(entryButton(entry, null, store, dialog))
            } else if (displayedPairs.add(checkNotNull(entry.pairKey))) {
                val card = LinearLayout(activity).apply {
                    orientation = LinearLayout.VERTICAL
                    setPadding(dp(12), dp(10), dp(12), dp(10))
                    background = GradientDrawable().apply {
                        setColor(Color.rgb(236, 247, 245))
                        setStroke(dp(1), Color.rgb(177, 214, 208))
                        cornerRadius = dp(12).toFloat()
                    }
                }
                body.addView(card, LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = dp(10) })
                card.addView(TextView(activity).apply {
                    text = tr("Mahlzeit mit Hydrierung", "Meal with hydration")
                    setTextColor(Color.rgb(23, 86, 89))
                    setTypeface(typeface, Typeface.BOLD)
                    textSize = 14f
                    setAccessibilityHeading(true)
                })
                card.addView(entryButton(pair.first(OwnEntry::nutrition), pair, store, dialog))
                val hydration = LinearLayout(activity).apply {
                    gravity = Gravity.CENTER_VERTICAL
                    setPaddingRelative(dp(16), 0, 0, 0)
                }
                hydration.addView(android.view.View(activity).apply {
                    setBackgroundColor(Color.rgb(23, 107, 112))
                    importantForAccessibility = android.view.View.IMPORTANT_FOR_ACCESSIBILITY_NO
                }, LinearLayout.LayoutParams(dp(2), dp(40)).apply { marginEnd = dp(8) })
                hydration.addView(entryButton(pair.first { !it.nutrition }, pair, store, dialog),
                    LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
                card.addView(hydration)
            }
        }
        dialog.show()
    }

    private fun dp(value: Int): Int = (value * activity.resources.displayMetrics.density + 0.5f).toInt()

    private fun entryButton(
        entry: OwnEntry, pair: List<OwnEntry>?, store: OwnRecordsStore, dialog: AlertDialog
    ) = Button(activity).apply {
        isAllCaps = false
        gravity = Gravity.START or Gravity.CENTER_VERTICAL
        text = entry.description()
        setOnClickListener {
            val choices = if (pair == null) arrayOf(tr("Diesen Eintrag löschen", "Delete this entry"))
                else arrayOf(tr("Diesen Eintrag löschen", "Delete this entry"), tr("Ganze Mahlzeit löschen", "Delete whole meal"))
            AlertDialog.Builder(activity).setTitle(entry.title).setItems(choices) { _, choice ->
                val selection = if (choice == 1 && pair != null) pair else listOf(entry)
                confirmDelete(store, selection, dialog)
            }.setNegativeButton(tr("Abbrechen", "Cancel"), null).show()
        }
    }

    private fun confirmDelete(store: OwnRecordsStore, entries: List<OwnEntry>, list: AlertDialog) {
        AlertDialog.Builder(activity)
            .setTitle(tr("Ausgewählte Einträge löschen?", "Delete selected entries?"))
            .setMessage(entries.joinToString("\n\n") { it.description() })
            .setNegativeButton(tr("Abbrechen", "Cancel"), null)
            .setPositiveButton(tr("Löschen", "Delete")) { _, _ ->
                list.dismiss()
                loading = true
                scope.launch {
                    try {
                        val removed = mutableListOf<String>()
                        val deleted = mutableListOf<OwnMealIdentity>()
                        val failed = mutableListOf<String>()
                        var journalFailed = false
                        writeLock.withLock {
                            try {
                                for (entry in entries) {
                                    try {
                                        store.delete(entry)
                                        removed += entry.title
                                        deleted += entry.identity
                                    } catch (e: CancellationException) {
                                        throw e
                                    } catch (_: Exception) {
                                        failed += entry.title
                                    }
                                }
                            } finally {
                                journalFailed = runCatching { onDeleted(deleted) }.isFailure
                            }
                        }
                        val result = listOfNotNull(
                            removed.takeIf { it.isNotEmpty() }?.joinToString(prefix = tr("Gelöscht: ", "Deleted: ")),
                            failed.takeIf { it.isNotEmpty() }?.joinToString(prefix = tr("Löschung nicht bestätigt: ", "Deletion not confirmed: ")),
                            tr("Der lokale Duplikatstatus konnte nicht aktualisiert werden.", "Could not update the local duplicate status.").takeIf { journalFailed }
                        )
                        AlertDialog.Builder(activity).setTitle(tr("Löschergebnis", "Deletion results"))
                            .setMessage(result.joinToString("\n"))
                            .setPositiveButton(tr("Aktualisieren", "Refresh")) { _, _ -> show() }
                            .setNegativeButton(tr("Schließen", "Close"), null).show()
                    } finally {
                        loading = false
                    }
                }
            }.show()
    }

    private fun message(text: String) {
        AlertDialog.Builder(activity).setTitle(tr("Eigene Datensätze", "Own records")).setMessage(text)
            .setPositiveButton(tr("Schließen", "Close"), null).show()
    }
    private fun OwnEntry.description(): String {
        val date = time.atZone(ZoneId.systemDefault()).format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss"))
        val category = if (nutrition) tr("Ernährung · ", "Nutrition · ") else ""
        return listOf(category + title, date, values).filter(String::isNotEmpty).joinToString("\n")
    }
}
