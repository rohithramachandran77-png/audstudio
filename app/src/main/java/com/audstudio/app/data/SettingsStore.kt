package com.audstudio.app.data

import android.content.Context
import com.audstudio.app.model.CustomPreset
import com.audstudio.app.model.DspSettings
import org.json.JSONArray
import org.json.JSONObject

class SettingsStore(context: Context) {

    private val prefs = context.getSharedPreferences("audstudio_prefs", Context.MODE_PRIVATE)

    fun loadSettings(): DspSettings {
        // Automatically migrate v1.x installs to clean v2.0 Atmos Cinema tuning on first launch
        val savedVer = prefs.getInt(KEY_SCHEMA_VERSION, 1)
        if (savedVer < CURRENT_SCHEMA_VERSION) {
            val upgraded = DspSettings()
            saveSettings(upgraded)
            return upgraded
        }

        val raw = prefs.getString(KEY_SETTINGS, null) ?: return DspSettings()
        return try {
            val j = JSONObject(raw)
            val defaults = DspSettings()
            val bands = mutableListOf<Float>()
            val arr = j.optJSONArray("eqBandsDb")
            if (arr != null && arr.length() == 10) {
                for (i in 0 until 10) bands.add(arr.optDouble(i, 0.0).toFloat())
            } else {
                bands.addAll(defaults.eqBandsDb)
            }
            DspSettings(
                masterEnabled = j.optBoolean("masterEnabled", true),
                systemFxEnabled = j.optBoolean("systemFxEnabled", true),
                legacyGlobalMix = j.optBoolean("legacyGlobalMix", true),
                atmosSpatialEnabled = j.optBoolean("atmosSpatialEnabled", true),
                activeModeId = j.optString("activeModeId", defaults.activeModeId),
                activeEarbudProfileId = j.optString("activeEarbudProfileId", defaults.activeEarbudProfileId),
                activeLightThemeId = j.optString("activeLightThemeId", defaults.activeLightThemeId),
                lightingEnabled = j.optBoolean("lightingEnabled", true),
                preAmpDb = j.optDouble("preAmpDb", defaults.preAmpDb.toDouble()).toFloat(),
                autoHeadroom = j.optBoolean("autoHeadroom", true),
                masterIntensity = j.optDouble("masterIntensity", defaults.masterIntensity.toDouble()).toFloat(),
                eqBandsDb = bands,
                revealDetail = j.optDouble("revealDetail", defaults.revealDetail.toDouble()).toFloat(),
                harmonicExciter = j.optDouble("harmonicExciter", defaults.harmonicExciter.toDouble()).toFloat(),
                transientClarity = j.optDouble("transientClarity", defaults.transientClarity.toDouble()).toFloat(),
                sideDetailBoost = j.optDouble("sideDetailBoost", defaults.sideDetailBoost.toDouble()).toFloat(),
                atmosImmersion = j.optDouble("atmosImmersion", defaults.atmosImmersion.toDouble()).toFloat(),
                stereoWidth = j.optDouble("stereoWidth", defaults.stereoWidth.toDouble()).toFloat(),
                roomReflections = j.optDouble("roomReflections", defaults.roomReflections.toDouble()).toFloat(),
                crossfeed = j.optDouble("crossfeed", defaults.crossfeed.toDouble()).toFloat(),
                bassPunch = j.optDouble("bassPunch", defaults.bassPunch.toDouble()).toFloat(),
                limiterCeilingDb = j.optDouble("limiterCeilingDb", defaults.limiterCeilingDb.toDouble()).toFloat()
            )
        } catch (_: Exception) {
            DspSettings()
        }
    }

