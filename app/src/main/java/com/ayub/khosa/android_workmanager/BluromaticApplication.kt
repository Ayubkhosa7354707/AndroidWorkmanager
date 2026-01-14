package com.ayub.khosa.android_workmanager

import android.app.Application
import com.ayub.khosa.android_workmanager.data.AppContainer
import com.ayub.khosa.android_workmanager.data.DefaultAppContainer

class BluromaticApplication : Application()  {

    /** AppContainer instance used by the rest of classes to obtain dependencies */
    lateinit var container: AppContainer
    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer(this)
    }
}