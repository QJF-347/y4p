package com.sixteenhalves.orangeadmin.domain

/**
 * Which source the color scheme is derived from.
 *
 * [DYNAMIC] uses the platform wallpaper colors (Android 12+); [DEFAULT] uses the
 * Orange brand palette shared with orangemain.
 */
enum class ColorSchemePreference {
    DEFAULT,
    DYNAMIC,
    ;

    companion object {
        fun fromString(value: String): ColorSchemePreference =
            entries.find { it.name == value } ?: DEFAULT
    }
}
