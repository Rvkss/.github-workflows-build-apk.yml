package com.oneui95.islandlauncher

import android.content.Context

object Prefs {
    private const val NAME = "oneui95_prefs"
    private const val KEY_OFFSET = "island_offset_dp"
    private const val KEY_OVERLAY = "island_overlay_enabled"
    private const val KEY_CITY = "weather_city"
    private const val KEY_LAT = "weather_lat"
    private const val KEY_LON = "weather_lon"
    private const val KEY_TEMP = "weather_temp_cache"

    private fun sp(ctx: Context) = ctx.getSharedPreferences(NAME, Context.MODE_PRIVATE)

    fun getIslandOffsetDp(ctx: Context): Int = sp(ctx).getInt(KEY_OFFSET, 10)
    fun setIslandOffsetDp(ctx: Context, dp: Int) = sp(ctx).edit().putInt(KEY_OFFSET, dp).apply()

    fun isOverlayEnabled(ctx: Context): Boolean = sp(ctx).getBoolean(KEY_OVERLAY, false)
    fun setOverlayEnabled(ctx: Context, enabled: Boolean) = sp(ctx).edit().putBoolean(KEY_OVERLAY, enabled).apply()

    fun getCity(ctx: Context): String = sp(ctx).getString(KEY_CITY, "Kota") ?: "Kota"
    fun getLat(ctx: Context): String = sp(ctx).getString(KEY_LAT, "25.18") ?: "25.18"
    fun getLon(ctx: Context): String = sp(ctx).getString(KEY_LON, "75.86") ?: "75.86"

    fun saveWeatherLocation(ctx: Context, city: String, lat: String, lon: String) {
        sp(ctx).edit()
            .putString(KEY_CITY, city.ifBlank { "Kota" })
            .putString(KEY_LAT, lat.ifBlank { "25.18" })
            .putString(KEY_LON, lon.ifBlank { "75.86" })
            .apply()
    }

    fun getCachedTemp(ctx: Context): String = sp(ctx).getString(KEY_TEMP, "--°C") ?: "--°C"
    fun setCachedTemp(ctx: Context, temp: String) = sp(ctx).edit().putString(KEY_TEMP, temp).apply()
}
