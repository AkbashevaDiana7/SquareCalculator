package com.akbash.squarecalculator

import android.content.ComponentName
import android.content.Context
import android.content.ServiceConnection
import android.os.Bundle
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.Message
import android.os.Messenger
import android.os.RemoteException
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var editText: EditText
    private lateinit var button: Button
    private lateinit var textView: TextView

    private var serviceMessenger: Messenger? = null
    private var isBound = false

    private val replyMessenger = Messenger(ReplyHandler())

    private inner class ReplyHandler : Handler(Looper.getMainLooper()) {
        override fun handleMessage(msg: Message) {
            when (msg.what) {
                SquareService.MSG_SQUARE_RESULT -> {
                    val result = msg.arg1
                    textView.text = "Результат: $result"
                }
                else -> super.handleMessage(msg)
            }
        }
    }

    private val serviceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            serviceMessenger = Messenger(service)
            isBound = true
            Log.d("SERVICE_TAG", "MainActivity (PID: ${android.os.Process.myPid()}): подключена к сервису")
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            serviceMessenger = null
            isBound = false
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        editText = findViewById(R.id.editText)
        button = findViewById(R.id.button)
        textView = findViewById(R.id.textView)

        button.setOnClickListener {
            calculateSquare()
        }
    }

    private fun calculateSquare() {
        val input = editText.text.toString().toIntOrNull()
        if (input == null) {
            Toast.makeText(this, "Введите корректное число", Toast.LENGTH_SHORT).show()
            return
        }

        if (!isBound || serviceMessenger == null) {
            Toast.makeText(this, "Сервис еще не подключен", Toast.LENGTH_SHORT).show()
            return
        }

        val msg = Message.obtain(null, SquareService.MSG_SQUARE_NUMBER, input, 0)
        msg.replyTo = replyMessenger

        try {
            serviceMessenger?.send(msg)
        } catch (e: RemoteException) {
            Log.e("SERVICE_TAG", "Ошибка отправки: ${e.message}")
        }
    }

    override fun onStart() {
        super.onStart()
        bindService(
            SquareService.newIntent(this),
            serviceConnection,
            Context.BIND_AUTO_CREATE
        )
    }

    override fun onStop() {
        super.onStop()
        if (isBound) {
            unbindService(serviceConnection)
            isBound = false
        }
    }
}