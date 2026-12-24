package dev.drishti.app.ui

import androidx.annotation.DrawableRes
import androidx.camera.compose.CameraXViewfinder
import androidx.camera.core.SurfaceRequest
import androidx.camera.viewfinder.core.ImplementationMode
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.runtime.key
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.drishti.app.R
import dev.drishti.app.camera.CameraPermissionStatus
import dev.drishti.app.camera.FrameHealthStatus
import dev.drishti.app.find.DeskItemCatalog
import dev.drishti.app.find.DetectorAvailability
import dev.drishti.app.find.FindDiagnosticSnapshot
import dev.drishti.app.session.PlaybackPhase
import dev.drishti.app.session.Screen
import dev.drishti.app.session.SessionUiState
import dev.drishti.app.session.VoiceAvailability
import kotlin.math.roundToInt

@Composable
fun DrishtiApp(
    state: SessionUiState,
    surfaceRequest: SurfaceRequest?,
    onEnterFind: () -> Unit,
    onEnterRead: () -> Unit,
    onStartFindDetectorCheck: () -> Unit,
    onAnnounceCurrentMatch: () -> Unit,
    onStartSimulatedRead: () -> Unit,
    onRetryCameraPermission: () -> Unit,
    onOpenAppSettings: () -> Unit,
    onRetryCameraBind: () -> Unit,
    onRetryDetectorInit: () -> Unit,
    onRepeat: () -> Unit,
    onStop: () -> Unit,
    onBackToHome: () -> Unit,
    onRetryVoiceCheck: () -> Unit,
    onOpenTtsSettings: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        val cameraScreen = state.screen in setOf(Screen.FINDING, Screen.READY, Screen.READING, Screen.FINISHED)
        val scroll = key(state.screen) { rememberScrollState() }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .then(if (cameraScreen) Modifier else Modifier.verticalScroll(scroll))
                .padding(horizontal = 20.dp, vertical = if (cameraScreen) 8.dp else 24.dp),
            verticalArrangement = Arrangement.spacedBy(if (cameraScreen) 8.dp else 16.dp),
        ) {
            when (state.screen) {
                Screen.IDLE -> HomeScreen(
                    state = state,
                    onEnterFind = onEnterFind,
                    onEnterRead = onEnterRead,
                    onRetryVoiceCheck = onRetryVoiceCheck,
                    onOpenTtsSettings = onOpenTtsSettings,
                    onRetryDetectorInit = onRetryDetectorInit,
                )

                Screen.CHECKING -> CheckingPermissionScreen(
                    state = state,
                    onRetryCameraPermission = onRetryCameraPermission,
                    onOpenAppSettings = onOpenAppSettings,
                    onBackToHome = onBackToHome,
                )

                Screen.SELECTING -> FindSelectingScreen(
                    state = state,
                    onStartFindDetectorCheck = onStartFindDetectorCheck,
                    onBackToHome = onBackToHome,
                )

                Screen.FINDING -> FindActiveScreen(
                    state = state,
                    surfaceRequest = surfaceRequest,
                    onAnnounceCurrentMatch = onAnnounceCurrentMatch,
                    onRetryCameraBind = onRetryCameraBind,
                    onRepeat = onRepeat,
                    onStop = onStop,
                    onBackToHome = onBackToHome,
                )

                Screen.READY -> ReadReadyScreen(
                    state = state,
                    surfaceRequest = surfaceRequest,
                    onRetryCameraBind = onRetryCameraBind,
                    onStartSimulatedRead = onStartSimulatedRead,
                    onBackToHome = onBackToHome,
                )

                Screen.READING, Screen.FINISHED -> ReadPlaybackScreen(
                    state = state,
                    surfaceRequest = surfaceRequest,
                    onRetryCameraBind = onRetryCameraBind,
                    onRepeat = onRepeat,
                    onPlayAgain = onStartSimulatedRead,
                    onStop = onStop,
                    onBackToHome = onBackToHome,
                )
            }
        }
    }
}

