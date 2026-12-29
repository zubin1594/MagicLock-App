package com.example.data.api

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface MagicLockApi {
    @POST("auth.php?action=login")
    suspend fun login(@Body request: LoginRequest): LoginResponse

    @GET("auth.php?action=me")
    suspend fun me(): MeResponse

    @POST("auth.php?action=logout")
    suspend fun logout(): GenericResponse

    @POST("auth.php?action=update_profile")
    suspend fun updateProfile(@Body request: UpdateProfileRequest): MeResponse

    @GET("products.php")
    suspend fun getProducts(
        @Query("category") category: String = "",
        @Query("q") query: String = "",
        @Query("updated_since") updatedSince: String = ""
    ): ProductsResponse

    @GET("orders.php")
    suspend fun getOrders(
        @Query("insurance_type") insuranceType: String? = null,
        @Query("state") state: String? = null,
        @Query("payment_status") paymentStatus: String? = null,
        @Query("limit") limit: Int = 50
    ): OrdersResponse

    @POST("orders.php?action=create")
    suspend fun createOrder(@Body request: CreateOrderRequest): CreateOrderResponse

    @POST("orders.php?action=renew")
    suspend fun renewOrder(@Body request: RenewOrderRequest): RenewOrderResponse

    @GET("users.php")
    suspend fun getUsers(): UsersResponse

    @POST("locations.php")
    suspend fun postLocation(@Body request: LocationPingRequest): GenericResponse

    @GET("locations.php")
    suspend fun getLocations(
        @Query("state") state: String = "",
        @Query("city") city: String = ""
    ): LocationsResponse

    @GET("knowledge.php")
    suspend fun searchKnowledge(
        @Query("q") query: String,
        @Query("lang") lang: String = "en",
        @Query("category") category: String = "",
        @Query("limit") limit: Int = 6
    ): KnowledgeResponse

    @GET("broadcasts.php")
    suspend fun getBroadcasts(
        @Query("since") since: String = ""
    ): BroadcastsResponse

    @POST("broadcasts.php?action=read")
    suspend fun markBroadcastRead(@Body request: ReadBroadcastRequest): GenericResponse
}
