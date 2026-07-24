package org.example.csv_to_pain_converter.network

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URI

object BicLookupService {
    suspend fun fetchBicForIban(iban: String): String? = withContext(Dispatchers.IO) {
        val cleanIban = iban.uppercase().replace(Regex("[^A-Z0-9]"), "")
        if (cleanIban.length < 15) return@withContext null

        try {
            val urlString = "https://openiban.com/validate/$cleanIban?getBIC=true&validateBankCode=true"
            val url = URI.create(urlString).toURL()

            val connection = url.openConnection() as HttpURLConnection
            connection.requestMethod = "GET"
            connection.setRequestProperty("User-Agent", "Mozilla/5.0")
            connection.setRequestProperty("Accept", "application/json")
            connection.connectTimeout = 4000
            connection.readTimeout = 4000

            if (connection.responseCode == 200) {
                val jsonResponse = connection.inputStream.bufferedReader().use { it.readText() }
                val isValid = jsonResponse.contains(""""valid":\s*true""".toRegex())

                if (isValid) {
                    val bicRegex = Regex(""""bic"\s*:\s*"([^"]+)"""")
                    val match = bicRegex.find(jsonResponse)
                    return@withContext match?.groupValues?.get(1)
                }
            } else {
                println("OpenIBAN HTTP Fehler: ${connection.responseCode}")
            }
            null
        } catch (e: Exception) {
            println("BIC-Abfrage fehlgeschlagen: ${e.message}")
            null
        }
    }
}