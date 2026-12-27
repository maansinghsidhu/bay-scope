package com.northfield.bayscope.ui.screens

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.net.Uri
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.northfield.bayscope.BayScopeAction
import com.northfield.bayscope.BayScopeUiState
import com.northfield.bayscope.BuildConfig
import com.northfield.bayscope.R
import com.northfield.bayscope.data.ai.BayTriageResult
import com.northfield.bayscope.data.cloud.CloudSyncState
import com.northfield.bayscope.data.local.ThemeMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext



@Composable
fun BayTriageAndProScreen(
    state: BayScopeUiState,
    onAction: (BayScopeAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val activity = LocalActivity.current
    val scope = rememberCoroutineScope()

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview(),
    ) { bitmap ->
        if (bitmap != null) onAction(BayScopeAction.TriagePhotoSelected(bitmap))
    }
    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            cameraLauncher.launch(null)
        } else {
            onAction(BayScopeAction.TriagePhotoSelected(createSampleBayDiagnosticBitmap()))
            onAction(BayScopeAction.ShowBanner(context.getString(R.string.banner_camera_denied)))
        }
    }
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val bmp = decodeDownsampledBitmap(context, uri)
                if (bmp != null) {
                    onAction(BayScopeAction.TriagePhotoSelected(bmp))
                } else {
                    onAction(BayScopeAction.ShowBanner(context.getString(R.string.banner_image_decode_failed)))
                }
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        ProTierSummaryCard(state = state, onAction = onAction)
        AiTriageCard(
            state = state,
            onAction = onAction,
            onTakePhoto = { cameraPermissionLauncher.launch(android.Manifest.permission.CAMERA) },
            onPickGallery = { galleryLauncher.launch("image/*") },
        )
        CloudSyncCard(
            state = state,
            onSignIn = { activity?.let { onAction(BayScopeAction.SignInGoogle(it)) } },
            onSignOut = { onAction(BayScopeAction.SignOutGoogle) },
            onSyncCloud = { onAction(BayScopeAction.SyncGarageToCloud) },
        )
        SettingsCard(
            state = state,
            onAction = onAction,
            onOpenPrivacy = {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(BuildConfig.PRIVACY_POLICY_URL))
                runCatching { context.startActivity(intent) }.onFailure {
                    onAction(BayScopeAction.ShowBanner(context.getString(R.string.banner_no_browser_privacy)))
                }
            },
        )
        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun ProTierSummaryCard(
    state: BayScopeUiState,
    onAction: (BayScopeAction) -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = MaterialTheme.shapes.large,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(
                            if (state.entitlement.isPro) R.string.triage_pro_active else R.string.triage_free_tier,
                        ),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = state.entitlement.statusMessage,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Button(
                    onClick = { onAction(BayScopeAction.OpenPaywall) },
                    modifier = Modifier.testTag("upgrade_pro_btn"),
                ) {
                    val actionRes = if (state.entitlement.isPro) {
                        R.string.action_manage
                    } else {
                        R.string.action_upgrade
                    }
                    Text(stringResource(actionRes))
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.debug_pro_preview_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = stringResource(R.string.triage_debug_preview_desc),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(
                    checked = state.entitlement.isDebugPreview,
                    onCheckedChange = { onAction(BayScopeAction.SetDebugProPreview(it)) },
                    modifier = Modifier.testTag("pro_preview_switch"),
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AiTriageCard(
    state: BayScopeUiState,
    onAction: (BayScopeAction) -> Unit,
    onTakePhoto: () -> Unit,
    onPickGallery: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = MaterialTheme.shapes.large,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = stringResource(R.string.triage_ai_header),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.secondary,
            )
            OutlinedTextField(
                value = state.triageDtcInput,
                onValueChange = { onAction(BayScopeAction.TriageDtcChanged(it)) },
                label = { Text(stringResource(R.string.triage_dtc_label)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("triage_dtc_field"),
            )
            OutlinedTextField(
                value = state.triageObservation,
                onValueChange = { onAction(BayScopeAction.TriageObservationChanged(it)) },
                label = { Text(stringResource(R.string.triage_observation_label)) },
                maxLines = 3,
                modifier = Modifier.fillMaxWidth().testTag("triage_note_field"),
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                OutlinedButton(onClick = onTakePhoto, modifier = Modifier.testTag("triage_camera_btn")) {
                    Icon(Icons.Default.CameraAlt, contentDescription = null)
                    Spacer(modifier = Modifier.padding(horizontal = 3.dp))
                    Text(stringResource(R.string.action_camera))
                }
                OutlinedButton(onClick = onPickGallery, modifier = Modifier.testTag("triage_gallery_btn")) {
                    Icon(Icons.Default.PhotoLibrary, contentDescription = null)
                    Spacer(modifier = Modifier.padding(horizontal = 3.dp))
                    Text(stringResource(R.string.action_gallery))
                }
                OutlinedButton(
                    onClick = { onAction(BayScopeAction.TriagePhotoSelected(createSampleBayDiagnosticBitmap())) },
                    modifier = Modifier.testTag("triage_demo_photo_btn"),
                ) {
                    Text(stringResource(R.string.triage_sample_photo_btn))
                }
            }
            state.triagePhoto?.let { bmp ->
                Image(
                    bitmap = bmp.asImageBitmap(),
                    contentDescription = stringResource(R.string.triage_photo_cd),
                    modifier = Modifier.fillMaxWidth().height(130.dp),
                )
            }
            Button(
                onClick = { onAction(BayScopeAction.RunAiBayTriage) },
                enabled = !state.isTriageLoading,
                modifier = Modifier.fillMaxWidth().testTag("run_ai_triage_btn"),
            ) {
                if (state.isTriageLoading) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.padding(end = 8.dp),
                    )
                } else {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null)
                    Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                }
                val runLabelRes = if (state.entitlement.isPro) {
                    R.string.triage_run_btn
                } else {
                    R.string.triage_run_pro_btn
                }
                Text(stringResource(runLabelRes))
            }
            state.triageResult?.let { result -> AiTriageResultBox(result = result) }
        }
    }
}

