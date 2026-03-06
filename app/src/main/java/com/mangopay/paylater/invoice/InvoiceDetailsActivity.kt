package com.mangopay.paylater.invoice

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.mangopay.paylater.invoice.databinding.ActivityInvoiceDetailsBinding

class InvoiceDetailsActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityInvoiceDetailsBinding
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityInvoiceDetailsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        loadInvoices()
    }
    
    private fun loadInvoices() {
        binding.tvInvoiceList.text = "No invoices yet"
    }
}