@Composable
private fun HomeScreen(
    state: SessionUiState,
    onEnterFind: () -> Unit,
    onEnterRead: () -> Unit,
    onRetryVoiceCheck: () -> Unit,
    onOpenTtsSettings: () -> Unit,
    onRetryDetectorInit: () -> Unit,
) {
    val isDark = isSystemInDarkTheme()
    val voiceDisabledReason = when (state.voiceAvailability) {
        VoiceAvailability.CHECKING -> "Checking offline English voice"
        VoiceAvailability.MISSING_OFFLINE_VOICE -> "Unavailable. Install an offline English voice first"
        VoiceAvailability.ENGINE_ERROR -> "Unavailable. Text-to-speech engine error"
        VoiceAvailability.READY -> null
    }
    val findDisabledReason = voiceDisabledReason ?: when (state.detectorAvailability) {
        DetectorAvailability.LOADING -> "Loading local object detector"
        DetectorAvailability.ERROR -> "Unavailable. Bundled detector failed to load"
        DetectorAvailability.READY -> null
    }

    // 1. Heading
    ScreenHeading(title = stringResource(R.string.app_name))

    // 2. Offline voice status / recovery banner
    when (state.voiceAvailability) {
        VoiceAvailability.READY -> {
            StatusBanner(
                iconRes = R.drawable.ic_play,
                title = state.selectedVoiceTag?.let { "Offline voice ready ($it)" } ?: "Offline voice ready",
                body = "Local English speech is available. Camera preview and detector run locally.",
                background = if (isDark) DrishtiColors.ReadyGreenBgDark else DrishtiColors.ReadyGreenBg,
                contentColor = if (isDark) Color(0xFFB7F0C7) else DrishtiColors.ReadyGreen,
            )
        }

        VoiceAvailability.CHECKING -> {
            StatusBanner(
                iconRes = R.drawable.ic_repeat,
                title = "Checking offline English voice",
                body = "Looking for an installed offline English voice pack on this phone.",
                background = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            )
        }

        VoiceAvailability.MISSING_OFFLINE_VOICE, VoiceAvailability.ENGINE_ERROR -> {
            StatusBanner(
                iconRes = R.drawable.ic_warning,
                title = state.statusMessage,
                body = state.errorMessage
                    ?: "Install an offline English voice in phone Text-to-speech settings, then retry.",
                background = if (isDark) DrishtiColors.WarningAmberBgDark else DrishtiColors.WarningAmberBg,
                contentColor = if (isDark) Color(0xFFFFE0A3) else DrishtiColors.WarningAmber,
            )
            SecondaryActionButton(
                label = stringResource(R.string.action_open_tts_settings),
                iconRes = R.drawable.ic_read,
                onClick = onOpenTtsSettings,
            )
            SecondaryActionButton(
                label = stringResource(R.string.action_retry),
                iconRes = R.drawable.ic_repeat,
                onClick = onRetryVoiceCheck,
            )
        }
    }

    // 3. Bundled offline detector status / recovery banner (does not block Read)
    when (state.detectorAvailability) {
        DetectorAvailability.READY -> {
            StatusBanner(
                iconRes = R.drawable.ic_find,
                title = "Offline detector ready (${state.detectorModelName})",
                body = "Bundled model loaded locally on CPU. No internet used.",
                background = if (isDark) DrishtiColors.ReadyGreenBgDark else DrishtiColors.ReadyGreenBg,
                contentColor = if (isDark) Color(0xFFB7F0C7) else DrishtiColors.ReadyGreen,
            )
        }

        DetectorAvailability.LOADING -> {
            StatusBanner(
                iconRes = R.drawable.ic_repeat,
                title = "Loading local object detector",
                body = "Preparing bundled ${state.detectorModelName} offline.",
                background = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            )
        }

        DetectorAvailability.ERROR -> {
            StatusBanner(
                iconRes = R.drawable.ic_warning,
                title = "Object detector unavailable",
                body = state.detectorError
                    ?: "Bundled object detector failed to load. Read text remains available.",
                background = if (isDark) DrishtiColors.WarningAmberBgDark else DrishtiColors.WarningAmberBg,
                contentColor = if (isDark) Color(0xFFFFE0A3) else DrishtiColors.WarningAmber,
            )
            SecondaryActionButton(
                label = stringResource(R.string.action_retry_detector),
                iconRes = R.drawable.ic_repeat,
                onClick = onRetryDetectorInit,
            )
        }
    }

    // 4. Primary task button: Find an item (UI-1 order)
    PrimaryTaskButton(
        label = stringResource(R.string.home_find_action),
        subtitle = stringResource(R.string.home_find_hint),
        iconRes = R.drawable.ic_find,
        enabled = state.findEnabled,
        disabledStateDescription = findDisabledReason,
        onClick = onEnterFind,
    )

    // 5. Primary task button: Read text (UI-1 order)
    PrimaryTaskButton(
        label = stringResource(R.string.home_read_action),
        subtitle = stringResource(R.string.home_read_hint),
        iconRes = R.drawable.ic_read,
        enabled = state.readEnabled,
        disabledStateDescription = voiceDisabledReason,
        onClick = onEnterRead,
    )

    Spacer(modifier = Modifier.height(4.dp))

    // 6. Concise offline & safety scope note
    Text(
        text = stringResource(R.string.home_offline_note),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onBackground,
    )
}

