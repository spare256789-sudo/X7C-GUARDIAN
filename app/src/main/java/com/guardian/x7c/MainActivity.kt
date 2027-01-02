
package com.guardian.x7c

import android.app.Activity
import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.BatteryManager
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.os.StatFs
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import org.json.JSONArray
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : Activity() {

    private val bg = Color.rgb(7, 10, 16)
    private val panel = Color.rgb(17, 23, 33)
    private val line = Color.rgb(39, 49, 62)
    private val cyan = Color.rgb(0, 225, 245)
    private val green = Color.rgb(70, 235, 160)
    private val muted = Color.rgb(145, 158, 175)

    private lateinit var ram: Meter
    private lateinit var battery: Meter
    private lateinit var storage: Meter
    private lateinit var health: TextView
    private lateinit var logs: LinearLayout

    private val events = mutableListOf<String>()
    private val prefs by lazy {
        getSharedPreferences("guardian_data", Context.MODE_PRIVATE)
    }

    private class Meter(val value: TextView, val bar: ProgressBar)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        loadEvents()
        buildDashboard()
        displayLogs()
    }

    override fun onResume() {
        super.onResume()
        refresh()
    }

    private fun buildDashboard() {
        val root = column().apply {
            setPadding(dp(20), dp(24), dp(20), dp(24))
        }

        val scroll = ScrollView(this).apply {
            setBackgroundColor(bg)
            isFillViewport = true
            fitsSystemWindows = true
            addView(root)
        }

        setContentView(scroll)

        root.addView(text("X7c GUARDIAN", 28f, cyan, true))
        root.addView(text("YOUR PHONE. YOUR COMMAND CENTRE.", 10f, muted))

        card(root, "DEVICE OVERVIEW").apply {
            addView(text(
                "${Build.MANUFACTURER.uppercase()} ${Build.MODEL}",
                20f, Color.WHITE, true
            ))
            addView(text(
                "Android ${Build.VERSION.RELEASE}  •  API ${Build.VERSION.SDK_INT}",
                12f, muted
            ))
        }

        ram = meter(root, "MEMORY", cyan)
        battery = meter(root, "BATTERY", green)
        storage = meter(root, "INTERNAL STORAGE", cyan)

        health = text("", 13f, green, true)
        card(root, "MEMORY HEALTH").addView(health)

        button(root, "↻   REFRESH") { refresh() }
        button(root, "⚡   LOG FREEZE / LAG") {
            addLog("FREEZE / LAG EVENT")
        }
        button(root, "🎮   LOG GAMING SESSION") {
            addLog("GAMING SESSION LOGGED")
        }

        logs = column()
        card(root, "RECENT EVENTS").addView(logs)

        root.addView(
            text("VERSION 0.3  •  NO ROOT REQUIRED", 10f, muted).apply {
                gravity = Gravity.CENTER
            },
            spaced(20)
        )
    }

    private fun memoryInfo(): ActivityManager.MemoryInfo {
        val manager = getSystemService(
            Context.ACTIVITY_SERVICE
        ) as ActivityManager

        return ActivityManager.MemoryInfo().also {
            manager.getMemoryInfo(it)
        }
    }

    private fun batteryInfo(): Pair<Int, String> {
        val intent = registerReceiver(
            null,
            IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        )

        val level = intent?.getIntExtra(
            BatteryManager.EXTRA_LEVEL, -1
        ) ?: -1

        val scale = intent?.getIntExtra(
            BatteryManager.EXTRA_SCALE, -1
        ) ?: -1

        val percent = if (level >= 0 && scale > 0) {
            level * 100 / scale
        } else {
            -1
        }

        val status = when (
            intent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
        ) {
            BatteryManager.BATTERY_STATUS_CHARGING -> "CHARGING"
            BatteryManager.BATTERY_STATUS_FULL -> "FULL"
            BatteryManager.BATTERY_STATUS_DISCHARGING -> "DISCHARGING"
            BatteryManager.BATTERY_STATUS_NOT_CHARGING -> "NOT CHARGING"
            else -> "UNKNOWN"
        }

        return percent to status
    }

    private fun refresh() {
        val memory = memoryInfo()
        val used = memory.totalMem - memory.availMem

        ram.value.text = "${gb(used)} / ${gb(memory.totalMem)}"
        ram.bar.progress =
            (used * 100 / memory.totalMem).toInt()

        val (percent, status) = batteryInfo()

        battery.value.text =
            if (percent >= 0) "$percent%  •  $status" else "Unavailable"

        battery.bar.progress = percent.coerceAtLeast(0)

        val stat = StatFs(Environment.getDataDirectory().path)
        val usedStorage = stat.totalBytes - stat.availableBytes

        storage.value.text =
            "${gb(usedStorage)} / ${gb(stat.totalBytes)}"

        storage.bar.progress =
            (usedStorage * 100 / stat.totalBytes).toInt()

        health.text =
            if (memory.lowMemory) "LOW MEMORY WARNING" else "● MEMORY OK"

        health.setTextColor(
            if (memory.lowMemory) Color.RED else green
        )
    }

    private fun loadEvents() {
        try {
            val array = JSONArray(
                prefs.getString("events", "[]")
            )

            for (i in 0 until array.length()) {
                events.add(array.getString(i))
            }
        } catch (e: Exception) {
            events.clear()
        }
    }

    private fun addLog(title: String) {
        val date = SimpleDateFormat(
            "dd MMM yyyy, HH:mm:ss",
            Locale.getDefault()
        ).format(Date())

        val (percent, status) = batteryInfo()
        val power = if (percent >= 0) {
            "$percent% ($status)"
        } else {
            "Unavailable"
        }

        events.add(
            0,
            "$title\n$date\nFree RAM: ${gb(memoryInfo().availMem)}\nBattery: $power"
        )

        while (events.size > 50) {
            events.removeAt(events.lastIndex)
        }

        prefs.edit()
            .putString("events", JSONArray(events).toString())
            .apply()

        displayLogs()

        Toast.makeText(
            this,
            "Event saved",
            Toast.LENGTH_SHORT
        ).show()
    }

    private fun displayLogs() {
        logs.removeAllViews()

        if (events.isEmpty()) {
            logs.addView(text("No events recorded.", 12f, muted))
        }

        events.forEach {
            logs.addView(
                text(it, 12f, muted).apply {
                    setPadding(0, dp(8), 0, dp(8))
                }
            )
        }
    }

    private fun column() =
        LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

    private fun spaced(top: Int) =
        LinearLayout.LayoutParams(-1, -2).apply {
            topMargin = dp(top)
        }

    private fun box(stroke: Int) =
        GradientDrawable().apply {
            setColor(panel)
            cornerRadius = dp(14).toFloat()
            setStroke(dp(1), stroke)
        }

    private fun card(
        parent: LinearLayout,
        title: String
    ): LinearLayout {
        val card = column().apply {
            setPadding(dp(16), dp(16), dp(16), dp(16))
            background = box(line)

            addView(
                text(title, 12f, cyan, true).apply {
                    setPadding(0, 0, 0, dp(10))
                }
            )
        }

        parent.addView(card, spaced(14))
        return card
    }

    private fun meter(
        parent: LinearLayout,
        title: String,
        color: Int
    ): Meter {
        val card = card(parent, title)
        val value = text("--", 22f, Color.WHITE, true)

        val bar = ProgressBar(
            this,
            null,
            android.R.attr.progressBarStyleHorizontal
        ).apply {
            max = 100
            progressTintList = ColorStateList.valueOf(color)
            progressBackgroundTintList = ColorStateList.valueOf(line)
        }

        card.addView(value)
        card.addView(bar, spaced(10))

        return Meter(value, bar)
    }

    private fun button(
        parent: LinearLayout,
        title: String,
        action: () -> Unit
    ) {
        val button: View = text(
            title, 13f, cyan, true
        ).apply {
            gravity = Gravity.CENTER
            setPadding(dp(12), dp(16), dp(12), dp(16))
            background = box(cyan)
            setOnClickListener { action() }
        }

        parent.addView(button, spaced(10))
    }

    private fun text(
        value: String,
        size: Float,
        color: Int,
        bold: Boolean = false
    ) =
        TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            if (bold) typeface = Typeface.DEFAULT_BOLD
        }

    private fun dp(value: Int) =
        (value * resources.displayMetrics.density).toInt()

    private fun gb(bytes: Long) =
        String.format(
            Locale.US,
            "%.2f GB",
            bytes / (1024.0 * 1024.0 * 1024.0)
        )
}
