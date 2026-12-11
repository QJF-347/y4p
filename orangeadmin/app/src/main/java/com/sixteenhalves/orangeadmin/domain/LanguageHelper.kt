package com.sixteenhalves.orangeadmin.domain

import android.app.LocaleConfig
import android.content.Context
import android.os.Build
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import com.sixteenhalves.orangeadmin.R
import org.xmlpull.v1.XmlPullParser
import java.util.Locale

fun getSupportedLocales(context: Context): List<Locale> {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
        val localeList = LocaleConfig(context).supportedLocales
        if (localeList != null) {
            return (0 until localeList.size()).map { localeList.get(it) }
        }
    }

    val locales = mutableListOf<Locale>()
    val parser = context.resources.getXml(R.xml.locales_config)
    var eventType = parser.eventType
    while (eventType != XmlPullParser.END_DOCUMENT) {
        if (eventType == XmlPullParser.START_TAG && parser.name == "locale") {
            val tag = parser.getAttributeValue("http://schemas.android.com/apk/res/android", "name")
            if (!tag.isNullOrEmpty()) {
                locales.add(Locale.forLanguageTag(tag))
            }
        }
        eventType = parser.next()
    }
    return locales
}

fun getCurrentLanguageTag(): String {
    val appLocales = AppCompatDelegate.getApplicationLocales()

    val currentLocale: Locale =
        if (!appLocales.isEmpty) {
            appLocales[0] ?: Locale.getDefault()
        } else {
            Locale.getDefault()
        }
    return currentLocale.toLanguageTag()
}

fun setAppLanguage(languageTag: String) {
    val appLocale = LocaleListCompat.forLanguageTags(languageTag)
    AppCompatDelegate.setApplicationLocales(appLocale)
}
