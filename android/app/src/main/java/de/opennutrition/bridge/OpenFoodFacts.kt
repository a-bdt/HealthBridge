// SPDX-FileCopyrightText: 2026 Andreas Behrendt (abdt)
// SPDX-License-Identifier: AGPL-3.0-or-later

package de.opennutrition.bridge

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import java.net.URL
import java.net.URLEncoder

internal data class FoodMatch(
    val name: String,
    val barcode: String,
    val quantity: String? = null,
    val listedInGermany: Boolean = false,
    val thumbnail: String? = null,
    val brands: List<String> = emptyList(),
    val stores: List<String> = emptyList(),
) {
    val displayName: String get() {
        val brand = brands.firstOrNull() ?: return name
        return if (name.contains(brand, ignoreCase = true)) name else "$name – $brand"
    }
}

internal data class FoodProduct(val match: FoodMatch, val unit: String, val per100: Map<String, Double>) {
    val name get() = match.name
    val barcode get() = match.barcode
}

internal object OpenFoodFacts {
    private const val fields = "code,product_name,nutriments,nutrition_data_per,product_quantity_unit,quantity,serving_size,serving_quantity_unit,brands,stores"
    private val nutrientKeys = mapOf(
        "energy-kcal" to "energy_kcal",
        "proteins" to "protein_g",
        "carbohydrates" to "carbohydrates_g",
        "fat" to "fat_g",
        "sugars" to "sugar_g",
        "fiber" to "fiber_g",
    )

    fun isBarcode(value: String): Boolean =
        value.length in setOf(8, 12, 13, 14) && value.all { it in '0'..'9' }

    suspend fun search(query: String, preferGermany: Boolean): List<FoodMatch> = withContext(Dispatchers.IO) {
        val terms = foodSearchTerms(query)
        if (terms.expression.isBlank()) return@withContext emptyList()
        val language = if (preferGermany) "de,en" else "en"
        val matchFields = "code,product_name,quantity,product_quantity,product_quantity_unit,countries,image_front_thumb_url,brands,stores"
        fun find(expression: String): List<FoodMatch> {
            val encoded = URLEncoder.encode(expression, "UTF-8")
            val products = read("https://search.openfoodfacts.org/search?q=$encoded&langs=$language&page_size=40&fields=$matchFields")
                ?.optJSONArray("hits") ?: return emptyList()
            return (0 until minOf(products.length(), 40)).mapNotNull { products.optJSONObject(it)?.let(::match) }
        }
        val preferred = find(terms.expression)
        val results = if (preferred.isEmpty() && (terms.brand != null || terms.store != null)) {
            val unfiltered = FoodSearchTerms(query, null, null).expression
            find(unfiltered)
        } else preferred
        results
            .distinctBy(FoodMatch::barcode)
            .sortedWith(compareByDescending<FoodMatch> { terms.product.isNotEmpty() && it.name.contains(terms.product, ignoreCase = true) }
                .thenByDescending { preferGermany && it.listedInGermany }
                .thenByDescending { it.quantity != null && it.thumbnail != null })
            .take(12)
    }

    suspend fun thumbnail(url: String): Bitmap? =
        if (thumbnailUrl.matches(url)) downloadImage(url, 128_000, 512) else null

    suspend fun detailImage(match: FoodMatch): Bitmap? {
        val url = match.thumbnail?.takeIf(thumbnailUrl::matches) ?: return null
        return downloadImage(url.removeSuffix(".100.jpg") + ".400.jpg", 512_000, 800)
            ?: downloadImage(url.removeSuffix(".100.jpg") + ".200.jpg", 256_000, 512)
    }

    private suspend fun downloadImage(url: String, maxBytes: Int, maxDimension: Int): Bitmap? =
        withContext(Dispatchers.IO) {
            val connection = connection(url, "image/jpeg")
            try {
                if (connection.responseCode != 200) return@withContext null
                val bytes = connection.inputStream.use { input ->
                    val output = java.io.ByteArrayOutputStream()
                    val buffer = ByteArray(4096)
                    while (true) {
                        val count = input.read(buffer)
                        if (count < 0) break
                        if (output.size() + count > maxBytes) return@withContext null
                        output.write(buffer, 0, count)
                    }
                    output.toByteArray()
                }
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
                if (bounds.outWidth !in 1..maxDimension || bounds.outHeight !in 1..maxDimension) return@withContext null
                BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
            } catch (_: java.io.IOException) {
                null
            } finally {
                connection.disconnect()
            }
        }

