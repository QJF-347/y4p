package org.whoismacy.mainconsumapp.ui.theme

enum class ThemeMode {
    LIGHT,
    DARK;

    companion object {
        fun fromString(value: String?): ThemeMode = when (value?.uppercase()) {
            "DARK" -> DARK
            else -> LIGHT
        }
    }
}
