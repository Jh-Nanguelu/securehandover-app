package com.example.securehandover.features.handovers.presentation.state

import com.example.securehandover.features.handovers.domain.model.Handover
import com.example.securehandover.features.handovers.domain.model.OfferItem

enum class HandoverTab {
    ACTIVE,
    OFFERS,
    COMPLETED
}

data class HandoversUiState(
    val isLoading: Boolean = false,
    val processingOfferId: String? = null,
    val selectedTab: HandoverTab = HandoverTab.ACTIVE,
    val handovers: List<Handover> = emptyList(),
    val offers: List<OfferItem> = emptyList(),
    val errorMessage: String? = null
) {
    val activeHandovers: List<Handover>
        get() = handovers.filter {
            it.status != "completed" && it.status != "disputed_frozen" && it.status != "cancelled"
        }

    val completedHandovers: List<Handover>
        get() = handovers.filter {
            it.status == "completed" || it.status == "disputed_frozen" || it.status == "cancelled"
        }

    val pendingOffers: List<OfferItem>
        get() = offers.filter { it.isPending }
}