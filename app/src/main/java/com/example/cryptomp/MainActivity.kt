package com.example.cryptomp

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ListView
import android.widget.Spinner
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider

class MainActivity : AppCompatActivity() {

    lateinit var viewModel: MainViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        viewModel = ViewModelProvider(this)[MainViewModel::class.java]
        observeViewModel()
        initView()
    }

    private fun observeViewModel() {
        val textQuote = findViewById<TextView>(R.id.text_quote)
        val listHistory = findViewById<ListView>(R.id.list_history)

        viewModel.quote.observe(this) {
            textQuote.text = it
        }
        viewModel.history.observe(this) {
            listHistory.adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, it)
        }
    }

    private fun initView() {
        val spinnerCrypto = findViewById<Spinner>(R.id.spinner_crypto)
        val spinnerFiat = findViewById<Spinner>(R.id.spinner_fiat)
        val editInterval = findViewById<EditText>(R.id.edit_interval)

        findViewById<Button>(R.id.btn_refresh).setOnClickListener {
            viewModel.refresh(
                spinnerCrypto.selectedItem.toString(),
                spinnerFiat.selectedItem.toString()
            )
        }

        findViewById<Button>(R.id.btn_start).setOnClickListener {
            val seconds = (editInterval.text.toString().toLongOrNull() ?: 60).coerceAtLeast(15)
            editInterval.setText(seconds.toString())
            viewModel.startTimer(
                spinnerCrypto.selectedItem.toString(),
                spinnerFiat.selectedItem.toString(),
                seconds
            )
        }

        findViewById<Button>(R.id.btn_stop).setOnClickListener {
            viewModel.stopTimer()
        }
    }
}
