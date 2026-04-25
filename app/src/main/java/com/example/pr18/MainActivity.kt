package com.example.pr18

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var statusLog: TextView
    private lateinit var progress: ProgressBar

    private val statusReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action != MyService.ACTION_STATUS) return
            val msg = intent.getStringExtra(MyService.EXTRA_MESSAGE) ?: return
            appendLine(msg)
            when {
                intent.hasExtra(MyService.EXTRA_RUNNING) -> {
                    val running = intent.getBooleanExtra(MyService.EXTRA_RUNNING, false)
                    progress.visibility = if (running) View.VISIBLE else View.GONE
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        statusLog = findViewById(R.id.statusLog)
        progress = findViewById(R.id.progress)
        progress.visibility = View.GONE
        appendLine("Нажми Start — сервис отработает ~5 с и сам завершится. События приходят сюда (раньше они были только в Logcat).")
    }

    override fun onStart() {
        super.onStart()
        val filter = IntentFilter(MyService.ACTION_STATUS)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(statusReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            @Suppress("DEPRECATION")
            registerReceiver(statusReceiver, filter)
        }
    }

    override fun onStop() {
        unregisterReceiver(statusReceiver)
        super.onStop()
    }

    fun onClickStart(v: View) {
        startService(Intent(this, MyService::class.java))
        Toast.makeText(this, "startService()", Toast.LENGTH_SHORT).show()
    }

    fun onClickStop(v: View) {
        stopService(Intent(this, MyService::class.java))
        Toast.makeText(this, "stopService()", Toast.LENGTH_SHORT).show()
    }

    private fun appendLine(line: String) {
        statusLog.append(line)
        statusLog.append("\n")
    }
}
