package com.mangopay.paylater.invoice

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.mangopay.paylater.invoice.models.Invoice
import com.mangopay.paylater.invoice.network.ApiService
import com.mangopay.paylater.invoice.network.ApiResponse
import com.mangopay.paylater.invoice.network.InvoiceResponse
import com.mangopay.paylater.invoice.utils.CloverHelper
import com.mangopay.paylater.invoice.utils.EmployeeInfo
import retrofit2.Call
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import retrofit2.Callback
import retrofit2.Response
import java.text.SimpleDateFormat
import java.util.*

/**
 * Invoice Tender Activity - Bilingual Support
 * Automatically displays in French or English based on device language settings
 *
 * Updated to use string resources for full bilingual support
 */
class InvoiceTenderActivity : AppCompatActivity() {

    private lateinit var apiService: ApiService
    private lateinit var cloverHelper: CloverHelper

    // UI Components
    private lateinit var tvEmployeeInfo: TextView
    private lateinit var etCustomerName: EditText
    private lateinit var etCustomerEmail: EditText
    private lateinit var etCustomerPhone: EditText
    private lateinit var btnSelectDueDate: Button
    private lateinit var tvSelectedDate: TextView
    private lateinit var spinnerReminderFrequency: Spinner
    private lateinit var etNotes: EditText
    private lateinit var btnSendInvoice: Button

