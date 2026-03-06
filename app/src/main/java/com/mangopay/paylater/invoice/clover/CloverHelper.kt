package com.mangopay.paylater.invoice.utils

import android.content.Context
import android.os.RemoteException
import com.clover.sdk.util.CloverAccount
import com.clover.sdk.v1.BindingException
import com.clover.sdk.v1.ClientException
import com.clover.sdk.v1.ServiceException
import com.clover.sdk.v1.merchant.MerchantConnector
import com.clover.sdk.v3.employees.EmployeeConnector
import com.clover.sdk.v3.order.Order
import com.clover.sdk.v3.order.OrderConnector

/**
 * Helper class for Clover SDK operations
 * Handles merchant, employee, and order information
 */
class CloverHelper(private val context: Context) {

    private var merchantConnector: MerchantConnector? = null
    private var employeeConnector: EmployeeConnector? = null
    private var orderConnector: OrderConnector? = null

    companion object {
        // Production Clover App credentials
        // TODO: Replace with your production app credentials from Clover Developer Dashboard
        const val APP_ID = "ZGK52XTGC1KPP"
        const val APP_SECRET = "c6cdfa54-f0f1-63e5-be80-ab0dfd2c2181"

        // OAuth URLs (Production)
        const val OAUTH_URL = "https://www.clover.com/oauth/authorize"
        const val TOKEN_URL = "https://www.clover.com/oauth/token"
    }

    init {
        try {
            val account = CloverAccount.getAccount(context)

            if (account != null) {
                merchantConnector = MerchantConnector(context, account, null)
                merchantConnector?.connect()

                employeeConnector = EmployeeConnector(context, account, null)
                employeeConnector?.connect()

                orderConnector = OrderConnector(context, account, null)
                orderConnector?.connect()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    /**
     * Get the merchant ID from Clover account
     */
    fun getMerchantId(): String? {
        return try {
            merchantConnector?.merchant?.id
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    /**
     * Get the currently logged-in employee
     * This automatically detects who is using the device
     */
    fun getCurrentEmployee(): EmployeeInfo? {
        return try {
            val employee = employeeConnector?.employee
            if (employee != null) {
                EmployeeInfo(
                    id = employee.id,
                    name = employee.name ?: employee.nickname ?: "Unknown Employee",
                    email = employee.email
                )
            } else {
                null
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    /**
     * Get the current active order
     */
    fun getCurrentOrder(): Order? {
        return try {
            // Get the current order from Clover
            // This would typically be passed from the POS activity
            // For now, return null - you'll need to pass this from your POS integration
            null
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    /**
     * Get order by ID
     */
    fun getOrder(orderId: String): Order? {
        return try {
            orderConnector?.getOrder(orderId)
        } catch (e: RemoteException) {
            e.printStackTrace()
            null
        } catch (e: ClientException) {
            e.printStackTrace()
            null
        } catch (e: ServiceException) {
            e.printStackTrace()
            null
        } catch (e: BindingException) {
            e.printStackTrace()
            null
        }
    }

    /**
     * Check if Clover is available on this device
     */
    fun isCloverAvailable(): Boolean {
        return CloverAccount.getAccount(context) != null
    }

    /**
     * Clean up connections
     */
    fun disconnect() {
        merchantConnector?.disconnect()
        employeeConnector?.disconnect()
        orderConnector?.disconnect()
    }
}

/**
 * Simple employee info data class
 */
data class EmployeeInfo(
    val id: String,
    val name: String,
    val email: String?
)
