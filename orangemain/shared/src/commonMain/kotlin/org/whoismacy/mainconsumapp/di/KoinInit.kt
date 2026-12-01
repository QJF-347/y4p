package org.whoismacy.mainconsumapp.di

import org.koin.core.context.startKoin
import org.koin.core.module.Module
import org.koin.dsl.KoinAppDeclaration
import org.koin.dsl.module
import org.whoismacy.mainconsumapp.data.local.DatabaseDriverFactory
import org.whoismacy.mainconsumapp.data.local.createDatabase

/**
 * Starts Koin once the database is ready. Database creation is suspending because
 * the browser driver runs SQLite in a worker and has to await the schema setup.
 */
suspend fun initKoin(
    driverFactory: DatabaseDriverFactory,
    appDeclaration: KoinAppDeclaration = {},
) {
    val database = createDatabase(driverFactory)
    startKoin {
        appDeclaration()
        modules(module { single { database } })
        modules(appModule + platformModule)
    }
}
