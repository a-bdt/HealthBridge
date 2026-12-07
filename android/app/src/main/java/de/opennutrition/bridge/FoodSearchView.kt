package de.opennutrition.bridge

import android.app.AlertDialog
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.text.InputType
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.lifecycle.LifecycleCoroutineScope
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

internal class FoodSearchView(
    context: Context,
    padding: Int,
    private val scope: LifecycleCoroutineScope,
    private val german: Boolean,
    private val review: (FoodProduct, Double) -> Unit,
    private val contribute: (String) -> Unit,
) : LinearLayout(context) {
    private val query = EditText(context)
    private val search = Button(context)
    private val scan = ImageButton(context)
    private val results = LinearLayout(context)
    private var request: Job? = null
    private var thumbnails: Job? = null
    private var scanning = false
    var queryText: String
        get() = query.text.toString()
        set(value) { query.setText(value) }

    private fun tr(de: String, en: String) = if (german) de else en

    init {
        orientation = VERTICAL
        setPadding(padding, padding, padding, padding)
        background = GradientDrawable().apply {
            cornerRadius = padding.toFloat()
            setColor(Color.rgb(236, 247, 245))
        }
        addView(TextView(context).apply {
            text = "Open Food Facts"
            textSize = 19f
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(Color.rgb(23, 86, 89))
            setAccessibilityHeading(true)
        })
        addView(LinearLayout(context).apply {
            gravity = android.view.Gravity.CENTER_VERTICAL
            addView(query.apply {
                hint = tr("Produkt, Marke, Händler oder Barcode", "Product, brand, store or barcode")
                isSingleLine = true
                filters = arrayOf(android.text.InputFilter.LengthFilter(120))
                imeOptions = EditorInfo.IME_ACTION_SEARCH
                setOnEditorActionListener { _, action, _ ->
                    if (action == EditorInfo.IME_ACTION_SEARCH) {
                        find()
                        true
                    } else false
                }
            }, LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f))
            addView(scan.apply {
                contentDescription = tr("Barcode scannen", "Scan barcode")
                setImageResource(R.drawable.ic_barcode)
                setOnClickListener { scanBarcode() }
            }, LayoutParams(padding * 3, padding * 3))
        })
        addView(search.apply {
            text = tr("Suchen", "Search")
            setOnClickListener { find() }
        })
        addView(TextView(context).apply {
            text = tr(
                "Suche und Produktbilder von Open Food Facts. Produktdaten: ODbL. Fotos: CC BY-SA.",
                "Search and product photos from Open Food Facts. Data: ODbL. Photos: CC BY-SA.",
            )
        })
        addView(results.apply { orientation = VERTICAL })
    }

    private fun message(text: String) {
        results.removeAllViews()
        results.addView(TextView(context).apply {
            this.text = text
            accessibilityLiveRegion = ACCESSIBILITY_LIVE_REGION_POLITE
        })
    }

    private fun scanBarcode() {
        if (scanning) return
        scanning = true
        val options = GmsBarcodeScannerOptions.Builder()
            .setBarcodeFormats(Barcode.FORMAT_EAN_13, Barcode.FORMAT_EAN_8,
                Barcode.FORMAT_UPC_A, Barcode.FORMAT_UPC_E, Barcode.FORMAT_ITF)
            .enableAutoZoom()
            .build()
        GmsBarcodeScanning.getClient(context, options).startScan()
            .addOnSuccessListener { barcode ->
                val value = barcode.rawValue.orEmpty()
                if (OpenFoodFacts.isBarcode(value)) queryText = value
                else message(tr("Kein gültiger Produktbarcode erkannt.", "No valid product barcode detected."))
            }
            .addOnFailureListener {
                message(tr("Scanner nicht verfügbar. Du kannst den Barcode eingeben.", "Scanner unavailable. You can enter the barcode manually."))
            }
            .addOnCompleteListener { scanning = false }
    }

    private fun find() {
        if (request?.isActive == true) return
        val value = queryText.trim()
        if (value.length < 2 || (value.all { it.isDigit() } && !OpenFoodFacts.isBarcode(value))) {
            message(tr("Gib einen Produktnamen oder gültigen Barcode ein.", "Enter a product name or a valid barcode."))
            return
        }
        context.getSystemService(InputMethodManager::class.java).hideSoftInputFromWindow(windowToken, 0)
        if (OpenFoodFacts.isBarcode(value)) {
            loadProduct(value)
            return
        }
        runSearch {
            val matches = OpenFoodFacts.search(value, preferGermany = german)
            if (matches.isEmpty()) {
                message(tr("Keine Produkte gefunden.", "No products found."))
            } else {
                results.removeAllViews()
                showMatches(matches)
            }
        }
    }

    private fun loadProduct(barcode: String, selected: FoodMatch? = null) {
        runSearch {
            val product = OpenFoodFacts.lookup(barcode)?.let { found ->
                if (selected == null) found else found.copy(match = found.match.copy(
                    quantity = found.match.quantity ?: selected.quantity,
                    brands = found.match.brands.ifEmpty { selected.brands },
                    stores = found.match.stores.ifEmpty { selected.stores },
                ))
            }
            if (product == null) {
                if (OpenFoodFacts.isMissing(barcode)) {
                    message(tr("Dieser Barcode fehlt in Open Food Facts.", "This barcode is missing from Open Food Facts."))
                    results.addView(Button(context).apply {
                        text = tr("Produkt ergänzen", "Add product")
                        setOnClickListener { contribute(barcode) }
                    })
                } else {
                    message(tr("Für dieses Produkt fehlen nutzbare Nährwerte oder eine eindeutige Einheit.",
                        "This product has no usable nutrition values or clear unit."))
                }
            } else {
                results.removeAllViews()
                results.addView(Button(context).apply {
                    text = product.match.displayName
                    isAllCaps = false
                    setOnClickListener { chooseAmount(product) }
                })
                if (isShown) chooseAmount(product)
            }
        }
    }

    private fun runSearch(block: suspend () -> Unit) {
        if (request?.isActive == true) return
        thumbnails?.cancel()
        message(tr("Suche läuft …", "Searching …"))
        search.isEnabled = false
        request = scope.launch {
            try {
                block()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                message(tr("Suche fehlgeschlagen. Bitte später erneut versuchen.", "Search failed. Please try again later."))
            } finally {
                search.isEnabled = true
            }
        }
    }

    private fun showMatches(matches: List<FoodMatch>) {
        val inset = (8 * resources.displayMetrics.density).toInt()
        val imageSize = inset * 8
        val images = matches.mapNotNull { match ->
            val image = ImageView(context).apply {
                scaleType = ImageView.ScaleType.FIT_CENTER
                importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO
                visibility = GONE
            }
            val details = listOfNotNull(
                match.brands.takeIf(List<String>::isNotEmpty)?.joinToString(", "),
                match.quantity ?: tr("Packungsgröße fehlt", "Pack size unavailable"),
                match.stores.takeIf(List<String>::isNotEmpty)?.joinToString(", ")
                    ?.let { tr("Händler: $it", "Stores: $it") },
            ).joinToString(" · ")
            results.addView(LinearLayout(context).apply {
                gravity = android.view.Gravity.CENTER_VERTICAL
                minimumHeight = imageSize
                setPadding(inset, inset, inset, inset)
                val backgroundAttribute = android.util.TypedValue()
                context.theme.resolveAttribute(android.R.attr.selectableItemBackground, backgroundAttribute, true)
                setBackgroundResource(backgroundAttribute.resourceId)
                addView(image, LayoutParams(imageSize, imageSize).apply { marginEnd = inset })
                addView(LinearLayout(context).apply {
                    orientation = VERTICAL
                    addView(TextView(context).apply {
                        text = match.name
                        setTypeface(typeface, Typeface.BOLD)
                        textSize = 16f
                    })
                    addView(TextView(context).apply { text = details })
                }, LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f))
                contentDescription = "${match.name}, $details"
                isFocusable = true
                setOnClickListener { showMatchDetails(match) }
            })
            match.thumbnail?.let { it to image }
        }
        thumbnails = scope.launch {
            for ((url, image) in images) {
                val bitmap = OpenFoodFacts.thumbnail(url) ?: continue
                image.setImageBitmap(bitmap)
                image.visibility = VISIBLE
            }
        }
    }

    private fun showMatchDetails(match: FoodMatch) {
        val details = listOfNotNull(
            match.brands.takeIf(List<String>::isNotEmpty)?.joinToString(", ")?.let { tr("Marke: $it", "Brand: $it") },
            match.quantity?.let { tr("Packung: $it", "Pack size: $it") }
                ?: tr("Keine Packungsgröße hinterlegt.", "Pack size unavailable."),
            match.stores.takeIf(List<String>::isNotEmpty)?.joinToString(", ")?.let { tr("Händler: $it", "Stores: $it") },
            "Barcode: ${match.barcode}",
        ).joinToString("\n")
        val density = resources.displayMetrics.density
        val imageHeight = (resources.configuration.screenHeightDp / 2)
            .coerceIn(120, 400)
        val image = ImageView(context).apply {
            scaleType = ImageView.ScaleType.FIT_CENTER
            contentDescription = tr("Produktbild: ${match.displayName}", "Product image: ${match.displayName}")
            visibility = GONE
        }
        val content = LinearLayout(context).apply {
            orientation = VERTICAL
            val inset = (24 * density).toInt()
            setPadding(inset, 0, inset, inset)
            addView(image, LayoutParams(LayoutParams.MATCH_PARENT, (imageHeight * density).toInt()))
            addView(TextView(context).apply {
                text = details
                textSize = 16f
            })
        }
        val dialog = AlertDialog.Builder(context)
            .setTitle(match.name)
            .setView(ScrollView(context).apply { addView(content) })
            .setNegativeButton(tr("Zurück", "Back"), null)
            .setPositiveButton(tr("Nährwerte laden", "Load nutrition")) { _, _ -> loadProduct(match.barcode, match) }
            .show()
        val imageLoad = scope.launch {
            val bitmap = OpenFoodFacts.detailImage(match) ?: return@launch
            if (dialog.isShowing) {
                image.setImageBitmap(bitmap)
                image.visibility = VISIBLE
            }
        }
        dialog.setOnDismissListener { imageLoad.cancel() }
    }

    private fun chooseAmount(product: FoodProduct) {
        val amount = EditText(context).apply {
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
            hint = tr("Verzehrte Menge (${product.unit})", "Amount consumed (${product.unit})")
            isSingleLine = true
        }
        val dialog = AlertDialog.Builder(context)
            .setTitle(product.match.displayName)
            .setMessage(tr("Nährwerte aus Open Food Facts pro 100 ${product.unit}.",
                "Open Food Facts nutrition values per 100 ${product.unit}."))
            .setView(amount)
            .setNegativeButton(android.R.string.cancel, null)
            .setPositiveButton(tr("Werte prüfen", "Review values"), null)
            .create()
        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val value = amount.text.toString().trim().replace(',', '.').toDoubleOrNull()
                if (value != null && value.isFinite() && value in 0.001..100_000.0) {
                    dialog.dismiss()
                    review(product, value)
                } else {
                    amount.error = tr("Bitte eine gültige Menge eingeben.", "Enter a valid amount.")
                }
            }
        }
        dialog.show()
    }
}
