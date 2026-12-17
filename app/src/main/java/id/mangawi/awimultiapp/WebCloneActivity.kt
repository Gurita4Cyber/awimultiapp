package id.mangawi.awimultiapp

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast

/**
 * Layar clone: WebView di dalam aplikasi. Cookie/sesi disimpan aplikasi
 * sendiri; clone duplikat berjalan di proses terpisah (subclass di bawah)
 * sehingga login-nya tidak tercampur dengan clone lain.
 *
 * Catatan jujur: sebagian layanan (mis. Google) kadang menolak login di
 * dalam WebView. Tombol "Browser" membuka alamat yang sama di browser HP
 * sebagai jalan keluar — sesi browser terpisah dari sesi clone.
 */
open class WebCloneActivity : Activity() {

    private lateinit var webView: WebView
    private lateinit var progress: ProgressBar
    private var homeUrl: String = "about:blank"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val name = intent.getStringExtra(EXTRA_NAME) ?: "Clone"
        homeUrl = intent.getStringExtra(EXTRA_URL) ?: "about:blank"
        val color = intent.getIntExtra(EXTRA_COLOR, Ui.ACCENT)

        val root = Ui.column(this).apply { setBackgroundColor(Ui.BG) }

        // Bilah atas: nama clone + tombol muat ulang / browser / beranda
        val bar = Ui.row(this).apply {
            setBackgroundColor(Ui.SURFACE)
            setPadding(Ui.dp(context, 14), Ui.dp(context, 10),
                Ui.dp(context, 8), Ui.dp(context, 10))
        }
        val dot = TextView(this).apply {
            text = "●"; textSize = 14f; setTextColor(color)
            setPadding(0, 0, Ui.dp(context, 8), 0)
        }
        val title = Ui.title(this, name, 17f).apply {
            layoutParams = LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            maxLines = 1
        }
        bar.addView(dot); bar.addView(title)
        bar.addView(barButton("⟳") { webView.reload() })
        bar.addView(barButton("⌂") { webView.loadUrl(homeUrl) })
        bar.addView(barButton("Browser") {
            try {
                startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(webView.url ?: homeUrl)))
            } catch (e: Exception) {
                Toast.makeText(this, "Tidak ada browser yang bisa dibuka",
                    Toast.LENGTH_SHORT).show()
            }
        })
        root.addView(bar)

        progress = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = 100
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, Ui.dp(context, 3))
        }
        root.addView(progress)

        webView = WebView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f)
            setBackgroundColor(Color.WHITE)
        }
        root.addView(webView)
        setContentView(root)

        val settings = webView.settings
        settings.javaScriptEnabled = true
        settings.domStorageEnabled = true
        settings.databaseEnabled = true
        settings.loadWithOverviewMode = true
        settings.useWideViewPort = true
        settings.builtInZoomControls = true
        settings.displayZoomControls = false
        settings.mediaPlaybackRequiresUserGesture = false
        // User-Agent menyerupai Chrome Android biasa (tanpa penanda WebView)
        // supaya peluang login layanan yang ketat lebih besar.
        settings.userAgentString =
            "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 " +
            "(KHTML, like Gecko) Chrome/126.0.0.0 Mobile Safari/537.36"

        val cookies = CookieManager.getInstance()
        cookies.setAcceptCookie(true)
        cookies.setAcceptThirdPartyCookies(webView, true)

        webView.webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                progress.progress = newProgress
                progress.visibility =
                    if (newProgress >= 100) ProgressBar.GONE else ProgressBar.VISIBLE
            }
        }
        webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(
                view: WebView?, request: WebResourceRequest?
            ): Boolean {
                val url = request?.url?.toString() ?: return false
                if (url.startsWith("http://") || url.startsWith("https://")) {
                    return false // tetap di dalam clone
                }
                // Skema lain (intent:, tel:, whatsapp:, dll) lempar ke aplikasi luar.
                return try {
                    startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                    true
                } catch (e: Exception) {
                    true
                }
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                CookieManager.getInstance().flush()
            }
        }

        if (savedInstanceState != null) {
            webView.restoreState(savedInstanceState)
        } else {
            webView.loadUrl(homeUrl)
        }
    }

    private fun barButton(text: String, onClick: () -> Unit): TextView =
        TextView(this).apply {
            this.text = text
            textSize = 15f
            setTextColor(Ui.TEXT)
            gravity = Gravity.CENTER
            background = Ui.rounded(Ui.SURFACE2, 10, context)
            setPadding(Ui.dp(context, 12), Ui.dp(context, 7),
                Ui.dp(context, 12), Ui.dp(context, 7))
            val lp = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT)
            lp.marginStart = Ui.dp(context, 6)
            layoutParams = lp
            setOnClickListener { onClick() }
        }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        webView.saveState(outState)
    }

    override fun onPause() {
        super.onPause()
        CookieManager.getInstance().flush()
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (::webView.isInitialized && webView.canGoBack()) {
            webView.goBack()
        } else {
            @Suppress("DEPRECATION") super.onBackPressed()
        }
    }

    companion object {
        const val EXTRA_NAME = "extra_name"
        const val EXTRA_URL = "extra_url"
        const val EXTRA_COLOR = "extra_color"
    }
}

// Subclass kosong: masing-masing dideklarasikan di manifest dengan proses
// sendiri (:clone2..:clone9) untuk sesi login terpisah.
class WebCloneActivity2 : WebCloneActivity()
class WebCloneActivity3 : WebCloneActivity()
class WebCloneActivity4 : WebCloneActivity()
class WebCloneActivity5 : WebCloneActivity()
class WebCloneActivity6 : WebCloneActivity()
class WebCloneActivity7 : WebCloneActivity()
class WebCloneActivity8 : WebCloneActivity()
class WebCloneActivity9 : WebCloneActivity()
