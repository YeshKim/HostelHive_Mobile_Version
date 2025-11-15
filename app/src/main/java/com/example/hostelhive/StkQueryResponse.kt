data class StkQueryResponse(
    val ResponseCode: String,
    val ResponseDescription: String,
    val MerchantRequestID: String,
    val CheckoutRequestID: String,
    val ResultCode: String,
    val ResultDesc: String?
)