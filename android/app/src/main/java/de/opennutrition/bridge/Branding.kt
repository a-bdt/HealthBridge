package de.opennutrition.bridge

import android.graphics.Color
import android.text.SpannableString
import android.text.Spanned
import android.text.style.ForegroundColorSpan

internal fun healthBridgeWordmark() = SpannableString("HealthBridge").apply {
    setSpan(ForegroundColorSpan(Color.rgb(177, 244, 124)), "Health".length, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
}
