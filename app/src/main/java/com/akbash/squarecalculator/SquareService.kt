package com.akbash.squarecalculator

import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.Message
import android.os.Messenger
import android.os.RemoteException
import android.util.Log

class SquareService : Service() {

    private val incomingMessenger = Messenger(IncomingHandler())

    private class IncomingHandler : Handler(Looper.getMainLooper()) {
        override fun handleMessage(msg: Message) {
            when (msg.what) {
                MSG_SQUARE_NUMBER -> {
                    val number = msg.arg1
                    val result = number * number
                    Log.d("SERVICE_TAG", "SquareService (PID: ${android.os.Process.myPid()}): $number^2 = $result")

                    val replyMsg = Message.obtain(null, MSG_SQUARE_RESULT, result, 0)
                    try {
                        msg.replyTo?.send(replyMsg)
                    } catch (e: RemoteException) {
                        Log.e("SERVICE_TAG", "Ошибка отправки ответа: ${e.message}")
                    }
                }
                else -> super.handleMessage(msg)
            }
        }
    }

    override fun onBind(intent: Intent?): IBinder? {
        Log.d("SERVICE_TAG", "SquareService: onBind")
        return incomingMessenger.binder
    }

    companion object {
        const val MSG_SQUARE_NUMBER = 1
        const val MSG_SQUARE_RESULT = 2

        fun newIntent(context: Context): Intent {
            return Intent(context, SquareService::class.java)
        }
    }
}