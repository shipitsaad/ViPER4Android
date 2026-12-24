package com.llsl.viper4android.ui.screens.main

import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SpeakerGroup
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FabPosition
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import com.llsl.viper4android.ui.theme.master_on_container_dark
import com.llsl.viper4android.ui.theme.master_on_onContainer_dark
import com.llsl.viper4android.ui.theme.status_active_green
import com.llsl.viper4android.ui.theme.status_standby_red
import com.llsl.viper4android.ui.theme.studio_hero_off_bottom
import com.llsl.viper4android.ui.theme.studio_hero_off_top
import com.llsl.viper4android.ui.theme.studio_hero_on_bottom
import com.llsl.viper4android.ui.theme.studio_hero_on_top
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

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
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier =
                                Modifier
                                    .size(34.dp)
                                    .background(
                                        brush =
                                            Brush.linearGradient(
                                                listOf(
                                                    MaterialTheme.colorScheme.primary,
                                                    MaterialTheme.colorScheme.secondary,
                                                ),
                                            ),
                                        shape = RoundedCornerShape(10.dp),
                                    ),
                        ) {
                            Icon(
                                imageVector = Icons.Default.GraphicEq,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = stringResource(R.string.app_name),
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                            Text(
                                text = if (appVersionName.isNotEmpty()) "DSP Studio · v$appVersionName" else "DSP Studio",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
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
                    IconButton(onClick = { showSettingsDialog = true }) {
                        Icon(
                            Icons.Default.Settings,
                            contentDescription = stringResource(R.string.menu_settings),
                        )
                    }
                },
            )
        },
        floatingActionButton = {
            val masterOn = state.masterEnable
            val containerColor by animateColorAsState(
                targetValue = if (masterOn) master_on_container_dark else MaterialTheme.colorScheme.errorContainer,
                label = "fabContainer",
            )
            val contentColor by animateColorAsState(
                targetValue = if (masterOn) master_on_onContainer_dark else MaterialTheme.colorScheme.onErrorContainer,
                label = "fabContent",
            )
            FloatingActionButton(
                onClick = { viewModel.setMasterEnabled(!masterOn) },
                shape = CircleShape,
                containerColor = containerColor,
                contentColor = contentColor,
            ) {
                Icon(
                    imageVector = Icons.Default.PowerSettingsNew,
                    contentDescription = stringResource(R.string.master_enable),
                )
            }
        },
        floatingActionButtonPosition = FabPosition.End,
    ) { paddingValues ->
        EffectList(
            state = state,
            viewModel = viewModel,
            driverStatus = driverStatus,
            presetCount = presets.size,
            deviceCount = deviceSettings.size,
            onOpenDevices = { showDeviceDialog = true },
            onOpenPresets = { showPresetDialog = true },
            onOpenDriverStatus = { showDriverStatusDialog = true },
            modifier = Modifier.padding(paddingValues),
        )
    }
}

private fun countActiveEffects(state: EffectState): Int {
    var count = 0
    if (state.playbackGainControl.enable) count++
    if (state.lufs.enable) count++
    if (state.fetCompressor.enable) count++
    if (state.multibandCompressor.enable) count++
    if (state.ddc.enable) count++
    if (state.spectrumExtension.enable) count++
    if (state.eq.enable) count++
    if (state.dynamicEq.enable) count++
    if (state.convolver.enable) count++
    if (state.fieldSurround.enable) count++
    if (state.diffSurround.enable) count++
    if (state.stereoImager.enable) count++
    if (state.headphoneSurround.enable) count++
    if (state.reverb.enable) count++
    if (state.dynamicSystem.enable) count++
    if (state.tubeSimulator.enable) count++
    if (state.psychoacousticBass.enable) count++
    if (state.bass.enable) count++
    if (state.bassMono.enable) count++
    if (state.clarity.enable) count++
    if (state.cure.enable) count++
    if (state.analogX.enable) count++
    if (state.speakerCorrection.enable) count++
    return count
}

