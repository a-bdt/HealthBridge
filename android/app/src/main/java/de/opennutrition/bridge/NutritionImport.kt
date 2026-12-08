// SPDX-FileCopyrightText: 2026 Andreas Behrendt (abdt)
// SPDX-License-Identifier: AGPL-3.0-or-later

package de.opennutrition.bridge

import org.json.JSONObject
import java.math.BigDecimal
import java.util.Locale

internal class SharedLinkImportException :
    IllegalArgumentException("Das ist ein Link. Kopiere oder teile stattdessen den Antworttext der KI-App.")

internal object NutritionImport {
    private val aliases = mapOf(
        "energy_kcal" to "energie|brennwert|energy|kalorien|calories",
        "protein_g" to "protein|proteins|eiweiß|eiweiss",
        "carbohydrates_g" to "kohlenhydrate|carbohydrates|carbs|total carbohydrate|total carbohydrates",
        "fat_g" to "fett|fat|total fat|gesamtfett",
        "sugar_g" to "zucker|davon zucker|sugar|sugars|of which sugars|total sugars",
        "fiber_g" to "ballaststoffe|fiber|fibre|dietary fiber|dietary fibre",
        "water_ml" to "wasser|water|getränkeflüssigkeit|flüssigkeit",
        "caffeine_mg" to "koffein|caffeine"
    ).flatMap { (key, labels) -> labels.split('|').map { it to key } }.toMap()
    private const val units = "kcal|kj|kg|mg|µg|μg|ug|g|ml|cl|dl|l"
    private val unitPattern = Regex(units)
    private val suffix = Regex("""\s*(?:\(($units)\)|\[($units)\]|\s($units))$""")
    private val quantity = Regex("""([+-]?(?:[0-9]+(?:[.,][0-9]+)?|[.,][0-9]+)(?:e[+-]?[0-9]+)?)\s*($units)?""")
    private val missing = setOf("", "-", "–", "—", "n/a", "na", "null", "k. a.", "k.a.")
    private val unitLabels = setOf("unit", "units", "einheit", "einheiten")
    private val headers = setOf("nährwert", "nährwerte", "nährstoff", "nährwertangaben", "nutrient", "nutrients", "nutrition", "nutrition facts", "nutrition information")
    private val explicitReference = Regex("""\b(?:pro|je|per)\s*100\s*(?:g|ml)\b""")
    private val dualEnergy = Regex("""[0-9]+(?:[.,][0-9]+)?\s*k[jJ]\s*(?:/|\()\s*([0-9]+(?:[.,][0-9]+)?\s*kcal)\)?""")
    private val reference = Regex("""\b(?:pro|je|per)\s*100\s*(?:g|ml)\b|(?<!\S)100\s*(?:g|ml)$""")

    private fun unwrap(input: String): String {
        val trimmed = input.trim(' ', '\r', '\n').trimStart('\uFEFF').trim(' ', '\r', '\n')
        val fence = "\u0060\u0060\u0060"
        return if (trimmed.startsWith(fence) && trimmed.endsWith(fence) && '\n' in trimmed)
            trimmed.substringAfter('\n').dropLast(3).trim(' ', '\r', '\n') else trimmed
    }

    fun isAiResponse(input: String, keys: Set<String>): Boolean {
        val source = unwrap(input)
        return source.startsWith("{") && source.endsWith("}") &&
            runCatching { parse(source, keys)["name"]?.isNotBlank() == true }.getOrDefault(false)
    }

    fun parse(input: String, keys: Set<String>): Map<String, String> {
        require(input.length <= 128_000) { "Der kopierte Text ist zu lang." }
        val source = unwrap(input)
        require(source.isNotBlank()) { "Die Zwischenablage enthält keinen Nährwerttext." }
        if (Regex("https?://\\S+", RegexOption.IGNORE_CASE).matches(source)) {
            throw SharedLinkImportException()
        }
        val values = if (source.startsWith("{")) {
            val json = try {
                JSONObject(source)
            } catch (e: org.json.JSONException) {
                throw IllegalArgumentException("Das kopierte JSON ist ungültig.", e)
            }
            require(json.optString("schema") == "nutrition-bridge/1") { "Unbekanntes JSON-Schema." }
            buildMap {
                for (key in listOf("name", "meal_type", "datetime") + keys) {
                    if (json.isNull(key)) continue
                    val rawValue = json.get(key)
                    require(rawValue is String || (key in keys && rawValue is Number)) {
                        "Ungültiger Wert für $key."
                    }
                    val value = rawValue.toString().trim()
                    if (clean(value) in missing) continue
                    put(key, if (key in keys) normalize(key, value, "") else value)
                }
            }
        } else parseTable(source)
        require(keys.any { it in values }) { "Keine bekannten Nährwerte gefunden." }
        return values
    }

