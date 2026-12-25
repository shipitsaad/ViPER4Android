package com.llsl.viper4android.ui.screens.main

import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LibraryMusic
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SpeakerGroup
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.llsl.viper4android.R
import com.llsl.viper4android.effect.EffectState
import com.llsl.viper4android.ui.components.UiDimens
import com.llsl.viper4android.ui.screens.debug.DebugLogDialog
import com.llsl.viper4android.ui.screens.device.DeviceDialog
import com.llsl.viper4android.ui.screens.preset.PresetDialog
import com.llsl.viper4android.ui.screens.settings.AppFilterDialog
import com.llsl.viper4android.ui.screens.settings.SettingsDialog
import com.llsl.viper4android.ui.screens.settings.UpdateDialog
import com.llsl.viper4android.ui.screens.status.DriverStatusDialog
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

private val GroupTopShape =
    RoundedCornerShape(
        topStart = UiDimens.GroupOuterCorner,
        topEnd = UiDimens.GroupOuterCorner,
        bottomStart = UiDimens.GroupInnerCorner,
        bottomEnd = UiDimens.GroupInnerCorner,
    )

private val GroupMiddleShape =
    RoundedCornerShape(UiDimens.GroupInnerCorner)

private val GroupBottomShape =
    RoundedCornerShape(
        topStart = UiDimens.GroupInnerCorner,
        topEnd = UiDimens.GroupInnerCorner,
        bottomStart = UiDimens.GroupOuterCorner,
        bottomEnd = UiDimens.GroupOuterCorner,
    )

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(viewModel: MainViewModel = hiltViewModel()) {
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) {
        viewModel.saveSettingsOnBackground()
    }

    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val presets by viewModel.presetList.collectAsStateWithLifecycle()
    val deviceSettings by viewModel.deviceSettingsList.collectAsStateWithLifecycle()
    val driverStatus by viewModel.driverStatus.collectAsStateWithLifecycle()
    val autoStart by viewModel.autoStartEnabled.collectAsStateWithLifecycle()
    val globalMode by viewModel.globalModeEnabled.collectAsStateWithLifecycle()
    val aidlMode by viewModel.aidlModeEnabled.collectAsStateWithLifecycle()
    val debugMode by viewModel.debugModeEnabled.collectAsStateWithLifecycle()
    val updateState by viewModel.updateState.collectAsStateWithLifecycle()
    val excludedApps by viewModel.excludedApps.collectAsStateWithLifecycle()
    val includedApps by viewModel.includedApps.collectAsStateWithLifecycle()
    val appFilterMode by viewModel.appFilterMode.collectAsStateWithLifecycle()

    var showPresetDialog by remember { mutableStateOf(false) }
    var showDriverStatusDialog by remember { mutableStateOf(false) }
    var showSettingsDialog by remember { mutableStateOf(false) }
    var showDebugLog by remember { mutableStateOf(false) }
    var showDeviceDialog by remember { mutableStateOf(false) }
    var showAppFilterDialog by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val appVersionName =
        remember {
            try {
                context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: ""
            } catch (_: Exception) {
                ""
            }
        }

    val clearAllProgressStr = stringResource(R.string.preset_clear_all_progress)
    val clearedStr = stringResource(R.string.preset_cleared)

    if (showAppFilterDialog) {
        AppFilterDialog(
            filterMode = appFilterMode,
            onFilterModeChange = viewModel::setAppFilterMode,
            excludedApps = excludedApps,
            includedApps = includedApps,
            onToggleExcluded = viewModel::setAppExcluded,
            onToggleIncluded = viewModel::setAppIncluded,
            loadInstalledApps = viewModel::loadInstalledApps,
            onDismiss = { showAppFilterDialog = false },
        )
    }

    if (showPresetDialog) {
        PresetDialog(
            presets = presets,
            onSave = viewModel::savePreset,
            onLoad = { id ->
                viewModel.loadPreset(id)
                showPresetDialog = false
            },
            onDelete = viewModel::deletePreset,
            onRename = viewModel::renamePreset,
            onUpdate = viewModel::updatePreset,
            onClearAll = {
                viewModel.clearAllPresets(
                    notificationTitle = clearAllProgressStr,
                    successStr = clearedStr,
                ) { count ->
                    Toast.makeText(context, "$clearedStr: $count", Toast.LENGTH_SHORT).show()
                }
            },
            onDismiss = { showPresetDialog = false },
        )
    }

    if (showDriverStatusDialog) {
        LaunchedEffect(Unit) {
            while (true) {
                viewModel.queryDriverStatus()
                delay(500.milliseconds)
            }
        }
        DriverStatusDialog(
            driverStatus = driverStatus,
            onDismiss = { showDriverStatusDialog = false },
        )
    }

    if (showDebugLog) {
        DebugLogDialog(
            onDisableDebug = {
                viewModel.disableDebugMode()
                showDebugLog = false
            },
            onDismiss = { showDebugLog = false },
        )
    }

    if (showDeviceDialog) {
        DeviceDialog(
            devices = deviceSettings,
            activeDeviceId = state.activeDeviceId,
            onRename = viewModel::renameDevice,
            onLoad = viewModel::loadDevicePreset,
            onUpdate = viewModel::saveDevicePreset,
            onDelete = viewModel::deleteDeviceSettings,
            onDismiss = { showDeviceDialog = false },
        )
    }

    val importSuccessStr = stringResource(R.string.import_success)
    val importFailedStr = stringResource(R.string.import_failed)
    val importPresetStr = stringResource(R.string.settings_import_preset)
    val importPresetLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.OpenMultipleDocuments(),
        ) { uris ->
            if (uris.isNotEmpty()) {
                viewModel.importPresetFiles(uris, notificationTitle = importPresetStr, successStr = importSuccessStr) { success ->
                    val msg = if (success) importSuccessStr else importFailedStr
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                }
            }
        }

    val importKernelStr = stringResource(R.string.settings_import_kernel)
    val importKernelLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.OpenMultipleDocuments(),
        ) { uris ->
            if (uris.isNotEmpty()) {
                viewModel.importKernels(uris, notificationTitle = importKernelStr, successStr = importSuccessStr) { success ->
                    val msg = if (success) importSuccessStr else importFailedStr
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                }
            }
        }

    val importVdcStr = stringResource(R.string.settings_import_vdc)
    val importVdcLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.OpenMultipleDocuments(),
        ) { uris ->
            if (uris.isNotEmpty()) {
                viewModel.importVdcs(uris, notificationTitle = importVdcStr, successStr = importSuccessStr) { success ->
                    val msg = if (success) importSuccessStr else importFailedStr
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                }
            }
        }

    if (showSettingsDialog) {
        LaunchedEffect(Unit) { viewModel.queryDriverStatus() }
        SettingsDialog(
            autoStartEnabled = autoStart,
            globalModeEnabled = globalMode,
            appFilterMode = appFilterMode,
            excludedAppsCount = excludedApps.size,
            includedAppsCount = includedApps.size,
            aidlModeActive = aidlMode,
            debugModeEnabled = debugMode,
            onGlobalModeChanged = viewModel::toggleGlobalMode,
            onOpenAppFilter = { showAppFilterDialog = true },
            driverStatus = driverStatus,
            appVersionName = appVersionName,
            onAutoStartChanged = viewModel::toggleAutoStart,
            onImportPreset = { importPresetLauncher.launch(arrayOf("application/json")) },
            onImportKernel = {
                importKernelLauncher.launch(
                    arrayOf(
                        "audio/*",
                        "application/octet-stream",
                        "*/*",
                    ),
                )
            },
            onDebugUnlocked = viewModel::enableDebugMode,
            onImportVdc = { importVdcLauncher.launch(arrayOf("*/*")) },
            onCheckUpdate = { viewModel.checkForUpdate() },
            onDismiss = { showSettingsDialog = false },
        )
    }

    val updateCheckingStr = stringResource(R.string.update_checking)
    val updateNoApkStr = stringResource(R.string.update_no_apk_asset)
    val updateCheckFailedFmt = stringResource(R.string.update_check_failed)
    LaunchedEffect(updateState.checking) {
        if (updateState.checking) {
            Toast.makeText(context, updateCheckingStr, Toast.LENGTH_SHORT).show()
        }
    }
    LaunchedEffect(updateState.error) {
        val err = updateState.error
        if (err != null) {
            Toast.makeText(context, updateCheckFailedFmt.format(err), Toast.LENGTH_LONG).show()
            viewModel.dismissUpdate()
        }
    }
    updateState.release?.let { release ->
        UpdateDialog(
            release = release,
            currentVersion = appVersionName,
            upToDate = updateState.upToDate,
            downloading = updateState.downloading,
            downloadProgress = updateState.downloadProgress,
            onDownloadInstall = {
                viewModel.downloadAndInstall(release) {
                    Toast.makeText(context, updateNoApkStr, Toast.LENGTH_SHORT).show()
                }
            },
            onViewOnGithub = {
                context.startActivity(Intent(Intent.ACTION_VIEW, release.htmlUrl.toUri()))
            },
            onDismiss = { viewModel.dismissUpdate() },
        )
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Medium,
                    )
                },
                colors =
                    TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background,
                        titleContentColor = MaterialTheme.colorScheme.onBackground,
                        actionIconContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    ),
                actions = {
                    if (debugMode) {
                        IconButton(onClick = { showDebugLog = true }) {
                            Icon(
                                Icons.Default.BugReport,
                                contentDescription = stringResource(R.string.debug_log_title),
                            )
                        }
                    }
                    IconButton(onClick = { showDeviceDialog = true }) {
                        Icon(
                            Icons.Outlined.SpeakerGroup,
                            contentDescription = stringResource(R.string.menu_devices),
                        )
                    }
                    IconButton(onClick = { showDriverStatusDialog = true }) {
                        Icon(
                            Icons.Outlined.Info,
                            contentDescription = stringResource(R.string.menu_driver_status),
                        )
                    }
                    IconButton(onClick = { showPresetDialog = true }) {
                        Icon(
                            Icons.Outlined.LibraryMusic,
                            contentDescription = stringResource(R.string.menu_presets),
                        )
                    }
                    IconButton(onClick = { showSettingsDialog = true }) {
                        Icon(
                            Icons.Outlined.Settings,
                            contentDescription = stringResource(R.string.menu_settings),
                        )
                    }
                },
            )
        },
    ) { paddingValues ->
        EffectList(
            state = state,
            viewModel = viewModel,
            onOpenDevices = { showDeviceDialog = true },
            modifier = Modifier.padding(paddingValues),
        )
    }
}

