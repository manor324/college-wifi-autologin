package com.college.wifiautologin

import android.net.Network
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

object WifiPortalClient {
    private const val LOGIN_URL = "http://172.16.16.16:8090/login.xml"
    private const val REFERRER_URL = "http://172.16.16.16:8090/httpclient.html"

    data class LoginResult(val success: Boolean, val message: String)

    fun login(username: String, password: String, wifiNetwork: Network?): LoginResult {
        if (username.isBlank() || password.isBlank()) {
            return LoginResult(false, "Username or password is empty.")
        }

        return try {
            val url = URL(LOGIN_URL)
            val connection = (wifiNetwork?.openConnection(url) ?: url.openConnection()) as HttpURLConnection
            connection.requestMethod = "POST"
            connection.connectTimeout = 5000
            connection.readTimeout = 5000
            connection.doOutput = true
            connection.setRequestProperty("Content-Type", "application/x-www-form-urlencoded")
            connection.setRequestProperty("Referer", REFERRER_URL)

            val timestampMs = System.currentTimeMillis().toString()
            val body = listOf(
                "mode" to "191",
                "username" to username,
                "password" to password,
                "a" to timestampMs,
                "producttype" to "0"
            ).joinToString("&") { (k, v) ->
                "${URLEncoder.encode(k, "UTF-8")}=${URLEncoder.encode(v, "UTF-8")}"
            }

            OutputStreamWriter(connection.outputStream, Charsets.UTF_8).use { writer ->
                writer.write(body)
                writer.flush()
            }

            val code = connection.responseCode
            val responseText = (if (code in 200..299) connection.inputStream else connection.errorStream)
                ?.bufferedReader(Charsets.UTF_8)
                ?.use { it.readText() }
                .orEmpty()

            connection.disconnect()

            val isLive = responseText.contains("<status>LIVE</status>", ignoreCase = true) ||
                responseText.contains("signed in", ignoreCase = true)
            val xmlMessage = Regex("<message><!\\[CDATA\\[(.*?)]]></message>", RegexOption.DOT_MATCHES_ALL)
                .find(responseText)?.groupValues?.getOrNull(1)
                ?: Regex("<message>(.*?)</message>", RegexOption.DOT_MATCHES_ALL)
                    .find(responseText)?.groupValues?.getOrNull(1)

            if (isLive) {
                LoginResult(true, xmlMessage ?: "Logged in to College Wi-Fi!")
            } else {
                LoginResult(false, xmlMessage ?: "HTTP $code: $responseText".take(160))
            }
        } catch (e: Exception) {
            LoginResult(false, "Could not reach portal (not on college Wi-Fi?): ${e.message}")
        }
    }
}
