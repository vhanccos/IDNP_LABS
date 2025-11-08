package com.example.myapplication001.data

import kotlinx.coroutines.flow.Flow

class FavoritePlaceRepository(private val favoritePlaceDao: FavoritePlaceDao) {
    val allFavoritePlaces: Flow<List<FavoritePlace>> = favoritePlaceDao.getAllFavoritePlaces()

    suspend fun insert(favoritePlace: FavoritePlace) {
        favoritePlaceDao.insert(favoritePlace)
    }
}