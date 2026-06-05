package com.example.brownnoise

import android.content.Intent
import android.os.Bundle
import android.app.Activity
import android.widget.Button

class MainActivity : Activity() {

    private var running = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val btn = findViewById<Button>(R.id.btn_toggle)
        btn.setOnClickListener { toggle(btn) }
    }

    override fun onDestroy() {
        super.onDestroy()
        // Service keeps running after activity is gone — that's intentional.
    }

    private fun toggle(btn: Button) {
        if (running) {
            stopService(Intent(this, NoiseService::class.java))
            btn.text = "Play"
        } else {
            startService(Intent(this, NoiseService::class.java))
            btn.text = "Stop"
        }
        running = !running
    }
}
