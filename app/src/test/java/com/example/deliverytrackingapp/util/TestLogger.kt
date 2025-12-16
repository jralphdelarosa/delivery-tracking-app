package com.example.deliverytrackingapp.util

/**
 * Created by John Ralph Dela Rosa on 12/16/2025.
 */
class TestLogger : Logger {
    override fun e(tag: String, msg: String) { /* no-op */ }
    override fun d(tag: String, msg: String) { /* no-op */ }
}