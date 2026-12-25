package com.timeout

import android.content.Context
import android.graphics.drawable.Icon
import android.provider.Settings
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService

val TIMEOUTS = intArrayOf(15_000, 30_000, 60_000, 120_000, 300_000, 600_000)

private val ICONS = intArrayOf(
    R.drawable.ic_moon_15s, R.drawable.ic_moon_30s, R.drawable.ic_moon_1m,
    R.drawable.ic_moon_2m, R.drawable.ic_moon_5m, R.drawable.ic_moon_10m,
)

const val KEY_TILE_ENABLED = "tile_enabled"

const val KEY_TILE_ADDED = "tile_added"

val Context.prefs get() = getSharedPreferences("timeout_prefs", Context.MODE_PRIVATE)

const val KEY_PRESETS = "preset_mask" // bit i set = TIMEOUTS[i] is in the cycle

fun selectedTimeouts(mask: Int): List<Int> = TIMEOUTS.filterIndexed { i, _ -> mask and (1 shl i) != 0 }

/** The next of [presets] longer than [current], wrapping to the shortest. */
fun nextTimeout(current: Int, presets: List<Int>): Int =
    presets.firstOrNull { it > current } ?: presets[0]

class TimeoutTileService : TileService() {

    override fun onTileAdded() = setAdded(true)

    override fun onTileRemoved() = setAdded(false)

    override fun onStartListening() {
        setAdded(true) // covers tiles added before this was tracked
        refresh()
    }

    private fun setAdded(added: Boolean) = prefs.edit().putBoolean(KEY_TILE_ADDED, added).apply()

    override fun onClick() {
        if (!Settings.System.canWrite(this) || !prefs.getBoolean(KEY_TILE_ENABLED, true)) return
        val presets = selectedTimeouts(prefs.getInt(KEY_PRESETS, -1))
        Settings.System.putInt(
            contentResolver, Settings.System.SCREEN_OFF_TIMEOUT,
            nextTimeout(systemTimeout(), presets)
        )
        refresh()
    }

    private fun systemTimeout() = Settings.System.getInt(
        contentResolver, Settings.System.SCREEN_OFF_TIMEOUT, TIMEOUTS[0]
    )

    private fun refresh() {
        val tile = qsTile ?: return
        val icon: Int
        when {
            !Settings.System.canWrite(this) -> {
                icon = R.drawable.ic_moon_disabled
                tile.state = Tile.STATE_UNAVAILABLE
            }
            !prefs.getBoolean(KEY_TILE_ENABLED, true) -> {
                icon = R.drawable.ic_moon_disabled
                tile.state = Tile.STATE_INACTIVE
            }
            else -> {
                val index = systemTimeout().let { now -> TIMEOUTS.indexOfFirst { it == now } }
                icon = if (index >= 0) ICONS[index] else R.drawable.ic_moon_unknown
                tile.state = Tile.STATE_ACTIVE
            }
        }
        tile.icon = Icon.createWithResource(this, icon)
        tile.updateTile()
    }
}
