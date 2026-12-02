package com.example.securehandover.features.protocol.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DigitalCertificateDto(
    val id: String = "",
    @SerialName("handover_id") val handoverId: String = "",
    @SerialName("certificate_code") val certificateCode: String = "",
    @SerialName("certificate_hash") val certificateHash: String = "",
    @SerialName("signed_pdf_url") val signedPdfUrl: String? = null,
    @SerialName("issued_at") val issuedAt: String = "",
    @SerialName("viewer_role") val viewerRole: String = "Comprador",
    @SerialName("my_review") val myReview: HandoverReviewDto? = null,
    @SerialName("counterpart_review") val counterpartReview: HandoverReviewDto? = null,
    @SerialName("summary_data") val summaryData: CertificateSummaryDto? = null,
    @SerialName("evidence_photos") val evidencePhotos: List<ProtocolEvidencePhotoDto> = emptyList()
)

@Serializable
data class ProtocolHandoverDto(
    val id: String = "",
    @SerialName("handover_code") val handoverCode: String = "",
    val role: String = "buyer",
    @SerialName("current_step") val currentStep: Int = 1,
    val status: String = "active",
    @SerialName("public_meeting_point") val publicMeetingPoint: ProtocolMeetingPointDto? = null,
    @SerialName("buyer_gps_verified") val buyerGpsVerified: Boolean = false,
    @SerialName("seller_gps_verified") val sellerGpsVerified: Boolean = false,
    @SerialName("inspection_passed") val inspectionPassed: Boolean = false,
    val listing: ProtocolListingDto? = null,
    val offer: ProtocolOfferDto? = null,
    val buyer: ProtocolParticipantDto? = null,
    val seller: ProtocolParticipantDto? = null
)

@Serializable
data class HandoverReviewDto(
    val id: String = "",
    val rating: Int = 5,
    val comment: String? = null,
    val role: String = "",
    @SerialName("created_at") val createdAt: String = ""
)

@Serializable
data class ProtocolEvidencePhotoDto(
    val id: String = "",
    val url: String = "",
    val role: String = "buyer",
    @SerialName("captured_at") val capturedAt: String = ""
)
@Serializable
data class ProtocolListingDto(
    val id: String = "",
    val title: String = "",
    @SerialName("price_mxn") val priceMxn: Double = 0.0,
    @SerialName("location_zone") val locationZone: String? = null,
    val images: List<ProtocolListingImageDto> = emptyList()
)

@Serializable
data class ProtocolListingImageDto(
    val id: String = "",
    @SerialName("image_url") val imageUrl: String = "",
    @SerialName("order_index") val orderIndex: Int = 0
)

@Serializable
data class ProtocolOfferDto(
    @SerialName("offer_amount") val offerAmount: Double = 0.0,
    @SerialName("total_amount") val totalAmount: Double = 0.0,
    @SerialName("payment_method") val paymentMethod: String = "escrow"
)

@Serializable
data class ProtocolParticipantDto(
    val id: String = "",
    @SerialName("visible_name") val visibleName: String = "",
    @SerialName("is_identity_verified") val isIdentityVerified: Boolean = false
)

@Serializable
data class ProtocolMeetingPointDto(
    val name: String = "",
    val lat: Double = 0.0,
    val lng: Double = 0.0,
    @SerialName("scheduled_at") val scheduledAt: String? = null
)
@Serializable
data class CertificateSummaryDto(
    @SerialName("handover_code") val handoverCode: String = "",
    @SerialName("completed_at") val completedAt: String = "",
    val listing: ProtocolListingDto? = null,
    val offer: ProtocolOfferDto? = null,
    val buyer: ProtocolParticipantDto? = null,
    val seller: ProtocolParticipantDto? = null,
    @SerialName("meeting_point") val meetingPoint: ProtocolMeetingPointDto? = null
)