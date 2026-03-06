package com.mangopay.paylater.invoice.models

import com.google.gson.annotations.SerializedName

/**
 * Invoice data model for PayLater Invoice System
 * Updated to include employee tracking and line items
 */
data class Invoice(
    @SerializedName("merchantId") val merchantId: String,
    @SerializedName("orderId") val orderId: String,
    @SerializedName("customerName") val customerName: String,
    @SerializedName("customerEmail") val customerEmail: String? = null,
    @SerializedName("customerPhone") val customerPhone: String? = null,
    @SerializedName("dueDate") val dueDate: String,
    @SerializedName("reminderFrequency") val reminderFrequency: String,
    @SerializedName("notes") val notes: String? = null,
    @SerializedName("employeeId") val employeeId: String? = null,
    @SerializedName("employeeName") val employeeName: String? = null,
    @SerializedName("lineItems") val lineItems: String? = null // JSON string of line items
)

/**
 * Employee model from Clover API
 */
data class Employee(
    @SerializedName("id") val id: String,
    @SerializedName("name") val name: String,
    @SerializedName("email") val email: String?
)

/**
 * Inventory item model from Clover API
 */
data class InventoryItem(
    @SerializedName("id") val id: String,
    @SerializedName("name") val name: String,
    @SerializedName("price") val price: Int, // Price in cents
    @SerializedName("sku") val sku: String?
)

/**
 * Line item for invoice (stored as JSON)
 */
data class LineItem(
    val id: String,
    val name: String,
    val price: Int, // Price in cents
    val quantity: Int
)
