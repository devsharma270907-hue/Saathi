
package com.saathi

import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import android.util.Log

object SaathiAiClient {

    private const val API_URL =
        "http://127.0.0.1:8000/analyze"

    fun analyze(message: String): JSONObject? {

        var connection: HttpURLConnection? = null

        return try {

            Log.d("SaathiAI", "Connecting to backend")

            connection = URL(API_URL)
                .openConnection() as HttpURLConnection

            connection.requestMethod = "POST"

            connection.setRequestProperty(
                "Content-Type",
                "application/json"
            )

            connection.connectTimeout = 10000
            connection.readTimeout = 120000
            connection.doOutput = true

            val body = JSONObject()
            body.put("message", message)

            connection.outputStream.use {
                it.write(
                    body.toString()
                        .toByteArray(Charsets.UTF_8)
                )
            }

            Log.d("SaathiAI", "Request sent")

            val status = connection.responseCode

            Log.d("SaathiAI", "HTTP Status: $status")

            if (status == 200) {

                val response = connection.inputStream
                    .bufferedReader()
                    .use { it.readText() }

                val result = JSONObject(response)

                Log.d(
                    "SaathiAI",
                    "Gemini response received successfully"
                )

                result

            } else {

                Log.e(
                    "SaathiAI",
                    "Backend returned HTTP $status"
                )

                null
            }

        } catch (e: Exception) {

            Log.e(
                "SaathiAI",
                "Connection error",
                e
            )

            null

        } finally {

            connection?.disconnect()
        }
    }
}
