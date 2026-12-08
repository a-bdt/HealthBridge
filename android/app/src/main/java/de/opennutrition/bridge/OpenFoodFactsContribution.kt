// SPDX-FileCopyrightText: 2026 Andreas Behrendt (abdt)
// SPDX-License-Identifier: AGPL-3.0-or-later

package de.opennutrition.bridge

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.IOException
import java.net.URL
import java.util.UUID
import javax.net.ssl.HttpsURLConnection

internal data class PackageFacts(
    val barcode: String,
    val name: String,
    val language: String,
    val unit: String,
    val packageSize: String,
    val per100: Map<String, Double>,
    val brand: String,
    val store: String,
) {
    fun localProduct() = FoodProduct(FoodMatch(name, barcode, "$packageSize $unit",
        brands = listOfNotNull(brand.takeIf(String::isNotBlank)),
        stores = listOfNotNull(store.takeIf(String::isNotBlank))), unit, per100)
}

internal object OpenFoodFactsContribution {
    private val nutrients = mapOf(
        "energy_kcal" to ("energy-kcal" to "kcal"), "protein_g" to ("proteins" to "g"),
        "carbohydrates_g" to ("carbohydrates" to "g"), "fat_g" to ("fat" to "g"),
        "sugar_g" to ("sugars" to "g"), "fiber_g" to ("fiber" to "g"),
    )
    enum class Result { ACCEPTED, ALREADY_EXISTS, PHOTOS_INCOMPLETE }

    suspend fun submit(
        facts: PackageFacts, username: String, password: String, front: ByteArray, nutrition: ByteArray,
    ): Result = withContext(Dispatchers.IO) {
        if (!OpenFoodFacts.isMissing(facts.barcode)) return@withContext Result.ALREADY_EXISTS
        val auth = mapOf("user_id" to username, "password" to password, "code" to facts.barcode)
        val fields = auth + buildMap {
            put("lc", facts.language)
            put("product_name_${facts.language}", facts.name)
            if (facts.brand.isNotBlank()) put("add_brands", facts.brand)
            if (facts.store.isNotBlank()) put("stores", facts.store)
            put("quantity", "${facts.packageSize} ${facts.unit}")
            put("nutrition_data", "on")
            put("nutrition_data_per", "100g")
            facts.per100.forEach { (key, value) ->
                val (nutrient, unit) = nutrients.getValue(key)
                put("nutriment_$nutrient", java.math.BigDecimal.valueOf(value).toPlainString())
                put("nutriment_${nutrient}_unit", unit)
            }
        }
        val edit = post("product_jqm2.pl", fields)
        if (edit.optInt("status", -1) != 1) throw IOException("Product contribution rejected")
        var complete = true
        for ((type, photo) in listOf("front" to front, "nutrition" to nutrition)) {
            val field = "${type}_${facts.language}"
            try {
                val result = post("product_image_upload.pl", auth + ("imagefield" to field), field to photo)
                if (result.optInt("imgid", 0) <= 0) complete = false
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                complete = false
            }
        }
        if (complete) Result.ACCEPTED else Result.PHOTOS_INCOMPLETE
    }

    private fun post(path: String, fields: Map<String, String>, photo: Pair<String, ByteArray>? = null): JSONObject {
        val boundary = "HealthBridge${UUID.randomUUID()}"
        val connection = (URL("https://world.openfoodfacts.org/cgi/$path").openConnection() as HttpsURLConnection).apply {
            requestMethod = "POST"
            instanceFollowRedirects = false
            connectTimeout = 8_000
            readTimeout = 20_000
            useCaches = false
            doOutput = true
            setRequestProperty("User-Agent", "HealthBridge/${BuildConfig.VERSION_NAME} (app.healthbridge@gmail.com)")
            setRequestProperty("Accept", "application/json")
            setRequestProperty("Content-Type", "multipart/form-data; boundary=$boundary")
        }
        return try {
            connection.outputStream.buffered().use { output ->
                fun write(text: String) = output.write(text.toByteArray(Charsets.UTF_8))
                fields.forEach { (name, value) ->
                    write("--$boundary\r\nContent-Disposition: form-data; name=\"$name\"\r\n\r\n$value\r\n")
                }
                photo?.let { (type, image) ->
                    write("--$boundary\r\nContent-Disposition: form-data; name=\"imgupload_$type\"; filename=\"product.jpg\"\r\nContent-Type: image/jpeg\r\n\r\n")
                    output.write(image)
                    write("\r\n")
                }
                write("--$boundary--\r\n")
            }
            if (connection.responseCode !in 200..299) throw IOException("Request rejected")
            connection.inputStream.bufferedReader(Charsets.UTF_8).use { input ->
                val buffer = CharArray(4096)
                val response = StringBuilder()
                while (true) {
                    val count = input.read(buffer)
                    if (count < 0) break
                    if (response.length + count > 128_000) throw IOException("Response too large")
                    response.append(buffer, 0, count)
                }
                JSONObject(response.toString())
            }
        } finally {
            connection.disconnect()
        }
    }
}
