package com.dipesht16.riftwalls.data.service

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import java.io.IOException
import java.net.ConnectException
import java.net.NoRouteToHostException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.net.ssl.SSLException

object NetworkHelper {

    fun isOnline(context: Context): Boolean {
        val cm = context.applicationContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return false
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
            (caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) ||
                caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) ||
                caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN))
    }

    fun isNetworkError(t: Throwable?): Boolean {
        var cur: Throwable? = t
        while (cur != null) {
            when (cur) {
                is UnknownHostException,
                is SocketTimeoutException,
                is ConnectException,
                is NoRouteToHostException,
                is SSLException -> return true
                is IOException -> {
                    val msg = cur.message?.lowercase().orEmpty()
                    if (msg.contains("unable to resolve") ||
                        msg.contains("failed to connect") ||
                        msg.contains("network") ||
                        msg.contains("timeout") ||
                        msg.contains("connection reset")
                    ) {
                        return true
                    }
                }
            }
            cur = cur.cause
        }
        return false
    }
}