    fun saveSettings(s: DspSettings) {
        val eqArr = JSONArray()
        s.eqBandsDb.forEach { eqArr.put(it.toDouble()) }
        val j = JSONObject().apply {
            put("masterEnabled", s.masterEnabled)
            put("systemFxEnabled", s.systemFxEnabled)
            put("legacyGlobalMix", s.legacyGlobalMix)
            put("atmosSpatialEnabled", s.atmosSpatialEnabled)
            put("activeModeId", s.activeModeId)
            put("activeEarbudProfileId", s.activeEarbudProfileId)
            put("activeLightThemeId", s.activeLightThemeId)
            put("lightingEnabled", s.lightingEnabled)
            put("preAmpDb", s.preAmpDb.toDouble())
            put("autoHeadroom", s.autoHeadroom)
            put("masterIntensity", s.masterIntensity.toDouble())
            put("eqBandsDb", eqArr)
            put("revealDetail", s.revealDetail.toDouble())
            put("harmonicExciter", s.harmonicExciter.toDouble())
            put("transientClarity", s.transientClarity.toDouble())
            put("sideDetailBoost", s.sideDetailBoost.toDouble())
            put("atmosImmersion", s.atmosImmersion.toDouble())
            put("stereoWidth", s.stereoWidth.toDouble())
            put("roomReflections", s.roomReflections.toDouble())
            put("crossfeed", s.crossfeed.toDouble())
            put("bassPunch", s.bassPunch.toDouble())
            put("limiterCeilingDb", s.limiterCeilingDb.toDouble())
        }
        prefs.edit()
            .putInt(KEY_SCHEMA_VERSION, CURRENT_SCHEMA_VERSION)
            .putString(KEY_SETTINGS, j.toString())
            .apply()
    }

    fun loadCustomPresets(): List<CustomPreset> {
        val raw = prefs.getString(KEY_PRESETS, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val j = arr.getJSONObject(i)
                    val eqArr = j.optJSONArray("eqBandsDb")
                    val bands = List(10) { idx ->
                        eqArr?.optDouble(idx, 0.0)?.toFloat() ?: 0f
                    }
                    add(
                        CustomPreset(
                            id = j.optString("id", "preset_$i"),
                            name = j.optString("name", "Custom $i"),
                            eqBandsDb = bands,
                            revealDetail = j.optDouble("revealDetail", 0.55).toFloat(),
                            harmonicExciter = j.optDouble("harmonicExciter", 0.42).toFloat(),
                            transientClarity = j.optDouble("transientClarity", 0.40).toFloat(),
                            sideDetailBoost = j.optDouble("sideDetailBoost", 0.55).toFloat(),
                            stereoWidth = j.optDouble("stereoWidth", 1.48).toFloat(),
                            roomReflections = j.optDouble("roomReflections", 0.44).toFloat(),
                            crossfeed = j.optDouble("crossfeed", 0.36).toFloat(),
                            bassPunch = j.optDouble("bassPunch", 0.48).toFloat(),
                            preAmpDb = j.optDouble("preAmpDb", 0.0).toFloat(),
                            masterIntensity = j.optDouble("masterIntensity", 1.0).toFloat(),
                            atmosImmersion = j.optDouble("atmosImmersion", 0.68).toFloat()
                        )
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun saveCustomPresets(presets: List<CustomPreset>) {
        val arr = JSONArray()
        presets.forEach { p ->
            val eqArr = JSONArray()
            p.eqBandsDb.forEach { eqArr.put(it.toDouble()) }
            arr.put(JSONObject().apply {
                put("id", p.id)
                put("name", p.name)
                put("eqBandsDb", eqArr)
                put("revealDetail", p.revealDetail.toDouble())
                put("harmonicExciter", p.harmonicExciter.toDouble())
                put("transientClarity", p.transientClarity.toDouble())
                put("sideDetailBoost", p.sideDetailBoost.toDouble())
                put("stereoWidth", p.stereoWidth.toDouble())
                put("roomReflections", p.roomReflections.toDouble())
                put("crossfeed", p.crossfeed.toDouble())
                put("bassPunch", p.bassPunch.toDouble())
                put("preAmpDb", p.preAmpDb.toDouble())
                put("masterIntensity", p.masterIntensity.toDouble())
                put("atmosImmersion", p.atmosImmersion.toDouble())
            })
        }
        prefs.edit().putString(KEY_PRESETS, arr.toString()).apply()
    }

    companion object {
        private const val CURRENT_SCHEMA_VERSION = 3
        private const val KEY_SCHEMA_VERSION = "settings_schema_version"
        private const val KEY_SETTINGS = "dsp_settings_v1"
        private const val KEY_PRESETS = "custom_presets_v1"
    }
}
