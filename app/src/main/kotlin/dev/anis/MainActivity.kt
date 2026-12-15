package dev.anis

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import dev.anis.ui.AnisApp

class MainActivity : ComponentActivity() {

    private val viewModel: AdhkarViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AnisApp(viewModel)
        }
    }
}
