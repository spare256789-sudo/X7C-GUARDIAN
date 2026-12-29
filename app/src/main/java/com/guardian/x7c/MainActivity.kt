package com.guardian.x7c

import android.app.Activity
import android.os.Bundle
import android.os.BatteryManager
import android.os.Build
import android.content.Context
import android.graphics.Color
import android.widget.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : Activity() {

    private lateinit var details: TextView
    private lateinit var logsView: TextView
    private val logs = mutableListOf<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildDashboard()
        refresh()
    }

    private fun buildDashboard() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 30, 24, 24)
            setBackgroundColor(Color.rgb(12, 18, 30))
        }

        fun addText(value: String, size: Float, color: Int) =
            TextView(this).apply {
                text = value
                textSize = size
                setTextColor(color)
                setPadding(0, 10, 0, 10)
            }

        root.addView(addText("X7c GUARDIAN", 28f, Color.CYAN))
        root.addView(addText("YOUR PHONE. YOUR COMMAND CENTRE.", 11f, Color.LTGRAY))

        details = addText("", 16f, Color.WHITE)
        root.addView(details)

        root.addView(Button(this).apply {
            text = "REFRESH DIAGNOSTICS"
            setOnClickListener { refresh() }
        })

        root.addView(Button(this).apply {
            text = "LOG FREEZE / LAG"
            setOnClickListener {
                val time = SimpleDateFormat(
                    "HH:mm:ss", Locale.getDefault()
                ).format(Date())

                logs.add(0, "[$time] Freeze / lag reported")
                updateLogs()
            }
        })

        root.addView(Button(this).apply {
            text = "LOG GAMING SESSION"
            setOnClickListener {
                val time = SimpleDateFormat(
                    "HH:mm:ss", Locale.getDefault()
                ).format(Date())

                logs.add(0, "[$time] Gaming session recorded")
                updateLogs()
            }
        })

        root.addView(addText("RECENT EVENTS", 16f, Color.CYAN))
        logsView = addText("No events recorded.", 13f, Color.LTGRAY)
        root.addView(logsView)

        root.addView(addText(
            "Prototype 0.1 | No root required",
            11f, Color.GRAY
        ))

        setContentView(ScrollView(this).apply {
            addView(root)
        })
    }

    private fun refresh() {
        val battery = getSystemService(
            Context.BATTERY_SERVICE
        ) as BatteryManager

        val level = battery.getIntProperty(
            BatteryManager.BATTERY_PROPERTY_CAPACITY
        )

        val memory = android.app.ActivityManager.MemoryInfo()

        (getSystemService(Context.ACTIVITY_SERVICE)
                as android.app.ActivityManager)
            .getMemoryInfo(memory)

        val freeRam = memory.availMem / (1024L * 1024L)
        val totalRam = memory.totalMem / (1024L * 1024L)

        details.text =
            "DEVICE: ${Build.MODEL}\n" +
            "ANDROID: ${Build.VERSION.RELEASE}\n" +
            "BATTERY: ${if (level >= 0) "$level%" else "Unavailable"}\n" +
            "AVAILABLE RAM: $freeRam MB\n" +
            "TOTAL RAM: $totalRam MB\n\n" +
            "Status: Monitoring available device readings."
    }

    private fun updateLogs() {
        logsView.text = if (logs.isEmpty()) {
            "No events recorded."
        } else {
            logs.take(10).joinToString("\n")
        }
    }
}
