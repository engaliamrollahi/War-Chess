package com.example.data

import android.content.Context
import android.util.Log
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import com.google.android.play.core.appupdate.AppUpdateInfo
import com.google.android.play.core.appupdate.AppUpdateManager
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.appupdate.AppUpdateOptions
import com.google.android.play.core.install.InstallStateUpdatedListener
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.InstallStatus
import com.google.android.play.core.install.model.UpdateAvailability
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

private const val TAG = "PlayUpdateManager"

sealed interface PlayUpdateUiState {
    data object Idle : PlayUpdateUiState
    data object Checking : PlayUpdateUiState
    data object UpToDate : PlayUpdateUiState
    data class UpdateAvailable(
        val availableVersionCode: Int,
        val info: AppUpdateInfo
    ) : PlayUpdateUiState

    data class Downloading(val progressPercent: Int) : PlayUpdateUiState
    data object ReadyToInstall : PlayUpdateUiState
    data class Unavailable(val reason: String) : PlayUpdateUiState
}

class PlayUpdateManager(context: Context) {
    private val appUpdateManager: AppUpdateManager =
        AppUpdateManagerFactory.create(context.applicationContext)

    private val _state = MutableStateFlow<PlayUpdateUiState>(PlayUpdateUiState.Idle)
    val state: StateFlow<PlayUpdateUiState> = _state.asStateFlow()

    private val installListener = InstallStateUpdatedListener { installState ->
        when (installState.installStatus()) {
            InstallStatus.DOWNLOADING -> {
                val downloaded = installState.bytesDownloaded()
                val total = installState.totalBytesToDownload().coerceAtLeast(1L)
                val pct = ((downloaded * 100L) / total).toInt().coerceIn(0, 100)
                _state.value = PlayUpdateUiState.Downloading(pct)
            }
            InstallStatus.DOWNLOADED -> {
                _state.value = PlayUpdateUiState.ReadyToInstall
            }
            InstallStatus.FAILED, InstallStatus.CANCELED -> {
                _state.value = PlayUpdateUiState.Unavailable(
                    "دریافت آپدیت کم‌حجم متوقف شد. بعداً دوباره تلاش کنید."
                )
            }
            else -> Unit
        }
    }

    fun registerListener() {
        try {
            appUpdateManager.registerListener(installListener)
        } catch (e: Exception) {
            Log.w(TAG, "Unable to register Play update listener", e)
        }
    }

    fun unregisterListener() {
        try {
            appUpdateManager.unregisterListener(installListener)
        } catch (e: Exception) {
            Log.w(TAG, "Unable to unregister Play update listener", e)
        }
    }

    fun checkForLightweightUpdate(userInitiated: Boolean = false) {
        if (userInitiated) {
            _state.value = PlayUpdateUiState.Checking
        }
        try {
            appUpdateManager.appUpdateInfo
                .addOnSuccessListener { info ->
                    when {
                        info.installStatus() == InstallStatus.DOWNLOADED -> {
                            _state.value = PlayUpdateUiState.ReadyToInstall
                        }
                        info.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE &&
                            info.isUpdateTypeAllowed(AppUpdateType.FLEXIBLE) -> {
                            _state.value = PlayUpdateUiState.UpdateAvailable(
                                availableVersionCode = info.availableVersionCode(),
                                info = info
                            )
                        }
                        info.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE &&
                            info.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE) -> {
                            _state.value = PlayUpdateUiState.UpdateAvailable(
                                availableVersionCode = info.availableVersionCode(),
                                info = info
                            )
                        }
                        else -> {
                            if (userInitiated) {
                                _state.value = PlayUpdateUiState.UpToDate
                            }
                        }
                    }
                }
                .addOnFailureListener { error ->
                    Log.w(TAG, "Play Store update check unavailable", error)
                    if (userInitiated) {
                        _state.value = PlayUpdateUiState.Unavailable(
                            "سرویس آپدیت گوگل پلی روی این دستگاه در دسترس نیست (محیط توسعه/نصب مستقیم)."
                        )
                    }
                }
        } catch (e: Exception) {
            Log.w(TAG, "Play update manager invocation failed", e)
            if (userInitiated) {
                _state.value = PlayUpdateUiState.Unavailable(
                    "بررسی آپدیت گوگل پلی امکان‌پذیر نشد."
                )
            }
        }
    }

    fun startFlexibleUpdate(
        info: AppUpdateInfo,
        launcher: ActivityResultLauncher<IntentSenderRequest>
    ) {
        try {
            val type = if (info.isUpdateTypeAllowed(AppUpdateType.FLEXIBLE)) {
                AppUpdateType.FLEXIBLE
            } else {
                AppUpdateType.IMMEDIATE
            }
            appUpdateManager.startUpdateFlowForResult(
                info,
                launcher,
                AppUpdateOptions.newBuilder(type).build()
            )
        } catch (e: Exception) {
            Log.e(TAG, "Failed to launch Play In-App Update flow", e)
            _state.value = PlayUpdateUiState.Unavailable(
                "خطا در شروع آپدیت کم‌حجم گوگل پلی."
            )
        }
    }

    fun completeUpdate() {
        try {
            appUpdateManager.completeUpdate()
        } catch (e: Exception) {
            Log.e(TAG, "Failed to complete Play update", e)
        }
    }
}
