package org.whoismacy.mainconsumapp.data.network

import kotlinx.browser.window
import kotlinx.coroutines.flow.StateFlow

/** The browser's navigator.onLine flag is the only hint a web build gets. */
class WebNetworkMonitor : NetworkMonitor {
    private val delegate = PollingNetworkMonitor { window.navigator.onLine }

    override val isOnline: StateFlow<Boolean> = delegate.isOnline

    override fun refresh() = delegate.refresh()
}
