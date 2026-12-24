package dev.drishti.app.camera

import org.junit.Assert.assertEquals
import org.junit.Test

class CameraPermissionPolicyTest {

    @Test
    fun firstEntryRequestsSystemPromptOnceAndClearsPendingActionOnLaunch() {
        val entered = CameraPermissionPolicy.onEnterCameraTask(
            isGranted = false,
            shouldShowRationale = false,
            hasAskedBefore = false,
        )
        assertEquals(CameraPermissionAction.REQUEST_SYSTEM_PROMPT, entered.pendingAction)
        assertEquals(0, entered.promptCountThisEntry)

        val launched = CameraPermissionPolicy.onPromptLaunched(entered)
        assertEquals(CameraPermissionAction.NONE, launched.pendingAction)
        assertEquals(1, launched.promptCountThisEntry)
    }

    @Test
    fun resumeAfterDenialNeverLoopsSystemPrompt() {
        val denied = CameraPermissionPolicy.onSystemPromptResult(
            current = CameraPermissionState(),
            isGranted = false,
            shouldShowRationale = true,
        )
        assertEquals(CameraPermissionStatus.DENIED_CAN_RETRY, denied.status)
        assertEquals(CameraPermissionAction.SHOW_RETRY_RATIONALE, denied.pendingAction)

        val afterResume = CameraPermissionPolicy.onResumeRecheck(
            current = denied,
            isGranted = false,
            shouldShowRationale = true,
            hasAskedBefore = true,
        )
        assertEquals(CameraPermissionStatus.DENIED_CAN_RETRY, afterResume.status)
        assertEquals(CameraPermissionAction.SHOW_RETRY_RATIONALE, afterResume.pendingAction)
    }

    @Test
    fun permanentDenialRoutesToSettingsAndRetryDoesNotLoopDialog() {
        val permanent = CameraPermissionPolicy.onSystemPromptResult(
            current = CameraPermissionState(),
            isGranted = false,
            shouldShowRationale = false,
        )
        assertEquals(CameraPermissionStatus.DENIED_PERMANENTLY, permanent.status)
        assertEquals(CameraPermissionAction.SHOW_OPEN_SETTINGS, permanent.pendingAction)

        val retryAttempt = CameraPermissionPolicy.onUserRetry(permanent, isGranted = false)
        assertEquals(CameraPermissionStatus.DENIED_PERMANENTLY, retryAttempt.status)
        assertEquals(CameraPermissionAction.SHOW_OPEN_SETTINGS, retryAttempt.pendingAction)

        val grantedInSettings = CameraPermissionPolicy.onResumeRecheck(
            current = permanent,
            isGranted = true,
            shouldShowRationale = false,
            hasAskedBefore = true,
        )
        assertEquals(CameraPermissionStatus.GRANTED, grantedInSettings.status)
        assertEquals(CameraPermissionAction.NONE, grantedInSettings.pendingAction)
    }
}
