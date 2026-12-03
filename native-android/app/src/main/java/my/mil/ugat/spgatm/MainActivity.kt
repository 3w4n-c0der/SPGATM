package my.mil.ugat.spgatm

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.webkit.SafeBrowsingResponse
import android.webkit.SslErrorHandler
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView

private const val PORTAL_URL = "https://spgatm.ugat.mil.my/"
private val MilitaryGreen = Color(0xFF123D32)
private val DeepGreen = Color(0xFF082B22)
private val Gold = Color(0xFFC6A45A)
private val Canvas = Color(0xFFF4F6F3)
private val Ink = Color(0xFF20352B)
private val Muted = Color(0xFF78877D)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { SpgatmApp() }
    }
}

private enum class AppTab(val label: String) {
    HOME("Utama"), SERVICES("Perkhidmatan"), ACCOUNT("Akaun")
}

@Composable
private fun SpgatmApp() {
    var tab by remember { mutableStateOf(AppTab.HOME) }
    var showPortal by remember { mutableStateOf(false) }
    var portalTitle by remember { mutableStateOf("Portal Rasmi SPGATM") }

    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = MilitaryGreen,
            secondary = Gold,
            background = Canvas,
            surface = Color.White
        )
    ) {
        Scaffold(
            containerColor = Canvas,
            bottomBar = {
                NavigationBar(containerColor = Color.White) {
                    NavigationBarItem(
                        selected = !showPortal && tab == AppTab.HOME,
                        onClick = { showPortal = false; tab = AppTab.HOME },
                        icon = { Icon(Icons.Default.Home, contentDescription = null) },
                        label = { Text("Utama") }
                    )
                    NavigationBarItem(
                        selected = !showPortal && tab == AppTab.SERVICES,
                        onClick = { showPortal = false; tab = AppTab.SERVICES },
                        icon = { Icon(Icons.Default.GridView, contentDescription = null) },
                        label = { Text("Perkhidmatan") }
                    )
                    NavigationBarItem(
                        selected = !showPortal && tab == AppTab.ACCOUNT,
                        onClick = { showPortal = false; tab = AppTab.ACCOUNT },
                        icon = { Icon(Icons.Default.AccountCircle, contentDescription = null) },
                        label = { Text("Akaun") }
                    )
                }
            }
        ) { padding ->
            if (showPortal) {
                PortalScreen(
                    title = portalTitle,
                    modifier = Modifier.padding(padding),
                    onClose = { showPortal = false }
                )
            } else {
                when (tab) {
                    AppTab.HOME -> HomeScreen(
                        modifier = Modifier.padding(padding),
                        onOpenPortal = { portalTitle = "Portal Rasmi SPGATM"; showPortal = true }
                    )
                    AppTab.SERVICES -> ServicesScreen(
                        modifier = Modifier.padding(padding),
                        onOpen = { label -> portalTitle = label; showPortal = true }
                    )
                    AppTab.ACCOUNT -> AccountScreen(
                        modifier = Modifier.padding(padding),
                        onOpenPortal = { portalTitle = "Portal Rasmi SPGATM"; showPortal = true }
                    )
                }
            }
        }
    }
}

