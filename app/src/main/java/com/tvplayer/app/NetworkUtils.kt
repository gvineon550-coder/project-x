package com.tvplayer.app
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import java.net.InetSocketAddress
import java.net.Socket

object NetworkUtils {
    fun isOnline(context: Context): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = cm.activeNetwork ?: return false
        val capabilities = cm.getNetworkCapabilities(network) ?: return false
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
               capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    }

    fun ping(host: String = "api.live.vkvideo.ru"): Long {
        return try {
            val start = System.currentTimeMillis()
            val socket = Socket()
            socket.connect(InetSocketAddress(host, 443), 2000)
            socket.close()
            System.currentTimeMillis() - start
        } catch (e: Exception) { -1L }
    }

    fun measureSpeed(host: String = "api.live.vkvideo.ru"): Double {
        return try {
            val url = java.net.URL("https://$host")
            val conn = url.openConnection() as java.net.HttpURLConnection
            conn.connectTimeout = 3000
            conn.readTimeout = 5000
            conn.requestMethod = "GET"
            val start = System.currentTimeMillis()
            val input = conn.inputStream
            val buffer = ByteArray(1024)
            var totalBytes = 0L
            var bytesRead = 0
            while (true) {
                bytesRead = input.read(buffer)
                if (bytesRead == -1) break
                totalBytes += bytesRead
                if (totalBytes > 1024 * 1024 || (System.currentTimeMillis() - start) > 2000) break
            }
            input.close()
            val elapsed = System.currentTimeMillis() - start
            if (elapsed > 0) (totalBytes * 8.0 / 1000.0 / 1000.0) / (elapsed / 1000.0) else 0.0
        } catch (e: Exception) { 0.0 }
    }
}
