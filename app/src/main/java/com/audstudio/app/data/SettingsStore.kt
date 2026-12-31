package com.audstudio.app.data

import android.content.Context
import com.audstudio.app.model.CustomPreset
import com.audstudio.app.model.DspSettings
import org.json.JSONArray
import org.json.JSONObject

class SettingsStore(context: Context) {

    private val prefs = context.getSharedPreferences("audstudio_prefs", Context.MODE_PRIVATE)

    fun loadSettings(): DspSettings {
        val raw = prefs.getString(KEY_SETTINGS, null) ?: return DspSettings()
        return try {
            val j = JSONObject(raw)
            val bands = mutableListOf<Float>()
            val arr = j.optJSONArray("eqBandsDb")
            if (arr != null && arr.length() == 10) {
                for (i in 0 until 10) bands.add(arr.optDouble(i, 0.0).toFloat())
            } else {
                bands.addAll(DspSettings().eqBandsDb)
            }
            DspSettings(
                masterEnabled = j.optBoolean("masterEnabled", true),
                systemFxEnabled = j.optBoolean("systemFxEnabled", true),
                legacyGlobalMix = j.optBoolean("legacyGlobalMix", true),
                activeModeId = j.optString("activeModeId", "hidden_detail"),
                activeEarbudProfileId = j.optString("activeEarbudProfileId", "mid_range"),
                preAmpDb = j.optDouble("preAmpDb", -2.5).toFloat(),
                autoHeadroom = j.optBoolean("autoHeadroom", true),
                eqBandsDb = bands,
                revealDetail = j.optDouble("revealDetail", 0.72).toFloat(),
                harmonicExciter = j.optDouble("harmonicExciter", 0.56).toFloat(),
                transientClarity = j.optDouble("transientClarity", 0.48).toFloat(),
                sideDetailBoost = j.optDouble("sideDetailBoost", 0.62).toFloat(),
                stereoWidth = j.optDouble("stereoWidth", 1.42).toFloat(),
                roomReflections = j.optDouble("roomReflections", 0.34).toFloat(),
                crossfeed = j.optDouble("crossfeed", 0.28).toFloat(),
                bassPunch = j.optDouble("bassPunch", 0.28).toFloat(),
                limiterCeilingDb = j.optDouble("limiterCeilingDb", -0.5).toFloat()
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
            put("activeModeId", s.activeModeId)
            put("activeEarbudProfileId", s.activeEarbudProfileId)
            put("preAmpDb", s.preAmpDb.toDouble())
            put("autoHeadroom", s.autoHeadroom)
            put("eqBandsDb", eqArr)
            put("revealDetail", s.revealDetail.toDouble())
            put("harmonicExciter", s.harmonicExciter.toDouble())
            put("transientClarity", s.transientClarity.toDouble())
            put("sideDetailBoost", s.sideDetailBoost.toDouble())
            put("stereoWidth", s.stereoWidth.toDouble())
            put("roomReflections", s.roomReflections.toDouble())
            put("crossfeed", s.crossfeed.toDouble())
            put("bassPunch", s.bassPunch.toDouble())
            put("limiterCeilingDb", s.limiterCeilingDb.toDouble())
        }
        prefs.edit().putString(KEY_SETTINGS, j.toString()).apply()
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
                            revealDetail = j.optDouble("revealDetail", 0.5).toFloat(),
                            harmonicExciter = j.optDouble("harmonicExciter", 0.4).toFloat(),
                            transientClarity = j.optDouble("transientClarity", 0.3).toFloat(),
                            sideDetailBoost = j.optDouble("sideDetailBoost", 0.4).toFloat(),
                            stereoWidth = j.optDouble("stereoWidth", 1.25).toFloat(),
                            roomReflections = j.optDouble("roomReflections", 0.25).toFloat(),
                            crossfeed = j.optDouble("crossfeed", 0.25).toFloat(),
                            bassPunch = j.optDouble("bassPunch", 0.2).toFloat(),
                            preAmpDb = j.optDouble("preAmpDb", -2.0).toFloat()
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
            })
        }
        prefs.edit().putString(KEY_PRESETS, arr.toString()).apply()
    }

    companion object {
        private const val KEY_SETTINGS = "dsp_settings_v1"
        private const val KEY_PRESETS = "custom_presets_v1"
    }
}
