package com.timeout

import android.content.Context
import android.graphics.drawable.Icon
import android.provider.Settings
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService

private val TIMEOUTS = intArrayOf(15_000, 30_000, 60_000, 120_000, 300_000, 600_000)

private val ICONS = intArrayOf(
    R.drawable.ic_moon_15s, R.drawable.ic_moon_30s, R.drawable.ic_moon_1m,
    R.drawable.ic_moon_2m, R.drawable.ic_moon_5m, R.drawable.ic_moon_10m,
)

const val KEY_TILE_ENABLED = "tile_enabled"

val Context.prefs get() = getSharedPreferences("timeout_prefs", Context.MODE_PRIVATE)

/** The next preset longer than [current], wrapping to the shortest. */
fun nextTimeout(current: Int): Int = TIMEOUTS.firstOrNull { it > current } ?: TIMEOUTS[0]

class TimeoutTileService : TileService() {

    override fun onStartListening() = refresh()

    override fun onClick() {
        if (!Settings.System.canWrite(this) || !prefs.getBoolean(KEY_TILE_ENABLED, true)) return
        Settings.System.putInt(
            contentResolver, Settings.System.SCREEN_OFF_TIMEOUT, nextTimeout(systemTimeout())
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
