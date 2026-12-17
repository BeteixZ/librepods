package me.kavishdevar.librepods.data

import android.content.SharedPreferences
import me.kavishdevar.librepods.BuildConfig
import me.kavishdevar.librepods.R

internal enum class MaxAppearance(val label: Int) {
    AUTO(R.string.max_color_auto),
    BLUE(R.string.max_color_blue),
    MIDNIGHT(R.string.max_color_midnight);

    fun resolve(detected: String?): String? = when (this) {
        AUTO -> detected?.takeUnless { it.startsWith("Unknown") }
        BLUE -> "Blue"
        MIDNIGHT -> "Midnight"
    }

    companion object {
        const val CHOICE = "max_color_choice_"
        const val DETECTED = "max_color_detected_"

        fun choice(prefs: SharedPreferences, model: AirPodsBase): MaxAppearance {
            if (model !is AirPodsMax2) return AUTO
            val saved = prefs.getString(key(prefs, CHOICE, model), null)
            return entries.find { it.name == saved } ?: if (BuildConfig.DEFAULT_BLUE_MAX2) BLUE else AUTO
        }

        fun key(prefs: SharedPreferences, prefix: String, model: AirPodsBase): String =
            prefix + model.name + "_" + prefs.getString("mac_address", "")
    }
}