@Composable
private fun CheckingPermissionScreen(
    state: SessionUiState,
    onRetryCameraPermission: () -> Unit,
    onOpenAppSettings: () -> Unit,
    onBackToHome: () -> Unit,
) {
    val isDark = isSystemInDarkTheme()
    val permanentlyDenied = state.cameraPermission.status == CameraPermissionStatus.DENIED_PERMANENTLY

    ScreenHeading(title = "Camera access needed")
    StatusBanner(
        iconRes = R.drawable.ic_warning,
        title = if (permanentlyDenied) "Permission blocked" else "Permission required",
        body = state.statusMessage,
        background = if (isDark) DrishtiColors.WarningAmberBgDark else DrishtiColors.WarningAmberBg,
        contentColor = if (isDark) Color(0xFFFFE0A3) else DrishtiColors.WarningAmber,
    )
    if (permanentlyDenied) {
        PrimaryActionButton(
            label = stringResource(R.string.action_open_app_settings),
            iconRes = R.drawable.ic_read,
            enabled = true,
            onClick = onOpenAppSettings,
        )
    } else {
        PrimaryActionButton(
            label = stringResource(R.string.action_retry),
            iconRes = R.drawable.ic_repeat,
            enabled = true,
            onClick = onRetryCameraPermission,
        )
    }
    BackHomeButton(onClick = onBackToHome)
}

@Composable
private fun FindSelectingScreen(
    state: SessionUiState,
    onStartFindDetectorCheck: () -> Unit,
    onBackToHome: () -> Unit,
) {
    ScreenHeading(title = "Find an item")
    StageBadge(text = stringResource(R.string.week4_badge))
    StatusCard(
        title = "${state.detectorModelName} ready (T02 check)",
        body = state.statusMessage +
            "\nCandidates: bottle, cup, book, laptop (backups: bowl, keyboard, mouse, remote). " +
            "Excluded: chair, cell phone, and non-COCO items.",
    )
    PrimaryActionButton(
        label = "Start live detector check",
        iconRes = R.drawable.ic_find,
        enabled = state.findEnabled,
        onClick = onStartFindDetectorCheck,
    )
    BackHomeButton(onClick = onBackToHome)
}

@Composable
private fun ColumnScope.FindActiveScreen(
    state: SessionUiState,
    surfaceRequest: SurfaceRequest?,
    onAnnounceCurrentMatch: () -> Unit,
    onRetryCameraBind: () -> Unit,
    onRepeat: () -> Unit,
    onStop: () -> Unit,
    onBackToHome: () -> Unit,
) {
    val snapshot = state.findDiagnostic
    var details by remember { mutableStateOf<FindDiagnosticSnapshot?>(null) }
    ScreenHeading(title = "Find an item")
    CameraStatusSection(state.cameraError, surfaceRequest, onRetryCameraBind)
    // Keep changing scores out of TalkBack focus. Announce and Details are user initiated.
    Text(
        text = state.errorMessage ?: diagnosticHeadline(snapshot),
        style = MaterialTheme.typography.titleLarge,
        modifier = if (state.errorMessage == null) Modifier.clearAndSetSemantics { hideFromAccessibility() } else Modifier,
    )
    CameraControls {
        PrimaryActionButton(
            label = stringResource(R.string.action_announce_match),
            iconRes = R.drawable.ic_play,
            enabled = state.findEnabled,
            onClick = onAnnounceCurrentMatch,
        )
        SecondaryActionButton(
            label = stringResource(R.string.action_repeat),
            iconRes = R.drawable.ic_repeat,
            enabled = state.canRepeat,
            disabledStateDescription = "No active cue to repeat",
            onClick = onRepeat,
        )
        StopActionButton(
            subtitle = "Stops detector, camera, and speech; returns to Find",
            onClick = onStop,
        )
        BackHomeButton(onClick = onBackToHome)
        TextButton(
            onClick = { details = snapshot },
            enabled = snapshot != null,
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
        ) { Text("Detection details") }
    }
    details?.let { frozen ->
        AlertDialog(
            onDismissRequest = { details = null },
            title = { Text("Detection details") },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    Text(diagnosticBody(frozen))
                    Spacer(Modifier.height(12.dp))
                    DetectorTelemetry(frozen)
                }
            },
            confirmButton = { TextButton(onClick = { details = null }) { Text("Close") } },
        )
    }
}

