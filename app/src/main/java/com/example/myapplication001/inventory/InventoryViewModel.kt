package com.example.myapplication001.inventory

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication001.data.Item
import com.example.myapplication001.data.ItemRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class InventoryViewModel(private val itemRepository: ItemRepository) : ViewModel() {

    val inventoryUiState: StateFlow<InventoryUiState> =
        itemRepository.allItems.map { InventoryUiState(it) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(TIMEOUT_MILLIS),
                initialValue = InventoryUiState()
            )

    fun addItem(item: Item) {
        viewModelScope.launch {
            itemRepository.insert(item)
        }
    }

    companion object {
        private const val TIMEOUT_MILLIS = 5_000L
    }
}

data class InventoryUiState(val itemList: List<Item> = listOf())