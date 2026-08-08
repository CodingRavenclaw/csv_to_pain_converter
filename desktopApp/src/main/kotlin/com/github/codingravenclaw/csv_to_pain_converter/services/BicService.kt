package com.github.codingravenclaw.csv_to_pain_converter.services

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URI

object BicService {

    /**
     * Asynchronously retrieves the BIC for a given IBAN using the OpenIBAN REST API.
     *
     * This function sanitizes the input IBAN, executes an HTTP GET request to `openiban.com`,
     * and extracts the BIC from the JSON response using regular expressions.
     *
     * Configured with a 4-second connection and read timeout, gracefully returning `null`
     * if network errors or parsing issues occur.
     *
     * @param iban The IBAN to look up (can contain spaces or non-alphanumeric characters).
     * @return The matching BIC as a [String], or `null` if the IBAN is invalid,
     *         no BIC was found, or a network error occurred.
     */
    suspend fun fetchBicForIban(iban: String): String? = withContext(Dispatchers.IO) {
        val cleanIban: String = iban.uppercase().replace(Regex("[^A-Z0-9]"), "")
        if (cleanIban.length < 15) return@withContext null

        try {
            val urlString = "https://openiban.com/validate/$cleanIban?getBIC=true&validateBankCode=true"
            val url = URI.create(urlString).toURL()

            val connection: HttpURLConnection = url.openConnection() as HttpURLConnection
            connection.requestMethod = "GET"
            connection.setRequestProperty("User-Agent", "Mozilla/5.0")
            connection.setRequestProperty("Accept", "application/json")
            connection.connectTimeout = 4000
            connection.readTimeout = 4000

            if (connection.responseCode == 200) {
                val jsonResponse: String = connection.inputStream.bufferedReader().use { it.readText() }
                val isValid: Boolean = jsonResponse.contains(""""valid":\s*true""".toRegex())

                if (isValid) {
                    val bicRegex = Regex(""""bic"\s*:\s*"([^"]+)"""")
                    val match: MatchResult? = bicRegex.find(jsonResponse)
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