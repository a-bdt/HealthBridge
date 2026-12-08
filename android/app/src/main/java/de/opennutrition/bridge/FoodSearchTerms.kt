// SPDX-FileCopyrightText: 2026 Andreas Behrendt (abdt)
// SPDX-License-Identifier: AGPL-3.0-or-later

package de.opennutrition.bridge

import java.util.Locale

internal data class FoodSearchTerms(val product: String, val brand: String?, val store: String?) {
    val expression: String get() = listOfNotNull(
        product.takeIf(String::isNotBlank)?.let(::searchText),
        brand?.let { "brands:\"xx:$it\"" },
        store?.let { "stores:\"$it\"" },
    ).joinToString(" ")
}

private val brands = mapOf(
    "milbona" to "Milbona", "gut-gunstig" to "GUT&GÜNSTIG", "ja" to "ja!", "milsani" to "Milsani",
)

internal fun displayBrand(value: String): String {
    val plain = value.removePrefix("xx:").trim()
    return brands[plain.lowercase(Locale.ROOT)] ?: plain.replace('-', ' ').replaceFirstChar(Char::uppercaseChar)
}

internal fun foodSearchTerms(input: String): FoodSearchTerms {
    val brand = listOf(
        """\bmilbona\b""" to "milbona", """\bgut\s*(?:&|und|\+|-)\s*g[üu]nstig\b""" to "gut-gunstig",
        """(?<!\p{L})ja!""" to "ja", """\bmilsani\b""" to "milsani",
    ).firstNotNullOfOrNull { (pattern, slug) ->
        Regex(pattern, RegexOption.IGNORE_CASE).find(input)?.let { it.value to slug }
    }
    val stores = Regex("""\b(lidl|edeka|rewe|aldi(?:\s+(?:nord|s[üu]d))?)\b""", RegexOption.IGNORE_CASE)
    val store = stores.find(input)?.value
    val product = input.removeTerm(brand?.first).removeTerm(store).trim().replace(Regex("""\s+"""), " ")
    return FoodSearchTerms(product, brand?.second, store?.lowercase(Locale.ROOT))
}

private fun String.removeTerm(term: String?): String =
    if (term == null) this else replaceFirst(term, " ", ignoreCase = true)

private fun searchText(value: String): String =
    value.replace(Regex("""[+\-=&|!(){}\[\]^"~*?:\\/<>]"""), " ").trim()