@Composable
private fun MasterToggleCard(
    enabled: Boolean,
    deviceName: String,
    onToggle: (Boolean) -> Unit,
    onDeviceClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color =
            if (enabled) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surfaceContainerHigh
            },
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(horizontal = UiDimens.Standard),
    ) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .clickable { onToggle(!enabled) }
                    .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (enabled) "Enabled" else "Disabled",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium,
                    color =
                        if (enabled) {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                )
                if (deviceName.isNotEmpty()) {
                    Text(
                        text = deviceName,
                        style = MaterialTheme.typography.bodySmall,
                        color =
                            if (enabled) {
                                MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.78f)
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.clickable(onClick = onDeviceClick),
                    )
                }
            }
            Switch(
                checked = enabled,
                onCheckedChange = onToggle,
            )
        }
    }
}

@Composable
private fun EffectList(
    state: EffectState,
    viewModel: MainViewModel,
    onOpenDevices: () -> Unit,
    modifier: Modifier = Modifier,
) {
    CompositionLocalProvider(LocalMasterEnabled provides state.masterEnable) {
        LazyColumn(
            modifier = modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 4.dp, bottom = UiDimens.FabListPadding),
        ) {
            item(key = "master_toggle") {
                MasterToggleCard(
                    enabled = state.masterEnable,
                    deviceName = state.activeDeviceName,
                    onToggle = viewModel::setMasterEnabled,
                    onDeviceClick = onOpenDevices,
                )
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }

            item(key = "master_limiter") {
                CompositionLocalProvider(LocalEffectCardShape provides GroupTopShape) {
                    MasterLimiterRows(state, viewModel)
                }
            }
            item(key = "playback_gain") {
                CompositionLocalProvider(LocalEffectCardShape provides GroupMiddleShape) {
                    PlaybackGainSection(state, viewModel)
                }
            }
            item(key = "lufs") {
                CompositionLocalProvider(LocalEffectCardShape provides GroupMiddleShape) {
                    LUFSTargetingSection(state, viewModel)
                }
            }
            item(key = "multiband_comp") {
                CompositionLocalProvider(LocalEffectCardShape provides GroupMiddleShape) {
                    MultibandCompressorSection(state, viewModel)
                }
            }
            item(key = "fet_comp") {
                CompositionLocalProvider(LocalEffectCardShape provides GroupBottomShape) {
                    FetCompressorSection(state, viewModel)
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }

            item(key = "ddc") {
                CompositionLocalProvider(LocalEffectCardShape provides GroupTopShape) {
                    DdcSection(state, viewModel)
                }
            }
            item(key = "spectrum_ext") {
                CompositionLocalProvider(LocalEffectCardShape provides GroupMiddleShape) {
                    SpectrumExtensionSection(state, viewModel)
                }
            }
            item(key = "eq") {
                CompositionLocalProvider(LocalEffectCardShape provides GroupMiddleShape) {
                    EqualizerSection(state, viewModel)
                }
            }
            item(key = "dynamic_eq") {
                CompositionLocalProvider(LocalEffectCardShape provides GroupMiddleShape) {
                    DynamicEqSection(state, viewModel)
                }
            }
            item(key = "convolver") {
                CompositionLocalProvider(LocalEffectCardShape provides GroupBottomShape) {
                    ConvolverSection(state, viewModel)
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }

            item(key = "field_surround") {
                CompositionLocalProvider(LocalEffectCardShape provides GroupTopShape) {
                    FieldSurroundSection(state, viewModel)
                }
            }
            item(key = "diff_surround") {
                CompositionLocalProvider(LocalEffectCardShape provides GroupMiddleShape) {
                    DiffSurroundSection(state, viewModel)
                }
            }
            item(key = "stereo_imager") {
                CompositionLocalProvider(LocalEffectCardShape provides GroupMiddleShape) {
                    StereoImagerSection(state, viewModel)
                }
            }
            item(key = "headphone_surround") {
                CompositionLocalProvider(LocalEffectCardShape provides GroupMiddleShape) {
                    HeadphoneSurroundSection(state, viewModel)
                }
            }
            item(key = "reverb") {
                CompositionLocalProvider(LocalEffectCardShape provides GroupBottomShape) {
                    ReverberationSection(state, viewModel)
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }

            item(key = "dynamic_system") {
                CompositionLocalProvider(LocalEffectCardShape provides GroupTopShape) {
                    DynamicSystemSection(state, viewModel)
                }
            }
            item(key = "tube_sim") {
                CompositionLocalProvider(LocalEffectCardShape provides GroupMiddleShape) {
                    TubeSimulatorSection(state, viewModel)
                }
            }
            item(key = "psycho_bass") {
                CompositionLocalProvider(LocalEffectCardShape provides GroupMiddleShape) {
                    PsychoacousticBassSection(state, viewModel)
                }
            }
            item(key = "viper_bass") {
                CompositionLocalProvider(LocalEffectCardShape provides GroupMiddleShape) {
                    ViperBassSection(state, viewModel)
                }
            }
            item(key = "viper_bass_mono") {
                CompositionLocalProvider(LocalEffectCardShape provides GroupMiddleShape) {
                    ViperBassMonoSection(state, viewModel)
                }
            }
            item(key = "viper_clarity") {
                CompositionLocalProvider(LocalEffectCardShape provides GroupBottomShape) {
                    ViperClaritySection(state, viewModel)
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }

            item(key = "cure") {
                CompositionLocalProvider(LocalEffectCardShape provides GroupTopShape) {
                    AuditoryProtectionSection(state, viewModel)
                }
            }
            item(key = "analogx") {
                CompositionLocalProvider(LocalEffectCardShape provides GroupMiddleShape) {
                    AnalogXSection(state, viewModel)
                }
            }
            item(key = "speaker_opt") {
                CompositionLocalProvider(LocalEffectCardShape provides GroupBottomShape) {
                    SpeakerOptSection(state, viewModel)
                }
            }
        }
    }
}
