package com.timeout

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.widget.Switch
import android.widget.TextView

class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        findViewById<View>(R.id.grant).setOnClickListener {
            startActivity(
                Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS, Uri.parse("package:$packageName"))
            )
        }

        val toggle = findViewById<Switch>(R.id.tile_enabled)
        toggle.isChecked = prefs.getBoolean(KEY_TILE_ENABLED, true)
        showToggleState(toggle.isChecked)
        toggle.setOnCheckedChangeListener { _, enabled ->
            prefs.edit().putBoolean(KEY_TILE_ENABLED, enabled).apply()
            showToggleState(enabled)
        }
    }

    // The permission is granted on a system screen, so check again on every return.
    override fun onResume() {
        super.onResume()
        val granted = Settings.System.canWrite(this)
        findViewById<View>(R.id.granted).visibility = if (granted) View.VISIBLE else View.GONE
        findViewById<View>(R.id.request).visibility = if (granted) View.GONE else View.VISIBLE
    }

    private fun showToggleState(enabled: Boolean) {
        findViewById<TextView>(R.id.tile_state).setText(
            if (enabled) R.string.tile_on else R.string.tile_paused
        )
    }
}
