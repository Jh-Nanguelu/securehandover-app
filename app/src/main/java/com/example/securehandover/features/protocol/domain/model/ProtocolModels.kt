package com.example.securehandover.features.protocol.domain.model

data class ProtocolHandover(
    val id: String,
    val handoverCode: String,
    val role: String,
    val currentStep: Int,
    val status: String,
    val meetingPoint: ProtocolMeetingPoint,
    val buyerGpsVerified: Boolean,
    val sellerGpsVerified: Boolean,
    val inspectionPassed: Boolean = false,
    val listingTitle: String,
    val listingImageUrl: String?,
    val listingPriceMxn: Double,
    val agreedAmountMxn: Double,
    val paymentMethod: String,
    val buyerName: String,
    val buyerVerified: Boolean,
    val sellerName: String,
    val sellerVerified: Boolean
) {
    val isSeller: Boolean get() = role == "seller"
    val roleLabel: String get() = if (isSeller) "Vendedor" else "Comprador"
    val counterpartName: String get() = if (isSeller) buyerName else sellerName
}

data class DigitalCertificate(
    val id: String,
    val handoverId: String,
    val certificateCode: String,
    val certificateHash: String,
    val signedPdfUrl: String?,
    val issuedAt: String,
    val viewerRole: String,
    val listingTitle: String,
    val agreedAmount: Double,
    val locationZone: String,
    val meetingPlaceName: String,
    val meetingLat: Double?,
    val meetingLng: Double?,
    val sellerName: String,
    val buyerName: String,
    val productImageUrls: List<String>,
    val evidencePhotos: List<CertificateEvidencePhoto>,
    val myReview: HandoverReview? = null,
    val counterpartReview: HandoverReview? = null
) {
    val counterpartName: String
        get() = if (viewerRole.equals("Vendedor", ignoreCase = true)) {
            buyerName.ifBlank { "el comprador" }
        } else {
            sellerName.ifBlank { "el vendedor" }
        }
}

data class HandoverReview(
    val id: String,
    val rating: Int,
    val comment: String?,
    val role: String,
    val createdAt: String
)

data class CertificateEvidencePhoto(
    val id: String,
    val url: String,
    val role: String,
    val capturedAt: String
)

data class ProtocolMeetingPoint(
    val name: String,
    val lat: Double,
    val lng: Double,
    val scheduledAt: String?
)