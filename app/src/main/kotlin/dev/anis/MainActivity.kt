package dev.anis

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import dev.anis.core.data.SystemLanguageRepository
import dev.anis.navigation.AnisApp
import org.koin.android.ext.android.get

class MainActivity : ComponentActivity() {

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(SystemLanguageRepository.localized(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Arabic on first launch. Set here, not in the Application, so the system recreates this
        // activity in Arabic; an activity started during the change would keep the old language.
        get<SystemLanguageRepository>().applyDefaultIfUnset()
        setContent {
            AnisApp()
        }
    }
}
