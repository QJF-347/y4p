package org.whoismacy.mainconsumapp

import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import kotlinx.coroutines.runBlocking
import org.whoismacy.mainconsumapp.data.local.DatabaseDriverFactory
import org.whoismacy.mainconsumapp.di.initKoin

fun main() {
    runBlocking { initKoin(DatabaseDriverFactory()) }

    application {
        Window(
            onCloseRequest = ::exitApplication,
            title = "Orange Main",
            icon = painterResource("icon.png")
        ) {
            App()
        }
    }
}
