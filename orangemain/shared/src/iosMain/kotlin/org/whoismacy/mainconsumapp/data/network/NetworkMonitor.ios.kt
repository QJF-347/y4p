package org.whoismacy.mainconsumapp.data.network

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import platform.Network.nw_path_get_status
import platform.Network.nw_path_monitor_create
import platform.Network.nw_path_monitor_set_queue
import platform.Network.nw_path_monitor_set_update_handler
import platform.Network.nw_path_monitor_start
import platform.Network.nw_path_status_satisfied
import platform.darwin.dispatch_queue_create

/** Reports the system path status, which already accounts for captive portals. */
@OptIn(ExperimentalForeignApi::class)
class IosNetworkMonitor : NetworkMonitor {
    private val _isOnline = MutableStateFlow(true)
    override val isOnline: StateFlow<Boolean> = _isOnline.asStateFlow()

    private val monitor = nw_path_monitor_create()

    init {
        // The monitor pushes changes, so there is nothing to poll.
        nw_path_monitor_set_update_handler(monitor) { path ->
            _isOnline.value = path != null && nw_path_get_status(path) == nw_path_status_satisfied
        }
        nw_path_monitor_set_queue(monitor, dispatch_queue_create(LABEL, null))
        nw_path_monitor_start(monitor)
    }

    override fun refresh() = Unit

    private companion object {
        const val LABEL = "org.whoismacy.mainconsumapp.network-monitor"
    }
}
