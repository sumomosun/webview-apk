package com.sumomosun.chatroom

import android.annotation.SuppressLint
import android.os.Bundle
import android.util.Log
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.appcompat.app.AppCompatActivity
import com.huawei.hms.aaid.HmsInstanceId
import com.huawei.hms.common.ApiException
import java.net.HttpURLConnection
import java.net.URL

class MainActivity : AppCompatActivity() {

    private lateinit var webView: WebView

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        webView = findViewById(R.id.webView)

        val settings: WebSettings = webView.settings
        settings.javaScriptEnabled = true
        settings.domStorageEnabled = true
        settings.databaseEnabled = true
        settings.mediaPlaybackRequiresUserGesture = false

        webView.webViewClient = WebViewClient()
        webView.webChromeClient = WebChromeClient()

        val url = intent.getStringExtra("url") ?: "https://sumomosun.us.ci/room_id=1"
        webView.loadUrl(url)

        getHmsPushToken()
    }

    private fun getHmsPushToken() {
        Thread {
            try {
                val appId = "120532457"
                val token = HmsInstanceId.getInstance(this).getToken(appId, "HCM")
                Log.d("HMSPUSH", "Push Token: $token")
                if (!token.isNullOrEmpty()) {
                    uploadPushToken(token)
                }
            } catch (e: ApiException) {
                Log.e("HMSPUSH", "get token failed: " + e.message)
            }
        }.start()
    }

    private fun uploadPushToken(token: String) {
        Thread {
            try {
                val url = URL("https://sumomosun.us.ci/push-token")
                val conn = url.openConnection() as HttpURLConnection
                conn.requestMethod = "POST"
                conn.doOutput = true
                conn.setRequestProperty("Content-Type", "application/json")
                val body = "{\"token\":\"$token\"}"
                conn.outputStream.use { it.write(body.toByteArray()) }
                Log.d("HMSPUSH", "upload code=${conn.responseCode}")
                conn.disconnect()
            } catch (e: Exception) {
                Log.e("HMSPUSH", "upload failed: " + e.message)
            }
        }.start()
    }

    override fun onBackPressed() {
        if (::webView.isInitialized && webView.canGoBack()) {
            webView.goBack()
        } else {
            super.onBackPressed()
        }
    }
}