@Composable
private fun BrandHeader() {
    Row(
        modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(48.dp).background(Color.White, RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text("ATM", color = MilitaryGreen, fontWeight = FontWeight.Black, fontSize = 15.sp)
        }
        Column(Modifier.padding(start = 12.dp)) {
            Text("ANGKATAN TENTERA MALAYSIA", color = Muted, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            Text("SPGATM", color = MilitaryGreen, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.5.sp)
        }
    }
}

@Composable
private fun HomeScreen(modifier: Modifier = Modifier, onOpenPortal: () -> Unit) {
    Column(
        modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 22.dp)
    ) {
        BrandHeader()
        Column(
            Modifier.fillMaxWidth().background(
                androidx.compose.ui.graphics.Brush.linearGradient(listOf(MilitaryGreen, DeepGreen)),
                RoundedCornerShape(24.dp)
            ).padding(22.dp)
        ) {
            Text("SISTEM PENYATA GAJI", color = Gold, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.7.sp)
            Spacer(Modifier.height(17.dp))
            Text("Urusan gaji,", color = Color.White, fontSize = 29.sp, fontWeight = FontWeight.ExtraBold)
            Text("lebih mudah.", color = Gold, fontSize = 29.sp, fontWeight = FontWeight.ExtraBold)
            Spacer(Modifier.height(10.dp))
            Text(
                "Akses penyata gaji dan penyata pendapatan Angkatan Tentera Malaysia melalui sistem rasmi.",
                color = Color(0xFFD5E0D8), fontSize = 12.sp, lineHeight = 18.sp
            )
            Spacer(Modifier.height(20.dp))
            Button(
                onClick = onOpenPortal,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = DeepGreen),
                shape = RoundedCornerShape(13.dp)
            ) {
                Text("Log masuk ke SPGATM", fontWeight = FontWeight.Bold)
                Spacer(Modifier.width(8.dp))
                Icon(Icons.Default.OpenInNew, contentDescription = null)
            }
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Security, contentDescription = null, tint = Gold, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(7.dp))
                Text("Pengesahan melalui portal rasmi UGAT", color = Color(0xFFC7D5CC), fontSize = 10.sp)
            }
        }
        Spacer(Modifier.height(26.dp))
        Text("AKSES PANTAS", color = Color(0xFF9B8249), fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.6.sp)
        Text("Perkhidmatan utama", color = Ink, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ServiceCard("Penyata Gaji", "Semak penyata bulanan", Modifier.weight(1f), onOpenPortal)
            ServiceCard("Borang EC", "Penyata pendapatan tahunan", Modifier.weight(1f), onOpenPortal)
        }
        Spacer(Modifier.height(16.dp))
        Row(
            Modifier.fillMaxWidth().background(Color(0xFFFAF8F0), RoundedCornerShape(15.dp)).padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.Security, contentDescription = null, tint = Color(0xFF8B7137))
            Spacer(Modifier.width(10.dp))
            Column {
                Text("Akses yang lebih selamat", color = Color(0xFF61583E), fontWeight = FontWeight.Bold, fontSize = 11.sp)
                Text("Data akaun diproses oleh portal rasmi SPGATM.", color = Muted, fontSize = 10.sp)
            }
        }
    }
}

@Composable
private fun ServiceCard(title: String, description: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Column(
        modifier.background(Color.White, RoundedCornerShape(17.dp)).clickable(onClick = onClick).padding(14.dp)
    ) {
        Icon(Icons.Default.Description, contentDescription = null, tint = MilitaryGreen, modifier = Modifier.size(25.dp))
        Spacer(Modifier.height(13.dp))
        Text(title, color = Ink, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        Spacer(Modifier.height(5.dp))
        Text(description, color = Muted, fontSize = 10.sp, lineHeight = 14.sp)
        Spacer(Modifier.height(10.dp))
        Text("Buka portal  ›", color = MilitaryGreen, fontWeight = FontWeight.Bold, fontSize = 10.sp)
    }
}

@Composable
private fun ServicesScreen(modifier: Modifier = Modifier, onOpen: (String) -> Unit) {
    Column(modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp)) {
        BrandHeader()
        Text("KEMUDAHAN SPGATM", color = Color(0xFF9B8249), fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
        Text("Perkhidmatan", color = MilitaryGreen, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
        Text("Pilih urusan untuk diteruskan melalui portal rasmi.", color = Muted, fontSize = 12.sp)
        Spacer(Modifier.height(20.dp))
        ServiceRow("Penyata Gaji", "Rekod gaji dan dokumen PDF") { onOpen("Penyata Gaji") }
        ServiceRow("Borang EC", "Penyata pendapatan tahunan") { onOpen("Borang EC") }
        ServiceRow("Bantuan & panduan", "Rujuk maklumat di portal rasmi") { onOpen("Bantuan & panduan") }
    }
}

@Composable
private fun ServiceRow(title: String, subtitle: String, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(bottom = 10.dp).background(Color.White, RoundedCornerShape(15.dp))
            .clickable(onClick = onClick).padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Default.Description, contentDescription = null, tint = MilitaryGreen)
        Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
            Text(title, color = Ink, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Text(subtitle, color = Muted, fontSize = 10.sp)
        }
        Text("›", color = MilitaryGreen, fontSize = 24.sp)
    }
}

