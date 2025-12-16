package com.example.deliverytrackingapp.util

/**
 * Created by John Ralph Dela Rosa on 12/16/2025.
 */
class AndroidLogger : Logger {
    override fun e(tag: String, msg: String) {
        android.util.Log.e(tag, msg)
    }

    override fun d(tag: String, msg: String) {
        android.util.Log.d(tag, msg)
    }
}