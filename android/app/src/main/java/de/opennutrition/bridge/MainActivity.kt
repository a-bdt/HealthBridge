// SPDX-FileCopyrightText: 2026 Andreas Behrendt (abdt)
// SPDX-License-Identifier: AGPL-3.0-or-later

package de.opennutrition.bridge

import android.app.AlertDialog
import android.content.ClipboardManager
import android.content.ActivityNotFoundException
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Bundle
import android.text.InputType
import android.view.View
import android.view.Gravity
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.PopupWindow
import android.widget.GridLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.PermissionController
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.HydrationRecord
import androidx.health.connect.client.records.MealType
import androidx.health.connect.client.records.NutritionRecord
import androidx.health.connect.client.records.Record
import androidx.health.connect.client.records.metadata.Metadata
import androidx.health.connect.client.units.Energy
import androidx.health.connect.client.units.Mass
import androidx.health.connect.client.units.Volume
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.util.Locale
import java.util.UUID

class MainActivity : ComponentActivity() {
    private companion object {
        val writeLock = Mutex()
        val petrol = Color.rgb(23, 107, 112)
    }

    private lateinit var root: LinearLayout
    private lateinit var scroll: ScrollView
    private lateinit var status: TextView
    private lateinit var review: LinearLayout
    private lateinit var save: Button
    private lateinit var newMeal: Button
    private lateinit var menuButton: ImageButton
    private lateinit var foodSearchPreview: FoodSearchView
    private var emptyManualTime: String? = null
    private val german get() = resources.configuration.locales[0].language == "de"
    private fun tr(de: String, en: String) = if (german) de else en

