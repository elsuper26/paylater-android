package com.mangopay.paylater.invoice.model

import com.google.gson.annotations.SerializedName

data class Customer(
    @SerializedName("id")
    val id: String? = null,

    @SerializedName("firstName")
    val firstName: String,

    @SerializedName("lastName")
    val lastName: String,

    @SerializedName("email")
    val email: String,

    @SerializedName("phone")
    val phone: String,

    @SerializedName("cloverCustomerId")
    val cloverCustomerId: String? = null,

    @SerializedName("createdAt")
    val createdAt: String? = null,

    @SerializedName("updatedAt")
    val updatedAt: String? = null
) {
    val fullName: String
        get() = "$firstName $lastName"
}

data class CustomerResponse(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("customer")
    val customer: Customer? = null,

    @SerializedName("customers")
    val customers: List<Customer>? = null,

    @SerializedName("message")
    val message: String? = null
)

