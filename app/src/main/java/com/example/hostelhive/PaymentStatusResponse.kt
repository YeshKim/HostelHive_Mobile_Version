data class PaymentStatusResponse(
    val id: Long,
    val bookingId: Long,
    val transactionId: String?,
    val status: String,
    val amount: Double,
    val phoneNumber: String?,
    val checkoutRequestId: String?,
    val createdAt: String?
)