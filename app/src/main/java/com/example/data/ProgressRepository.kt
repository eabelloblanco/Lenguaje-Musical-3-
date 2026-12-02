package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class StudentProgress(
    val completedIds: Set<String> = emptySet(),
    val favoriteIds: Set<String> = emptySet(),
    val dailyActivity: Map<String, Int> = emptyMap(),
    val examsCompleted: Int = 0,
    val lastExamScoreOutOfTen: Float? = null,
    val bestExamScoreOutOfTen: Float? = null,
    val customLogoVersion: Int = 0,
    val hasCustomLogo: Boolean = false
)

/**
 * Device-local persistence equivalent to browser localStorage using Android SharedPreferences
 * plus private internal file storage for the optional custom CPM Palencia center logo.
 */
class ProgressRepository(private val context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val logoFile = File(context.filesDir, LOGO_FILENAME)
    private val dateFormatter = SimpleDateFormat("yyyy-MM-dd", Locale.US)

    companion object {
        private const val PREFS_NAME = "solfeo_3ee_cpm_palencia_storage"
        private const val KEY_COMPLETED = "completed_ids"
        private const val KEY_FAVORITES = "favorite_ids"
        private const val KEY_DAILY_JSON = "daily_activity_json"
        private const val KEY_EXAMS_COUNT = "exams_completed"
        private const val KEY_LAST_EXAM = "last_exam_score"
        private const val KEY_BEST_EXAM = "best_exam_score"
        private const val KEY_LOGO_VERSION = "custom_logo_version"
        private const val LOGO_FILENAME = "cpm_palencia_logo.png"
    }

    fun load(): StudentProgress {
        val completed = prefs.getStringSet(KEY_COMPLETED, emptySet())?.toSet() ?: emptySet()
        val favorites = prefs.getStringSet(KEY_FAVORITES, emptySet())?.toSet() ?: emptySet()
        val daily = parseDailyJson(prefs.getString(KEY_DAILY_JSON, "{}") ?: "{}")
        val examsCount = prefs.getInt(KEY_EXAMS_COUNT, 0)
        val lastExam = if (prefs.contains(KEY_LAST_EXAM)) prefs.getFloat(KEY_LAST_EXAM, 0f) else null
        val bestExam = if (prefs.contains(KEY_BEST_EXAM)) prefs.getFloat(KEY_BEST_EXAM, 0f) else null
        val logoVersion = prefs.getInt(KEY_LOGO_VERSION, 0)

        return StudentProgress(
            completedIds = completed,
            favoriteIds = favorites,
            dailyActivity = daily,
            examsCompleted = examsCount,
            lastExamScoreOutOfTen = lastExam,
            bestExamScoreOutOfTen = bestExam,
            customLogoVersion = logoVersion,
            hasCustomLogo = logoFile.exists() && logoFile.length() > 0L
        )
    }

    fun markCompleted(exerciseId: String): StudentProgress {
        val current = load()
        val isNew = exerciseId !in current.completedIds
        val updatedSet = current.completedIds + exerciseId
        val updatedDaily = if (isNew) incrementToday(current.dailyActivity) else current.dailyActivity
        saveSetsAndDaily(updatedSet, current.favoriteIds, updatedDaily)
        return load()
    }

    fun toggleCompleted(exerciseId: String): StudentProgress {
        val current = load()
        val adding = exerciseId !in current.completedIds
        val updatedSet = if (adding) current.completedIds + exerciseId else current.completedIds - exerciseId
        val updatedDaily = if (adding) incrementToday(current.dailyActivity) else current.dailyActivity
        saveSetsAndDaily(updatedSet, current.favoriteIds, updatedDaily)
        return load()
    }

    fun toggleFavorite(exerciseId: String): StudentProgress {
        val current = load()
        val updatedFavs = if (exerciseId in current.favoriteIds) {
            current.favoriteIds - exerciseId
        } else {
            current.favoriteIds + exerciseId
        }
        saveSetsAndDaily(current.completedIds, updatedFavs, current.dailyActivity)
        return load()
    }

    fun recordExamResult(scoreOutOfTen: Float): StudentProgress {
        val current = load()
        val updatedDaily = incrementToday(current.dailyActivity)
        val best = maxOf(current.bestExamScoreOutOfTen ?: 0f, scoreOutOfTen)
        prefs.edit()
            .putString(KEY_DAILY_JSON, serializeDailyJson(updatedDaily))
            .putInt(KEY_EXAMS_COUNT, current.examsCompleted + 1)
            .putFloat(KEY_LAST_EXAM, scoreOutOfTen)
            .putFloat(KEY_BEST_EXAM, best)
            .apply()
        return load()
    }

    fun saveCustomLogoFromUri(uri: Uri): StudentProgress {
        runCatching {
            val rawBitmap = context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream)
            } ?: return load()

            // Resize safely to max 360px keeping aspect ratio so UI and Print remain crisp & light
            val maxDim = 360
            val scale = minOf(1f, maxDim.toFloat() / maxOf(rawBitmap.width, rawBitmap.height).coerceAtLeast(1))
            val scaled = if (scale < 1f) {
                Bitmap.createScaledBitmap(
                    rawBitmap,
                    (rawBitmap.width * scale).toInt().coerceAtLeast(1),
                    (rawBitmap.height * scale).toInt().coerceAtLeast(1),
                    true
                )
            } else {
                rawBitmap
            }

            FileOutputStream(logoFile).use { out ->
                scaled.compress(Bitmap.CompressFormat.PNG, 95, out)
            }
            if (scaled !== rawBitmap) scaled.recycle()
            rawBitmap.recycle()

            val nextVersion = prefs.getInt(KEY_LOGO_VERSION, 0) + 1
            prefs.edit().putInt(KEY_LOGO_VERSION, nextVersion).apply()
        }
        return load()
    }

    fun clearCustomLogo(): StudentProgress {
        runCatching { if (logoFile.exists()) logoFile.delete() }
        val nextVersion = prefs.getInt(KEY_LOGO_VERSION, 0) + 1
        prefs.edit().putInt(KEY_LOGO_VERSION, nextVersion).apply()
        return load()
    }

    fun loadCustomLogoBitmap(): Bitmap? {
        if (!logoFile.exists() || logoFile.length() == 0L) return null
        return runCatching { BitmapFactory.decodeFile(logoFile.absolutePath) }.getOrNull()
    }

    fun loadCustomLogoDataUri(): String? {
        val bmp = loadCustomLogoBitmap() ?: return null
        return runCatching {
            val out = ByteArrayOutputStream()
            bmp.compress(Bitmap.CompressFormat.PNG, 92, out)
            bmp.recycle()
            "data:image/png;base64," + Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
        }.getOrNull()
    }

    fun recentDaysSeries(daysCount: Int, daily: Map<String, Int>): List<Pair<String, Int>> {
        val cal = Calendar.getInstance()
        val result = ArrayList<Pair<String, Int>>(daysCount)
        cal.add(Calendar.DAY_OF_YEAR, -(daysCount - 1))
        val shortLabelFmt = SimpleDateFormat("dd/MM", Locale.getDefault())
        for (i in 0 until daysCount) {
            val key = dateFormatter.format(cal.time)
            val label = shortLabelFmt.format(cal.time)
            result.add(label to (daily[key] ?: 0))
            cal.add(Calendar.DAY_OF_YEAR, 1)
        }
        return result
    }

    private fun incrementToday(daily: Map<String, Int>): Map<String, Int> {
        val today = dateFormatter.format(Date())
        val next = daily.toMutableMap()
        next[today] = (next[today] ?: 0) + 1
        return next
    }

    private fun saveSetsAndDaily(
        completed: Set<String>,
        favorites: Set<String>,
        daily: Map<String, Int>
    ) {
        prefs.edit()
            .putStringSet(KEY_COMPLETED, completed)
            .putStringSet(KEY_FAVORITES, favorites)
            .putString(KEY_DAILY_JSON, serializeDailyJson(daily))
            .apply()
    }

    private fun parseDailyJson(raw: String): Map<String, Int> {
        val map = mutableMapOf<String, Int>()
        runCatching {
            val obj = JSONObject(raw)
            val keys = obj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                map[k] = obj.optInt(k, 0)
            }
        }
        return map
    }

    private fun serializeDailyJson(map: Map<String, Int>): String {
        val obj = JSONObject()
        map.forEach { (k, v) -> obj.put(k, v) }
        return obj.toString()
    }
}
