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
import androidx.compose.foundation.layout.aspectRatio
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
import dev.drishti.app.camera.FrameHealthSnapshot
import dev.drishti.app.camera.FrameHealthStatus
import dev.drishti.app.session.PlaybackPhase
import dev.drishti.app.session.Screen
import dev.drishti.app.session.SessionUiState
import dev.drishti.app.session.VoiceAvailability

@Composable
fun DrishtiApp(
    state: SessionUiState,
    surfaceRequest: SurfaceRequest?,
    onEnterFind: () -> Unit,
    onEnterRead: () -> Unit,
    onStartFindPreviewCheck: () -> Unit,
    onStartSimulatedRead: () -> Unit,
    onRetryCameraPermission: () -> Unit,
    onOpenAppSettings: () -> Unit,
    onRetryCameraBind: () -> Unit,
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            when (state.screen) {
                Screen.IDLE -> HomeScreen(
                    state = state,
                    onEnterFind = onEnterFind,
                    onEnterRead = onEnterRead,
                    onRetryVoiceCheck = onRetryVoiceCheck,
                    onOpenTtsSettings = onOpenTtsSettings,
                )

                Screen.CHECKING -> CheckingPermissionScreen(
                    state = state,
                    onRetryCameraPermission = onRetryCameraPermission,
                    onOpenAppSettings = onOpenAppSettings,
                    onBackToHome = onBackToHome,
                )

                Screen.SELECTING -> FindSelectingScreen(
                    state = state,
                    onStartFindPreviewCheck = onStartFindPreviewCheck,
                    onBackToHome = onBackToHome,
                )

                Screen.FINDING -> FindActiveScreen(
                    state = state,
                    surfaceRequest = surfaceRequest,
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
) {
    val isDark = isSystemInDarkTheme()
    val tasksEnabled = state.tasksEnabled
    val disabledReason = when (state.voiceAvailability) {
        VoiceAvailability.CHECKING -> "Checking offline English voice"
        VoiceAvailability.MISSING_OFFLINE_VOICE -> "Unavailable. Install an offline English voice first"
        VoiceAvailability.ENGINE_ERROR -> "Unavailable. Text-to-speech engine error"
        VoiceAvailability.READY -> null
    }

    // 1. Heading
    ScreenHeading(title = stringResource(R.string.app_name))

    // 2. Offline voice status / recovery banner
    when (state.voiceAvailability) {
        VoiceAvailability.READY -> {
            StatusBanner(
                iconRes = R.drawable.ic_play,
                title = state.selectedVoiceTag?.let { "Offline voice ready ($it)" } ?: "Offline voice ready",
                body = "Local English speech is available. Camera preview uses the rear camera locally.",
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

    // 3. Primary task button: Find an item (UI-1 order)
    PrimaryTaskButton(
        label = stringResource(R.string.home_find_action),
        subtitle = stringResource(R.string.home_find_hint),
        iconRes = R.drawable.ic_find,
        enabled = tasksEnabled,
        disabledStateDescription = disabledReason,
        onClick = onEnterFind,
    )

    // 4. Primary task button: Read text (UI-1 order)
    PrimaryTaskButton(
        label = stringResource(R.string.home_read_action),
        subtitle = stringResource(R.string.home_read_hint),
        iconRes = R.drawable.ic_read,
        enabled = tasksEnabled,
        disabledStateDescription = disabledReason,
        onClick = onEnterRead,
    )

    Spacer(modifier = Modifier.height(4.dp))

    // 5. Concise offline & safety scope note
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
    onStartFindPreviewCheck: () -> Unit,
    onBackToHome: () -> Unit,
) {
    ScreenHeading(title = "Find an item")
    PreviewStageBadge()
    StatusCard(title = "Camera ready (no detector yet)", body = state.statusMessage)
    PrimaryActionButton(
        label = "Start camera preview check",
        iconRes = R.drawable.ic_find,
        enabled = state.tasksEnabled,
        onClick = onStartFindPreviewCheck,
    )
    BackHomeButton(onClick = onBackToHome)
}

@Composable
private fun FindActiveScreen(
    state: SessionUiState,
    surfaceRequest: SurfaceRequest?,
    onRetryCameraBind: () -> Unit,
    onRepeat: () -> Unit,
    onStop: () -> Unit,
    onBackToHome: () -> Unit,
) {
    ScreenHeading(title = "Find preview active")
    PreviewStageBadge()
    StatusCard(
        title = playbackTitle(state.playbackPhase, isFind = true),
        body = state.errorMessage ?: state.statusMessage,
    )
    SecondaryActionButton(
        label = stringResource(R.string.action_repeat),
        iconRes = R.drawable.ic_repeat,
        enabled = state.canRepeat,
        disabledStateDescription = "No active check sentence to repeat",
        onClick = onRepeat,
    )
    StopActionButton(
        subtitle = "Stops preview analysis and speech, returns to Find",
        onClick = onStop,
    )
    BackHomeButton(onClick = onBackToHome)
    CameraStatusSection(
        cameraError = state.cameraError,
        frameHealth = state.frameHealth,
        surfaceRequest = surfaceRequest,
        onRetryCameraBind = onRetryCameraBind,
    )
}

@Composable
private fun ReadReadyScreen(
    state: SessionUiState,
    surfaceRequest: SurfaceRequest?,
    onRetryCameraBind: () -> Unit,
    onStartSimulatedRead: () -> Unit,
    onBackToHome: () -> Unit,
) {
    ScreenHeading(title = "Read text")
    PreviewStageBadge()
    StatusCard(title = "Read preview ready (no OCR yet)", body = state.statusMessage)
    PrimaryActionButton(
        label = "Play simulated sentence",
        iconRes = R.drawable.ic_play,
        enabled = state.tasksEnabled,
        onClick = onStartSimulatedRead,
    )
    BackHomeButton(onClick = onBackToHome)
    CameraStatusSection(
        cameraError = state.cameraError,
        frameHealth = null,
        surfaceRequest = surfaceRequest,
        onRetryCameraBind = onRetryCameraBind,
    )
}

@Composable
private fun ReadPlaybackScreen(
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
    PreviewStageBadge()
    StatusCard(
        title = playbackTitle(state.playbackPhase, isFind = false),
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
            enabled = state.tasksEnabled,
            onClick = onPlayAgain,
        )
    }
    StopActionButton(
        subtitle = "Stops speech and returns to Read ready",
        onClick = onStop,
    )
    BackHomeButton(onClick = onBackToHome)
    CameraStatusSection(
        cameraError = state.cameraError,
        frameHealth = null,
        surfaceRequest = surfaceRequest,
        onRetryCameraBind = onRetryCameraBind,
    )
}

@Composable
private fun CameraStatusSection(
    cameraError: String?,
    frameHealth: FrameHealthSnapshot?,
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

    if (frameHealth != null) {
        val label = when (frameHealth.health) {
            FrameHealthStatus.USABLE -> "Image lighting usable"
            FrameHealthStatus.TOO_DARK -> "Image too dark."
            FrameHealthStatus.UNCLEAR_OR_BLOCKED -> "Image unclear."
            FrameHealthStatus.INVALID -> "Frame check unavailable"
        }
        val details =
            "Upright ${frameHealth.uprightWidth}x${frameHealth.uprightHeight} · rotation ${frameHealth.rotationDegrees}° · frames ${frameHealth.framesAnalyzed}/${frameHealth.framesReleased} released"
        StatusCard(title = label, body = details)
    }

    CameraPreviewPanel(surfaceRequest = surfaceRequest)
}

@Composable
private fun CameraPreviewPanel(surfaceRequest: SurfaceRequest?) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(3f / 4f)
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
                contentScale = ContentScale.Crop,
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
private fun PreviewStageBadge() {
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
            text = stringResource(R.string.week3_badge),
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

private fun playbackTitle(phase: PlaybackPhase, isFind: Boolean): String {
    return when (phase) {
        PlaybackPhase.NONE -> if (isFind) "Find idle" else "Read idle"
        PlaybackPhase.WAITING_QUIET_DELAY -> "Preparing speech"
        PlaybackPhase.SPEAKING -> if (isFind) "Speaking offline check cue" else "Speaking simulated sentence"
        PlaybackPhase.COMPLETED -> "Playback finished"
        PlaybackPhase.ERROR -> "Playback error"
    }
}