@Composable
private fun ColumnScope.ReadReadyScreen(
    state: SessionUiState,
    surfaceRequest: SurfaceRequest?,
    onRetryCameraBind: () -> Unit,
    onStartSimulatedRead: () -> Unit,
    onBackToHome: () -> Unit,
) {
    ScreenHeading(title = "Read text")
    CameraStatusSection(state.cameraError, surfaceRequest, onRetryCameraBind)
    CameraControls {
        StatusCard(title = "Read preview ready (no OCR yet)", body = state.statusMessage)
        PrimaryActionButton(
            label = "Play simulated sentence",
            iconRes = R.drawable.ic_play,
            enabled = state.readEnabled,
            onClick = onStartSimulatedRead,
        )
        BackHomeButton(onClick = onBackToHome)
    }
}

@Composable
private fun ColumnScope.ReadPlaybackScreen(
    state: SessionUiState,
    surfaceRequest: SurfaceRequest?,
    onRetryCameraBind: () -> Unit,
    onRepeat: () -> Unit,
    onPlayAgain: () -> Unit,
    onStop: () -> Unit,
    onBackToHome: () -> Unit,
) {
    val isFinished = state.screen == Screen.FINISHED
    ScreenHeading(title = if (isFinished) "Finished reading" else "Reading sentence")
    CameraStatusSection(state.cameraError, surfaceRequest, onRetryCameraBind)
    CameraControls {
        StatusCard(
            title = playbackTitle(state.playbackPhase),
            body = state.errorMessage ?: state.statusMessage,
        )
        SecondaryActionButton(
            label = stringResource(R.string.action_repeat),
            iconRes = R.drawable.ic_repeat,
            enabled = state.canRepeat,
            disabledStateDescription = "No active sentence to repeat",
            onClick = onRepeat,
        )
        if (isFinished) {
            PrimaryActionButton(
                label = "Play again",
                iconRes = R.drawable.ic_play,
                enabled = state.readEnabled,
                onClick = onPlayAgain,
            )
        }
        StopActionButton(
            subtitle = "Stops speech and returns to Read ready",
            onClick = onStop,
        )
        BackHomeButton(onClick = onBackToHome)
    }
}

@Composable
private fun ColumnScope.CameraControls(content: @Composable ColumnScope.() -> Unit) {
    // Cap the controls only when large fonts or a short display would displace the preview.
    Column(
        modifier = Modifier.weight(1.5f, fill = false).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        content = content,
    )
}

@Composable
private fun ColumnScope.CameraStatusSection(
    cameraError: String?,
    surfaceRequest: SurfaceRequest?,
    onRetryCameraBind: () -> Unit,
) {
    val isDark = isSystemInDarkTheme()
    if (cameraError != null) {
        StatusBanner(
            iconRes = R.drawable.ic_warning,
            title = "Camera unavailable",
            body = cameraError,
            background = if (isDark) DrishtiColors.WarningAmberBgDark else DrishtiColors.WarningAmberBg,
            contentColor = if (isDark) Color(0xFFFFE0A3) else DrishtiColors.WarningAmber,
        )
        SecondaryActionButton(
            label = stringResource(R.string.action_retry_camera),
            iconRes = R.drawable.ic_repeat,
            onClick = onRetryCameraBind,
        )
        return
    }

    CameraPreviewPanel(surfaceRequest, Modifier.weight(1f))
}

@Composable
private fun DetectorTelemetry(findDiagnostic: FindDiagnosticSnapshot) {
    val thresholdPct = (findDiagnostic.scoreThreshold * 100f).roundToInt()
    val details =
        "${findDiagnostic.modelName} · threshold $thresholdPct% · ${findDiagnostic.inferenceMs} ms\n" +
            "Upright ${findDiagnostic.uprightWidth}x${findDiagnostic.uprightHeight} · rotation ${findDiagnostic.rotationDegrees}° · " +
            "crop [${findDiagnostic.cropLeft},${findDiagnostic.cropTop}–${findDiagnostic.cropRight},${findDiagnostic.cropBottom}]\n" +
            "Frames received ${findDiagnostic.framesReceived} · analyzed ${findDiagnostic.framesAnalyzed} · released ${findDiagnostic.framesReleased}"
    StatusCard(title = "Camera and detector telemetry", body = details)
}