    private fun parseTable(source: String): Map<String, String> = buildMap {
        var header: List<String>? = null
        for (line in source.lineSequence()) {
            val row = split(line)
            val label = clean(row.first())
            if (explicitReference.containsMatchIn(clean(line)) ||
                (row.size == 1 || label in headers || label.isEmpty()) &&
                row.any { reference.containsMatchIn(clean(it)) }) {
                error("Angaben pro 100 g/ml bitte zuerst auf die gegessene Portion umrechnen.")
            }
            if ((label in headers || label.isEmpty()) && row.size > 1 && row.drop(1).any { it.isNotBlank() }) {
                require(row.drop(1).count { clean(it) !in unitLabels } == 1) {
                    "Mehrere Wertespalten. Bitte nur die gegessene Portion kopieren."
                }
                header = row
                continue
            }
            if (row.size == 2 && clean(row[1]) !in missing) {
                when (label) {
                    "mahlzeit", "meal", "name" -> put("name", row[1].trim())
                    "zeit", "datetime", "time" -> put("datetime", row[1].trim())
                    "mahlzeitentyp", "meal_type" -> put("meal_type", row[1].trim())
                }
            }
            val labelUnit = suffix.find(label)
            val key = aliases[labelUnit?.let { label.substring(0, it.range.first).trim() } ?: label] ?: continue
            require(row.size >= 2 && (header == null || row.size == header.size)) { "Unklare Spalten für $label." }
            val unitIndex = header?.indexOfFirst { clean(it) in unitLabels } ?: -1
            val cells = row.drop(1).filterIndexed { index, _ -> index + 1 != unitIndex }
            val trailingUnit = cells.size == 2 && unitIndex < 0 && unitPattern.matches(clean(cells[1]))
            require(cells.size == 1 || trailingUnit) {
                "Mehrere Wertespalten für $label. Bitte nur die gegessene Portion kopieren."
            }
            if (clean(cells.first()) in missing) continue
            val unit = when {
                unitIndex > 0 -> clean(row[unitIndex])
                trailingUnit -> clean(cells[1])
                else -> labelUnit?.groupValues?.drop(1)?.firstOrNull { it.isNotEmpty() }.orEmpty()
            }
            val raw = cells.first()
            val kcal = if (key == "energy_kcal" && unit.isEmpty()) dualEnergy.matchEntire(clean(raw)) else null
            val normalized = normalize(key, kcal?.groupValues?.get(1) ?: raw, unit)
            require(this[key] == null || this[key] == normalized) { "Widersprüchliche Angaben für $label." }
            put(key, normalized)
        }
    }

    private fun split(line: String): List<String> {
        val text = line.trim(' ', '\r').removePrefix("- ").removePrefix("• ")
        if ('|' in text) return text.trim().removePrefix("|").removeSuffix("|").split('|')
        if ('\t' in text) return text.split('\t')
        if (':' in text) return text.split(':', limit = 2)
        val columns = text.split(Regex(""" {2,}"""))
        if (columns.size > 1) return columns
        val plain = Regex("""^(.+?)\s+((?:[+-]?[0-9.,].*|[–—-]))$""").matchEntire(text)
        return plain?.groupValues?.drop(1) ?: listOf(text)
    }

    private fun clean(text: String): String =
        text.trim().trim('*', '_', '\u0060').trim().lowercase(Locale.ROOT).replace(Regex("""\s+"""), " ")

    private fun normalize(key: String, raw: String, declaredUnit: String): String {
        val match = quantity.matchEntire(clean(raw)) ?: error("Ungültiger Wert für $key: $raw")
        val number = match.groupValues[1].replace(',', '.').toBigDecimal()
        require(number.scale() in -1000..1000) { "Ungültiger Zahlenbereich für $key." }
        val inlineUnit = match.groupValues[2]
        require(inlineUnit.isEmpty() || declaredUnit.isEmpty() || inlineUnit == declaredUnit) {
            "Widersprüchliche Einheiten für $key."
        }
        val unit = inlineUnit.ifBlank { declaredUnit }.ifBlank { key.substringAfterLast('_') }
        val factors = when (key.substringAfterLast('_')) {
            "kcal" -> mapOf("kcal" to 1.0, "kj" to 1 / 4.184)
            "ml" -> mapOf("ml" to 1.0, "cl" to 10.0, "dl" to 100.0, "l" to 1000.0)
            "mg" -> mapOf("mg" to 1.0, "g" to 1000.0, "µg" to .001, "μg" to .001, "ug" to .001)
            else -> mapOf("g" to 1.0, "mg" to .001, "kg" to 1000.0, "µg" to .000001, "μg" to .000001, "ug" to .000001)
        }
        val factor = factors[unit] ?: error("Unpassende Einheit für $key: $unit")
        val result = if (unit == "kj") number.divide(BigDecimal("4.184"), 9, java.math.RoundingMode.HALF_UP)
            else number.multiply(BigDecimal.valueOf(factor))
        require(result.toDouble().isFinite() && number.signum() >= 0) { "Ungültiger Wert für $key." }
        return result.stripTrailingZeros().toPlainString()
    }
}
