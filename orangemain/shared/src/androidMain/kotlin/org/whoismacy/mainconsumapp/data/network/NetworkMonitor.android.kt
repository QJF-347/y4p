package org.whoismacy.mainconsumapp.data.network

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import kotlinx.coroutines.flow.StateFlow

/**
 * Reads the system's validated-network state, so a Wi-Fi link with no uplink is
 * reported as offline rather than as a connection that cannot settle a payment.
 */
class AndroidNetworkMonitor(context: Context) : NetworkMonitor {
    private val appContext = context.applicationContext
    private val delegate = PollingNetworkMonitor { isConnected() }

    override val isOnline: StateFlow<Boolean> = delegate.isOnline

    override fun refresh() = delegate.refresh()

    private fun isConnected(): Boolean {
        val manager = appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return false
        val active = manager.activeNetwork ?: return false
        val capabilities = manager.getNetworkCapabilities(active) ?: return false
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
            capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    }
}
