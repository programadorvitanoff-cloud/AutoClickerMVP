package com.example.autoclicker

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    private lateinit var status: TextView

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        val pad = (24 * resources.displayMetrics.density).toInt()
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER; setPadding(pad, pad, pad, pad)
        }
        root.addView(TextView(this).apply { text = "Mi Auto Clicker"; textSize = 28f; gravity = Gravity.CENTER })
        status = TextView(this).apply { textSize = 16f; gravity = Gravity.CENTER; setPadding(0, pad, 0, pad) }
        root.addView(status)
        root.addView(TextView(this).apply {
            text = "1. Toca el botón y activa «Mi Auto Clicker» en Accesibilidad.\n" +
                "2. Aparecerá un panel flotante y un círculo rojo.\n" +
                "3. Arrastra el círculo al lugar donde quieres tocar.\n" +
                "4. Ajusta el intervalo con − / + y pulsa ▶."
            setPadding(0, 0, 0, pad)
        })
        root.addView(Button(this).apply {
            text = "Abrir ajustes de accesibilidad"
            setOnClickListener { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
        })
        setContentView(root)
    }

    override fun onResume() {
        super.onResume()
        status.text = if (ClickerService.isRunning) "✅ Servicio activo" else "⚠️ Servicio desactivado"
    }
}
