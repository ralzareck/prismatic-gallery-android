package fr.ralzareck.prismaticgallery

import android.app.Application
import fr.ralzareck.prismaticgallery.data.local.AppDatabase
import fr.ralzareck.prismaticgallery.data.local.CatalogSeeder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class AppInitiator : Application() {
    override fun onCreate() {
        super.onCreate()
        val db = AppDatabase.get(this)
        CoroutineScope(Dispatchers.IO).launch {
            CatalogSeeder(this@AppInitiator, db).syncIfNeeded()
        }
    }
}