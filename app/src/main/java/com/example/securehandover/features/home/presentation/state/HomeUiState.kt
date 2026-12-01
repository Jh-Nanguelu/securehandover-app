package com.example.securehandover.features.home.presentation.state

import com.example.securehandover.features.home.domain.model.Listing

data class HomeUiState(
    val isLoading: Boolean = false,
    val listings: List<Listing> = emptyList(),
    val selectedCategory: String = "Todo",
    val searchQuery: String = "",
    val currentLocationZone: String? = null,
    val isResolvingLocation: Boolean = false,
    val errorMessage: String? = null
)