package org.whoismacy.mainconsumapp.di

import org.koin.core.module.Module
import org.koin.dsl.module
import org.whoismacy.mainconsumapp.data.network.IosNetworkMonitor
import org.whoismacy.mainconsumapp.data.network.NetworkMonitor

// The database is created before Koin starts (see initKoin), so platform modules
// only hold bindings that need no async setup.
actual val platformModule: Module = module {
    single<NetworkMonitor> { IosNetworkMonitor() }
}
