package com.example.myapplication001

import android.app.Application
import com.example.myapplication001.data.AppDatabase
import com.example.myapplication001.data.FavoritePlaceRepository
import com.example.myapplication001.data.TravelWorkRepository

class TourGuideApplication : Application() {
    val database: AppDatabase by lazy { AppDatabase.getDatabase(this) }
    val repository by lazy { FavoritePlaceRepository(database.favoritePlaceDao()) }
    val workRepository by lazy { TravelWorkRepository(this) }
}