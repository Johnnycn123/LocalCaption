package com.johnny.localcaption

import android.app.Application
import com.johnny.localcaption.data.AppDatabase
import com.johnny.localcaption.data.Repository

class LocalCaptionApp : Application() {
    lateinit var repository: Repository
        private set

    override fun onCreate() {
        super.onCreate()
        repository = Repository(AppDatabase.get(this).transcriptDao())
    }
}
