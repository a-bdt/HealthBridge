// SPDX-FileCopyrightText: 2026 Andreas Behrendt (abdt)
// SPDX-License-Identifier: AGPL-3.0-or-later

package de.opennutrition.bridge

import android.app.AlertDialog
import android.graphics.Typeface
import android.content.Context
import android.content.Intent
import android.graphics.ImageDecoder
import android.net.Uri
import android.text.InputFilter
import android.text.InputType
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Spinner
import android.widget.TextView
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

internal class ProductContributionDialog(
    private val context: Context,
    private val barcode: String,
    private val german: Boolean,
    private val scope: CoroutineScope,
    private val pickPhoto: () -> Unit,
    private val review: (FoodProduct, Double) -> Unit,
    private val onClose: () -> Unit,
) {
    private fun tr(de: String, en: String) = if (german) de else en
    private val body = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        val padding = (20 * resources.displayMetrics.density).toInt()
        setPadding(padding, 0, padding, padding)
    }
    private lateinit var dialog: AlertDialog
    private lateinit var status: TextView
    private val photos = mutableMapOf<String, ByteArray>()
    private val photoButtons = mutableMapOf<String, Button>()
    private var requestedPhoto: String? = null
    private var photoLoading = false
    private var submitting = false

    fun show() {
        label("Barcode: $barcode")
        status = label(tr("Übernimm nur Angaben vom Etikett. Eigene Fotos kannst du aus der Galerie auswählen.",
            "Copy values from the label. Choose your own package photos from the gallery."))
        val product = input(tr("Produktname", "Product name"), 100)
        val brand = input(tr("Marke laut Etikett (optional)", "Brand on label (optional)"), 80)
        val store = input(tr("Händler (optional)", "Store (optional)"), 80)
        val languages = listOf("de", "en", "fr", "it", "es", "nl", "pl")
        label(tr("Sprache des fotografierten Etiketts", "Language of the photographed label"))
        val language = choice(languages).apply { setSelection(if (german) 0 else 1) }
        val units = listOf("g", "ml")
        label(tr("Mengeneinheit der Packung und der Nährwerttabelle", "Unit on the package and nutrition label"))
        val unit = choice(units)
        val packageSize = number(tr("Packungsgröße", "Pack size"))
        label(tr("Nährwerte je 100 g bzw. 100 ml laut Etikett", "Label values per 100 g or 100 ml"))
        val nutrients = linkedMapOf(
            "energy_kcal" to number(tr("Energie (kcal)", "Energy (kcal)")),
            "protein_g" to number(tr("Protein (g)", "Protein (g)")),
            "carbohydrates_g" to number(tr("Kohlenhydrate (g)", "Carbohydrates (g)")),
            "fat_g" to number(tr("Fett (g)", "Fat (g)")),
            "sugar_g" to number(tr("Zucker (g)", "Sugars (g)")),
            "fiber_g" to number(tr("Ballaststoffe (g)", "Fiber (g)")),
        )
        photoButton("front", tr("Foto der Vorderseite auswählen", "Choose front photo"))
        photoButton("nutrition", tr("Foto der Nährwerttabelle auswählen", "Choose nutrition label photo"))
        button(tr("In Open Food Facts öffnen", "Open in Open Food Facts")) { openOfficial() }

        fun facts(): PackageFacts? {
            val name = product.text.toString().trim()
            val size = decimal(packageSize)
            val values = nutrients.mapNotNull { (key, field) ->
                if (field.text.isBlank()) return@mapNotNull null
                val value = decimal(field)
                val max = if (key == "energy_kcal") 1000.0 else 100.0
                if (value == null || value !in 0.0..max) {
                    field.error = tr("Bitte Etikettwert prüfen.", "Check the label value.")
                    return null
                }
                key to value
            }.toMap()
            if (name.isBlank() || size == null || size <= 0 || values.isEmpty()) {
                status.text = tr("Produktname, Packungsgröße und mindestens einen Nährwert eingeben.",
                    "Enter the product name, pack size and at least one nutrient.")
                return null
            }
            return PackageFacts(barcode, name, languages[language.selectedItemPosition],
                units[unit.selectedItemPosition], java.math.BigDecimal.valueOf(size).stripTrailingZeros().toPlainString(),
                values, brand.text.toString().trim(), store.text.toString().trim())
        }

        button(tr("Für meine Mahlzeit verwenden", "Use for my meal")) {
            if (submitting) return@button
            val values = facts() ?: return@button
            val amount = EditText(context).apply {
                inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
                hint = tr("Verzehrte Menge (${values.unit})", "Amount consumed (${values.unit})")
            }
            val portion = AlertDialog.Builder(context).setTitle(values.name).setView(amount)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(tr("Werte prüfen", "Review values"), null).create()
            portion.setOnShowListener {
                portion.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                    val value = decimal(amount)
                    if (value == null || value !in 0.001..100_000.0) {
                        amount.error = tr("Bitte eine gültige Menge eingeben.", "Enter a valid amount.")
                    } else {
                        portion.dismiss()
                        dialog.dismiss()
                        review(values.localProduct(), value)
                    }
                }
            }
            portion.show()
        }
        dialog = AlertDialog.Builder(context)
            .setTitle(tr("Produkt bei Open Food Facts eintragen", "Add product to Open Food Facts"))
            .setView(ScrollView(context).apply { addView(body) })
            .setNegativeButton(tr("Schließen", "Close"), null)
            .setPositiveButton(tr("Produkt eintragen", "Add product"), null)
            .create()
        dialog.setOnDismissListener { onClose() }
        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                if (submitting || photoLoading) return@setOnClickListener
                val values = facts() ?: return@setOnClickListener
                val front = photos["front"]
                val nutrition = photos["nutrition"]
                if (front == null || nutrition == null) {
                    status.text = tr("Für die Einreichung sind beide eigenen Verpackungsfotos erforderlich.",
                        "Both of your own package photos are required to submit.")
                    AlertDialog.Builder(context).setMessage(status.text).setPositiveButton(android.R.string.ok, null).show()
                } else {
                    val summary = values.per100.entries.joinToString("\n") { (key, value) ->
                        "${nutrients.getValue(key).hint}: $value"
                    }
                    approve(values, front, nutrition, summary)
                }
            }
        }
        dialog.show()
    }

    private fun approve(facts: PackageFacts, front: ByteArray, nutrition: ByteArray, summary: String) {
        val container = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            val padding = (20 * resources.displayMetrics.density).toInt()
            setPadding(padding, 0, padding, padding)
        }
        container.addView(TextView(context).apply {
            text = listOfNotNull(
                facts.brand.takeIf(String::isNotBlank)?.let { tr("Marke: $it", "Brand: $it") },
                facts.store.takeIf(String::isNotBlank)?.let { tr("Händler: $it", "Store: $it") },
                tr("Packung: ${facts.packageSize} ${facts.unit}\nPro 100 ${facts.unit}:\n$summary",
                    "Pack size: ${facts.packageSize} ${facts.unit}\nPer 100 ${facts.unit}:\n$summary"),
            ).joinToString("\n")
        })
        val height = (104 * context.resources.displayMetrics.density).toInt()
        container.addView(LinearLayout(context).apply {
            listOf(front, nutrition).forEachIndexed { index, bytes ->
                addView(android.widget.ImageView(context).apply {
                    val options = android.graphics.BitmapFactory.Options().apply { inSampleSize = 4 }
                    setImageBitmap(android.graphics.BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options))
                    scaleType = android.widget.ImageView.ScaleType.FIT_CENTER
                    contentDescription = if (index == 0) tr("Vorderseite", "Front")
                        else tr("Nährwerttabelle", "Nutrition label")
                }, LinearLayout.LayoutParams(0, height, 1f))
            }
        })
        val user = EditText(context).apply {
            hint = tr("Open-Food-Facts-Benutzername", "Open Food Facts username")
            isSingleLine = true
            isSaveEnabled = false
        }
        val secret = EditText(context).apply {
            hint = tr("Passwort", "Password")
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
            typeface = Typeface.create("sans-serif-condensed", Typeface.NORMAL)
            isSaveEnabled = false
            importantForAutofill = View.IMPORTANT_FOR_AUTOFILL_NO
        }
        container.addView(user)
        container.addView(secret)
        val terms = listOf(
            tr("Nutzungsbedingungen", "Terms of use") to "https://world.openfoodfacts.org/terms-of-use",
            tr("Datenschutz", "Privacy") to "https://world.openfoodfacts.org/privacy",
            tr("Lizenzen", "Licenses") to "https://world.openfoodfacts.org/terms-of-use#licenses",
        )
        terms.forEach { (text, url) ->
            container.addView(Button(context).apply {
                this.text = text
                isAllCaps = false
                setOnClickListener {
                    try {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                    } catch (_: android.content.ActivityNotFoundException) {
                        AlertDialog.Builder(context).setMessage(url)
                            .setPositiveButton(android.R.string.ok, null).show()
                    }
                }
            })
        }
        val consent = android.widget.CheckBox(context).apply {
            text = tr(
                "Ich habe die Angaben direkt von der Originalverpackung übernommen und verwende ausschließlich selbst aufgenommene Fotos, für die ich die erforderlichen Rechte habe. Beitrag und Änderungshistorie sind öffentlich und nachvollziehbar. Ich akzeptiere die Nutzungsbedingungen und die unwiderruflichen Lizenzen von Open Food Facts.",
                "I copied the information directly from the original packaging and use only photos I took and have the necessary rights to share. My contribution and its revision history are public and traceable. I accept the Open Food Facts terms of use and irrevocable licenses.",
            )
        }
        container.addView(consent)
        val confirmation = AlertDialog.Builder(context)
            .setTitle(tr("Freiwillige Produkteinträge", "Voluntary product contributions"))
            .setMessage(tr(
                "${facts.name} · ${facts.barcode}\nProduktdaten und beide eigenen Fotos werden veröffentlicht (Fotos: CC BY-SA). Deine Mahlzeit bleibt lokal. Die Zugangsdaten gehen nur an Open Food Facts und werden nicht gespeichert.",
                "${facts.name} · ${facts.barcode}\nProduct data and your two photos will be public (photos: CC BY-SA). Your meal stays on-device. Credentials go only to Open Food Facts and are not saved.",
            ))
            .setView(ScrollView(context).apply { addView(container) })
            .setNegativeButton(android.R.string.cancel, null)
            .setPositiveButton(tr("Öffentlich einreichen", "Submit publicly"), null).create()
        confirmation.setOnShowListener {
            val submitButton = confirmation.getButton(AlertDialog.BUTTON_POSITIVE)
            submitButton.isEnabled = false
            consent.setOnCheckedChangeListener { _, checked -> submitButton.isEnabled = checked }
            submitButton.setOnClickListener {
                if (!consent.isChecked) return@setOnClickListener
                val username = user.text.toString().trim()
                val password = secret.text.toString()
                if (username.isBlank() || password.isBlank()) {
                    user.error = tr("Open-Food-Facts-Anmeldung erforderlich.", "Open Food Facts sign-in is required.")
                    return@setOnClickListener
                }
                secret.text.clear()
                confirmation.dismiss()
                submit(facts, username, password, front, nutrition)
            }
        }
        confirmation.show()
    }

    private fun submit(facts: PackageFacts, user: String, secret: String, front: ByteArray, nutrition: ByteArray) {
        submitting = true
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).isEnabled = false
        dialog.getButton(AlertDialog.BUTTON_NEGATIVE).isEnabled = false
        dialog.setCancelable(false)
        scope.launch {
            val result = try {
                when (OpenFoodFactsContribution.submit(facts, user, secret, front, nutrition)) {
                    OpenFoodFactsContribution.Result.ACCEPTED -> tr("Produkt erfolgreich eingetragen", "Product successfully added")
                    OpenFoodFactsContribution.Result.ALREADY_EXISTS -> tr("Der Barcode ist bereits gelistet.", "This barcode is already listed.")
                    OpenFoodFactsContribution.Result.PHOTOS_INCOMPLETE -> tr(
                        "Produktdaten gespeichert. Mindestens ein Foto fehlt. Ergänze es in Open Food Facts.",
                        "Product data saved. At least one photo is missing. Add it in Open Food Facts.")
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                tr("Einreichung nicht bestätigt. Prüfe Anmeldung und Verbindung oder öffne Open Food Facts.",
                    "Submission not confirmed. Check your account and connection or open Open Food Facts.")
            } finally {
                submitting = false
                dialog.setCancelable(true)
                dialog.getButton(AlertDialog.BUTTON_NEGATIVE).isEnabled = true
                dialog.getButton(AlertDialog.BUTTON_POSITIVE).isEnabled = true
            }
            if (dialog.isShowing) AlertDialog.Builder(context).setMessage(result).setPositiveButton(android.R.string.ok, null).show()
        }
    }

    fun receivePhoto(uri: Uri?) {
        val type = requestedPhoto ?: return
        requestedPhoto = null
        if (uri == null) return
        photoLoading = true
        scope.launch {
            try {
                val photo = withContext(Dispatchers.IO) {
                    val source = ImageDecoder.createSource(context.contentResolver, uri)
                    val bitmap = ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                        val scale = minOf(1.0, 1600.0 / maxOf(info.size.width, info.size.height))
                        decoder.setTargetSize((info.size.width * scale).toInt().coerceAtLeast(1),
                            (info.size.height * scale).toInt().coerceAtLeast(1))
                        decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                    }
                    try {
                        require(maxOf(bitmap.width, bitmap.height) >= 640 && minOf(bitmap.width, bitmap.height) >= 160)
                        java.io.ByteArrayOutputStream().use {
                            check(bitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG, 85, it))
                            it.toByteArray()
                        }
                    } finally {
                        bitmap.recycle()
                    }
                }
                photos[type] = photo
                photoButtons.getValue(type).let { button ->
                    button.text = if (type == "front") tr("Vorderseite ausgewählt · ändern", "Front photo selected · change")
                        else tr("Nährwerttabelle ausgewählt · ändern", "Nutrition label selected · change")
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                AlertDialog.Builder(context)
                    .setMessage(tr("Foto konnte nicht übernommen werden oder ist zu klein.", "The photo could not be opened or is too small."))
                    .setPositiveButton(android.R.string.ok, null).show()
            } finally {
                photoLoading = false
            }
        }
    }

    private fun openOfficial() {
        if (submitting) return
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://world.openfoodfacts.org/product/$barcode"))
        try {
            context.startActivity(intent)
        } catch (_: android.content.ActivityNotFoundException) {
            status.text = tr("Open Food Facts konnte nicht geöffnet werden.", "Could not open Open Food Facts.")
        }
    }

    private fun decimal(field: EditText) = field.text.toString().trim().replace(',', '.')
        .toDoubleOrNull()?.takeIf(Double::isFinite)

    private fun label(value: String) = TextView(context).apply { text = value; body.addView(this) }
    private fun button(value: String, run: () -> Unit) = Button(context).apply {
        text = value; isAllCaps = false; setOnClickListener { run() }; body.addView(this)
    }
    private fun choice(values: List<String>) = Spinner(context).apply {
        adapter = android.widget.ArrayAdapter(context, android.R.layout.simple_spinner_dropdown_item, values)
        body.addView(this)
    }
    private fun photoButton(type: String, value: String) {
        photoButtons[type] = button(value) {
            if (!photoLoading && !submitting) { requestedPhoto = type; pickPhoto() }
        }
    }
    private fun input(label: String, limit: Int) = EditText(context).apply {
        hint = label; isSingleLine = true; filters = arrayOf(InputFilter.LengthFilter(limit)); body.addView(this)
    }
    private fun number(label: String) = input(label, 12).apply {
        inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
    }
}
