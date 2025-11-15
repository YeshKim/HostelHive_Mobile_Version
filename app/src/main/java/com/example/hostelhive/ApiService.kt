package com.example.hostelhive
import StkQueryRequest
import StkQueryResponse
import retrofit2.Response
import retrofit2.http.*

interface ApiService {
    @POST("/auth/login")
    suspend fun loginStudent(
        @Body request: StudentLoginRequest
    ): LoginResponse

    @POST("/api/payments/query-stk")
    suspend fun queryStkPayment(
        @Header("Authorization") token: String,
        @Body request: StkQueryRequest
    ): StkQueryResponse

    @GET("/api/bookings/{id}")
    suspend fun getBookingById(
        @Header("Authorization") token: String,
        @Path("id") id: Long
    ): BookingResponse

    @PATCH("/api/bookings/{id}/status")
    suspend fun updateBookingStatus(
        @Header("Authorization") token: String,
        @Path("id") id: Long,
        @Body status: Map<String, String>
    ): BookingResponse

    @GET("/users/me")
    suspend fun getUserDetails(
        @Header("Authorization") token: String
    ): StudentResponse

    @GET("/api/hostels/{id}")
    suspend fun getHostelDetails(
        @Path("id") hostelId: Long
    ): Hostel
    @GET("/api/bookings/by-student/{studentId}")
    suspend fun getBookingsByStudentId(
        @Header("Authorization") token: String,
        @Path("studentId") studentId: Long
    ): List<BookingResponse>
    @POST("/api/bookings")
    suspend fun createBookingWithAuth(
        @Header("Authorization") token: String,
        @Body bookingRequest: BookingRequest
    ): BookingResponse

    // THIS IS THE FIX - Changed from Response<Void> to Response<okhttp3.ResponseBody>
    @POST("/api/payments/initiate")
    suspend fun initiatePayment(
        @Header("Authorization") token: String,
        @Body paymentRequest: PaymentRequest
    ): Response<okhttp3.ResponseBody>

    @POST("/auth/signup")
    suspend fun registerStudent(
        @Body request: StudentRegistrationRequest
    ): StudentResponse

    @GET("/api/hostels/search")
    suspend fun searchHostels(
        @Query("location") location: String,
        @Query("minPrice") minPrice: Int,
        @Query("maxPrice") maxPrice: Int
    ): List<Hostel>
}