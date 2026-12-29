package com.guardian.x7c

import android.app.Activity
import android.os.Bundle
import android.os.BatteryManager
import android.content.Context
import android.graphics.Color
import android.view.Gravity
import android.widget.*

class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(24, 24, 24, 24)
            setBackgroundColor(Color.rgb(12, 18, 30))
        }

        val title = TextView(this).apply {
            text = "X7c GUARDIAN"
            textSize = 28f
            setTextColor(Color.CYAN)
        }

        val info = TextView(this).apply {
            textSize = 17f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }

        val battery = getSystemService(
            Context.BATTERY_SERVICE
        ) as BatteryManager

        val level = battery.getIntProperty(
            BatteryManager.BATTERY_PROPERTY_CAPACITY
        )

        info.text = "Your Guardian is online.\\n\\nBattery: $level%"

        layout.addView(title)
        layout.addView(info)

        setContentView(layout)
    }
}
