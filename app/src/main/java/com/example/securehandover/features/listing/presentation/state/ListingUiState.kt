package com.example.securehandover.features.listing.presentation.state

import android.net.Uri

data class ListingFormState(
    val title: String = "",
    val category: String = "",
    val condition: String = "",
    val description: String = "",
    val price: String = "",
    val locationZone: String = "",
    val selectedPhotoUris: List<Uri> = emptyList()
)

data class ListingUiState(
    val formState: ListingFormState = ListingFormState(),
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)
