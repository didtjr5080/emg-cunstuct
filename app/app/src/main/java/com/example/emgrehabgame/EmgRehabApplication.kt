package com.example.emgrehabgame

import android.app.Application
import com.example.emgrehabgame.data.local.AppDatabase
import com.example.emgrehabgame.data.remote.ApiClient
import com.example.emgrehabgame.data.repository.RehabRepository

class EmgRehabApplication : Application() {
    lateinit var repository: RehabRepository
        private set
    override fun onCreate() {
        super.onCreate()
        val db = AppDatabase.create(this)
        repository = RehabRepository(db.rehabDao(), ApiClient.create("https://api.didtjr5080.xyz/"))
    }
}
