package dev.drishti.app.camera

enum class CameraPermissionStatus {
    UNKNOWN,
    GRANTED,
    DENIED_CAN_RETRY,
    DENIED_PERMANENTLY,
}

enum class CameraPermissionAction {
    NONE,
    REQUEST_SYSTEM_PROMPT,
    SHOW_RETRY_RATIONALE,
    SHOW_OPEN_SETTINGS,
}

data class CameraPermissionState(
    val status: CameraPermissionStatus = CameraPermissionStatus.UNKNOWN,
    val promptCountThisEntry: Int = 0,
    val pendingAction: CameraPermissionAction = CameraPermissionAction.NONE,
)

/**
 * Pure-Kotlin state machine enforcing non-looping camera permission recovery (CAM-1).
 *
 * Guarantees:
 * - Entering a camera task requests permission automatically at most once if never asked before.
 * - Resume after denial or Settings never auto-fires the system prompt in a loop.
 * - Permanent denial routes to Open Settings instead of re-prompting.
 */
object CameraPermissionPolicy {

    fun onEnterCameraTask(
        isGranted: Boolean,
        shouldShowRationale: Boolean,
        hasAskedBefore: Boolean,
    ): CameraPermissionState {
        return when {
            isGranted -> CameraPermissionState(
                status = CameraPermissionStatus.GRANTED,
                promptCountThisEntry = 0,
                pendingAction = CameraPermissionAction.NONE,
            )

            !hasAskedBefore -> CameraPermissionState(
                status = CameraPermissionStatus.UNKNOWN,
                promptCountThisEntry = 0,
                pendingAction = CameraPermissionAction.REQUEST_SYSTEM_PROMPT,
            )

            shouldShowRationale -> CameraPermissionState(
                status = CameraPermissionStatus.DENIED_CAN_RETRY,
                promptCountThisEntry = 0,
                pendingAction = CameraPermissionAction.SHOW_RETRY_RATIONALE,
            )

            else -> CameraPermissionState(
                status = CameraPermissionStatus.DENIED_PERMANENTLY,
                promptCountThisEntry = 0,
                pendingAction = CameraPermissionAction.SHOW_OPEN_SETTINGS,
            )
        }
    }

    fun onPromptLaunched(current: CameraPermissionState): CameraPermissionState {
        return current.copy(
            promptCountThisEntry = current.promptCountThisEntry + 1,
            pendingAction = CameraPermissionAction.NONE,
        )
    }

    fun onSystemPromptResult(
        current: CameraPermissionState,
        isGranted: Boolean,
        shouldShowRationale: Boolean,
    ): CameraPermissionState {
        return when {
            isGranted -> current.copy(
                status = CameraPermissionStatus.GRANTED,
                pendingAction = CameraPermissionAction.NONE,
            )

            shouldShowRationale -> current.copy(
                status = CameraPermissionStatus.DENIED_CAN_RETRY,
                pendingAction = CameraPermissionAction.SHOW_RETRY_RATIONALE,
            )

            else -> current.copy(
                status = CameraPermissionStatus.DENIED_PERMANENTLY,
                pendingAction = CameraPermissionAction.SHOW_OPEN_SETTINGS,
            )
        }
    }

    fun onUserRetry(
        current: CameraPermissionState,
        isGranted: Boolean,
    ): CameraPermissionState {
        if (isGranted) {
            return current.copy(
                status = CameraPermissionStatus.GRANTED,
                pendingAction = CameraPermissionAction.NONE,
            )
        }
        return if (current.status == CameraPermissionStatus.DENIED_PERMANENTLY) {
            current.copy(pendingAction = CameraPermissionAction.SHOW_OPEN_SETTINGS)
        } else {
            current.copy(pendingAction = CameraPermissionAction.REQUEST_SYSTEM_PROMPT)
        }
    }

    /**
     * Rechecks permission on Activity resume without auto-triggering the system dialog (CAM-1).
     */
    fun onResumeRecheck(
        current: CameraPermissionState,
        isGranted: Boolean,
        shouldShowRationale: Boolean,
        hasAskedBefore: Boolean,
    ): CameraPermissionState {
        if (isGranted) {
            return current.copy(
                status = CameraPermissionStatus.GRANTED,
                pendingAction = CameraPermissionAction.NONE,
            )
        }
        return when {
            !hasAskedBefore -> current.copy(
                status = CameraPermissionStatus.UNKNOWN,
                pendingAction = CameraPermissionAction.SHOW_RETRY_RATIONALE,
            )

            shouldShowRationale -> current.copy(
                status = CameraPermissionStatus.DENIED_CAN_RETRY,
                pendingAction = CameraPermissionAction.SHOW_RETRY_RATIONALE,
            )

            else -> current.copy(
                status = CameraPermissionStatus.DENIED_PERMANENTLY,
                pendingAction = CameraPermissionAction.SHOW_OPEN_SETTINGS,
            )
        }
    }
}
