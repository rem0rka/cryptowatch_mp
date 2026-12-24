package com.example.cryptomp

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.IOException
import java.net.URL

private const val API_KEY = "26477417a86c319d88bc0467a3985c0ada7aaa03c28db1658cb9ad5b70028251"

class QuoteRepository {

    suspend fun load(crypto: String, fiat: String): Double = withContext(Dispatchers.IO) {
        val json = getJson("price/bysymbol/$crypto")
        val usdPrice = json.getJSONArray("data").getDouble(0)

        if (fiat == "USD") usdPrice else usdPrice / getUsdRate(fiat)
    }

    // сколько долларов стоит одна единица валюты
    private fun getUsdRate(fiat: String): Double {
        val rates = getJson("rates").getJSONArray("data")
        for (i in 0 until rates.length()) {
            val rate = rates.getJSONObject(i)
            if (rate.getString("symbol") == fiat) {
                return rate.getDouble("rateUsd")
            }
        }
        throw IOException("Нет курса для $fiat")
    }

    private fun getJson(path: String): JSONObject {
        val text = URL("https://rest.coincap.io/v3/$path?apiKey=$API_KEY").readText()
        return JSONObject(text)
    }
}
