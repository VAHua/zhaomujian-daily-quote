package io.vahuaer.word

import android.app.Application
import io.vahuaer.word.widget.WidgetScheduler

class AWordApp : Application() {
    override fun onCreate() {
        super.onCreate()
        WidgetScheduler.schedule(this)
    }
}
