package com.grow.application.config

import android.content.Context

object ApiConfig {
    lateinit var CLAUDE_API_KEY: String

    fun init(context: Context) {
        CLAUDE_API_KEY = BuildConfig.CLAUDE_API_KEY
    }
}
