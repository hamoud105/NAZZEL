package com.nazzel.app

import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.webkit.CookieManager
import android.webkit.URLUtil
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import android.app.Activity

class MainActivity : Activity() {
    private lateinit var browser: WebView
    private lateinit var address: EditText
    private lateinit var status: TextView
    private lateinit var homePanel: LinearLayout
    private var downloadCount = 0

    private val dark = Color.rgb(16, 24, 32)
    private val panel = Color.rgb(27, 39, 49)
    private val mint = Color.rgb(22, 184, 154)
    private val white = Color.WHITE
    private val muted = Color.rgb(175, 190, 198)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildScreen()
        configureBrowser()
        handleIncomingIntent(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingIntent(intent)
    }

    private fun buildScreen() {
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(dark)
            layoutDirection = View.LAYOUT_DIRECTION_RTL
            setPadding(16, 12, 16, 8)
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val brand = TextView(this).apply {
            text = "نَزِّل"
            textSize = 28f
            setTextColor(mint)
            setTypeface(null, android.graphics.Typeface.BOLD)
        }
        val tagline = TextView(this).apply {
            text = "  متصفحك ومدير تنزيلاتك"
            textSize = 12f
            setTextColor(muted)
        }
        header.addView(brand)
        header.addView(tagline)
        page.addView(header)

        address = EditText(this).apply {
            hint = "الصق الرابط أو ابحث هنا"
            textSize = 14f
            singleLine = true
            setTextColor(white)
            setHintTextColor(muted)
            setPadding(14, 4, 14, 4)
            setBackgroundColor(panel)
            layoutDirection = View.LAYOUT_DIRECTION_LTR
        }
        val addressRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, 12, 0, 8)
        }
        val go = makeButton("اذهب", mint, dark)
        go.setOnClickListener { openAddress() }
        addressRow.addView(address, LinearLayout.LayoutParams(0, 50, 1f))
        addressRow.addView(go, LinearLayout.LayoutParams(76, 50))
        page.addView(addressRow)

        val nav = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }
        val home = makeButton("الرئيسية", panel, white)
        val downloads = makeButton("التنزيلات", panel, white)
        val back = makeButton("رجوع", panel, white)
        home.setOnClickListener { showHome() }
        downloads.setOnClickListener {
            startActivity(Intent(DownloadManager.ACTION_VIEW_DOWNLOADS))
        }
        back.setOnClickListener { if (::browser.isInitialized && browser.canGoBack()) browser.goBack() }
        nav.addView(home, LinearLayout.LayoutParams(0, 44, 1f).apply { marginEnd = 5 })
        nav.addView(downloads, LinearLayout.LayoutParams(0, 44, 1f).apply { marginEnd = 5 })
        nav.addView(back, LinearLayout.LayoutParams(0, 44, 1f))
        page.addView(nav)

        status = TextView(this).apply {
            text = "جاهز لاستقبال رابط للمشاهدة أو التنزيل"
            textSize = 12f
            setTextColor(muted)
            setPadding(2, 10, 2, 8)
        }
        page.addView(status)

        homePanel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(12, 28, 12, 28)
        }
        val welcome = TextView(this).apply {
            text = "أهلاً بك في نَزِّل"
            textSize = 23f
            setTextColor(white)
            setTypeface(null, android.graphics.Typeface.BOLD)
            gravity = Gravity.CENTER
        }
        val hint = TextView(this).apply {
            text = "الصق رابطاً في الأعلى، أو استخدم زر المشاركة من التطبيق الذي تتصفحه واختر نَزِّل."
            textSize = 14f
            setTextColor(muted)
            gravity = Gravity.CENTER
            setPadding(12, 14, 12, 14)
        }
        homePanel.addView(welcome)
        homePanel.addView(hint)
        page.addView(homePanel, LinearLayout.LayoutParams(-1, 0, 1f))

        browser = WebView(this)
        browser.visibility = View.GONE
        page.addView(browser, LinearLayout.LayoutParams(-1, 0, 1f))

        val footer = TextView(this).apply {
            text = "نَزِّل  •  الإصدار التجريبي 0.1"
            textSize = 10f
            setTextColor(muted)
            gravity = Gravity.CENTER
            setPadding(0, 8, 0, 2)
        }
        page.addView(footer)
        setContentView(page)
    }

    private fun makeButton(label: String, bg: Int, fg: Int): Button =
        Button(this).apply {
            text = label
            textSize = 12f
            isAllCaps = false
            setTextColor(fg)
            setBackgroundColor(bg)
            minHeight = 0
            minimumHeight = 0
            setPadding(6, 0, 6, 0)
        }

    private fun configureBrowser() {
        browser.settings.javaScriptEnabled = true
        browser.settings.domStorageEnabled = true
        browser.settings.loadsImagesAutomatically = true
        browser.settings.userAgentString = browser.settings.userAgentString
        CookieManager.getInstance().setAcceptCookie(true)
        browser.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView?, url: String?) {
                status.text = url ?: "تم تحميل الصفحة"
                address.setText(url ?: "")
            }
        }
        browser.webChromeClient = WebChromeClient()
        browser.setDownloadListener { url, userAgent, contentDisposition, mimeType, _ ->
            try {
                val request = DownloadManager.Request(Uri.parse(url))
                request.setMimeType(mimeType)
                request.addRequestHeader("User-Agent", userAgent)
                val cookie = CookieManager.getInstance().getCookie(url)
                if (!cookie.isNullOrBlank()) request.addRequestHeader("Cookie", cookie)
                request.setTitle(URLUtil.guessFileName(url, contentDisposition, mimeType))
                request.setDescription("جارٍ تنزيل الملف بواسطة نَزِّل")
                request.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                request.setDestinationInExternalPublicDir(
                    android.os.Environment.DIRECTORY_DOWNLOADS,
                    URLUtil.guessFileName(url, contentDisposition, mimeType)
                )
                val manager = getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
                manager.enqueue(request)
                downloadCount++
                status.text = "بدأ التنزيل — $downloadCount"
                Toast.makeText(this, "بدأ تنزيل الملف", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(this, "تعذر بدء التنزيل من هذا الرابط", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun openAddress() {
        var value = address.text.toString().trim()
        if (value.isEmpty()) return
        if (!value.contains("://")) {
            value = if (value.contains(".") && !value.contains(" ")) "https://$value"
                    else "https://www.google.com/search?q=" + Uri.encode(value)
        }
        showBrowser()
        browser.loadUrl(value)
    }

    private fun showBrowser() {
        homePanel.visibility = View.GONE
        browser.visibility = View.VISIBLE
    }

    private fun showHome() {
        browser.stopLoading()
        browser.visibility = View.GONE
        homePanel.visibility = View.VISIBLE
        status.text = "جاهز"
    }

    private fun handleIncomingIntent(intent: Intent?) {
        if (intent == null) return
        val shared = when (intent.action) {
            Intent.ACTION_SEND -> intent.getStringExtra(Intent.EXTRA_TEXT)
            Intent.ACTION_VIEW -> intent.dataString
            else -> null
        }?.trim()
        if (!shared.isNullOrEmpty()) {
            val url = Regex("""https?://\S+""").find(shared)?.value ?: shared
            address.setText(url)
            if (url.startsWith("http://") || url.startsWith("https://")) {
                showBrowser()
                browser.loadUrl(url)
                status.text = "تم استقبال الرابط"
            }
        }
    }

    override fun onDestroy() {
        if (::browser.isInitialized) browser.destroy()
        super.onDestroy()
    }
}
