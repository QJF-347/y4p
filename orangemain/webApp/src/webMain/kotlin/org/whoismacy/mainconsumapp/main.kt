package org.whoismacy.mainconsumapp

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.ComposeViewport
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.whoismacy.mainconsumapp.data.local.DatabaseDriverFactory
import org.whoismacy.mainconsumapp.di.initKoin

@OptIn(ExperimentalComposeUiApi::class)
fun main() {
    // The browser database runs in a worker, so the schema setup — and with it
    // Koin — can only start once the wasm module has loaded.
    CoroutineScope(Dispatchers.Default).launch {
        initKoin(DatabaseDriverFactory())
        ComposeViewport {
            App()
        }
    }
}