    private val thumbnailUrl = Regex("""https://images\.openfoodfacts\.org/images/products/(?:[0-9]+/)+front_[a-z]{2}\.[0-9]+\.100\.jpg""")

    suspend fun lookup(code: String): FoodProduct? = withContext(Dispatchers.IO) {
        require(isBarcode(code))
        read("https://world.openfoodfacts.org/api/v2/product/$code.json?fields=$fields")
            ?.optJSONObject("product")?.let(::parse)
    }

    suspend fun isMissing(code: String): Boolean = withContext(Dispatchers.IO) {
        require(isBarcode(code))
        val result = read("https://world.openfoodfacts.org/api/v2/product/$code.json?fields=code")
        result == null || (result.optInt("status", -1) == 0 && !result.has("product"))
    }

    private fun connection(url: String, accept: String) =
        (URL(url).openConnection() as javax.net.ssl.HttpsURLConnection).apply {
            instanceFollowRedirects = false
            connectTimeout = 8_000
            readTimeout = 12_000
            setRequestProperty("User-Agent", "HealthBridge/${BuildConfig.VERSION_NAME} (app.healthbridge@gmail.com)")
            setRequestProperty("Accept", accept)
        }

    private fun read(url: String): JSONObject? {
        val connection = connection(url, "application/json")
        return try {
            when (connection.responseCode) {
                404 -> null
                200 -> connection.inputStream.bufferedReader(Charsets.UTF_8).use { reader ->
                    val body = StringBuilder()
                    val buffer = CharArray(4096)
                    while (true) {
                        val read = reader.read(buffer)
                        if (read == -1) break
                        require(body.length + read <= 512_000)
                        body.append(buffer, 0, read)
                    }
                    JSONObject(body.toString())
                }
                else -> throw java.io.IOException("HTTP ${connection.responseCode}")
            }
        } finally {
            connection.disconnect()
        }
    }

    private fun match(json: JSONObject): FoodMatch? {
        val name = json.optString("product_name").trim().take(180)
        val code = json.optString("code")
        if (name.isBlank() || !isBarcode(code)) return null
        val quantity = json.optString("quantity").trim().take(50)
            .takeIf { it.any(Char::isDigit) && it.any(Char::isLetter) }
            ?: json.optDouble("product_quantity").takeIf { it.isFinite() && it > 0 }?.let { amount ->
                json.optString("product_quantity_unit").takeIf { it in setOf("g", "kg", "ml", "cl", "l") }
                    ?.let { unit -> "${java.math.BigDecimal.valueOf(amount).stripTrailingZeros().toPlainString()} $unit" }
            }
        val countries = json.optJSONArray("countries")
        val germany = countries != null && (0 until countries.length()).any { countries.optString(it) == "en:germany" }
        fun labels(key: String): List<String> {
            val array = json.optJSONArray(key)
            val entries = if (array == null) json.optString(key, "").split(',')
                else (0 until array.length()).map(array::optString)
            return entries.map { it.trim().take(80) }.filter { it.isNotBlank() && it != "null" }.distinct().take(5)
        }
        return FoodMatch(name, code, quantity, germany, json.optString("image_front_thumb_url").takeIf(thumbnailUrl::matches),
            labels("brands").map(::displayBrand).distinct(),
            labels("stores").map { it.replaceFirstChar(Char::uppercaseChar) }.distinct())
    }

    private fun parse(json: JSONObject): FoodProduct? {
        val match = match(json) ?: return null
        fun normalizedUnit(value: String): String? = when (value.lowercase()) {
            "g", "kg" -> "g"
            "ml", "cl", "dl", "l" -> "ml"
            else -> null
        }
        val packageUnit = normalizedUnit(json.optString("product_quantity_unit"))
        val servingUnit = normalizedUnit(json.optString("serving_quantity_unit"))
        if (packageUnit != null && servingUnit != null && packageUnit != servingUnit) return null
        val unit = packageUnit ?: servingUnit ?: return null
        if (json.optString("nutrition_data_per") != "100g") return null
        val nutriments = json.optJSONObject("nutriments") ?: return null
        val per100 = nutrientKeys.mapNotNull { (remote, local) ->
            val value = nutriments.optDouble("${remote}_100g")
            if (value.isFinite() && value >= 0) local to value else null
        }.toMap()
        if (per100.isEmpty()) return null
        return FoodProduct(match, unit, per100)
    }
}
