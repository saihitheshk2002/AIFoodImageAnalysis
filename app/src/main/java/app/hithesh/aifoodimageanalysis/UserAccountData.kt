package app.hithesh.aifoodimageanalysis

import android.content.Context
import androidx.core.content.edit

const val PREFS_NAME = "nutrition_app_prefs"

fun saveUserSession(
    context: Context,
    uid: String,
    profile: Map<String, Any>
) {
    context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        .edit {
            putBoolean("is_logged_in", true)
                .putString("uid", uid)
                .putString("name", profile["name"] as? String)
                .putString("email", profile["email"] as? String)
                .putInt("age", (profile["age"] as? Number)?.toInt() ?: 0)
                .putFloat("height_cm", (profile["heightCm"] as? Number)?.toFloat() ?: 0f)
                .putFloat("weight_kg", (profile["weightKg"] as? Number)?.toFloat() ?: 0f)
                .putString("activity_level", profile["activityLevel"] as? String)
                .putString("goal", profile["goal"] as? String)
        }
}

fun clearUserSession(context: Context) {
    context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        .edit {
            clear()
        }
}