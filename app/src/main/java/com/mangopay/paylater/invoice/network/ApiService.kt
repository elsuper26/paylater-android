package com.mangopay.paylater.invoice.network

import com.mangopay.paylater.invoice.models.*
import retrofit2.Call
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.*

/**
 * API Service for PayLater Invoice System
 * Updated with employee and inventory endpoints
 */
interface ApiService {

    /**
     * Create a new invoice
     */
    @POST("api/invoice/create" )
    fun createInvoice(@Body invoice: Invoice): Call<ApiResponse<InvoiceResponse>>

    /**
     * Search for customers in merchant's Clover account
     */
    @GET("api/clover/customers/search")
    fun searchCustomers(
        @Query("merchantId") merchantId: String,
        @Query("query") query: String? = null
    ): Call<ApiResponse<List<Customer>>>

    /**
     * List all employees for a merchant
     */
    @GET("api/clover/employees/list")
    fun listEmployees(
        @Query("merchantId") merchantId: String
    ): Call<ApiResponse<List<Employee>>>

    /**
     * Search inventory items
     */
    @GET("api/clover/inventory/search")
    fun searchInventory(
        @Query("merchantId") merchantId: String,
        @Query("query") query: String? = null
    ): Call<ApiResponse<List<InventoryItem>>>

    /**
     * Get merchant information
     */
    @GET("api/clover/merchant/{merchantId}")
    fun getMerchant(@Path("merchantId") merchantId: String): Call<ApiResponse<Merchant>>

    companion object {
        private const val BASE_URL = "https://paylaterpay-gmxzvbtj.manus.space/"

        fun create( ): ApiService {
            val retrofit = Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build()

            return retrofit.create(ApiService::class.java)
        }
    }

}

/**
 * Generic API response wrapper
 */
data class ApiResponse<T>(
    val success: Boolean,
    val data: T?,
    val error: String?
)

/**
 * Response from invoice creation
 */
data class InvoiceResponse(
    val invoiceId: String,
    val paymentLink: String
)

/**
 * Customer model from Clover API
 */
data class Customer(
    val id: String,
    val name: String,
    val email: String?,
    val phone: String?
)

/**
 * Merchant model
 */
data class Merchant(
    val id: Int,
    val merchantId: String,
    val businessName: String?,
    val contactEmail: String?,
    val contactPhone: String?
)
