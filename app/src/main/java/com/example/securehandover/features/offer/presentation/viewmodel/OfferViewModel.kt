package com.example.securehandover.features.offer.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.securehandover.features.offer.domain.model.SavedPaymentCard
import com.example.securehandover.features.offer.domain.usecase.AddPaymentCardUseCase
import com.example.securehandover.features.offer.domain.usecase.CreateOfferUseCase
import com.example.securehandover.features.offer.domain.usecase.GetOfferListingUseCase
import com.example.securehandover.features.offer.domain.usecase.GetSavedPaymentCardsUseCase
import com.example.securehandover.features.offer.presentation.state.MakeOfferUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OfferViewModel @Inject constructor(
    private val getOfferListingUseCase: GetOfferListingUseCase,
    private val getSavedPaymentCardsUseCase: GetSavedPaymentCardsUseCase,
    private val addPaymentCardUseCase: AddPaymentCardUseCase,
    private val createOfferUseCase: CreateOfferUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(MakeOfferUiState())
    val uiState: StateFlow<MakeOfferUiState> = _uiState.asStateFlow()

    fun initialize(listingId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingListing = true, errorMessage = null) }

            val cards = getSavedPaymentCardsUseCase()
            _uiState.update {
                it.copy(
                    savedCards = cards,
                    selectedCard = it.selectedCard ?: cards.firstOrNull()
                )
            }

            getOfferListingUseCase(listingId)
                .onSuccess { listing ->
                    val defaultAmount = if (listing.priceMxn % 1.0 == 0.0) {
                        listing.priceMxn.toInt().toString()
                    } else {
                        listing.priceMxn.toString()
                    }
                    _uiState.update {
                        it.copy(
                            isLoadingListing = false,
                            listing = listing,
                            offerAmountInput = it.offerAmountInput.ifBlank { defaultAmount }
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isLoadingListing = false,
                            errorMessage = err.message ?: "No se pudo cargar el artículo"
                        )
                    }
                }
        }
    }

    fun onOfferAmountChanged(raw: String) {
        val sanitized = raw.filter { it.isDigit() || it == '.' }
        if (sanitized.count { it == '.' } <= 1) {
            _uiState.update { it.copy(offerAmountInput = sanitized, errorMessage = null) }
        }
    }

    fun onPaymentMethodSelected(method: String) {
        _uiState.update { it.copy(selectedPaymentMethod = method, errorMessage = null) }
    }

    fun openCardSheet() {
        _uiState.update { it.copy(showCardSheet = true, cardFormError = null) }
    }

    fun closeCardSheet() {
        _uiState.update { it.copy(showCardSheet = false, cardFormError = null) }
    }

    fun selectCard(card: SavedPaymentCard) {
        _uiState.update {
            it.copy(
                selectedCard = card,
                showCardSheet = false,
                errorMessage = null
            )
        }
    }

    fun addNewCard(
        cardNumber: String,
        holderName: String,
        expiryMonthYear: String,
        isDebit: Boolean
    ) {
        viewModelScope.launch {
            addPaymentCardUseCase(cardNumber, holderName, expiryMonthYear, isDebit)
                .onSuccess { added ->
                    val updatedCards = getSavedPaymentCardsUseCase()
                    _uiState.update {
                        it.copy(
                            savedCards = updatedCards,
                            selectedCard = added,
                            showCardSheet = false,
                            cardFormError = null,
                            errorMessage = null
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(cardFormError = err.message) }
                }
        }
    }

    fun submitOffer(listingId: String) {
        val state = _uiState.value
        if (state.isSubmitting || state.submittedOffer != null) return

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            createOfferUseCase(
                listingId = listingId,
                offerAmount = state.parsedOfferAmount,
                paymentMethod = state.selectedPaymentMethod,
                selectedCard = state.selectedCard
            ).onSuccess { submitted ->
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        submittedOffer = submitted
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        errorMessage = err.message ?: "No se pudo enviar la oferta"
                    )
                }
            }
        }
    }
}