    // Data
    private var merchantId: String? = null
    private var orderId: String? = null
    private var currentEmployee: EmployeeInfo? = null
    private var selectedDueDate: Calendar = Calendar.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_invoice_tender)

        // Initialize
        apiService = ApiService.create()
        cloverHelper = CloverHelper(this)

        // Initialize views first so UI is ready
        initializeViews()
        setupListeners()
        setupReminderFrequencySpinner()

        // Check if Clover is available
        if (!cloverHelper.isCloverAvailable()) {
            Toast.makeText(this, R.string.error_clover_not_available, Toast.LENGTH_LONG).show()
            finish()
            return
        }

        // Load employee info (this is a local call, safe on main thread)
        loadEmployeeInfo()

        // Get merchant and order info on background thread (FIXES CRASH)
        lifecycleScope.launch {
            merchantId = withContext(Dispatchers.IO) {
                cloverHelper.getMerchantId()
            }
            orderId = intent.getStringExtra("ORDER_ID") ?: withContext(Dispatchers.IO) {
                cloverHelper.getCurrentOrder()?.id
            }

            if (merchantId == null) {
                Toast.makeText(
                    this@InvoiceTenderActivity,
                    R.string.error_merchant_not_found,
                    Toast.LENGTH_LONG
                ).show()
                finish()
                return@launch
            }

            if (orderId == null) {
                Toast.makeText(
                    this@InvoiceTenderActivity,
                    R.string.error_order_not_found,
                    Toast.LENGTH_LONG
                ).show()
                finish()
                return@launch
            }

            // Merchant and order loaded successfully — enable the send button
            btnSendInvoice.isEnabled = true
        }

        // Disable send button until merchant/order info is loaded
        btnSendInvoice.isEnabled = false
    }

    private fun initializeViews() {
        tvEmployeeInfo = findViewById(R.id.tvEmployeeInfo)
        etCustomerName = findViewById(R.id.etCustomerName)
        etCustomerEmail = findViewById(R.id.etCustomerEmail)
        etCustomerPhone = findViewById(R.id.etCustomerPhone)
        btnSelectDueDate = findViewById(R.id.btnSelectDueDate)
        tvSelectedDate = findViewById(R.id.tvSelectedDate)
        spinnerReminderFrequency = findViewById(R.id.spinnerReminderFrequency)
        etNotes = findViewById(R.id.etNotes)
        btnSendInvoice = findViewById(R.id.btnSendInvoice)
    }

    private fun setupListeners() {
        btnSelectDueDate.setOnClickListener {
            showDatePicker()
        }

        btnSendInvoice.setOnClickListener {
            createInvoice()
        }
    }

    private fun loadEmployeeInfo() {
        tvEmployeeInfo.text = getString(R.string.loading_employee_info)

        val employee = cloverHelper.getCurrentEmployee()
        if (employee != null) {
            currentEmployee = employee
            displayEmployeeInfo()
        } else {
            tvEmployeeInfo.text = getString(R.string.error_employee_not_found)
        }
    }

    private fun displayEmployeeInfo() {
        currentEmployee?.let {
            tvEmployeeInfo.text = "${it.name} (${it.id})"
        }
    }

    private fun setupReminderFrequencySpinner() {
        // Create array of reminder frequencies using string resources
        val frequencies = arrayOf(
            getString(R.string.reminder_daily),
            getString(R.string.reminder_weekly),
            getString(R.string.reminder_biweekly),
            getString(R.string.reminder_monthly)
        )

        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, frequencies)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerReminderFrequency.adapter = adapter

        // Default to weekly
        spinnerReminderFrequency.setSelection(1)
    }

    private fun showDatePicker() {
        val calendar = Calendar.getInstance()

        val datePickerDialog = DatePickerDialog(
            this,
            { _, year, month, dayOfMonth ->
                selectedDueDate.set(year, month, dayOfMonth)
                updateSelectedDateDisplay()
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )

        // Set minimum date to today
        datePickerDialog.datePicker.minDate = calendar.timeInMillis
        datePickerDialog.show()
    }

    private fun updateSelectedDateDisplay() {
        val dateFormat = SimpleDateFormat("MMMM dd, yyyy", Locale.getDefault())
        tvSelectedDate.text = dateFormat.format(selectedDueDate.time)
    }

    private fun createInvoice() {
        // Validate inputs
        val customerName = etCustomerName.text.toString().trim()
        val customerEmail = etCustomerEmail.text.toString().trim()
        val customerPhone = etCustomerPhone.text.toString().trim()
        val notes = etNotes.text.toString().trim()

        if (customerName.isEmpty()) {
            Toast.makeText(this, R.string.error_missing_fields, Toast.LENGTH_SHORT).show()
            etCustomerName.requestFocus()
            return
        }

        if (customerEmail.isEmpty() || !android.util.Patterns.EMAIL_ADDRESS.matcher(customerEmail).matches()) {
            Toast.makeText(this, R.string.error_invalid_email, Toast.LENGTH_SHORT).show()
            etCustomerEmail.requestFocus()
            return
        }

        if (tvSelectedDate.text == "No date selected") {
            Toast.makeText(this, R.string.error_invalid_date, Toast.LENGTH_SHORT).show()
            return
        }

        // Get reminder frequency (convert display text back to API value)
        val reminderFrequency = when (spinnerReminderFrequency.selectedItemPosition) {
            0 -> "daily"
            1 -> "weekly"
            2 -> "biweekly"
            3 -> "monthly"
            else -> "weekly"
        }

        // Format due date for API
        val dueDateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val dueDate = dueDateFormat.format(selectedDueDate.time)

        // Create invoice object
        val invoice = Invoice(
            merchantId = merchantId!!,
            orderId = orderId!!,
            customerName = customerName,
            customerEmail = customerEmail,
            customerPhone = customerPhone.ifEmpty { null },
            dueDate = dueDate,
            reminderFrequency = reminderFrequency,
            notes = notes.ifEmpty { null },
            employeeId = currentEmployee?.id,
            employeeName = currentEmployee?.name,
            lineItems = null // Will be added in future version
        )

        // Show loading
        btnSendInvoice.isEnabled = false
        btnSendInvoice.text = getString(R.string.loading_creating_invoice)

        // Send to API
        apiService.createInvoice(invoice).enqueue(object : Callback<ApiResponse<InvoiceResponse>> {
            override fun onResponse(
                call: Call<ApiResponse<InvoiceResponse>>,
                response: Response<ApiResponse<InvoiceResponse>>
            ) {
                btnSendInvoice.isEnabled = true
                btnSendInvoice.text = getString(R.string.button_send_invoice)

                if (response.isSuccessful && response.body()?.success == true) {
                    Toast.makeText(
                        this@InvoiceTenderActivity,
                        getString(R.string.success_invoice_created),
                        Toast.LENGTH_LONG
                    ).show()
                    finish()
                } else {
                    Toast.makeText(
                        this@InvoiceTenderActivity,
                        getString(R.string.error_create_invoice),
                        Toast.LENGTH_LONG
                    ).show()
                }
            }

            override fun onFailure(call: Call<ApiResponse<InvoiceResponse>>, t: Throwable) {
                btnSendInvoice.isEnabled = true
                btnSendInvoice.text = getString(R.string.button_send_invoice)

                Toast.makeText(
                    this@InvoiceTenderActivity,
                    getString(R.string.error_network),
                    Toast.LENGTH_LONG
                ).show()
            }
        })
    }

    override fun onDestroy() {
        super.onDestroy()
        cloverHelper.disconnect()
    }
}