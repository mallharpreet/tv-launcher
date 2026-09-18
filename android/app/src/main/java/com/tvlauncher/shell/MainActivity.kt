package com.tvlauncher.shell

import android.app.Activity
import android.content.Context
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.view.WindowManager
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    private lateinit var webView: WebView
    private lateinit var errorPanel: LinearLayout
    private lateinit var errorUrl: TextView
    private lateinit var serverUrlInput: EditText
    private lateinit var saveButton: Button
    private lateinit var retryButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        setContentView(R.layout.activity_main)
        bindViews()
        setupWebView()
        loadServer()
    }

    private fun bindViews() {
        webView = findViewById(R.id.web_view)
        errorPanel = findViewById(R.id.error_panel)
        errorUrl = findViewById(R.id.error_url)
        serverUrlInput = findViewById(R.id.server_url_input)
        saveButton = findViewById(R.id.save_button)
        retryButton = findViewById(R.id.retry_button)
        saveButton.setOnClickListener(::onSaveClicked)
        retryButton.setOnClickListener(::onRetryClicked)
    }

    private fun setupWebView() {
        webView.setBackgroundColor(Color.parseColor("#0B0D12"))
        webView.isFocusable = true
        webView.isFocusableInTouchMode = true
        applyWebSettings(webView.settings)
        webView.webViewClient = ServerWebViewClient(this)
        webView.webChromeClient = WebChromeClient()
    }

    private fun applyWebSettings(settings: WebSettings) {
        settings.javaScriptEnabled = true
        settings.domStorageEnabled = true
        settings.mediaPlaybackRequiresUserGesture = false
        settings.useWideViewPort = true
        settings.loadWithOverviewMode = true
        settings.builtInZoomControls = false
        settings.displayZoomControls = false
        settings.setSupportZoom(false)
        settings.mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
    }

    fun loadServer() {
        val serverUrl = readServerUrl()
        errorPanel.visibility = View.GONE
        webView.visibility = View.VISIBLE
        errorUrl.text = serverUrl
        serverUrlInput.setText(serverUrl)
        webView.loadUrl(serverUrl)
        webView.requestFocus()
    }

    fun showConnectionError() {
        val serverUrl = readServerUrl()
        errorUrl.text = serverUrl
        serverUrlInput.setText(serverUrl)
        webView.visibility = View.GONE
        errorPanel.visibility = View.VISIBLE
        serverUrlInput.requestFocus()
    }

    private fun onSaveClicked(view: View) {
        val typedUrl = serverUrlInput.text.toString().trim()

        if (typedUrl.isEmpty()) {
            return
        }

        saveServerUrl(typedUrl)
        loadServer()
    }

    private fun onRetryClicked(view: View) {
        loadServer()
    }

    private fun readServerUrl(): String {
        val stored = getPreferences(Context.MODE_PRIVATE).getString(SERVER_URL_KEY, null)

        if (!stored.isNullOrBlank()) {
            return stored
        }

        return BuildConfig.SERVER_URL
    }

    private fun saveServerUrl(url: String) {
        getPreferences(Context.MODE_PRIVATE)
            .edit()
            .putString(SERVER_URL_KEY, url)
            .apply()
    }

    override fun onBackPressed() {
        if (webView.canGoBack()) {
            webView.goBack()
            return
        }

        super.onBackPressed()
    }

    companion object {
        private const val SERVER_URL_KEY = "server_url"
    }
}