@Composable
private fun AiTriageResultBox(result: BayTriageResult) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth().testTag("triage_result_card"),
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(
                    text = result.headline,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = result.source.badge,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary,
                )
            }
            Text(text = result.summary, style = MaterialTheme.typography.bodyMedium)
            if (result.warningNote.isNotBlank()) {
                Text(
                    text = result.warningNote,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            result.checks.forEach { check ->
                Text(
                    text = "${check.rank}. ${check.title} (${check.confidencePct}%): ${check.instruction}",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
    }
}

@Composable
private fun CloudSyncCard(
    state: BayScopeUiState,
    onSignIn: () -> Unit,
    onSignOut: () -> Unit,
    onSyncCloud: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = MaterialTheme.shapes.large,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = stringResource(R.string.sync_section_header),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            when (val sync = state.cloudSync) {
                is CloudSyncState.UnavailableUnprovisioned -> Text(
                    text = stringResource(R.string.sync_unprovisioned_notice),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                is CloudSyncState.SignedOut -> {
                    Text(
                        text = stringResource(R.string.sync_signed_out_prompt),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    OutlinedButton(onClick = onSignIn, modifier = Modifier.testTag("google_signin_btn")) {
                        Text(stringResource(R.string.sync_google_signin_btn))
                    }
                }
                is CloudSyncState.SignedIn -> {
                    Text(text = "${sync.email} • ${sync.lastMessage}", style = MaterialTheme.typography.bodyMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = onSyncCloud,
                            enabled = !sync.isSyncing,
                            modifier = Modifier.testTag("cloud_sync_btn"),
                        ) {
                            Icon(Icons.Default.CloudSync, contentDescription = null)
                            Spacer(modifier = Modifier.padding(horizontal = 3.dp))
                            Text(
                                stringResource(
                                    if (sync.isSyncing) R.string.sync_syncing_btn else R.string.sync_now_btn,
                                ),
                            )
                        }
                        OutlinedButton(onClick = onSignOut) { Text(stringResource(R.string.sync_sign_out_btn)) }
                    }
                }
                is CloudSyncState.Error -> {
                    Text(
                        text = sync.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error,
                    )
                    OutlinedButton(onClick = onSignIn) { Text(stringResource(R.string.sync_retry_signin_btn)) }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SettingsCard(
    state: BayScopeUiState,
    onAction: (BayScopeAction) -> Unit,
    onOpenPrivacy: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = MaterialTheme.shapes.large,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = stringResource(R.string.settings_header),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ThemeMode.entries.forEach { mode ->
                    FilterChip(
                        selected = state.preferences.themeMode == mode,
                        onClick = { onAction(BayScopeAction.SetThemeMode(mode)) },
                        label = { Text(mode.label) },
                        modifier = Modifier.testTag("theme_mode_${mode.name}"),
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.settings_dynamic_color),
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.weight(1f),
                )
                Switch(
                    checked = state.preferences.dynamicColor,
                    onCheckedChange = { onAction(BayScopeAction.SetDynamicColor(it)) },
                    modifier = Modifier.testTag("dynamic_color_switch"),
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.settings_coolant_fahrenheit),
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.weight(1f),
                )
                Switch(
                    checked = state.preferences.useFahrenheit,
                    onCheckedChange = { onAction(BayScopeAction.SetUseFahrenheit(it)) },
                    modifier = Modifier.testTag("temp_unit_switch"),
                )
            }
            OutlinedButton(onClick = onOpenPrivacy) { Text(stringResource(R.string.settings_privacy_policy)) }
        }
    }
}

private suspend fun decodeDownsampledBitmap(context: Context, uri: Uri): Bitmap? =
    withContext(Dispatchers.IO) {
        runCatching {
            val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, boundsOpts)
            }
            var sample = 1
            val maxDim = maxOf(boundsOpts.outWidth, boundsOpts.outHeight)
            while (maxDim / sample > 1024) {
                sample *= 2
            }
            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sample }
            context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, decodeOpts)
            }
        }.getOrNull()
    }

private fun createSampleBayDiagnosticBitmap(): Bitmap {
    val bmp = Bitmap.createBitmap(320, 200, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bmp)
    canvas.drawColor(Color.rgb(24, 28, 32))
    val p = Paint().apply {
        color = Color.rgb(224, 122, 22)
        textSize = 22f
        isAntiAlias = true
    }
    canvas.drawText("SPARK PLUG & BAY SPECIMEN", 18f, 44f, p)
    p.color = Color.rgb(76, 178, 212)
    canvas.drawCircle(160f, 118f, 42f, p)
    return bmp
}
