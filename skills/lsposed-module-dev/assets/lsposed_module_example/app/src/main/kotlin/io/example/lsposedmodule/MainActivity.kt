package io.example.lsposedmodule

import android.annotation.SuppressLint
import android.app.Activity
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import io.github.libxposed.service.XposedService

@SuppressLint("SetTextI18n")
class MainActivity : Activity(), App.ServiceListener {

    private lateinit var statusView: TextView
    private lateinit var toggleButton: Button
    private lateinit var reloadButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        statusView = TextView(this).apply { text = "Waiting for XposedService..." }
        toggleButton = Button(this).apply {
            text = "Toggle Remote Enabled"
            isEnabled = false
        }
        reloadButton = Button(this).apply {
            text = "Hot Reload Running Targets"
            isEnabled = false
        }

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            val pad = (24 * resources.displayMetrics.density).toInt()
            setPadding(pad, pad, pad, pad)
            addView(statusView)
            addView(toggleButton)
            addView(reloadButton)
        }
        setContentView(layout)
    }

    override fun onStart() {
        super.onStart()
        App.addServiceListener(this)
    }

    override fun onStop() {
        App.removeServiceListener(this)
        super.onStop()
    }

    override fun onServiceChanged(service: XposedService?) {
        runOnUiThread {
            if (service == null) {
                statusView.text = "XposedService disconnected (module disabled or unsupported)"
                toggleButton.isEnabled = false
                reloadButton.isEnabled = false
                return@runOnUiThread
            }

            val hasRemote = (service.frameworkProperties and XposedService.PROP_CAP_REMOTE) != 0L
            statusView.text = buildString {
                appendLine("Framework: ${service.frameworkName} ${service.frameworkVersion}")
                appendLine("Service API: ${service.apiVersion}")
                appendLine("Scope: ${service.scope}")
                append("Remote capability: $hasRemote")
            }

            if (hasRemote) {
                val prefs = service.getRemotePreferences(App.PREF_GROUP)
                val enabled = prefs.getBoolean(App.KEY_ENABLED, true)
                toggleButton.isEnabled = true
                toggleButton.text = "Remote Enabled: $enabled"
                toggleButton.setOnClickListener {
                    val next = !prefs.getBoolean(App.KEY_ENABLED, true)
                    prefs.edit().putBoolean(App.KEY_ENABLED, next).apply()
                    toggleButton.text = "Remote Enabled: $next"
                }
            } else {
                toggleButton.isEnabled = false
            }

            if (service.apiVersion >= XposedService.API_102) {
                reloadButton.isEnabled = true
                reloadButton.setOnClickListener {
                    val targets = service.runningTargets
                    if (targets.isEmpty()) {
                        Toast.makeText(this, "No running hooked targets", Toast.LENGTH_SHORT).show()
                        return@setOnClickListener
                    }
                    for (target in targets) {
                        service.hotReloadModule(target, null) { p, result ->
                            runOnUiThread {
                                Toast.makeText(
                                    this,
                                    "Reload ${p.processName}: ${result.status}",
                                    Toast.LENGTH_SHORT,
                                ).show()
                            }
                        }
                    }
                }
            } else {
                reloadButton.isEnabled = false
            }
        }
    }
}
