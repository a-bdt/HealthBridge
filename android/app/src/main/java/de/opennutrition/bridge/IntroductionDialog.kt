// SPDX-FileCopyrightText: 2026 Andreas Behrendt (abdt)
// SPDX-License-Identifier: AGPL-3.0-or-later

package de.opennutrition.bridge

import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.widget.Button
import android.widget.CheckBox
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import kotlin.math.abs

internal class IntroductionDialog(
    context: Context,
    private val german: Boolean,
    initialPage: Int,
    private val skip: () -> Boolean,
    private val setSkip: (Boolean) -> Unit,
) : Dialog(context) {
    var page = initialPage.coerceIn(0, 3)
        private set
    private var downX = 0f
    private var downY = 0f
    private var singleTouch = false
    private lateinit var body: LinearLayout
    private lateinit var scroll: ScrollView
    private val petrol = Color.rgb(23, 107, 112)

    private fun tr(de: String, en: String) = if (german) de else en
    private fun dp(value: Int) = (value * context.resources.displayMetrics.density + .5f).toInt()

    override fun onCreate(savedInstanceState: android.os.Bundle?) {
        super.onCreate(savedInstanceState)
        requestWindowFeature(android.view.Window.FEATURE_NO_TITLE)
        val outer = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL; setBackgroundColor(Color.rgb(245, 248, 246)) }
        val header = LinearLayout(context).apply {
            gravity = Gravity.CENTER_VERTICAL
            setBackgroundColor(petrol)
            setPadding(dp(20), dp(10), dp(20), dp(10))
            addView(ImageView(context).apply {
                setImageResource(R.drawable.ic_header_bridge)
                translationY = dp(5).toFloat()
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            }, LinearLayout.LayoutParams(dp(53), dp(51)).apply { marginEnd = dp(12) })
            addView(LinearLayout(context).apply {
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
            })
        }
        outer.addView(header)
        body = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(10), dp(20), dp(20))
        }
        scroll = ScrollView(context).apply { addView(body) }
        outer.addView(scroll)
        setContentView(outer)
        window?.setLayout(minOf(dp(470), context.resources.displayMetrics.widthPixels - dp(28)), -2)
        window?.setBackgroundDrawable(android.graphics.drawable.ColorDrawable(Color.TRANSPARENT))
        setCanceledOnTouchOutside(false)
        render()
    }

    private fun render() {
        body.removeAllViews()
        addText(tr("Seite ${page + 1} von 4", "Page ${page + 1} of 4"), 13f)
        when (page) {
            0 -> {
                title(tr("Ernährung, Bewegung und Schlaf auf einen Blick", "Nutrition, activity and sleep at a glance"))
                addText(tr(
                    "Mit HealthBridge erfasst du Mahlzeiten und Getränke. In deiner Gesundheits-App kannst du sie zusammen mit deiner Bewegung und deinem Schlaf sehen.",
                    "Use HealthBridge to log meals and drinks. In your health app, you can view them together with your activity and sleep.",
                ))
                addText(tr(
                    "HealthBridge\n↓\nHealth Connect\n↓\nDeine Gesundheits-App, zum Beispiel OpenVitals",
                    "HealthBridge\n↓\nHealth Connect\n↓\nYour health app, for example OpenVitals",
                )).apply { gravity = Gravity.CENTER; background = panel(); setPadding(dp(12), dp(10), dp(12), dp(10)) }
                addText(tr(
                    "Welche Einträge du siehst, hängt davon ab, welche Daten deine Gesundheits-App aus Health Connect lesen kann und welche Berechtigungen du ihr gibst.",
                    "What you see depends on which Health Connect data your health app supports and which permissions you give it.",
                ))
            }
            1 -> {
                body.addView(ImageView(context).apply {
                    setImageResource(R.drawable.onboarding_meal)
                    scaleType = ImageView.ScaleType.FIT_CENTER
                    contentDescription = tr("Kolorierte Zeichnung eines gedeckten Tellers mit Wasserglas", "Coloured illustration of a plated meal with a glass of water")
                    background = panel()
                }, LinearLayout.LayoutParams(-1, dp(170)).apply { topMargin = dp(10) })
                title(tr("Mahlzeiten für Health Connect erfassen", "Log meals for Health Connect"))
                addText(tr(
                    "HealthBridge hilft dir, Mahlzeiten und Nährwerte festzuhalten. Du entscheidest, wie du sie erfasst.",
                    "HealthBridge helps you record meals and nutrition. You choose how to log them.",
                ))
            }
            2 -> {
                title(tr("Drei Wege zu deiner Mahlzeit", "Three ways to log your meal"))
                listOf(tr("Mit KI erfassen", "Record with AI"), tr("Manuell erfassen", "Enter manually"),
                    tr("Produkt suchen oder scannen", "Search or scan a product")).forEach { label ->
                    addText(label).apply { background = panel(); setPadding(dp(12), dp(8), dp(12), dp(8)) }
                }
                addText(tr("Du kannst Lebensmittel aus mehreren Wegen in einer Mahlzeit zusammenfassen.",
                    "You can combine foods entered in different ways into one meal."))
            }
            3 -> {
                body.addView(ImageView(context).apply {
                    setImageResource(R.drawable.ic_intro_clipboard_check)
                    scaleType = ImageView.ScaleType.FIT_CENTER
                    background = panel()
                    importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
                    setPadding(dp(6), dp(6), dp(6), dp(6))
                }, LinearLayout.LayoutParams(-1, dp(130)).apply { topMargin = dp(10) })
                title(tr("Prüfen und speichern", "Review and save"))
                addText(tr(
                    "Prüfe Mengen und Nährwerte und wähle den Mahlzeittyp. Erst wenn du „Speichern“ antippst, wird der Eintrag in Health Connect geschrieben.",
                    "Review amounts and nutrition and select a meal type. The entry is written to Health Connect when you tap Save.",
                ))
                body.addView(CheckBox(context).apply {
                    text = tr("Einführung künftig nicht mehr anzeigen", "Do not show the introduction again")
                    isChecked = skip()
                    setOnCheckedChangeListener { _, checked -> setSkip(checked) }
                })
                addText(tr("Du kannst diese Auswahl über die Einstellungen jederzeit anpassen.",
                    "You can change this choice anytime in Settings."), 13f)
            }
        }
        val controls = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL }
        body.addView(controls, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(8) })
        navigation(controls, if (page == 3) tr("Zur Startseite", "Go to home") else tr("Weiter", "Next")) {
            if (page == 3) dismiss() else change(1)
        }
        if (page > 0) navigation(controls, tr("Zurück", "Back")) { change(-1) }
        if (page < 3) navigation(controls, tr("Überspringen", "Skip")) { dismiss() }
        scroll.scrollTo(0, 0)
    }

    private fun panel() = GradientDrawable().apply {
        setColor(Color.rgb(225, 240, 235))
        cornerRadius = dp(12).toFloat()
    }

    private fun title(value: String) {
        addText(value, 24f).apply { setTypeface(typeface, Typeface.BOLD); setAccessibilityHeading(true) }
    }

    private fun addText(value: String, size: Float = 16f) = TextView(context).apply {
        text = value
        textSize = size
        setTextColor(Color.rgb(26, 54, 51))
        body.addView(this, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(7) })
    }

    private fun navigation(parent: LinearLayout, label: String, action: () -> Unit) {
        parent.addView(Button(context).apply { text = label; isAllCaps = false; setOnClickListener { action() } })
    }

    private fun change(direction: Int) {
        val next = page + direction
        if (next in 0..3) { page = next; render() }
    }

    override fun dispatchTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> { downX = event.x; downY = event.y; singleTouch = true }
            MotionEvent.ACTION_POINTER_DOWN, MotionEvent.ACTION_CANCEL -> singleTouch = false
            MotionEvent.ACTION_UP -> {
                val dx = event.x - downX
                if (singleTouch && abs(dx) >= dp(48) && abs(dx) > abs(event.y - downY) * 1.4f) {
                    val cancellation = MotionEvent.obtain(event)
                    cancellation.action = MotionEvent.ACTION_CANCEL
                    super.dispatchTouchEvent(cancellation)
                    cancellation.recycle()
                    change(if (dx < 0) 1 else -1)
                    return true
                }
            }
        }
        return super.dispatchTouchEvent(event)
    }
}
