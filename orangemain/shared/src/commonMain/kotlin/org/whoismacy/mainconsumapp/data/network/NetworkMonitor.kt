package org.whoismacy.mainconsumapp.data.network

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Tracks whether the device currently has a usable internet connection. Checkout
 * uses it to keep M-PESA off the till when an STK push could not get out anyway.
 */
interface NetworkMonitor {
    val isOnline: StateFlow<Boolean>

    /** Re-checks the connection now instead of waiting for the next poll. */
    fun refresh()
}

/**
 * Monitor for platforms without a connectivity callback: re-checks [check] on an
 * interval, so a dropped link is noticed without sending a network request.
 * A failing check is treated as online so a platform quirk never blocks a sale.
 */
class PollingNetworkMonitor(
    private val pollIntervalMs: Long = DEFAULT_POLL_INTERVAL_MS,
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default),
    private val check: () -> Boolean,
) : NetworkMonitor {
    private val _isOnline = MutableStateFlow(checkSafely())
    override val isOnline: StateFlow<Boolean> = _isOnline.asStateFlow()

    init {
        scope.launch {
            while (isActive) {
                delay(pollIntervalMs)
                refresh()
            }
        }
    }

    override fun refresh() {
        _isOnline.value = checkSafely()
    }

    private fun checkSafely(): Boolean = runCatching(check).getOrDefault(true)

    private companion object {
        const val DEFAULT_POLL_INTERVAL_MS = 3_000L
    }
}