@Composable
private fun HeroStatusCard(
    state: EffectState,
    driverStatus: DriverStatus,
    presetCount: Int,
    deviceCount: Int,
    onToggleMaster: () -> Unit,
    onOpenDevices: () -> Unit,
    onOpenPresets: () -> Unit,
    onOpenDriverStatus: () -> Unit,
) {
    val masterOn = state.masterEnable
    val activeCount = remember(state) { countActiveEffects(state) }
    val statusColor by animateColorAsState(
        targetValue = if (masterOn) status_active_green else status_standby_red,
        label = "heroStatusColor",
    )
    val borderColor by animateColorAsState(
        targetValue =
            if (masterOn) {
                status_active_green.copy(alpha = 0.42f)
            } else {
                MaterialTheme.colorScheme.outlineVariant
            },
        label = "heroBorderColor",
    )
    val heroGradient =
        if (masterOn) {
            Brush.verticalGradient(listOf(studio_hero_on_top, studio_hero_on_bottom))
        } else {
            Brush.verticalGradient(listOf(studio_hero_off_top, studio_hero_off_bottom))
        }

    Surface(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(horizontal = UiDimens.Standard, vertical = UiDimens.Medium),
        shape = RoundedCornerShape(UiDimens.HeroCornerRadius),
        color = Color.Transparent,
        border = BorderStroke(UiDimens.Hairline, borderColor),
    ) {
        Column(
            modifier =
                Modifier
                    .background(heroGradient)
                    .padding(UiDimens.Standard),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(
                    modifier =
                        Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onOpenDevices)
                            .padding(vertical = 2.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(contentAlignment = Alignment.Center) {
                            Canvas(modifier = Modifier.size(14.dp)) {
                                drawCircle(color = statusColor.copy(alpha = 0.25f))
                            }
                            Canvas(modifier = Modifier.size(7.dp)) {
                                drawCircle(color = statusColor)
                            }
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (masterOn) "ENGINE ACTIVE" else "ENGINE STANDBY",
                            style = MaterialTheme.typography.labelMedium,
                            color = statusColor,
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Headphones,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = state.activeDeviceName.ifEmpty { "Default Output" },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatusChip(
                            text = "$activeCount / 23 active",
                            accent = if (activeCount > 0 && masterOn) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        if (driverStatus.samplingRate > 0) {
                            StatusChip(
                                text = "${driverStatus.samplingRate / 1000} kHz",
                                accent = MaterialTheme.colorScheme.secondary,
                            )
                        } else if (driverStatus.installed) {
                            StatusChip(
                                text = if (driverStatus.streaming) "Streaming" else "AIDL Ready",
                                accent = if (driverStatus.streaming) status_active_green else MaterialTheme.colorScheme.secondary,
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                val powerBg by animateColorAsState(
                    targetValue = if (masterOn) status_active_green.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceContainerHigh,
                    label = "powerButtonBg",
                )
                Surface(
                    onClick = onToggleMaster,
                    shape = CircleShape,
                    color = powerBg,
                    border = BorderStroke(1.5.dp, statusColor.copy(alpha = if (masterOn) 0.9f else 0.45f)),
                    modifier = Modifier.size(62.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.PowerSettingsNew,
                            contentDescription = stringResource(R.string.master_enable),
                            tint = statusColor,
                            modifier = Modifier.size(28.dp),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f))
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                QuickActionPill(
                    icon = Icons.Filled.SpeakerGroup,
                    label = stringResource(R.string.menu_devices),
                    badge = if (deviceCount > 0) deviceCount.toString() else null,
                    onClick = onOpenDevices,
                    modifier = Modifier.weight(1f),
                )
                QuickActionPill(
                    icon = Icons.Default.LibraryMusic,
                    label = stringResource(R.string.menu_presets),
                    badge = if (presetCount > 0) presetCount.toString() else null,
                    onClick = onOpenPresets,
                    modifier = Modifier.weight(1f),
                )
                QuickActionPill(
                    icon = Icons.Default.Info,
                    label = "Driver",
                    badge = if (driverStatus.installed) "OK" else null,
                    badgeColor = if (driverStatus.installed) status_active_green else null,
                    onClick = onOpenDriverStatus,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun StatusChip(
    text: String,
    accent: Color,
) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = accent.copy(alpha = 0.14f),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = accent,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            maxLines = 1,
        )
    }
}

@Composable
private fun QuickActionPill(
    icon: ImageVector,
    label: String,
    badge: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    badgeColor: Color? = null,
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.85f),
        border = BorderStroke(UiDimens.Hairline, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(15.dp),
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (badge != null) {
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = badge,
                    style = MaterialTheme.typography.labelSmall,
                    color = badgeColor ?: MaterialTheme.colorScheme.secondary,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun SectionGroupHeader(title: String) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            letterSpacing = 1.1.sp,
        )
        Spacer(modifier = Modifier.width(10.dp))
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
        )
    }
}

@Composable
private fun EffectList(
    state: EffectState,
    viewModel: MainViewModel,
    driverStatus: DriverStatus,
    presetCount: Int,
    deviceCount: Int,
    onOpenDevices: () -> Unit,
    onOpenPresets: () -> Unit,
    onOpenDriverStatus: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val targetAlpha = if (state.masterEnable) 1f else 0.56f
    val alpha by animateFloatAsState(
        targetValue = targetAlpha,
        animationSpec = tween(durationMillis = 220),
        label = "effectListAlpha",
    )
    val dimMod = Modifier.graphicsLayer { this.alpha = alpha }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = UiDimens.FabListPadding),
    ) {
        item {
            HeroStatusCard(
                state = state,
                driverStatus = driverStatus,
                presetCount = presetCount,
                deviceCount = deviceCount,
                onToggleMaster = { viewModel.setMasterEnabled(!state.masterEnable) },
                onOpenDevices = onOpenDevices,
                onOpenPresets = onOpenPresets,
                onOpenDriverStatus = onOpenDriverStatus,
            )
        }

        item { SectionGroupHeader("MASTER & DYNAMICS") }
        item { Box(modifier = dimMod) { MasterLimiterRows(state, viewModel) } }
        item { Box(modifier = dimMod) { PlaybackGainSection(state, viewModel) } }
        item { Box(modifier = dimMod) { LUFSTargetingSection(state, viewModel) } }
        item { Box(modifier = dimMod) { MultibandCompressorSection(state, viewModel) } }
        item { Box(modifier = dimMod) { FetCompressorSection(state, viewModel) } }

        item { SectionGroupHeader("EQ & TONE") }
        item { Box(modifier = dimMod) { DdcSection(state, viewModel) } }
        item { Box(modifier = dimMod) { SpectrumExtensionSection(state, viewModel) } }
        item { Box(modifier = dimMod) { EqualizerSection(state, viewModel) } }
        item { Box(modifier = dimMod) { DynamicEqSection(state, viewModel) } }
        item { Box(modifier = dimMod) { ConvolverSection(state, viewModel) } }

        item { SectionGroupHeader("SPACE & SURROUND") }
        item { Box(modifier = dimMod) { FieldSurroundSection(state, viewModel) } }
        item { Box(modifier = dimMod) { DiffSurroundSection(state, viewModel) } }
        item { Box(modifier = dimMod) { StereoImagerSection(state, viewModel) } }
        item { Box(modifier = dimMod) { HeadphoneSurroundSection(state, viewModel) } }
        item { Box(modifier = dimMod) { ReverberationSection(state, viewModel) } }

        item { SectionGroupHeader("BASS & CLARITY") }
        item { Box(modifier = dimMod) { DynamicSystemSection(state, viewModel) } }
        item { Box(modifier = dimMod) { TubeSimulatorSection(state, viewModel) } }
        item { Box(modifier = dimMod) { PsychoacousticBassSection(state, viewModel) } }
        item { Box(modifier = dimMod) { ViperBassSection(state, viewModel) } }
        item { Box(modifier = dimMod) { ViperBassMonoSection(state, viewModel) } }
        item { Box(modifier = dimMod) { ViperClaritySection(state, viewModel) } }

        item { SectionGroupHeader("PROTECTION & OUTPUT") }
        item { Box(modifier = dimMod) { AuditoryProtectionSection(state, viewModel) } }
        item { Box(modifier = dimMod) { AnalogXSection(state, viewModel) } }
        item { Box(modifier = dimMod) { SpeakerOptSection(state, viewModel) } }
    }
}
