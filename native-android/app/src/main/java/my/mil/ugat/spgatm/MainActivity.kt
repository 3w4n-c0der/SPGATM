package my.mil.ugat.spgatm

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.webkit.CookieManager
import android.webkit.SslErrorHandler
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.viewinterop.AndroidView

private const val PORTAL_URL = "https://spgatm.ugat.mil.my/"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = Color.White) {
                    SpgatmPortal()
                }
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun SpgatmPortal() {
    val context = androidx.compose.ui.platform.LocalContext.current
    var webView by remember { mutableStateOf<WebView?>(null) }
    var loading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    fun openInBrowser(url: String = PORTAL_URL) {
        runCatching {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        }.onFailure {
            errorMessage = "Pautan tidak dapat dibuka pada peranti ini."
        }
    }

    BackHandler(enabled = true) {
        if (webView?.canGoBack() == true) webView?.goBack()
        else webView?.loadUrl(PORTAL_URL)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                WebView(ctx).apply {
                    webView = this
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    settings.loadsImagesAutomatically = true
                    settings.useWideViewPort = true
                    settings.loadWithOverviewMode = true
                    settings.allowFileAccess = false
                    settings.allowContentAccess = false
                    settings.javaScriptCanOpenWindowsAutomatically = false
                    settings.setSupportMultipleWindows(false)
                    settings.mixedContentMode = android.webkit.WebSettings.MIXED_CONTENT_NEVER_ALLOW
                    settings.safeBrowsingEnabled = true

                    CookieManager.getInstance().setAcceptCookie(true)
                    CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)
                    webChromeClient = WebChromeClient()
                    webViewClient = object : WebViewClient() {
                        override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                            loading = true
                            errorMessage = null
                        }

                        override fun onPageFinished(view: WebView?, url: String?) {
                            loading = false
                        }

                        override fun onReceivedError(
                            view: WebView?,
                            request: WebResourceRequest?,
                            error: WebResourceError?
                        ) {
                            if (request?.isForMainFrame == true) {
                                loading = false
                                errorMessage = "Halaman portal gagal dimuatkan (ralat ${error?.errorCode ?: "?"}). Semak sambungan internet atau cuba buka melalui Chrome."
                            }
                        }

                        override fun onReceivedHttpError(
                            view: WebView?,
                            request: WebResourceRequest?,
                            response: android.webkit.WebResourceResponse?
                        ) {
                            if (request?.isForMainFrame == true && (response?.statusCode ?: 200) >= 400) {
                                loading = false
                                errorMessage = "Portal memulangkan ralat HTTP ${response?.statusCode ?: 0}. Cuba lagi kemudian."
                            }
                        }

                        override fun onReceivedSslError(
                            view: WebView?,
                            handler: SslErrorHandler?,
                            error: android.net.http.SslError?
                        ) {
                            handler?.cancel()
                            loading = false
                            errorMessage = "Pengesahan sijil HTTPS gagal. Sambungan dihentikan demi keselamatan; amaran sijil tidak dipintas."
                        }

                        override fun shouldOverrideUrlLoading(
                            view: WebView?,
                            request: WebResourceRequest?
                        ): Boolean {
                            val uri = request?.url ?: return true
                            val host = uri.host.orEmpty().lowercase()
                            val allowed = uri.scheme == "https" &&
                                (host == "spgatm.ugat.mil.my" || host.endsWith(".ugat.mil.my"))
                            if (allowed) return false
                            if (uri.scheme == "https") openInBrowser(uri.toString())
                            else errorMessage = "Pautan tidak selamat telah disekat."
                            return true
                        }
                    }

                    // Portal rasmi mengawal sendiri langkah username, frasa/gambar keselamatan,
                    // password dan menu selepas login. Aplikasi tidak meniru atau menyimpan kredensial.
                    loadUrl(PORTAL_URL)
                }
            },
            update = { webView = it }
        )

        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.align(Alignment.Center),
                color = Color(0xFF174B3E)
            )
        }

        errorMessage?.let { message ->
            Surface(
                modifier = Modifier.align(Alignment.BottomCenter),
                color = Color(0xFFFFF3E0),
                shadowElevation = 8.dp
            ) {
                androidx.compose.foundation.layout.Column(
                    modifier = Modifier.fillMaxSize(fraction = 0.22f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center
                ) {
                    Text(message, color = Color(0xFF69451D))
                    androidx.compose.material3.TextButton(
                        onClick = {
                            errorMessage = null
                            loading = true
                            webView?.reload()
                        }
                    ) { Text("Cuba lagi") }
                    androidx.compose.material3.TextButton(
                        onClick = { openInBrowser() }
                    ) { Text("Buka melalui Chrome") }
                }
            }
        }
    }
}