@Composable
private fun CameraPreviewPanel(surfaceRequest: SurfaceRequest?, modifier: Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color.Black)
            .border(BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline), RoundedCornerShape(14.dp))
            .clearAndSetSemantics { hideFromAccessibility() },
        contentAlignment = Alignment.Center,
    ) {
        if (surfaceRequest != null) {
            CameraXViewfinder(
                surfaceRequest = surfaceRequest,
                implementationMode = ImplementationMode.EMBEDDED,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            Text(
                text = "Starting rear camera...",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White,
            )
        }
    }
}

@Composable
private fun ScreenHeading(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.headlineLarge,
        color = MaterialTheme.colorScheme.onBackground,
        modifier = Modifier
            .fillMaxWidth()
            .semantics { heading() },
    )
}

@Composable
private fun StageBadge(text: String) {
    val isDark = isSystemInDarkTheme()
    val bg = if (isDark) DrishtiColors.WarningAmberBgDark else DrishtiColors.WarningAmberBg
    val fg = if (isDark) Color(0xFFFFE0A3) else DrishtiColors.WarningAmber
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(bg, RoundedCornerShape(10.dp))
            .border(BorderStroke(1.5.dp, fg), RoundedCornerShape(10.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            painter = painterResource(R.drawable.ic_warning),
            contentDescription = null,
            colorFilter = ColorFilter.tint(fg),
            modifier = Modifier.size(20.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
            color = fg,
        )
    }
}

@Composable
private fun StatusBanner(
    @DrawableRes iconRes: Int,
    title: String,
    body: String,
    background: Color,
    contentColor: Color,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(background, RoundedCornerShape(12.dp))
            .border(BorderStroke(1.5.dp, contentColor), RoundedCornerShape(12.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = painterResource(iconRes),
                contentDescription = null,
                colorFilter = ColorFilter.tint(contentColor),
                modifier = Modifier.size(22.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = contentColor,
            )
        }
        Text(
            text = body,
            style = MaterialTheme.typography.bodyLarge,
            color = contentColor,
        )
    }
}

@Composable
private fun StatusCard(title: String, body: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = body,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@Composable
private fun PrimaryTaskButton(
    label: String,
    subtitle: String,
    @DrawableRes iconRes: Int,
    enabled: Boolean,
    disabledStateDescription: String?,
    onClick: () -> Unit,
) {
    var focused by remember { mutableStateOf(false) }
    val focusColor = if (isSystemInDarkTheme()) DrishtiColors.FocusOutlineDark else DrishtiColors.FocusOutlineLight
    val border = if (focused) BorderStroke(3.dp, focusColor) else null

    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(14.dp),
        border = border,
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 84.dp)
            .onFocusChanged { focused = it.isFocused }
            .semantics {
                if (!enabled && disabledStateDescription != null) {
                    stateDescription = disabledStateDescription
                }
            },
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Image(
                painter = painterResource(iconRes),
                contentDescription = null,
                colorFilter = ColorFilter.tint(
                    if (enabled) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
                ),
                modifier = Modifier.size(28.dp),
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(text = label, style = MaterialTheme.typography.labelLarge)
                Text(text = subtitle, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
private fun PrimaryActionButton(
    label: String,
    @DrawableRes iconRes: Int,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    var focused by remember { mutableStateOf(false) }
    val focusColor = if (isSystemInDarkTheme()) DrishtiColors.FocusOutlineDark else DrishtiColors.FocusOutlineLight
    val border = if (focused) BorderStroke(3.dp, focusColor) else null

    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(14.dp),
        border = border,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 68.dp)
            .onFocusChanged { focused = it.isFocused },
    ) {
        Image(
            painter = painterResource(iconRes),
            contentDescription = null,
            colorFilter = ColorFilter.tint(
                if (enabled) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
            ),
            modifier = Modifier.size(24.dp),
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(text = label, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
private fun SecondaryActionButton(
    label: String,
    @DrawableRes iconRes: Int,
    enabled: Boolean = true,
    disabledStateDescription: String? = null,
    onClick: () -> Unit,
) {
    var focused by remember { mutableStateOf(false) }
    val focusColor = if (isSystemInDarkTheme()) DrishtiColors.FocusOutlineDark else DrishtiColors.FocusOutlineLight
    val borderColor = if (focused) focusColor else MaterialTheme.colorScheme.outline

    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(if (focused) 3.dp else 1.5.dp, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 60.dp)
            .onFocusChanged { focused = it.isFocused }
            .semantics {
                if (!enabled && disabledStateDescription != null) {
                    stateDescription = disabledStateDescription
                }
            },
    ) {
        Image(
            painter = painterResource(iconRes),
            contentDescription = null,
            colorFilter = ColorFilter.tint(
                if (enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
            ),
            modifier = Modifier.size(22.dp),
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(text = label, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
private fun StopActionButton(
    subtitle: String,
    onClick: () -> Unit,
) {
    var focused by remember { mutableStateOf(false) }
    val focusColor = if (isSystemInDarkTheme()) DrishtiColors.FocusOutlineDark else DrishtiColors.FocusOutlineLight
    val border = if (focused) BorderStroke(3.dp, focusColor) else null

    Button(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        border = border,
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.error,
            contentColor = MaterialTheme.colorScheme.onError,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 72.dp)
            .onFocusChanged { focused = it.isFocused },
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Image(
                painter = painterResource(R.drawable.ic_stop),
                contentDescription = null,
                colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onError),
                modifier = Modifier.size(24.dp),
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = stringResource(R.string.action_stop),
                    style = MaterialTheme.typography.labelLarge,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
    }
}

@Composable
private fun BackHomeButton(onClick: () -> Unit) {
    SecondaryActionButton(
        label = stringResource(R.string.action_back_home),
        iconRes = R.drawable.ic_home,
        onClick = onClick,
    )
}

private fun diagnosticHeadline(snapshot: FindDiagnosticSnapshot?): String {
    if (snapshot == null) return "Waiting for camera frames"
    return when (snapshot.health) {
        FrameHealthStatus.TOO_DARK -> "Image too dark."
        FrameHealthStatus.UNCLEAR_OR_BLOCKED -> "Image unclear."
        FrameHealthStatus.INVALID -> "Frame check unavailable"
        FrameHealthStatus.USABLE -> {
            if (snapshot.detections.isEmpty()) {
                "No desk candidate detected"
            } else {
                val top = snapshot.detections.first()
                "${top.item.spokenSingular} · ${(top.score * 100f).roundToInt()}% · ${DeskItemCatalog.zoneSpokenWord(top.zone)}"
            }
        }
    }
}

private fun diagnosticBody(snapshot: FindDiagnosticSnapshot): String {
    return when (snapshot.health) {
        FrameHealthStatus.TOO_DARK ->
            "Lighting is too low for reliable detection. Uncover the lens or improve lighting."
        FrameHealthStatus.UNCLEAR_OR_BLOCKED ->
            "Image appears blocked or uniform. Check that the rear camera lens is clear."
        FrameHealthStatus.INVALID ->
            "Could not evaluate this frame. Waiting for the next frame."
        FrameHealthStatus.USABLE -> {
            val lines = if (snapshot.detections.isEmpty()) {
                mutableListOf("Point the rear camera toward a desk item (bottle, cup, book, or laptop).")
            } else {
                snapshot.detections.map { det ->
                    "${det.item.spokenSingular} (${det.item.label}) · ${(det.score * 100f).roundToInt()}% · ${DeskItemCatalog.zoneSpokenWord(det.zone)}"
                }.toMutableList()
            }
            if (snapshot.ignoredCount > 0) {
                val noun = if (snapshot.ignoredCount == 1) "object" else "objects"
                lines.add("${snapshot.ignoredCount} other $noun ignored (outside desk allowlist).")
            }
            lines.joinToString("\n")
        }
    }
}

private fun playbackTitle(phase: PlaybackPhase): String {
    return when (phase) {
        PlaybackPhase.NONE -> "Read idle"
        PlaybackPhase.WAITING_QUIET_DELAY -> "Preparing speech"
        PlaybackPhase.SPEAKING -> "Speaking simulated sentence"
        PlaybackPhase.COMPLETED -> "Playback finished"
        PlaybackPhase.ERROR -> "Playback error"
    }
}