    override fun attachBaseContext(base: android.content.Context) {
        val language = base.getSharedPreferences("settings", MODE_PRIVATE).getString("language", "")
        val locale = when (language) {
            "de" -> Locale.GERMAN
            "en" -> Locale.ENGLISH
            else -> if (android.content.res.Resources.getSystem().configuration.locales[0].language == "de") Locale.GERMAN else Locale.ENGLISH
        }
        val configuration = android.content.res.Configuration(base.resources.configuration)
        configuration.setLocale(locale)
        super.attachBaseContext(base.createConfigurationContext(configuration))
    }
    private lateinit var done: Button
    private lateinit var mealTray: Button
    private lateinit var landing: LinearLayout
    private lateinit var aiReturn: LinearLayout
    private var cameraFile: java.io.File? = null
    private val aiPhotos by lazy { java.io.File(cacheDir, "ai-photos") }
    private val scanProduct = registerForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK && ::foodSearchPreview.isInitialized) {
            result.data?.getStringExtra(BarcodeScannerActivity.BARCODE)
                ?.let(foodSearchPreview::acceptScannedBarcode)
        }
    }

    private val pickAiPhoto = registerForActivityResult(androidx.activity.result.contract.ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) prepareAiPhoto(uri)
    }
    private val takeAiPhoto = registerForActivityResult(androidx.activity.result.contract.ActivityResultContracts.TakePicture()) { success ->
        val file = cameraFile
        cameraFile = null
        if (file != null && success) prepareAiPhoto(aiPhotoUri(file), file) else file?.delete()
    }
    private val aiSession by lazy { getSharedPreferences("ai-return", MODE_PRIVATE) }
    private val agePreferences by lazy { getSharedPreferences("age-confirmation", MODE_PRIVATE) }
    private val aiTimer = android.os.Handler(android.os.Looper.getMainLooper())
    private val aiExpiry = Runnable { clearAiReturn() }
    private val aiScreenOff = object : android.content.BroadcastReceiver() {
        override fun onReceive(context: android.content.Context, intent: Intent) = clearAiReturn()
    }
    private val aiTimeoutMs = 300_000L
    private lateinit var searchBack: Button
    private var searching = false
    private var introduction: IntroductionDialog? = null
    private val introductionSettings by lazy { getSharedPreferences("introduction", MODE_PRIVATE) }
    private lateinit var addComponent: Button
    private lateinit var mealTypeButton: Button
    private var mealType = ""
    private val components = MealComponents()
    private var contribution: ProductContributionDialog? = null
    private val chooseProductPhoto = registerForActivityResult(androidx.activity.result.contract.ActivityResultContracts.GetContent()) { uri ->
        contribution?.receivePhoto(uri)
    }
    private var reviewingCombination = false
    private var componentAmount: String? = null
    private lateinit var form: GridLayout
    private var originalImport: Map<String, String>? = null
    private var saved = false
    private var tone: ToneGenerator? = null
    private val viewer: OwnRecordsViewer by lazy {
        OwnRecordsViewer(this, lifecycleScope, ::requestViewerPermissions, writeLock, ::updateJournalAfterDeletion)
    }
    // Both launchers use ComponentActivity's registry without an AndroidX Fragment.
    @android.annotation.SuppressLint("InvalidFragmentVersionForActivityResult")
    private var pendingBackup: ByteArray? = null
    private val backupPermissions = registerForActivityResult(PermissionController.createRequestPermissionResultContract()) {
        showInformation(tr("Health Connect", "Health Connect"),
            tr("Starte die gewünschte Aktion erneut, sobald die benötigten Rechte erteilt sind.",
                "Start the action again once the required permissions have been granted."))
    }
    private val backupTarget = registerForActivityResult(object :
        androidx.activity.result.contract.ActivityResultContracts.CreateDocument("application/json") {
        override fun createIntent(context: android.content.Context, input: String): Intent =
            super.createIntent(context, input).putExtra(Intent.EXTRA_LOCAL_ONLY, true)
    }) { uri ->
        val bytes = pendingBackup
        pendingBackup = null
        if (uri != null && bytes != null) backupAction {
            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                requireNotNull(contentResolver.openOutputStream(uri, "wt")).use { it.write(bytes) }
            }
            showInformation(tr("Sicherung", "Backup"), tr("Sicherung gespeichert.", "Backup saved."))
        }
        if (uri != null && bytes == null) backupError()
    }
    private val backupSource = registerForActivityResult(object :
        androidx.activity.result.contract.ActivityResultContracts.OpenDocument() {
        override fun createIntent(context: android.content.Context, input: Array<String>): Intent =
            super.createIntent(context, input).putExtra(Intent.EXTRA_LOCAL_ONLY, true)
    }) { uri ->
        if (uri != null && ageConfirmed()) backupAction {
            val records = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                val bytes = requireNotNull(contentResolver.openInputStream(uri)).use { input ->
                    val output = java.io.ByteArrayOutputStream()
                    val buffer = ByteArray(8192)
                    while (true) {
                        val count = input.read(buffer)
                        if (count < 0) break
                        require(output.size() + count <= OwnRecordsBackup.maxBytes)
                        output.write(buffer, 0, count)
                    }
                    output.toByteArray()
                }
                OwnRecordsBackup.decode(bytes, packageName)
            }
            AlertDialog.Builder(this).setTitle(tr("Einträge wiederherstellen", "Restore entries"))
                .setMessage(tr("Datei mit ${records.size} Einträgen. Vorhandene Datensätze werden übersprungen. Nur eine eigene, vertrauenswürdige Sicherung wiederherstellen.",
                    "File contains ${records.size} entries. Existing records will be skipped. Restore only from your own trusted backup."))
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(tr("Wiederherstellen", "Restore")) { _, _ ->
                    if (ageConfirmed()) backupAction {
                        val result = writeLock.withLock { OwnRecordsStore(this@MainActivity).restoreRecords(records) }
                        val counts = tr(
                            "${result.restored} Einträge wiederhergestellt, ${result.skipped} vorhandene übersprungen.",
                            "${result.restored} entries restored, ${result.skipped} existing entries skipped.",
                        )
                        val retry = if (result.incomplete) tr(
                            " Die Wiederherstellung wurde unterbrochen. Du kannst dieselbe Sicherung erneut auswählen.",
                            " Recovery was interrupted. You can select the same backup again.",
                        ) else ""
                        showInformation(tr("Wiederherstellung", "Recovery"), counts + retry)
                    }
                }.show()
        }
    }

    private val viewerPermissionRequest =
        registerForActivityResult(PermissionController.createRequestPermissionResultContract()) { viewer.show() }
    private val fields = linkedMapOf<String, EditText>()
    private val numeric by lazy { linkedMapOf(
        "energy_kcal" to tr("Energie (kcal)", "Energy (kcal)"), "protein_g" to "Protein (g)",
        "carbohydrates_g" to tr("Kohlenhydrate (g)", "Carbohydrates (g)"), "fat_g" to tr("Fett (g)", "Fat (g)"),
        "sugar_g" to tr("Zucker (g)", "Sugar (g)"), "fiber_g" to tr("Ballaststoffe (g)", "Fiber (g)"),
        "water_ml" to tr("Wassergehalt / Hydrierung (ml)", "Water content / hydration (ml)"), "caffeine_mg" to tr("Koffein (mg)", "Caffeine (mg)")
    ) }
    private val journal by lazy { getSharedPreferences("import-journal", MODE_PRIVATE) }
    private var sourceKey: String? = null
    private var newMealId: String? = null
    private var failureDetails: String? = null
    private var statusColor = Color.BLACK
    private var busy = false
    @android.annotation.SuppressLint("InvalidFragmentVersionForActivityResult")
    private val permissionRequest =
        registerForActivityResult(PermissionController.createRequestPermissionResultContract()) { granted ->
            showStatus(
                if (granted.isEmpty()) tr("Berechtigung fehlt. In Health Connect wurde nichts gespeichert.", "Permission required. Nothing was saved to Health Connect.")
                else tr("Berechtigungen aktualisiert. Bitte erneut speichern.", "Permissions updated. Try saving again."),
                if (granted.isEmpty()) Color.rgb(150, 25, 30) else Color.BLACK
            )
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        androidx.core.content.ContextCompat.registerReceiver(
            this, aiScreenOff, android.content.IntentFilter(Intent.ACTION_SCREEN_OFF),
            androidx.core.content.ContextCompat.RECEIVER_NOT_EXPORTED,
        )
        scheduleAiExpiry()
        cameraFile = savedInstanceState?.getString("aiCameraFile")
            ?.takeIf { it.matches(Regex("""capture-[a-zA-Z0-9._-]+\.jpg""")) }?.let { java.io.File(aiPhotos, it) }
        enableEdgeToEdge()
        root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        scroll = ScrollView(this).apply { addView(root) }
        val frame = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.rgb(247, 250, 249))
            addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
            addView(createFooter(), LinearLayout.LayoutParams(-1, -2))
        }
        setContentView(frame)
        val padding = (16 * resources.displayMetrics.density).toInt()
        ViewCompat.setOnApplyWindowInsetsListener(frame) { view, windowInsets ->
            val safe = windowInsets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout() or WindowInsetsCompat.Type.ime()
            )
            view.setPadding(padding + safe.left, padding + safe.top, padding + safe.right, padding + safe.bottom)
            windowInsets
        }
        ViewCompat.requestApplyInsets(frame)
        val permissionInfo = intent.action == "androidx.health.ACTION_SHOW_PERMISSIONS_RATIONALE" ||
            intent.action == "android.intent.action.VIEW_PERMISSION_USAGE"
        addHeader(padding, showMenu = !permissionInfo)
        if (permissionInfo) {
            root.addView(TextView(this).apply {
                text = tr(
                    "HealthBridge benötigt Health Connect, um bestätigte Mahlzeiten und Trinkmengen zu speichern und eigene Einträge anzuzeigen.",
                    "HealthBridge uses Health Connect to save confirmed meals and drinks and to display your own records.",
                )
            })
            return
        }
        searching = savedInstanceState?.getBoolean("searching") ?: false
        mealTray = button(root, "", ::showComponents)
        aiReturn = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            addView(TextView(context).apply {
                text = tr("Kopiere die ganze KI-Antwort mit dem Kopiersymbol und kehre hierher zurück.",
                    "Use the copy button on the whole AI response, then return here.")
            })
            button(this, tr("KI-Antwort übernehmen", "Import AI response")) { importAiClipboard(explicit = true) }
            button(this, tr("KI-Erfassung beenden", "End AI capture")) { clearAiReturn(); openHome() }
        }
        root.addView(aiReturn)
        addLanding(padding)
        searchBack = button(root, tr("← Zur Startseite", "← Home"), ::openHome)
        addFoodSearchPreview(padding)
        status = TextView(this).apply {
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            textSize = 16f
        }
        root.addView(status)
        button(root, tr("Technische Details", "Technical details")) {
            AlertDialog.Builder(this).setTitle(tr("Technische Details", "Technical details")).setMessage(failureDetails)
                .setPositiveButton(tr("Schließen", "Close"), null).show()
        }.also { detailsButton = it }

        review = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; visibility = View.GONE }
        root.addView(review)
        form = GridLayout(this).apply { columnCount = 1 }
        button(review, tr("← Zur Startseite", "← Home"), ::returnToFoodSearch)
        review.addView(form)
        form.addOnLayoutChangeListener { _, left, _, right, _, _, _, _, _ ->
            val columns = if ((right - left) / resources.displayMetrics.density >= 560) 2 else 1
            if (columns != form.columnCount) {
                val inputs = (0 until form.childCount).map(form::getChildAt)
                form.removeAllViews()
                form.columnCount = columns
                inputs.forEach { input -> addFormField(input) }
            }
        }
        field("name", tr("Mahlzeit", "Meal"))
        addMealTypeField()
        field("datetime", tr("Zeit (ISO, z. B. 2026-12-01T12:00)", "Time (ISO, e.g. 2026-12-01T12:00)"))
        numeric.forEach { (key, label) -> field(key, label, true) }
        addComponent = button(review, tr("Zu Mahlzeit hinzufügen", "Add to meal"), ::addCurrentComponent)
        save = button(review, tr("In Health Connect speichern", "Save to Health Connect")) { persist() }
        newMeal = button(review, tr("Als neue Mahlzeit erfassen", "Record as a new meal")) {
            AlertDialog.Builder(this).setTitle(tr("Neue Mahlzeit erfassen?", "Record a new meal?"))
                .setMessage(tr("Ein gleicher Import wurde bereits gespeichert. Bestätige hier, wenn du eine weitere Mahlzeit gegessen hast.", "The same import was already saved. Confirm if you ate another meal."))
                .setNegativeButton(tr("Abbrechen", "Cancel"), null)
                .setPositiveButton(tr("Neue Mahlzeit prüfen", "Review new meal")) { _, _ ->
                    newMealId = UUID.randomUUID().toString()
                    fields.getValue("datetime").setText(now())
                    setDuplicate(false)
                    showStatus(tr("Neue Mahlzeit. Bitte Werte und Zeitpunkt prüfen und speichern.", "New meal. Review the values and time, then save."))
                }.show()
        }
        review.removeView(newMeal)
        review.addView(newMeal, 0)
        done = button(root, tr("FERTIG", "DONE")) {
            resetDraft()
            openHome()
        }.apply { visibility = View.GONE }
        onBackPressedDispatcher.addCallback(this, object : androidx.activity.OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (review.visibility == View.VISIBLE) returnToFoodSearch()
                else if (searching) openHome()
                else {
                    isEnabled = false
                    onBackPressedDispatcher.onBackPressed()
                }
            }
        })
        setDuplicate(false)
        showStatus(savedInstanceState?.getString("status").orEmpty())
        if (savedInstanceState != null) {
            reviewingCombination = savedInstanceState.getBoolean("reviewingCombination")
            componentAmount = savedInstanceState.getString("componentAmount")
            savedInstanceState.getBundle("components")?.let { stored ->
                repeat(stored.getInt("count")) { index ->
                    val item = stored.getBundle(index.toString()) ?: return@repeat
                    val values = numeric.keys.mapNotNull { key -> item.getString(key)?.let { key to it } }.toMap()
                    components.items.add(MealComponent(item.getString("name").orEmpty(), values, item.getString("amount")))
                }
            }
            foodSearchPreview.queryText = savedInstanceState.getString("foodQuery").orEmpty()
            emptyManualTime = savedInstanceState.getString("emptyManualTime")
            sourceKey = savedInstanceState.getString("source")
            newMealId = savedInstanceState.getString("newMeal")
            originalImport = savedInstanceState.getBundle("originalImport")?.let { baseline ->
                reviewKeys().associateWith { baseline.getString(it).orEmpty() }
            }
            saved = savedInstanceState.getBoolean("saved")
            done.visibility = if (saved) View.VISIBLE else View.GONE
            if (saved) save.isEnabled = false
            if (savedInstanceState.getBoolean("review")) {
                review.visibility = View.VISIBLE
                fields.forEach { (key, field) -> field.setText(savedInstanceState.getString("field-$key").orEmpty()) }
                setMealType(savedInstanceState.getString("field-meal_type").orEmpty())
                setDuplicate(savedInstanceState.getBoolean("duplicate"))
            }
            showStatus(status.text.toString(), savedInstanceState.getInt("statusColor", Color.BLACK),
                savedInstanceState.getString("details"))
        } else {
            receiveImport(intent)
        }
        if (intent.action == Intent.ACTION_MAIN && !ageConfirmed() &&
            agePreferences.getString("declinedVersion", null) != BuildConfig.VERSION_NAME) {
            requireAdult()
            return
        }
        val restoredIntro = savedInstanceState?.getInt("introPage", -1) ?: -1
        if (restoredIntro >= 0) showIntroduction(restoredIntro)
        else if (savedInstanceState == null && intent.action == Intent.ACTION_MAIN && !skipIntroduction() && aiStartedAt() == 0L) showIntroduction()
    }

    private fun addHeader(padding: Int, showMenu: Boolean) {
        val header = LinearLayout(this).apply {
            gravity = Gravity.CENTER_VERTICAL
            background = GradientDrawable().apply {
                setColor(petrol)
                cornerRadius = padding.toFloat()
            }
            setPadding(padding, padding / 2, padding / 2, padding / 2)
        }
        val branding = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            addView(TextView(context).apply {
                text = healthBridgeWordmark()
                textSize = 23f
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(Color.WHITE)
            })
            addView(TextView(context).apply {
                text = tr("Ernährung", "Nutrition")
                textSize = 15f
                setTextColor(Color.rgb(220, 241, 238))
            })
        }
        val logoWidth = (53 * resources.displayMetrics.density).toInt()
        val logoHeight = (51 * resources.displayMetrics.density).toInt()
        header.addView(ImageView(this).apply {
            setImageResource(R.drawable.ic_header_bridge)
            translationY = 5 * resources.displayMetrics.density
            importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
        }, LinearLayout.LayoutParams(logoWidth, logoHeight).apply { marginEnd = padding * 3 / 4 })
        header.addView(branding, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        val target = (48 * resources.displayMetrics.density).toInt()
        menuButton = ImageButton(this).apply {
            contentDescription = tr("Menü öffnen", "Open menu")
            setImageResource(R.drawable.ic_menu)
            setColorFilter(Color.WHITE)
            val backgroundAttribute = android.util.TypedValue()
            theme.resolveAttribute(android.R.attr.selectableItemBackgroundBorderless, backgroundAttribute, true)
            setBackgroundResource(backgroundAttribute.resourceId)
            setOnClickListener { showActionMenu() }
        }
        if (showMenu) {
            header.addView(menuButton, LinearLayout.LayoutParams(target, target))
            header.addView(View(this).apply { setBackgroundColor(0x55FFFFFF) },
                LinearLayout.LayoutParams(1, target / 2))
            header.addView(ImageButton(this).apply {
                contentDescription = tr("Einstellungen öffnen", "Open settings")
                setImageResource(R.drawable.ic_settings)
                val attribute = android.util.TypedValue()
                theme.resolveAttribute(android.R.attr.selectableItemBackgroundBorderless, attribute, true)
                setBackgroundResource(attribute.resourceId)
                setOnClickListener { if (!busy) showSettings() }
            }, LinearLayout.LayoutParams(target, target))
        }
        root.addView(header)
    }

    private fun showActionMenu() {
        if (busy) return
        val dp = resources.displayMetrics.density
        val list = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, (6 * dp).toInt(), 0, (6 * dp).toInt())
        }
        val popup = PopupWindow(ScrollView(this).apply {
            addView(list)
            clipToOutline = true
            background = GradientDrawable().apply {
                setColor(Color.WHITE)
                cornerRadius = 16 * dp
            }
        }, minOf((320 * dp).toInt(), root.width), LinearLayout.LayoutParams.WRAP_CONTENT, true).apply {
            elevation = 8 * dp
            isOutsideTouchable = true
        }
        fun action(label: String, icon: Int, run: () -> Unit) {
            list.addView(TextView(this).apply {
                text = label
                textSize = 16f
                gravity = Gravity.CENTER_VERTICAL or Gravity.START
                typeface = Typeface.create("sans-serif-condensed", Typeface.NORMAL)
                setTextColor(Color.rgb(28, 37, 37))
                val size = (24 * dp).toInt()
                val glyph = requireNotNull(getDrawable(icon)).mutate().apply {
                    setTint(petrol)
                    setBounds(0, 0, size, size)
                }
                setCompoundDrawablesRelative(glyph, null, null, null)
                compoundDrawablePadding = (12 * dp).toInt()
                minimumHeight = (48 * dp).toInt()
                setPaddingRelative((16 * dp).toInt(), (4 * dp).toInt(), (16 * dp).toInt(), (4 * dp).toInt())
                val attribute = android.util.TypedValue()
                theme.resolveAttribute(android.R.attr.selectableItemBackground, attribute, true)
                setBackgroundResource(attribute.resourceId)
                isFocusable = true
                setOnClickListener {
                    popup.dismiss()
                    if (!busy) run()
                }
            }, LinearLayout.LayoutParams(-1, -2))
        }
        fun section(label: String, divider: Boolean = false) {
            if (divider) list.addView(View(this).apply {
                setBackgroundColor(Color.rgb(220, 232, 230))
            }, LinearLayout.LayoutParams(-1, dp.toInt().coerceAtLeast(1)).apply {
                marginStart = (16 * dp).toInt()
                marginEnd = (16 * dp).toInt()
                topMargin = (6 * dp).toInt()
            })
            list.addView(TextView(this).apply {
                text = label
                setTextColor(petrol)
                textSize = 12f
                typeface = Typeface.create("sans-serif-condensed", Typeface.BOLD)
                setAccessibilityHeading(true)
                setPaddingRelative((16 * dp).toInt(), (12 * dp).toInt(), (16 * dp).toInt(), 0)
            })
        }
        section(tr("NAVIGATION", "NAVIGATION"))
        action(tr("Startseite", "Home"), R.drawable.ic_nav_home) {
            if (review.visibility == View.VISIBLE) returnToFoodSearch() else openHome()
        }
        action(tr("Einträge verwalten", "Manage entries"), R.drawable.ic_nav_entries, run = ::showEntryManagement)
        action(tr("Einstellungen", "Settings"), R.drawable.ic_settings, run = ::showSettings)
        section(tr("HILFE & INFORMATION", "HELP & INFORMATION"), divider = true)
        action(tr("Hilfe & FAQ", "Help & FAQ"), R.drawable.ic_nav_help) {
            showInformation(tr("Hilfe & FAQ", "Help & FAQ"), faqText(german))
        }
        action(tr("Über HealthBridge", "About HealthBridge"), R.drawable.ic_nav_info, run = ::showReleaseInformation)
        popup.showAsDropDown(menuButton, 0, 0, Gravity.END)
    }

    private fun showEntryManagement() {
        AlertDialog.Builder(this).setTitle(tr("Einträge verwalten", "Manage entries"))
            .setItems(arrayOf(tr("Eigene Einträge", "Own entries"), tr("Einträge sichern", "Back up entries"),
                tr("Einträge wiederherstellen", "Restore entries"))) { _, choice ->
                when (choice) {
                    0 -> viewer.show()
                    1 -> chooseBackup(restore = false)
                    2 -> if (requireAdult()) chooseBackup(restore = true)
                }
            }.setNegativeButton(android.R.string.cancel, null).show()
    }

    private fun chooseBackup(restore: Boolean) = backupAction {
        if (!OwnRecordsStore.isAvailable(this@MainActivity) || OwnRecordsStore.usesLimitedHistory) {
            showInformation(tr("Sicherung und Wiederherstellung", "Backup and recovery"), tr(
                "Diese Funktion benötigt Health Connect mit Zugriff auf die vollständige eigene Historie.",
                "This feature requires Health Connect with access to the full history of the app’s records.",
            ))
            return@backupAction
        }
        val store = OwnRecordsStore(this@MainActivity)
        var missing = store.missingReadPermissions()
        if (restore) {
            val writes = setOf(HealthPermission.getWritePermission(NutritionRecord::class),
                HealthPermission.getWritePermission(HydrationRecord::class))
            val granted = HealthConnectClient.getOrCreate(this@MainActivity)
                .permissionController.getGrantedPermissions()
            missing = missing + (writes - granted)
        }
        if (missing.isNotEmpty()) {
            backupPermissions.launch(missing)
            return@backupAction
        }
        if (restore) {
            backupSource.launch(arrayOf("application/json"))
        } else {
            val records = store.backupRecords()
            pendingBackup = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
                OwnRecordsBackup.encode(records, packageName)
            }
            backupTarget.launch("HealthBridge-Eintraege.json")
        }
    }

    private fun backupAction(work: suspend () -> Unit) {
        lifecycleScope.launch {
            try {
                work()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                backupError()
            }
        }
    }

    private fun backupError() {
        showInformation(tr("Sicherung und Wiederherstellung", "Backup and recovery"), tr(
            "Der Vorgang konnte nicht abgeschlossen werden. Prüfe Dateiformat, Größe und Health-Connect-Rechte.",
            "The operation could not be completed. Check the file format, size, and Health Connect permissions.",
        ))
    }

    private fun showReleaseInformation() {
        val body = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            val pad = (20 * resources.displayMetrics.density).toInt()
            setPadding(pad, pad, pad, pad)
            addView(TextView(context).apply { text = disclaimerText(german) })
            addView(TextView(context).apply {
                val phase = BuildConfig.RELEASE_PHASE.takeIf(String::isNotBlank)?.let { " $it" }.orEmpty()
                text = tr("App-Version", "App version") + "\nHealthBridge v${BuildConfig.VERSION_NAME}$phase · Build ${BuildConfig.VERSION_CODE}"
                setPadding(pad, pad / 2, pad, pad / 2)
                setBackgroundColor(Color.rgb(236, 247, 245))
            }, LinearLayout.LayoutParams(-1, -2).apply { topMargin = pad })
            button(this, tr("Impressum", "Legal notice")) {
                showInformation(tr("Impressum", "Legal notice"), legalText(german))
            }.isAllCaps = false
            button(this, tr("Quellcode und Lizenz", "Source code and license")) {
                showInformation(tr("Quellcode und Lizenz", "Source code and license"), sourceLicenseText(german))
            }.isAllCaps = false
        }
        AlertDialog.Builder(this).setTitle(tr("Über HealthBridge", "About HealthBridge"))
            .setView(ScrollView(this).apply { addView(body) })
            .setPositiveButton(tr("Schließen", "Close"), null).show()
    }

    private fun addFoodSearchPreview(padding: Int) {
        foodSearchPreview = FoodSearchView(this, padding, lifecycleScope, german, ::reviewFood, ::contributeProduct) {
            scanProduct.launch(Intent(this, BarcodeScannerActivity::class.java))
        }
        root.addView(foodSearchPreview, LinearLayout.LayoutParams(-1, -2).apply { topMargin = padding })
    }

    private fun addLanding(padding: Int) {
        landing = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            addView(TextView(context).apply {
                text = tr("Mahlzeit und Getränk erfassen", "Log a meal or drink")
                textSize = 24f
                setTypeface(typeface, Typeface.BOLD)
                setAccessibilityHeading(true)
            })
        }
        root.addView(landing, LinearLayout.LayoutParams(-1, -2).apply { topMargin = padding })
        fun tile(title: String, subtitle: String, run: () -> Unit) {
            val backgroundAttribute = android.util.TypedValue()
            theme.resolveAttribute(android.R.attr.selectableItemBackground, backgroundAttribute, true)
            landing.addView(LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                minimumHeight = 4 * padding
                gravity = Gravity.CENTER_VERTICAL
                setPadding(padding, padding / 2, padding, padding / 2)
                background = GradientDrawable().apply {
                    setColor(Color.WHITE)
                    setStroke(1, Color.rgb(209, 224, 219))
                    cornerRadius = padding * .75f
                }
                foreground = getDrawable(backgroundAttribute.resourceId)
                addView(TextView(context).apply { text = title; textSize = 16f; setTypeface(typeface, Typeface.BOLD) })
                addView(TextView(context).apply { text = subtitle; textSize = 13f })
                contentDescription = "$title. $subtitle"
                isFocusable = true
                setOnClickListener { if (!busy) run() }
            }, LinearLayout.LayoutParams(-1, -2).apply { topMargin = padding / 2 })
        }
        tile(tr("Mit KI erfassen", "Record with AI"), tr("Mahlzeit beschreiben oder fotografieren", "Describe or photograph your meal"), ::shareNutritionPrompt)
        tile(tr("Manuell erfassen", "Enter manually"), tr("Mahlzeit und Nährwerte eingeben", "Enter the meal and nutrition values"), ::openManual)
        tile(tr("Produkt suchen oder scannen", "Search or scan a product"), tr("Name oder Barcode", "Name or barcode")) {
            searching = true
            showStatus("", reveal = true)
        }
        button(landing, tr("Einträge verwalten", "Manage entries")) { showEntryManagement() }.isAllCaps = false
        landing.addView(TextView(this).apply {
            text = "Your data. Your device. Your choice."
            textSize = 12f
            setTypeface(typeface, Typeface.ITALIC)
            setPadding(padding / 2, 0, 0, 0)
        })
    }

    private fun createFooter(): LinearLayout {
        val density = resources.displayMetrics.density
        val padding = (16 * density).toInt()
        val footer = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        footer.addView(View(this).apply { setBackgroundColor(petrol) },
            LinearLayout.LayoutParams(-1, (density + 0.5f).toInt().coerceAtLeast(1)))
        val row = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
        row.addView(Button(this).apply {
            text = instagramHandle
            contentDescription = tr("Instagram-Profil $instagramHandle öffnen", "Open Instagram profile $instagramHandle")
            isAllCaps = false
            gravity = Gravity.START or Gravity.CENTER_VERTICAL
            textSize = 13f
            setTextColor(Color.BLACK)
            minWidth = 0
            minimumWidth = 0
            setPaddingRelative(padding / 2, 0, padding / 2, 0)
            compoundDrawablePadding = padding / 2
            setCompoundDrawablesRelativeWithIntrinsicBounds(R.drawable.ic_instagram_profile, 0, 0, 0)
            val backgroundAttribute = android.util.TypedValue()
            theme.resolveAttribute(android.R.attr.selectableItemBackground, backgroundAttribute, true)
            setBackgroundResource(backgroundAttribute.resourceId)
            setOnClickListener {
                try {
                    startActivity(Intent(Intent.ACTION_VIEW, android.net.Uri.parse(instagramUrl)))
                } catch (_: ActivityNotFoundException) {
                    showStatus(tr("Das Instagram-Profil konnte nicht geöffnet werden.", "Could not open the Instagram profile."))
                }
            }
        }, LinearLayout.LayoutParams(0, (48 * density).toInt(), 1f).apply {
            gravity = Gravity.START
        })
        row.addView(TextView(this).apply {
            text = "©2026 by abdt"
            textSize = 12f
            setTextColor(Color.DKGRAY)
            setPaddingRelative(padding / 2, 0, padding / 2, 0)
        })
        footer.addView(row)
        return footer
    }

    private fun openHome() {
        searching = false
        showStatus("", reveal = true)
    }

    private fun openManual() {
        if (!requireAdult()) return
        resetDraft()
        emptyManualTime = now()
        fields.getValue("datetime").setText(emptyManualTime)
        review.visibility = View.VISIBLE
        showStatus(tr("Bitte Mahlzeit, Werte und Zeitpunkt eingeben.", "Enter the meal, values and time."))
    }

    private fun contributeProduct(barcode: String) {
        if (!requireAdult()) return
        contribution = ProductContributionDialog(
            this, barcode, german, lifecycleScope,
            pickPhoto = { chooseProductPhoto.launch("image/*") },
            review = { product, amount -> reviewFood(product, amount) },
            onClose = { contribution = null },
        ).also { it.show() }
    }

    private fun reviewFood(product: FoodProduct, amount: Double) {
        if (!requireAdult()) return
        resetDraft()
        val portion = "${java.math.BigDecimal.valueOf(amount).stripTrailingZeros().toPlainString()} ${product.unit}"
        val pack = product.match.quantity?.let { tr("Packung: $it", "Pack size: $it") }
        componentAmount = listOfNotNull(portion, pack).joinToString(" · ")
        fields.getValue("name").setText(product.match.displayName)
        fields.getValue("datetime").setText(now())
        product.per100.forEach { (key, value) ->
            val scaled = java.math.BigDecimal.valueOf(value).multiply(java.math.BigDecimal.valueOf(amount))
                .movePointLeft(2).setScale(4, java.math.RoundingMode.HALF_UP).stripTrailingZeros()
            fields.getValue(key).setText(scaled.toPlainString())
        }
        review.visibility = View.VISIBLE
        showStatus(tr(
            "Open Food Facts · ${product.barcode}. Bitte Werte und Zeitpunkt prüfen.",
            "Open Food Facts · ${product.barcode}. Review the values and time.",
        ) + product.match.quantity?.let { "\n" + tr("Packung: $it", "Pack size: $it") }.orEmpty(), reveal = true)
    }

    private fun returnToFoodSearch() {
        if (busy) return
        fun returnHome() {
            resetDraft()
            openHome()
        }
        val unchanged = emptyManualTime != null && draftValues().all { (key, value) ->
            if (key == "datetime") value == emptyManualTime else value.isEmpty()
        }
        if (saved || unchanged) {
            returnHome()
        } else {
            AlertDialog.Builder(this)
                .setTitle(tr("Entwurf verwerfen?", "Discard draft?"))
                .setNegativeButton(tr("Weiter bearbeiten", "Keep editing"), null)
                .setPositiveButton(tr("Verwerfen", "Discard")) { _, _ -> returnHome() }
                .show()
        }
    }

    private fun addCurrentComponent() {
        if (busy || saved || reviewingCombination) return
        val draft = draftValues()
        val name = draft.getValue("name")
        val values = numeric.keys.mapNotNull { key ->
            draft.getValue(key).takeIf(String::isNotBlank)?.let { input ->
                val value = input.replace(',', '.').toBigDecimalOrNull()
                if (value == null || value.signum() < 0 || !value.toDouble().isFinite() ||
                    !input.matches(Regex("""[0-9]+([.,][0-9]+)?"""))) {
                    fields.getValue(key).error = tr("Ungültiger Wert", "Invalid value")
                    return
                }
                key to value.toPlainString()
            }
        }.toMap()
        if (name.isBlank() || values.isEmpty()) {
            showStatus(tr("Gib einen Namen und mindestens einen Wert ein.", "Enter a name and at least one value."))
            return
        }
        if (components.items.size >= 30) {
            showStatus(tr("Der Entwurf enthält bereits 30 Lebensmittel.", "The draft already contains 30 foods."))
            return
        }
        components.items.add(MealComponent(name, values, componentAmount))
        resetDraft()
        searching = false
        showStatus(tr("Hinzugefügt: $name. Suche das nächste Lebensmittel oder prüfe die Mahlzeit.",
            "Added: $name. Find the next food or review the meal."), reveal = true)
    }

    private fun showComponents() {
        if (busy || components.items.isEmpty() || review.visibility == View.VISIBLE) return
        AlertDialog.Builder(this)
            .setTitle(tr("Lebensmittel im Entwurf", "Foods in draft"))
            .setItems(components.items.map { it.label }.toTypedArray()) { _, index ->
                AlertDialog.Builder(this).setTitle(components.items[index].label)
                    .setMessage(tr("Aus dem Mahlzeitenentwurf entfernen?", "Remove from the meal draft?"))
                    .setNegativeButton(tr("Abbrechen", "Cancel"), null)
                    .setPositiveButton(tr("Entfernen", "Remove")) { _, _ ->
                        components.items.removeAt(index)
                        showStatus("")
                        showComponents()
                    }.show()
            }
            .setNegativeButton(tr("Weiter erfassen", "Keep adding"), null)
            .setPositiveButton(tr("Mahlzeit prüfen", "Review meal")) { _, _ -> reviewComponents() }
            .show()
    }

    private fun reviewComponents() {
        resetDraft()
        reviewingCombination = true
        fields.getValue("name").setText(components.items.joinToString(" + ") { it.name }.take(100))
        fields.getValue("datetime").setText(now())
        components.totals(numeric.keys).forEach { (key, value) -> fields.getValue(key).setText(value) }
        val incomplete = components.incomplete(numeric.keys).joinToString(", ") { numeric.getValue(it) }
        review.visibility = View.VISIBLE
        val warning = if (incomplete.isEmpty()) "" else tr(
            "\nTeilsummen, da Werte für einzelne Lebensmittel fehlen: $incomplete",
            "\nPartial totals because some foods have missing values: $incomplete",
        )
        showStatus(tr("Mahlzeit aus ${components.items.size} Lebensmitteln. Bitte Summen und Zeitpunkt prüfen.",
            "Meal with ${components.items.size} foods. Review totals and time.") + warning, reveal = true)
    }

    private fun showLanguageSettings() {
        val preferences = getSharedPreferences("settings", MODE_PRIVATE)
        val languages = listOf("", "de", "en")
        AlertDialog.Builder(this)
            .setTitle(tr("Sprache", "Language"))
            .setSingleChoiceItems(arrayOf(tr("Gerätesprache", "Device language"), "Deutsch", "English"),
                languages.indexOf(preferences.getString("language", ""))) { dialog, index ->
                dialog.dismiss()
                if (preferences.getString("language", "") != languages[index]) {
                    preferences.edit().putString("language", languages[index]).apply()
                    recreate()
                }
            }.show()
    }

    private fun skipIntroduction() = introductionSettings.getBoolean("skip", false)

    private fun setSkipIntroduction(skip: Boolean) {
        introductionSettings.edit().putBoolean("skip", skip).apply()
    }

    private fun showIntroduction(page: Int = 0) {
        if (introduction?.isShowing == true) return
        introduction = IntroductionDialog(this, german, page, ::skipIntroduction, ::setSkipIntroduction)
            .also { it.show() }
    }

    private fun ageConfirmed() =
        agePreferences.getString("version", null) == BuildConfig.VERSION_NAME &&
            agePreferences.getLong("confirmedAt", 0L) > 0L

    private fun requireAdult(): Boolean {
        if (ageConfirmed()) return true
        AlertDialog.Builder(this)
            .setTitle(tr("Altersbestätigung", "Age confirmation"))
            .setMessage(tr("Ich bestätige, dass ich mindestens 18 Jahre alt bin.",
                "I confirm that I am at least 18 years old."))
            .setNegativeButton(android.R.string.cancel) { _, _ ->
                agePreferences.edit().putString("declinedVersion", BuildConfig.VERSION_NAME).apply()
            }
            .setPositiveButton(tr("Bestätigen", "Confirm")) { _, _ ->
                agePreferences.edit().putString("version", BuildConfig.VERSION_NAME)
                    .putLong("confirmedAt", System.currentTimeMillis()).remove("declinedVersion").apply()
            }
            .show()
        return false
    }

    private fun showSettings() {
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            val inset = (20 * resources.displayMetrics.density).toInt()
            setPadding(inset, 0, inset, inset)
        }
        val dialog = AlertDialog.Builder(this).setTitle(tr("Einstellungen", "Settings"))
            .setView(ScrollView(this).apply { addView(content) }).setNegativeButton(android.R.string.cancel, null).create()
        fun section(title: String) {
            content.addView(TextView(this).apply {
                text = title
                setTextColor(Color.rgb(23, 86, 89))
                setAccessibilityHeading(true)
            })
        }
        fun item(title: String, open: () -> Unit) {
            button(content, title) {
                dialog.dismiss()
                open()
            }.isAllCaps = false
        }
        section(tr("App-Einstellungen", "App settings"))
        item(tr("Allgemeine Einstellungen", "General settings"), ::showGeneralSettings)
        section(tr("Datenschutz & Disclaimer", "Privacy & disclaimer"))
        item(tr("Datenschutz auf einen Blick", "Privacy at a glance")) {
            showInformation(tr("Datenschutz auf einen Blick", "Privacy at a glance"), privacySummary(german))
        }
        item(tr("Medizinischer Disclaimer", "Medical disclaimer")) {
            showInformation(tr("Medizinischer Disclaimer", "Medical disclaimer"), disclaimerText(german))
        }
        item(tr("Datenschutzerklärung", "Privacy policy")) {
            showInformation(tr("Datenschutzerklärung", "Privacy policy"), tr(
                "Die vollständige Datenschutzerklärung ist in diesem internen Stand noch nicht veröffentlicht.",
                "The full privacy policy is pending publication for this internal build.",
            ))
        }
        section(tr("Information & Kontakt", "Information & contact"))
        item(tr("Kontakt", "Contact"), ::showContact)
        item(tr("Über HealthBridge", "About HealthBridge"), ::showReleaseInformation)
        dialog.show()
    }

    private fun showContact() {
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            val inset = (20 * resources.displayMetrics.density).toInt()
            setPadding(inset, 0, inset, inset)
        }
        fun section(title: String) {
            content.addView(TextView(this).apply {
                text = title
                setTextColor(petrol)
                setAccessibilityHeading(true)
            })
        }
        fun link(title: String, uri: String) {
            button(content, title) {
                try {
                    startActivity(Intent(Intent.ACTION_VIEW, android.net.Uri.parse(uri)))
                } catch (_: ActivityNotFoundException) {
                    showInformation(title, uri)
                }
            }.isAllCaps = false
        }
        section(tr("Direkter Kontakt", "Direct contact"))
        link("app.healthbridge@gmail.com", "mailto:app.healthbridge@gmail.com")
        link(instagramHandle, instagramUrl)
        section(tr("Feedback & Community", "Feedback & community"))
        content.addView(TextView(this).apply {
            text = tr(
                "Bitte keine Gesundheitsdaten, Zugangsdaten oder personenbezogenen Angaben in öffentlichen Issues teilen.",
                "Keep health data, credentials and personal information out of public issues.",
            )
        })
        val repository = "https://github.com/a-bdt/HealthBridge"
        link(tr("Problem melden", "Report a problem"), "$repository/issues/new?template=bug_report.yml")
        link(tr("Ideen und Anregungen", "Ideas and suggestions"), "$repository/issues/new?template=feature_request.yml")
        link("GitHub", repository)
        AlertDialog.Builder(this).setTitle(tr("Kontakt", "Contact"))
            .setView(ScrollView(this).apply { addView(content) })
            .setPositiveButton(tr("Schließen", "Close"), null).show()
    }

    private fun showGeneralSettings() {
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            val inset = (20 * resources.displayMetrics.density).toInt()
            setPadding(inset, 0, inset, inset)
        }
        val dialog = AlertDialog.Builder(this).setTitle(tr("Allgemeine Einstellungen", "General settings"))
            .setView(content).setNegativeButton(android.R.string.cancel, null).create()
        content.addView(android.widget.CheckBox(this).apply {
            text = tr("Einführung künftig nicht mehr anzeigen", "Do not show the introduction again")
            isChecked = skipIntroduction()
            setOnCheckedChangeListener { _, checked -> setSkipIntroduction(checked) }
        })
        button(content, tr("Einführung jetzt ansehen", "View introduction now")) {
            dialog.dismiss()
            showIntroduction()
        }.isAllCaps = false
        button(content, tr("Sprache", "Language")) {
            dialog.dismiss()
            showLanguageSettings()
        }.isAllCaps = false
        button(content, if (ageConfirmed()) tr("Altersbestätigung widerrufen", "Withdraw age confirmation")
            else tr("Alter bestätigen", "Confirm age")) {
            dialog.dismiss()
            if (ageConfirmed()) {
                agePreferences.edit().clear().putString("declinedVersion", BuildConfig.VERSION_NAME).apply()
                clearAiReturn()
            } else {
                requireAdult()
            }
        }.isAllCaps = false
        dialog.show()
    }

    private fun showInformation(title: String, content: String) {
        AlertDialog.Builder(this)
            .setTitle(title)
            .setMessage(content)
            .setPositiveButton(tr("Schließen", "Close"), null)
            .show()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (::review.isInitialized) receiveImport(intent)
    }

    private fun receiveImport(intent: Intent) {
        val extra = when (intent.action) {
            Intent.ACTION_SEND -> Intent.EXTRA_TEXT
            Intent.ACTION_PROCESS_TEXT -> Intent.EXTRA_PROCESS_TEXT
            else -> return
        }
        if (intent.type != "text/plain" || aiStartedAt() == 0L ||
            !ageConfirmed() || busy || saved || review.visibility == View.VISIBLE) return
        val text = intent.getCharSequenceExtra(extra)?.toString().orEmpty()
        if (text.length <= 32_000 && NutritionImport.isAiResponse(text, numeric.keys)) importData(text)
    }

    private fun shareNutritionPrompt() {
        if (!requireAdult() || saved || review.visibility == View.VISIBLE) return
        AlertDialog.Builder(this)
            .setTitle(tr("Mit KI erfassen", "Record with AI"))
            .setItems(arrayOf(tr("Foto aufnehmen", "Take a photo"), tr("Foto aus Galerie wählen", "Choose a photo"),
                tr("Ohne Foto beschreiben", "Describe without a photo"))) { _, index ->
                when (index) {
                    0 -> openAiCamera()
                    1 -> try {
                        pickAiPhoto.launch("image/*")
                    } catch (_: ActivityNotFoundException) {
                        showStatus(tr("Keine Galerie verfügbar.", "No photo picker available."))
                    }
                    else -> confirmAiShare()
                }
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    private fun aiPhotoUri(file: java.io.File) =
        androidx.core.content.FileProvider.getUriForFile(this, "$packageName.ai-photo", file)

    private fun newAiPhoto(prefix: String): java.io.File {
        check(aiPhotos.isDirectory || aiPhotos.mkdirs())
        val cutoff = System.currentTimeMillis() - 3_600_000L
        aiPhotos.listFiles()?.filter { it.isFile && it.lastModified() < cutoff }?.forEach { it.delete() }
        return java.io.File.createTempFile(prefix, ".jpg", aiPhotos)
    }

    private fun openAiCamera() {
        try {
            val file = newAiPhoto("capture-")
            cameraFile = file
            takeAiPhoto.launch(aiPhotoUri(file))
        } catch (_: Exception) {
            cameraFile?.delete()
            cameraFile = null
            showStatus(tr("Die Kamera konnte nicht geöffnet werden.", "Could not open the camera."))
        }
    }

    private fun prepareAiPhoto(uri: android.net.Uri, capture: java.io.File? = null) {
        lifecycleScope.launch {
            try {
                val (file, preview) = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                    val decoded = android.graphics.ImageDecoder.decodeBitmap(
                        android.graphics.ImageDecoder.createSource(contentResolver, uri),
                    ) { decoder, info, _ ->
                        val size = info.size
                        val scale = minOf(1.0, 1440.0 / maxOf(size.width, size.height))
                        decoder.setTargetSize((size.width * scale).toInt().coerceAtLeast(1),
                            (size.height * scale).toInt().coerceAtLeast(1))
                        decoder.allocator = android.graphics.ImageDecoder.ALLOCATOR_SOFTWARE
                    }
                    val temp = newAiPhoto("share-")
                    try {
                        temp.outputStream().use { check(decoded.compress(android.graphics.Bitmap.CompressFormat.JPEG, 86, it)) }
                        temp to decoded
                    } catch (e: Exception) {
                        temp.delete()
                        decoded.recycle()
                        throw e
                    }
                }
                confirmAiShare(file, preview)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                showStatus(tr("Das Foto konnte nicht vorbereitet werden.", "Could not prepare the photo."))
            } finally {
                capture?.delete()
            }
        }
    }

    private fun confirmAiShare(photo: java.io.File? = null, preview: android.graphics.Bitmap? = null) {
        var handedOff = false
        val prompt = if (german) nutritionPrompt else nutritionPromptEnglish
        val copyInstructions = tr(
            "Kopiere die fertige Antwort über das Kopiersymbol der KI-App und kehre zu HealthBridge zurück. HealthBridge prüft dann die frisch kopierte Antwort und öffnet die Vorschau.",
            "Use the AI app's copy button on its completed response and return to HealthBridge. HealthBridge checks the newly copied response and opens the preview.",
        )
        val info = if (photo == null) tr(
            "Angaben und Bilder ergänzt du in der KI-App. Der Anbieter kann sie außerhalb deines Geräts verarbeiten.",
            "Add details in the AI app. Its provider may process them off your device.",
        ) else tr(
            "Du gibst dieses Foto und die Importanweisung an die ausgewählte KI-App weiter. Der Anbieter kann das Foto außerhalb deines Geräts verarbeiten.",
            "This photo and the import instructions will be shared with the AI app you choose. Its provider may process the photo off your device.",
        )
        val builder = AlertDialog.Builder(this)
            .setTitle(tr("Mahlzeit mit KI erfassen", "Record a meal with AI"))
            .setMessage("$info\n\n$copyInstructions")
            .setNegativeButton(tr("Abbrechen", "Cancel"), null)
            .setPositiveButton(tr("KI-App auswählen", "Choose AI app")) { _, _ ->
                val share = Intent(Intent.ACTION_SEND).apply {
                    type = if (photo == null) "text/plain" else "image/jpeg"
                    putExtra(Intent.EXTRA_TEXT, prompt)
                    if (photo != null) {
                        val uri = aiPhotoUri(photo)
                        putExtra(Intent.EXTRA_STREAM, uri)
                        clipData = android.content.ClipData.newUri(contentResolver, "HealthBridge", uri)
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                }
                try {
                    if (review.visibility != View.VISIBLE && !saved) {
                        if (aiStartedAt() != 0L) clearAiReturn()
                        aiSession.edit().putLong("started", System.currentTimeMillis())
                            .putLong("elapsed", android.os.SystemClock.elapsedRealtime())
                            .putString("sharedPhoto", photo?.name).apply()
                        scheduleAiExpiry()
                        openHome()
                    }
                    startActivity(Intent.createChooser(share, tr("KI-App auswählen", "Choose AI app")))
                    handedOff = true
                } catch (_: ActivityNotFoundException) {
                    clearAiReturn()
                    showStatus(tr("Keine App zum Teilen verfügbar.", "No app is available for sharing."))
                }
            }
        if (preview != null) builder.setView(ImageView(this).apply {
            setImageBitmap(preview)
            scaleType = ImageView.ScaleType.FIT_CENTER
            contentDescription = tr("Ausgewähltes Foto", "Selected photo")
            minimumHeight = (150 * resources.displayMetrics.density).toInt()
            maxHeight = (180 * resources.displayMetrics.density).toInt()
            adjustViewBounds = true
        })
        builder.create().apply {
            setOnDismissListener { if (!handedOff) photo?.delete() }
            show()
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus && ::review.isInitialized && aiStartedAt() != 0L) {
            window.decorView.post {
                if (hasWindowFocus() && !isFinishing && !isDestroyed) importAiClipboard(explicit = false)
            }
        }
    }

    private fun aiStartedAt(): Long {
        val started = aiSession.getLong("started", 0L)
        if (started == 0L) return 0L
        val elapsed = aiSession.getLong("elapsed", -1L)
        val age = android.os.SystemClock.elapsedRealtime() - elapsed
        val wallAge = System.currentTimeMillis() - started
        if (elapsed < 0L || age !in 0L until aiTimeoutMs || wallAge !in 0L until aiTimeoutMs ||
            getSystemService(android.app.KeyguardManager::class.java).isDeviceLocked) {
            clearAiReturn()
            return 0L
        }
        return started
    }

    private fun scheduleAiExpiry() {
        aiTimer.removeCallbacks(aiExpiry)
        if (aiStartedAt() != 0L) {
            val age = android.os.SystemClock.elapsedRealtime() - aiSession.getLong("elapsed", 0L)
            aiTimer.postDelayed(aiExpiry, (aiTimeoutMs - age).coerceAtLeast(0L))
        }
    }

    private fun clearAiReturn() {
        aiTimer.removeCallbacks(aiExpiry)
        aiSession.getString("sharedPhoto", null)
            ?.takeIf { it.matches(Regex("""share-[a-zA-Z0-9._-]+[.]jpg""")) }
            ?.let { name ->
                val file = java.io.File(aiPhotos, name)
                revokeUriPermission(aiPhotoUri(file), Intent.FLAG_GRANT_READ_URI_PERMISSION)
                file.delete()
            }
        aiSession.edit().clear().apply()
        if (::aiReturn.isInitialized) aiReturn.visibility = View.GONE
    }

    private fun importAiClipboard(explicit: Boolean) {
        val started = aiStartedAt()
        if (started == 0L || !ageConfirmed() || busy || saved || review.visibility == View.VISIBLE) return
        val clipboard = getSystemService(ClipboardManager::class.java)
        val copiedAt = clipboard.primaryClipDescription?.timestamp ?: 0L
        val text = if (copiedAt >= started) clipboard.primaryClip?.let { clip ->
            if (clip.itemCount == 1) clip.getItemAt(0).text?.toString() else null
        } else null
        if (text == null || text.length > 32_000 || !NutritionImport.isAiResponse(text, numeric.keys)) {
            if (explicit) showStatus(tr(
                "Keine passende KI-Antwort gefunden. Tippe in der KI-App auf das Kopiersymbol unter der fertigen Antwort und komm zurück.",
                "No matching AI response found. Use the copy button under the completed response in your AI app, then return.",
            ), reveal = true)
            return
        }
        openHome()
        importData(text)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString("aiCameraFile", cameraFile?.name)
        if (!::review.isInitialized) return
        outState.putBoolean("reviewingCombination", reviewingCombination)
        outState.putString("componentAmount", componentAmount)
        outState.putBundle("components", Bundle().apply {
            putInt("count", components.items.size)
            components.items.forEachIndexed { index, item ->
                putBundle(index.toString(), Bundle().apply {
                    putString("name", item.name)
                    putString("amount", item.amount)
                    item.values.forEach { (key, value) -> putString(key, value) }
                })
            }
        })
        outState.putString("foodQuery", foodSearchPreview.queryText)
        outState.putString("emptyManualTime", emptyManualTime)
        outState.putString("source", sourceKey)
        outState.putString("newMeal", newMealId)
        outState.putBoolean("saved", saved)
        originalImport?.let { baseline ->
            outState.putBundle("originalImport", Bundle().apply {
                baseline.forEach { (key, value) -> putString(key, value) }
            })
        }
        outState.putString("status", status.text.toString())
        outState.putInt("statusColor", statusColor)
        outState.putString("details", failureDetails)
        outState.putBoolean("review", review.visibility == View.VISIBLE)
        outState.putBoolean("searching", searching)
        outState.putInt("introPage", introduction?.takeIf { it.isShowing }?.page ?: -1)
        outState.putBoolean("duplicate", newMeal.visibility == View.VISIBLE)
        fields.forEach { (key, field) -> outState.putString("field-$key", field.text.toString()) }
        outState.putString("field-meal_type", mealType)
    }

    private lateinit var detailsButton: Button

    private fun button(parent: LinearLayout, label: String, action: () -> Unit) =
        Button(this).apply {
            text = label
            setOnClickListener { action() }
            parent.addView(this)
        }

    private fun field(key: String, label: String, number: Boolean = false) {
        val id = View.generateViewId()
        val fieldGroup = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            addView(TextView(context).apply { text = label; labelFor = id })
        }
        fields[key] = EditText(this).apply {
            this.id = id
            isSingleLine = true
            if (number) {
                inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
                hint = "0,00"
            }
            val scale = resources.displayMetrics.density
            val inset = (8 * scale).toInt()
            background = GradientDrawable().apply {
                cornerRadius = 6 * scale
                setStroke(scale.toInt().coerceAtLeast(1), petrol)
            }
            setPadding(inset, inset, inset, inset)
            fieldGroup.addView(this, LinearLayout.LayoutParams(-1, -2))
        }
        addFormField(fieldGroup)
    }

    private fun addFormField(input: View) {
        form.addView(input, GridLayout.LayoutParams(GridLayout.spec(GridLayout.UNDEFINED),
            GridLayout.spec(GridLayout.UNDEFINED, 1f)).apply {
            width = 0
            height = -2
            val margin = (4 * resources.displayMetrics.density).toInt()
            setMargins(margin, margin, margin, margin)
        })
    }

    private fun addMealTypeField() {
        val group = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val id = View.generateViewId()
        group.addView(TextView(this).apply {
            text = tr("Mahlzeittyp", "Meal type")
            labelFor = id
        })
        mealTypeButton = button(group, tr("Bitte wählen", "Select meal type")) {
            if (busy || saved) return@button
            AlertDialog.Builder(this).setTitle(tr("Mahlzeittyp", "Meal type"))
                .setSingleChoiceItems(mealTypeLabels(), mealTypeIndex(mealType)) { dialog, index ->
                    setMealType(mealTypeCodes[index])
                    dialog.dismiss()
                }.setNegativeButton(android.R.string.cancel, null).show()
        }.apply {
            this.id = id
            isAllCaps = false
        }
        addFormField(group)
    }

    private val mealTypeCodes = listOf("breakfast", "lunch", "dinner", "snack")
    private fun mealTypeLabels() = if (german) arrayOf("Frühstück", "Mittagessen", "Abendessen", "Snack")
        else arrayOf("Breakfast", "Lunch", "Dinner", "Snack")

    private fun mealTypeIndex(value: String): Int = when (value.trim().lowercase(Locale.ROOT)) {
        "frühstück" -> 0
        "mittagessen" -> 1
        "abendessen" -> 2
        else -> mealTypeCodes.indexOf(value.trim().lowercase(Locale.ROOT))
    }

    private fun setMealType(value: String) {
        val index = mealTypeIndex(value)
        mealType = if (index >= 0) value.trim() else ""
        mealTypeButton.text = mealTypeLabels().getOrNull(index) ?: tr("Bitte wählen", "Select meal type")
        mealTypeButton.isEnabled = !saved && !busy
        save.isEnabled = !saved && !busy && index >= 0
    }

    private fun reviewKeys() = fields.keys.toMutableList().apply { add(1, "meal_type") }

    private fun requestViewerPermissions(permissions: Set<String>) {
        viewerPermissionRequest.launch(permissions)
    }

    private fun draftValues() = reviewKeys().associateWith { key ->
        if (key == "meal_type") mealType else fields.getValue(key).text.toString().trim()
    }

    private fun resetDraft() {
        reviewingCombination = false
        componentAmount = null
        emptyManualTime = null
        saved = false
        done.visibility = View.GONE
        review.visibility = View.GONE
        sourceKey = null
        originalImport = null
        newMealId = null
        fields.values.forEach { it.text.clear() }
        setMealType("")
        setDuplicate(false)
    }

    override fun onDestroy() {
        unregisterReceiver(aiScreenOff)
        if (isFinishing) clearAiReturn() else aiTimer.removeCallbacks(aiExpiry)
        tone?.release()
        super.onDestroy()
    }

    private fun now(): String = LocalDateTime.now().withSecond(0).withNano(0).toString()

    private fun showStatus(message: String, color: Int = Color.BLACK, details: String? = null, reveal: Boolean = false) {
        val idle = review.visibility == View.GONE && !saved
        landing.visibility = if (idle && !searching) View.VISIBLE else View.GONE
        foodSearchPreview.visibility = if (idle && searching) View.VISIBLE else View.GONE
        searchBack.visibility = foodSearchPreview.visibility
        mealTray.visibility = if (idle && components.items.isNotEmpty()) View.VISIBLE else View.GONE
        aiReturn.visibility = if (idle && !searching && aiStartedAt() != 0L) View.VISIBLE else View.GONE
        mealTray.text = tr("Mahlzeit fortsetzen", "Continue meal") + " (${components.items.size})"
        addComponent.visibility = if (reviewingCombination || saved) View.GONE else View.VISIBLE
        status.text = message
        status.setTextColor(color)
        statusColor = color
        failureDetails = details
        detailsButton.visibility = if (details == null) View.GONE else View.VISIBLE
        if (reveal) {
            getSystemService(InputMethodManager::class.java).hideSoftInputFromWindow(root.windowToken, 0)
            scroll.post { scroll.smoothScrollTo(0, 0) }
        }
    }

    private fun setDuplicate(duplicate: Boolean) {
        newMeal.visibility = if (duplicate) View.VISIBLE else View.GONE
        save.isEnabled = !saved && !busy && mealTypeIndex(mealType) >= 0
    }

    private fun duplicate() {
        setDuplicate(true)
        showStatus(tr("Duplikat erkannt. Es wurde kein weiterer Datensatz angelegt.", "Duplicate detected. No additional record was created."), Color.rgb(118, 77, 0), reveal = true)
    }

    private fun importData(source: String) {
        resetDraft()
        try {
            val values = NutritionImport.parse(source, numeric.keys)
            fields.forEach { (key, field) -> field.setText(values[key].orEmpty()) }
            setMealType(values["meal_type"].orEmpty())
            val importKey = "source-" + hash(JSONArray(reviewKeys().map { key ->
                val value = values[key].orEmpty()
                if (key == "name" || key == "meal_type") value.lowercase(Locale.ROOT) else value
            }).toString())
            sourceKey = importKey
            if (values["datetime"].isNullOrBlank()) {
                val previous = journal.getString(importKey, null)?.substringAfter('|')?.substringBefore('|')
                fields.getValue("datetime").setText(
                    previous?.let { ZonedDateTime.parse(it).toLocalDateTime().toString() } ?: now()
                )
            }
            originalImport = draftValues()
            val pendingNew = journal.getString("new-for-$importKey", null)
            newMealId = pendingNew
            restorePendingReview(if (pendingNew != null) "new-$pendingNew" else importKey)
            review.visibility = View.VISIBLE
            clearAiReturn()
            when {
                pendingNew != null || journal.getString(importKey, null)?.startsWith("pending|") == true ->
                    showStatus("Ein Speicherversuch ist offen. Bitte die wiederhergestellten Werte prüfen und erneut speichern.")
                hasCompletedSource(journal.all, importKey) -> duplicate()
                else -> showStatus(tr("Importiert. Bitte Mahlzeit, Werte und Zeitpunkt prüfen.", "Imported. Review the meal, values and time."))
            }
        } catch (e: Exception) {
            val detail = if (e is SharedLinkImportException) tr(
                "Das ist ein Link. Kopiere oder teile stattdessen den Antworttext der KI-App.",
                "This is a link. Copy or share the AI app's response text instead.",
            ) else e.message ?: tr("Bitte den kopierten Text prüfen.", "Check the copied text.")
            showStatus(tr("Import fehlgeschlagen. ", "Import failed. ") + detail,
                Color.rgb(150, 25, 30), e.javaClass.simpleName)
        }
    }

    private fun persist() {
        if (!requireAdult()) return
        if (busy || saved || mealTypeIndex(mealType) < 0) return
        busy = true
        save.isEnabled = false
        menuButton.isEnabled = false
        newMeal.isEnabled = false
        fields.values.forEach { it.isEnabled = false }
        mealTypeButton.isEnabled = false
        showStatus(tr("Speichere in Health Connect …", "Saving to Health Connect …"), reveal = true)
        lifecycleScope.launch {
            try {
                writeLock.withLock { writeReviewedMeal() }
            } catch (e: CancellationException) {
                throw e
            } catch (e: IllegalArgumentException) {
                showStatus("Speichern fehlgeschlagen. " + e.message.orEmpty(), Color.rgb(150, 25, 30),
                    e.javaClass.simpleName, reveal = true)
            } catch (e: Exception) {
                showStatus(tr("Speichern fehlgeschlagen. Bitte erneut versuchen.", "Save failed. Try again."), Color.rgb(150, 25, 30),
                    e.javaClass.simpleName + ": " + e.message.orEmpty(), reveal = true)
            } finally {
                busy = false
                menuButton.isEnabled = true
                fields.values.forEach { it.isEnabled = true }
                mealTypeButton.isEnabled = !saved
                newMeal.isEnabled = true
                save.isEnabled = !saved && mealTypeIndex(mealType) >= 0
            }
        }
    }

    private suspend fun writeReviewedMeal() {
        val values = draftValues()
        val name = values.getValue("name")
        require(name.isNotBlank()) { "Bitte einen Namen für die Mahlzeit eingeben." }
        val rawTime = values.getValue("datetime")
        val local = runCatching { LocalDateTime.parse(rawTime) }.getOrNull()
        val reviewedStart = if (local != null) local.atZone(ZoneId.systemDefault())
            else runCatching { ZonedDateTime.parse(rawTime) }.getOrNull()
        require(reviewedStart != null) { "Bitte die Zeit im ISO-Format eingeben." }
        require(!reviewedStart.toInstant().isAfter(Instant.now())) { "Die Zeit liegt in der Zukunft." }
        val meal = when (values["meal_type"]?.lowercase(Locale.ROOT)) {
            "breakfast", "frühstück" -> MealType.MEAL_TYPE_BREAKFAST
            "lunch", "mittagessen" -> MealType.MEAL_TYPE_LUNCH
            "dinner", "abendessen" -> MealType.MEAL_TYPE_DINNER
            "snack" -> MealType.MEAL_TYPE_SNACK
            else -> throw IllegalArgumentException("Unbekannter Mahlzeitentyp.")
        }
        val numbers = numeric.mapValues { (key, label) ->
            reviewedNumber(values.getValue(key), label)
        }
        val hasFood = numbers.any { it.key != "water_ml" && it.value != null }
        val water = numbers["water_ml"]?.takeIf { it > 0 }
        require(hasFood || water != null) { "Keine Nährwerte oder Flüssigkeit vorhanden." }

        val legacyFingerprint = hash(name + "|" + reviewedStart.toInstant() + "|" + meal + "|" + numbers)
        val source = sourceKey
        val sourceCompleted = source?.let { hasCompletedSource(journal.all, it) } ?: false
        val key = reviewedJournalKey(newMealId, source, sourceCompleted, values, originalImport, legacyFingerprint)
        val previous = journal.getString(key, null)
        if ((key == source && sourceCompleted) || previous?.startsWith("done|") == true || (newMealId == null &&
            journal.getString("timed-$legacyFingerprint", null)?.startsWith("done|") == true)) {
            duplicate()
            return
        }
        val pendingValues = journal.getString("review-$key", null)?.let { JSONObject(it) }
        if (pendingValues != null && values.any { (field, value) -> pendingValues.getString(field) != value }) {
            restorePendingReview(key)
            showStatus("Der vorige Speicherversuch ist offen. Bitte die wiederhergestellten Werte prüfen und erneut speichern.",
                Color.rgb(118, 77, 0), reveal = true)
            return
        }
        val start = previous?.let { ZonedDateTime.parse(it.substringAfter('|').substringBefore('|')) } ?: reviewedStart
        val end = start.plusSeconds(1)
        val fingerprint = when {
            previous != null -> previous.substringAfterLast('|')
            newMealId != null -> hash(key)
            else -> legacyFingerprint
        }
        val records = mutableListOf<Record>()
        if (hasFood) records.add(NutritionRecord(
            startTime = start.toInstant(), startZoneOffset = start.offset,
            endTime = end.toInstant(), endZoneOffset = end.offset,
            metadata = Metadata.manualEntry(clientRecordId = "food-$fingerprint"),
            name = name, mealType = meal,
            energy = numbers["energy_kcal"]?.let { Energy.kilocalories(it) },
            protein = numbers["protein_g"]?.let { Mass.grams(it) },
            totalCarbohydrate = numbers["carbohydrates_g"]?.let { Mass.grams(it) },
            totalFat = numbers["fat_g"]?.let { Mass.grams(it) },
            sugar = numbers["sugar_g"]?.let { Mass.grams(it) },
            dietaryFiber = numbers["fiber_g"]?.let { Mass.grams(it) },
            caffeine = numbers["caffeine_mg"]?.let { Mass.milligrams(it) }
        ))
        if (water != null) records.add(HydrationRecord(
            startTime = start.toInstant(), startZoneOffset = start.offset,
            endTime = end.toInstant(), endZoneOffset = end.offset,
            metadata = Metadata.manualEntry(clientRecordId = "water-$fingerprint"),
            volume = Volume.liters(water / 1000)
        ))
        require(HealthConnectClient.getSdkStatus(this) == HealthConnectClient.SDK_AVAILABLE) {
            "Health Connect fehlt oder benötigt ein Update."
        }
        val client = HealthConnectClient.getOrCreate(this)
        val needed = buildSet {
            if (hasFood) add(HealthPermission.getWritePermission(NutritionRecord::class))
            if (water != null) add(HealthPermission.getWritePermission(HydrationRecord::class))
        }
        if (!client.permissionController.getGrantedPermissions().containsAll(needed)) {
            showStatus(tr("Bitte die Schreibberechtigung für Health Connect erteilen.", "Grant write access to Health Connect."), reveal = true)
            permissionRequest.launch(needed)
            return
        }

        val pending = "pending|$start|$fingerprint"
        val attempt = journal.edit().putString(key, pending).putString("review-$key", JSONObject(values).toString())
        val pendingNewKey = sourceKey?.let { "new-for-$it" }
        newMealId?.let { if (pendingNewKey != null) attempt.putString(pendingNewKey, it) }
        check(attempt.commit()) { "Das lokale Importprotokoll ist nicht verfügbar." }
        client.insertRecords(records)
        val recordTypes = (if (hasFood) JOURNAL_FOOD else 0) or (if (water != null) JOURNAL_WATER else 0)
        val completed = journalCompletion(start, fingerprint, recordTypes, source.takeIf { key == source || newMealId != null })
        val completion = journal.edit().putString(key, completed).remove("review-$key")
        if (newMealId == null) completion.putString("timed-$legacyFingerprint", completed)
        if (newMealId != null && pendingNewKey != null) completion.remove(pendingNewKey)
        check(completion.commit()) { "Der Importstatus konnte nicht gespeichert werden." }
        saved = true
        if (reviewingCombination) components.items.clear()
        review.visibility = View.GONE
        done.visibility = View.VISIBLE
        showStatus(tr("Gespeichert in Health Connect.", "Saved to Health Connect."), Color.rgb(17, 103, 58), reveal = true)
        runCatching {
            val generator = tone ?: ToneGenerator(AudioManager.STREAM_NOTIFICATION, 65).also { tone = it }
            generator.startTone(ToneGenerator.TONE_PROP_ACK, 160)
        }
    }

    private fun updateJournalAfterDeletion(deleted: List<OwnMealIdentity>) {
        val changes = journalChangesAfterDeletion(journal.all, deleted)
        if (changes.isEmpty()) return
        val edit = journal.edit()
        for ((key, value) in changes) {
            if (value == null) edit.remove(key) else edit.putString(key, value)
        }
        check(edit.commit()) { "Der Importstatus konnte nicht gespeichert werden." }
    }

    private fun restorePendingReview(key: String) {
        val saved = journal.getString("review-$key", null)?.let { JSONObject(it) } ?: return
        fields.forEach { (field, view) -> view.setText(saved.getString(field)) }
        setMealType(saved.getString("meal_type").orEmpty())
    }

    private fun hash(value: String): String = MessageDigest.getInstance("SHA-256")
        .digest(value.toByteArray()).joinToString("") { "%02x".format(it) }
}