@Composable
private fun AccountScreen(modifier: Modifier = Modifier, onOpenPortal: () -> Unit) {
    Column(modifier.fillMaxSize().padding(20.dp)) {
        BrandHeader()
        Text("PENGURUSAN PENGGUNA", color = Color(0xFF9B8249), fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
        Text("Akaun", color = MilitaryGreen, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
        Spacer(Modifier.height(8.dp))
        Text("Tetapan akaun dan urusan peribadi dikendalikan melalui sistem rasmi.", color = Muted, fontSize = 12.sp, lineHeight = 18.sp)
        Spacer(Modifier.height(20.dp))
        Button(onClick = onOpenPortal, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = MilitaryGreen)) {
            Text("Buka portal rasmi")
            Spacer(Modifier.width(8.dp))
            Icon(Icons.Default.OpenInNew, contentDescription = null)
        }
        Spacer(Modifier.height(14.dp))
        Text("Untuk keselamatan, aplikasi ini tidak menyimpan kata laluan atau maklumat peribadi.", color = Muted, fontSize = 11.sp, lineHeight = 17.sp)
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun PortalScreen(title: String, modifier: Modifier = Modifier, onClose: () -> Unit) {
    var webView by remember { mutableStateOf<WebView?>(null) }
    var canGoBack by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(true) }
    var pageError by remember { mutableStateOf<String?>(null) }

    BackHandler(enabled = canGoBack || true) {
        if (webView?.canGoBack() == true) webView?.goBack() else onClose()
    }

    Column(modifier.fillMaxSize().background(Color.White)) {
        Row(
            Modifier.fillMaxWidth().background(MilitaryGreen).padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("‹", color = Color.White, fontSize = 28.sp, modifier = Modifier.clickable(onClick = onClose).padding(horizontal = 8.dp))
            Text(title, color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            if (loading) CircularProgressIndicator(color = Gold, modifier = Modifier.size(19.dp), strokeWidth = 2.dp)
        }
        pageError?.let {
            Text(it, color = Color(0xFF9B3434), fontSize = 12.sp, modifier = Modifier.padding(12.dp))
        }
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { context ->
                WebView(context).apply {
                    webView = this
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    settings.allowFileAccess = false
                    settings.allowContentAccess = false
                    settings.javaScriptCanOpenWindowsAutomatically = false
                    settings.setSupportMultipleWindows(false)
                    settings.mixedContentMode = android.webkit.WebSettings.MIXED_CONTENT_NEVER_ALLOW
                    settings.safeBrowsingEnabled = true
                    webChromeClient = WebChromeClient()
                    webViewClient = object : WebViewClient() {
                        override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                            loading = true
                            pageError = null
                            canGoBack = view?.canGoBack() == true
                        }
                        override fun onPageFinished(view: WebView?, url: String?) {
                            loading = false
                            canGoBack = view?.canGoBack() == true
                        }
                        override fun onReceivedError(view: WebView?, request: WebResourceRequest?, err: WebResourceError?) {
                            if (request?.isForMainFrame == true) {
                                loading = false
                                pageError = "Halaman portal tidak dapat dimuat. Semak sambungan internet dan cuba lagi."
                            }
                        }
                        override fun onReceivedSslError(view: WebView?, handler: SslErrorHandler?, error: android.net.http.SslError?) {
                            handler?.cancel()
                            loading = false
                            this@apply.let { error = "Sambungan selamat gagal disahkan. Akses telah dihentikan." }
                        }
                        override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                            val uri: Uri = request?.url ?: return true
                            val host = uri.host.orEmpty().lowercase()
                            val allowed = uri.scheme == "https" && (host == "spgatm.ugat.mil.my" || host.endsWith(".ugat.mil.my"))
                            return !allowed
                        }
                    }
                    loadUrl(PORTAL_URL)
                }
            },
            update = { canGoBack = it.canGoBack() }
        )
    }
}
