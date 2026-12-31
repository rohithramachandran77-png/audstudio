package com.audstudio.app

import android.app.Application
import android.net.Uri
import com.audstudio.app.audio.AudStudioService
import com.audstudio.app.audio.StudioPlayerEngine
import com.audstudio.app.audio.SystemFxController
import com.audstudio.app.data.SettingsStore
import com.audstudio.app.model.CustomPreset
import com.audstudio.app.model.DspSettings
import com.audstudio.app.model.EngineTelemetry
import com.audstudio.app.model.StudioMode
import com.audstudio.app.model.StudioPresets
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

class AudStudioApp : Application() {

    lateinit var store: SettingsStore
        private set
    lateinit var systemFx: SystemFxController
        private set
    lateinit var player: StudioPlayerEngine
        private set

    private val _settingsFlow = MutableStateFlow(DspSettings())
    val settingsFlow: StateFlow<DspSettings> = _settingsFlow.asStateFlow()

    private val _customPresetsFlow = MutableStateFlow<List<CustomPreset>>(emptyList())
    val customPresetsFlow: StateFlow<List<CustomPreset>> = _customPresetsFlow.asStateFlow()

    private val _telemetryTick = MutableStateFlow(0L)
    val telemetryTick: StateFlow<Long> = _telemetryTick.asStateFlow()

    override fun onCreate() {
        super.onCreate()
        store = SettingsStore(this)
        systemFx = SystemFxController()
        player = StudioPlayerEngine(this) { notifyStateChanged() }

        val saved = store.loadSettings()
        _settingsFlow.value = saved
        _customPresetsFlow.value = store.loadCustomPresets()
        player.updateSettings(saved)
        systemFx.applySettings(saved)
    }

    fun updateSettings(newSettings: DspSettings) {
        _settingsFlow.value = newSettings
        store.saveSettings(newSettings)
        player.updateSettings(newSettings)
        systemFx.applySettings(newSettings)
        notifyStateChanged()
    }

    fun applyMode(mode: StudioMode) {
        val cur = _settingsFlow.value
        updateSettings(
            cur.copy(
                activeModeId = mode.id,
                eqBandsDb = mode.eqBandsDb,
                revealDetail = mode.revealDetail,
                harmonicExciter = mode.harmonicExciter,
                transientClarity = mode.transientClarity,
                sideDetailBoost = mode.sideDetailBoost,
                stereoWidth = mode.stereoWidth,
                roomReflections = mode.roomReflections,
                crossfeed = mode.crossfeed,
                bassPunch = mode.bassPunch,
                preAmpDb = mode.preAmpDb
            )
        )
    }

    fun updateEqBand(index: Int, gainDb: Float) {
        val cur = _settingsFlow.value
        val next = cur.eqBandsDb.toMutableList()
        if (index in next.indices) {
            next[index] = gainDb.coerceIn(-12f, 12f)
            updateSettings(cur.copy(activeModeId = "custom", eqBandsDb = next))
        }
    }

    fun resetEqFlat() {
        val cur = _settingsFlow.value
        updateSettings(
            cur.copy(
                activeModeId = "custom",
                eqBandsDb = List(10) { 0f },
                preAmpDb = 0f
            )
        )
    }

    fun saveCustomPreset(name: String) {
        val clean = name.trim().ifEmpty { "Preset ${_customPresetsFlow.value.size + 1}" }
        val s = _settingsFlow.value
        val preset = CustomPreset(
            id = UUID.randomUUID().toString(),
            name = clean,
            eqBandsDb = s.eqBandsDb,
            revealDetail = s.revealDetail,
            harmonicExciter = s.harmonicExciter,
            transientClarity = s.transientClarity,
            sideDetailBoost = s.sideDetailBoost,
            stereoWidth = s.stereoWidth,
            roomReflections = s.roomReflections,
            crossfeed = s.crossfeed,
            bassPunch = s.bassPunch,
            preAmpDb = s.preAmpDb
        )
        val updated = listOf(preset) + _customPresetsFlow.value
        _customPresetsFlow.value = updated
        store.saveCustomPresets(updated)
    }

    fun applyCustomPreset(preset: CustomPreset) {
        val cur = _settingsFlow.value
        updateSettings(
            cur.copy(
                activeModeId = "custom",
                eqBandsDb = preset.eqBandsDb,
                revealDetail = preset.revealDetail,
                harmonicExciter = preset.harmonicExciter,
                transientClarity = preset.transientClarity,
                sideDetailBoost = preset.sideDetailBoost,
                stereoWidth = preset.stereoWidth,
                roomReflections = preset.roomReflections,
                crossfeed = preset.crossfeed,
                bassPunch = preset.bassPunch,
                preAmpDb = preset.preAmpDb
            )
        )
    }

    fun deleteCustomPreset(id: String) {
        val updated = _customPresetsFlow.value.filterNot { it.id == id }
        _customPresetsFlow.value = updated
        store.saveCustomPresets(updated)
    }

    fun startDemoPlayback() {
        runCatching { AudStudioService.ensureStarted(this) }
        player.playDemo()
        notifyStateChanged()
    }

    fun playAudioUri(uri: Uri) {
        runCatching { AudStudioService.ensureStarted(this) }
        player.loadAndPlayUri(uri)
        notifyStateChanged()
    }

    fun toggleSystemFxService(enabled: Boolean) {
        val next = _settingsFlow.value.copy(systemFxEnabled = enabled)
        updateSettings(next)
        if (enabled) {
            runCatching { AudStudioService.ensureStarted(this) }
        }
    }

    fun snapshotTelemetry(): EngineTelemetry {
        val dsp = player.dspEngine
        val specCopy = dsp.spectrumBands.copyOf()
        return EngineTelemetry(
            spectrum = specCopy,
            peakLeft = dsp.peakLeft,
            peakRight = dsp.peakRight,
            rmsDb = dsp.rmsDb,
            stereoCorrelation = dsp.stereoCorrelation,
            sideEnergy = dsp.sideEnergy,
            gainReductionDb = dsp.gainReductionDb,
            isPlaying = player.isPlaying,
            positionMs = player.currentPositionMs(),
            durationMs = player.durationMs,
            sampleRateHz = player.sampleRateHz,
            trackTitle = player.trackTitle,
            trackSubtitle = player.trackSubtitle,
            isDemoTrack = player.isDemoTrack,
            systemFxStatus = systemFx.statusText,
            systemFxBackend = systemFx.activeBackend,
            activeSessionCount = systemFx.sessionCount(),
            lastSessionPackage = systemFx.lastPackage,
            errorMessage = player.errorMessage
        )
    }

    fun notifyStateChanged() {
        _telemetryTick.value = System.nanoTime()
    }

    fun activeModeLabel(): String {
        val id = _settingsFlow.value.activeModeId
        return StudioPresets.findMode(id)?.shortLabel ?: "CUSTOM"
    }
}
