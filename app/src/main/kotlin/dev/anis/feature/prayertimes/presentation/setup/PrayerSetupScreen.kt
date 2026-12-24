package dev.anis.feature.prayertimes.presentation.setup

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.wear.compose.foundation.lazy.TransformingLazyColumn
import androidx.wear.compose.foundation.lazy.rememberTransformingLazyColumnState
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.Text
import dev.anis.R
import dev.anis.core.presentation.AnisCard
import dev.anis.core.presentation.ornament.OrnateHeader
import dev.anis.core.presentation.theme.AnisColors
import dev.anis.feature.prayertimes.domain.PrayerSettings
import dev.anis.feature.prayertimes.presentation.nameRes
import org.koin.androidx.compose.koinViewModel

@Composable
fun PrayerSetupRoot(
    onPickCity: () -> Unit,
    onPickMethod: () -> Unit,
    viewModel: PrayerSetupViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val askPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        viewModel.onAction(if (granted) PrayerSetupAction.OnUseLocation else PrayerSetupAction.OnLocationDenied)
    }
    PrayerSetupScreen(
        state = state,
        onUseLocation = {
            val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) ==
                PackageManager.PERMISSION_GRANTED
            if (granted) {
                viewModel.onAction(PrayerSetupAction.OnUseLocation)
            } else {
                askPermission.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
            }
        },
        onAction = viewModel::onAction,
        onPickCity = onPickCity,
        onPickMethod = onPickMethod,
    )
}

@Composable
fun PrayerSetupScreen(
    state: PrayerSetupState,
    onUseLocation: () -> Unit,
    onAction: (PrayerSetupAction) -> Unit,
    onPickCity: () -> Unit,
    onPickMethod: () -> Unit,
) {
    val listState = rememberTransformingLazyColumnState()
    val hanafi = state.settings.hanafiAsr

    ScreenScaffold(scrollState = listState) { contentPadding ->
        TransformingLazyColumn(state = listState, contentPadding = contentPadding) {
            item { OrnateHeader(stringResource(R.string.prayer_setup)) }
            item {
                SettingCard(
                    label = stringResource(R.string.prayer_city),
                    value = state.cityName ?: stringResource(R.string.prayer_from_list),
                    onClick = onPickCity,
                )
            }
            item {
                AnisCard(
                    onClick = onUseLocation,
                    frame = AnisColors.GoldFrameSoft,
                    label = {
                        val locating = state.location == LocationStatus.LOCATING
                        Text(stringResource(if (locating) R.string.prayer_locating else R.string.prayer_use_location))
                    },
                )
            }
            state.location.messageRes()?.let { message ->
                item {
                    Text(
                        text = stringResource(message),
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.bodySmall,
                        color = AnisColors.Coral,
                        textAlign = TextAlign.Center,
                    )
                }
            }
            item {
                SettingCard(
                    label = stringResource(R.string.prayer_method),
                    value = state.settings.methodName(),
                    onClick = onPickMethod,
                )
            }
            item {
                SettingCard(
                    label = stringResource(R.string.prayer_asr_school),
                    value = stringResource(if (hanafi) R.string.prayer_asr_hanafi else R.string.prayer_asr_standard),
                    onClick = { onAction(PrayerSetupAction.OnHanafiAsrChange(!hanafi)) },
                )
            }
        }
    }
}

/** "Automatic · Muslim World League", or the chosen method's name. */
@Composable
fun PrayerSettings.methodName(): String {
    val name = stringResource(method.nameRes)
    return if (chosenMethod == null) stringResource(R.string.prayer_method_automatic, name) else name
}

@Composable
private fun SettingCard(label: String, value: String, onClick: () -> Unit) {
    AnisCard(
        onClick = onClick,
        label = { Text(label, style = MaterialTheme.typography.labelSmall, color = AnisColors.Parchment) },
        secondaryLabel = {
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge,
                color = AnisColors.Gold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        },
    )
}

@StringRes
private fun LocationStatus.messageRes(): Int? = when (this) {
    LocationStatus.IDLE, LocationStatus.LOCATING -> null
    LocationStatus.DENIED -> R.string.prayer_location_denied
    LocationStatus.TURNED_OFF -> R.string.prayer_location_off
    LocationStatus.NOT_FOUND -> R.string.prayer_location_not_found
}
