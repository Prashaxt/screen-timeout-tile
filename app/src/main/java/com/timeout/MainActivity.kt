package com.timeout

import android.annotation.TargetApi
import android.app.Activity
import android.app.StatusBarManager
import android.content.ComponentName
import android.content.Intent
import android.graphics.drawable.Icon
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.GridLayout
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        findViewById<View>(R.id.grant).setOnClickListener {
            startActivity(
                Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS, Uri.parse("package:$packageName"))
            )
        }

        showPresets()

        val toggle = findViewById<Switch>(R.id.tile_enabled)
        toggle.isChecked = prefs.getBoolean(KEY_TILE_ENABLED, true)
        showToggleState(toggle.isChecked)
        toggle.setOnCheckedChangeListener { _, enabled ->
            prefs.edit().putBoolean(KEY_TILE_ENABLED, enabled).apply()
            showToggleState(enabled)
        }

        // The button is only visible on Android 13+, see showTileAdded().
        findViewById<View>(R.id.add_tile).setOnClickListener {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) addTile()
        }
    }

    // The permission is granted on a system screen, so check again on every return.
    override fun onResume() {
        super.onResume()
        val granted = Settings.System.canWrite(this)
        findViewById<View>(R.id.granted).visibility = if (granted) View.VISIBLE else View.GONE
        findViewById<View>(R.id.request).visibility = if (granted) View.GONE else View.VISIBLE
        showTileAdded()
    }

    // Closing the notification shade does not call onResume, but it does return window focus.
    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) showTileAdded()
    }

    private fun showTileAdded() {
        val added = prefs.getBoolean(KEY_TILE_ADDED, false)
        val canRequest = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
        findViewById<View>(R.id.tile_added).visibility = if (added) View.VISIBLE else View.GONE
        findViewById<View>(R.id.how_to).visibility = if (added) View.GONE else View.VISIBLE
        findViewById<View>(R.id.add_tile).visibility =
            if (!added && canRequest) View.VISIBLE else View.GONE
    }

    private fun showPresets() {
        val grid = findViewById<GridLayout>(R.id.presets)
        val saved = prefs.getInt(KEY_PRESETS, -1) // all selected by default
        resources.getStringArray(R.array.timeout_names).forEachIndexed { i, name ->
            val box = CheckBox(this)
            box.text = name
            box.minHeight = (48 * resources.displayMetrics.density).toInt()
            box.isChecked = saved and (1 shl i) != 0
            box.setOnCheckedChangeListener { _, checked ->
                val mask = prefs.getInt(KEY_PRESETS, -1)
                val changed = if (checked) mask or (1 shl i) else mask and (1 shl i).inv()
                if (selectedTimeouts(changed).isEmpty()) {
                    box.isChecked = true
                    Toast.makeText(this, R.string.keep_one, Toast.LENGTH_SHORT).show()
                } else {
                    prefs.edit().putInt(KEY_PRESETS, changed).apply()
                }
            }
            val cell = GridLayout.LayoutParams(
                GridLayout.spec(GridLayout.UNDEFINED), GridLayout.spec(GridLayout.UNDEFINED, 1f)
            )
            cell.width = 0 // equal-width columns
            grid.addView(box, cell)
        }
    }

    @TargetApi(Build.VERSION_CODES.TIRAMISU)
    private fun addTile() {
        getSystemService(StatusBarManager::class.java).requestAddTileService(
            ComponentName(this, TimeoutTileService::class.java),
            getString(R.string.tile_label),
            Icon.createWithResource(this, R.drawable.ic_moon_disabled),
            mainExecutor
        ) { result ->
            if (result == StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ADDED ||
                result == StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ALREADY_ADDED
            ) {
                prefs.edit().putBoolean(KEY_TILE_ADDED, true).apply()
                showTileAdded()
            } else if (result >= StatusBarManager.TILE_ADD_REQUEST_ERROR_MISMATCHED_PACKAGE) {
                Toast.makeText(this, R.string.tile_failed, Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showToggleState(enabled: Boolean) {
        findViewById<TextView>(R.id.tile_state).setText(
            if (enabled) R.string.tile_on else R.string.tile_paused
        )
        // Dim and lock the timeout choices while the tile is disabled.
        val alpha = if (enabled) 1f else 0.38f
        findViewById<View>(R.id.presets_title).alpha = alpha
        val grid = findViewById<ViewGroup>(R.id.presets)
        grid.alpha = alpha
        for (i in 0 until grid.childCount) grid.getChildAt(i).isEnabled = enabled
    }
}
