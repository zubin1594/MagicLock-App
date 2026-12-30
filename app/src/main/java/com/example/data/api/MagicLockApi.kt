package com.example.data.api

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface MagicLockApi {
    // 1. Auth (/auth.php)
    @POST("auth.php?action=login")
    suspend fun login(@Body request: LoginRequest): LoginResponse

    @POST("auth.php?action=forgot_password")
    suspend fun forgotPassword(@Body request: ForgotPasswordRequest): GenericResponse

    @POST("auth.php?action=reset_password")
    suspend fun resetPassword(@Body request: ResetPasswordRequest): GenericResponse

    @GET("auth.php?action=me")
    suspend fun me(): MeResponse

    @POST("auth.php?action=logout")
    suspend fun logout(): GenericResponse

    @POST("auth.php?action=update_profile")
    suspend fun updateProfile(@Body request: UpdateProfileRequest): MeResponse

    @POST("auth.php?action=change_password")
    suspend fun changePassword(@Body request: ChangePasswordRequest): GenericResponse

    // 2. Public Products (/products.php)
    @GET("products.php")
    suspend fun getProducts(
        @Query("category") category: String = "",
        @Query("q") query: String = ""
    ): ProductsResponse

    // 3. Orders & Insurance Renewal (/orders.php)
    @GET("orders.php")
    suspend fun getOrders(
        @Query("insurance_type") insuranceType: String? = null,
        @Query("state") state: String? = null,
        @Query("payment_status") paymentStatus: String? = null,
        @Query("limit") limit: Int = 100
    ): OrdersResponse

    @POST("orders.php?action=create")
    suspend fun createOrder(@Body request: CreateOrderRequest): CreateOrderResponse

    @POST("orders.php?action=renew")
    suspend fun renewOrder(@Body request: RenewOrderRequest): RenewOrderResponse

    @POST("orders.php?action=send_email_pdf")
    suspend fun sendEmailPdf(@Body request: SendEmailPdfRequest): GenericResponse

    // 4. Public Guest Warranty & Insurance Renewal (/guest_warranty.php)
    @POST("guest_warranty.php?action=register_warranty")
    suspend fun registerGuestWarranty(@Body request: GuestWarrantyRequest): GuestWarrantyResponse

    @POST("guest_warranty.php?action=renew_insurance")
    suspend fun renewGuestInsurance(@Body request: GuestRenewInsuranceRequest): GuestRenewInsuranceResponse

    // 5. Media & Docs Downloads Center (/downloads.php)
    @GET("downloads.php")
    suspend fun getDownloads(): DownloadsResponse

    // 6. Read-only Distributor Network (/users.php)
    @GET("users.php")
    suspend fun getUsers(): UsersResponse

    // 7. Background GPS Locations (/locations.php)
    @POST("locations.php")
    suspend fun postLocation(@Body request: LocationPingRequest): GenericResponse

    @GET("locations.php")
    suspend fun getLocations(
        @Query("state") state: String = "",
        @Query("city") city: String = ""
    ): LocationsResponse

    // 8. Public Knowledge Base (/knowledge.php)
    @GET("knowledge.php")
    suspend fun searchKnowledge(
        @Query("q") query: String = "",
        @Query("lang") lang: String = "en",
        @Query("category") category: String = "",
        @Query("limit") limit: Int = 10
    ): KnowledgeResponse

    // 9. Broadcast Alerts (/broadcasts.php)
    @GET("broadcasts.php")
    suspend fun getBroadcasts(
        @Query("since") since: String = ""
    ): BroadcastsResponse

    @POST("broadcasts.php?action=read")
    suspend fun markBroadcastRead(@Body request: ReadBroadcastRequest): GenericResponse

    // 10. Telecaller Meta Ads CRM Leads (/leads.php)
    @GET("leads.php")
    suspend fun getLeads(
        @Query("status") status: String? = null,
        @Query("q") query: String? = null
    ): LeadsResponse

    @POST("leads.php?action=log_interaction")
    suspend fun logLeadInteraction(@Body request: LogLeadInteractionRequest): LeadSingleResponse

    @POST("leads.php?action=update")
    suspend fun updateLead(@Body request: UpdateLeadRequest): LeadSingleResponse
}
