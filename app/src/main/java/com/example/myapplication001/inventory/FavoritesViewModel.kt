package com.example.myapplication001.inventory

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication001.data.FavoritePlace
import com.example.myapplication001.data.FavoritePlaceRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FavoritesViewModel(private val favoritePlaceRepository: FavoritePlaceRepository) : ViewModel() {

    val favoritesUiState: StateFlow<FavoritesUiState> =
        favoritePlaceRepository.allFavoritePlaces.map { FavoritesUiState(it) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(TIMEOUT_MILLIS),
                initialValue = FavoritesUiState()
            )

    fun addFavoritePlace(favoritePlace: FavoritePlace) {
        viewModelScope.launch {
            favoritePlaceRepository.insert(favoritePlace)
        }
    }

    companion object {
        private const val TIMEOUT_MILLIS = 5_000L
    }
}

data class FavoritesUiState(val favoritePlaceList: List<FavoritePlace> = listOf())