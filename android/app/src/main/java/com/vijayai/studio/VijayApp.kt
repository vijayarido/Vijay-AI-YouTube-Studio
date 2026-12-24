package com.vijayai.studio

import android.app.Application
import android.content.Context
import com.vijayai.studio.core.ai.AiRepository
import com.vijayai.studio.core.security.KeystoreVault
import com.vijayai.studio.core.settings.SettingsStore

/** Simple manual dependency container (see docs/ARCHITECTURE.md for the DI decision). */
class AppGraph(context: Context) {
    val settings: SettingsStore = SettingsStore(context)
    val vault: KeystoreVault = KeystoreVault()
    val aiRepository: AiRepository = AiRepository(settings, vault)
}

class VijayApp : Application() {
    lateinit var graph: AppGraph
        private set

    override fun onCreate() {
        super.onCreate()
        graph = AppGraph(applicationContext)
    }
}
