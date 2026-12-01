package com.example.securehandover.features.offer.data.datasource

import android.content.Context
import com.example.securehandover.features.offer.data.model.StoredCardDto
import com.example.securehandover.features.offer.domain.model.CardBrand
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PaymentCardLocalDataSource @Inject constructor(
    @ApplicationContext context: Context,
    private val json: Json
) {
    private val prefs = context.getSharedPreferences("securehandover_wallet_cards", Context.MODE_PRIVATE)
    private val key = "saved_cards_json"

    fun getCards(): List<StoredCardDto> {
        val raw = prefs.getString(key, null) ?: return emptyList()
        return runCatching { json.decodeFromString<List<StoredCardDto>>(raw) }.getOrDefault(emptyList())
    }

    fun addCard(
        digits: String,
        holderName: String,
        expiryMonthYear: String,
        isDebit: Boolean
    ): StoredCardDto {
        val brand = detectBrand(digits)
        val newCard = StoredCardDto(
            id = UUID.randomUUID().toString(),
            brand = brand.name,
            last4 = digits.takeLast(4),
            holderName = holderName.uppercase(),
            expiryMonthYear = expiryMonthYear,
            isDebit = isDebit
        )
        val updated = listOf(newCard) + getCards()
        prefs.edit().putString(key, json.encodeToString(updated)).apply()
        return newCard
    }

    private fun detectBrand(digits: String): CardBrand = when {
        digits.startsWith("4") -> CardBrand.VISA
        digits.startsWith("34") || digits.startsWith("37") -> CardBrand.AMEX
        digits.take(2).toIntOrNull() in 51..55 || digits.take(4).toIntOrNull() in 2221..2720 -> CardBrand.MASTERCARD
        else -> CardBrand.CARD
    }
}