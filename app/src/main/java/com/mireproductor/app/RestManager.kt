package com.mireproductor.app

import android.content.Context

object RestManager {
    private const val PREFS_NAME = "rest_prefs"
    private const val KEY_END_TIME = "rest_end_time"

    fun setRestTime(context: Context, minutes: Int) {
        val endTime = System.currentTimeMillis() + (minutes * 60 * 1000)
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putLong(KEY_END_TIME, endTime)
            .apply()
    }

    fun getRemainingTime(context: Context): Long {
        val endTime = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getLong(KEY_END_TIME, 0)
        val now = System.currentTimeMillis()
        return if (endTime > now) endTime - now else 0
    }

    fun cancelRest(context: Context) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putLong(KEY_END_TIME, 0)
            .apply()
    }
}
