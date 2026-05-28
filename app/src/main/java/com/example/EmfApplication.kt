package com.example

import android.app.Application
import com.example.data.AppDatabase
import com.example.data.SourceRepository

class EmfApplication : Application() {
    val database by lazy { AppDatabase.getDatabase(this) }
    val repository by lazy { SourceRepository(database.sourceDao()) }
}
