package com.example.pr18

import android.app.Service
import android.content.Intent
import android.os.IBinder
import android.util.Log
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference

class MyService : Service() {

    private val logTag = "MyServiceLogs"
    private val worker = AtomicReference<Thread?>(null)

    override fun onCreate() {
        super.onCreate()
        Log.d(logTag, "onCreate")
        sendStatus("onCreate()", running = null)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Log.d(logTag, "onStartCommand")
        sendStatus("onStartCommand() — фоновая задача запущена", running = true)
        startWorkerIfIdle()
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        worker.getAndSet(null)?.interrupt()
        Log.d(logTag, "onDestroy")
        sendStatus("onDestroy() — сервис остановлен", running = false)
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? {
        Log.d(logTag, "onBind")
        return null
    }

    private fun startWorkerIfIdle() {
        val thread = Thread {
            try {
                for (i in 1..5) {
                    if (Thread.currentThread().isInterrupted) return@Thread
                    Log.d(logTag, "i = $i")
                    sendStatus("Счётчик: $i из 5 (подождите 1 с…)", running = true)
                    try {
                        TimeUnit.SECONDS.sleep(1)
                    } catch (_: InterruptedException) {
                        sendStatus("Прервано (stopService или interrupt)", running = false)
                        return@Thread
                    }
                }
                sendStatus("Цикл завершён, вызываю stopSelf()", running = false)
            } finally {
                worker.compareAndSet(Thread.currentThread(), null)
                stopSelf()
            }
        }
        val previous = worker.get()
        if (previous?.isAlive == true) {
            sendStatus("Задача уже выполняется, повторный start не запускает второй поток", running = true)
            return
        }
        if (!worker.compareAndSet(null, thread)) {
            sendStatus("Задача уже выполняется", running = true)
            return
        }
        thread.start()
    }

    private fun sendStatus(message: String, running: Boolean?) {
        sendBroadcast(
            Intent(ACTION_STATUS).apply {
                setPackage(packageName)
                putExtra(EXTRA_MESSAGE, message)
                if (running != null) putExtra(EXTRA_RUNNING, running)
            }
        )
    }

    companion object {
        const val ACTION_STATUS = "com.example.pr18.ACTION_SERVICE_STATUS"
        const val EXTRA_MESSAGE = "message"
        const val EXTRA_RUNNING = "running"
    }
}
