package dev.anis

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.lifecycleScope
import androidx.wear.ambient.AmbientLifecycleObserver
import dev.anis.core.presentation.AmbientState
import dev.anis.core.presentation.LocalAmbient
import dev.anis.core.data.SystemLanguageRepository
import dev.anis.feature.tasbih.domain.TasbihRepository
import dev.anis.navigation.AnisApp
import dev.anis.navigation.AppLink
import kotlinx.coroutines.launch
import org.koin.android.ext.android.get

class MainActivity : ComponentActivity() {

    private val ambient = mutableStateOf(false)
    private val ambientState = AmbientState(ambient)

    // With Always On Display on, a palm over the screen dims Anis instead of turning it off.
    private val ambientObserver = AmbientLifecycleObserver(
        this,
        object : AmbientLifecycleObserver.AmbientLifecycleCallback {
            override fun onEnterAmbient(ambientDetails: AmbientLifecycleObserver.AmbientDetails) {
                ambient.value = true
            }

            override fun onExitAmbient() {
                ambient.value = false
            }

            override fun onUpdateAmbient() = Unit
        },
    )

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(SystemLanguageRepository.localized(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        lifecycle.addObserver(ambientObserver)
        // Arabic on first launch. Set here, not in the Application, so the system recreates this
        // activity in Arabic; an activity started during the change would keep the old language.
        get<SystemLanguageRepository>().applyDefaultIfUnset()
        // Opened from a reminder: only on a fresh start, not when the system recreates the activity.
        val link = if (savedInstanceState == null) AppLink.read(intent) else null
        if (link is AppLink.Target.OpenTasbih) {
            lifecycleScope.launch { get<TasbihRepository>().selectPhrase(link.phraseId) }
        }
        setContent {
            CompositionLocalProvider(LocalAmbient provides ambientState) {
                AnisApp(link)
            }
        }
    }
}
