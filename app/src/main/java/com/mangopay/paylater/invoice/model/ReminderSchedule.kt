package com.mangopay.paylater.invoice.model

import com.google.gson.annotations.SerializedName

/**
 * Reminder schedule configuration for invoices
 */
data class ReminderSchedule(
    @SerializedName("id")
    val id: String? = null,

    @SerializedName("invoiceId")
    val invoiceId: String,

    @SerializedName("enabled")
    val enabled: Boolean = true,

    @SerializedName("frequency")
    val frequency: ReminderFrequency = ReminderFrequency.WEEKLY,

    @SerializedName("daysBefore")
    val daysBefore: Int = 7,

    @SerializedName("sendEmail")
    val sendEmail: Boolean = true,

    @SerializedName("sendSms")
    val sendSms: Boolean = true,

    @SerializedName("lastSentAt")
    val lastSentAt: String? = null,

    @SerializedName("nextSendAt")
    val nextSendAt: String? = null,

    @SerializedName("createdAt")
    val createdAt: String? = null,

    @SerializedName("updatedAt")
    val updatedAt: String? = null
)

enum class ReminderFrequency {
    @SerializedName("daily")
    DAILY,

    @SerializedName("weekly")
    WEEKLY,

    @SerializedName("biweekly")
    BIWEEKLY,

    @SerializedName("monthly")
    MONTHLY
}

data class ReminderScheduleRequest(
    @SerializedName("invoiceId")
    val invoiceId: String,

    @SerializedName("enabled")
    val enabled: Boolean = true,

    @SerializedName("frequency")
    val frequency: String = "weekly",

    @SerializedName("daysBefore")
    val daysBefore: Int = 7,

    @SerializedName("sendEmail")
    val sendEmail: Boolean = true,

    @SerializedName("sendSms")
    val sendSms: Boolean = true
)

data class ReminderScheduleResponse(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("schedule")
    val schedule: ReminderSchedule? = null,

    @SerializedName("message")
    val message: String? = null
)
