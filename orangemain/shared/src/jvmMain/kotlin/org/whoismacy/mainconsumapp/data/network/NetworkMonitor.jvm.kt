package org.whoismacy.mainconsumapp.data.network

import java.net.NetworkInterface
import kotlinx.coroutines.flow.StateFlow

/** Desktop exposes no connectivity callback, so the interface table is polled. */
class JvmNetworkMonitor : NetworkMonitor {
    private val delegate = PollingNetworkMonitor { hasActiveInterface() }

    override val isOnline: StateFlow<Boolean> = delegate.isOnline

    override fun refresh() = delegate.refresh()

    private fun hasActiveInterface(): Boolean =
        NetworkInterface.getNetworkInterfaces()
            ?.toList()
            .orEmpty()
            .any { it.isUp && !it.isLoopback && !it.isVirtual }
}
