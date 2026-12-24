package com.example.cryptomp

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.json.JSONException
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainViewModel : ViewModel() {
    private val repository = QuoteRepository()
    private var timerJob: Job? = null

    val quote = MutableLiveData<String>()
    val history = MutableLiveData<List<String>>(emptyList())

    fun refresh(crypto: String, fiat: String) {
        viewModelScope.launch { loadQuote(crypto, fiat) }
    }

    fun startTimer(crypto: String, fiat: String, seconds: Long) {
        stopTimer()
        timerJob = viewModelScope.launch {
            while (true) {
                loadQuote(crypto, fiat)
                delay(seconds * 1000)
            }
        }
    }

    fun stopTimer() {
        timerJob?.cancel()
    }

    private suspend fun loadQuote(crypto: String, fiat: String) {
        try {
            val price = repository.load(crypto, fiat)
            val text = "1 $crypto = ${String.format("%.4f", price)} $fiat"
            val time = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())

            quote.value = text
            // новая запись в начало списка
            history.value = listOf("$time   $text") + history.value.orEmpty()
        } catch (e: IOException) {
            quote.value = "Ошибка: $e"
        } catch (e: JSONException) {
            quote.value = "Неверный ответ сервера"
        }
    }
}
