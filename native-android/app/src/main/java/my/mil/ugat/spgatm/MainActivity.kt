package my.mil.ugat.spgatm

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.util.Base64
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
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView

private const val PORTAL_URL = "https://spgatm.ugat.mil.my/"
private val Green = Color(0xFF123D32)
private val DeepGreen = Color(0xFF071F1A)
private val Gold = Color(0xFFC6A45A)
private val Canvas = Color(0xFFF2F4F0)
private val Ink = Color(0xFF182C25)
private val Muted = Color(0xFF738078)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { SpgatmApp() }
    }
}

private enum class AppTab { HOME, SERVICES, ACCOUNT }
private data class Artwork(val full: Bitmap, val tiles: List<Pair<String, Bitmap>>)

@Composable
private fun rememberArtwork(): Artwork? {
    val context = LocalContext.current
    return remember {
        runCatching {
            val encoded = context.assets.open("atm_collage.webp.b64").bufferedReader().use { it.readText() }
            val bytes = Base64.decode(encoded, Base64.DEFAULT)
            val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: error("Artwork tidak dapat dibaca")
            val w = bitmap.width / 2
            val h = bitmap.height / 3
            val labels = listOf("Anggota ATM", "Jet pejuang TUDM", "Kapal TLDM", "Kapal selam", "Kereta kebal")
            Artwork(bitmap, labels.mapIndexed { i, label ->
                label to Bitmap.createBitmap(bitmap, (i % 2) * w, (i / 2) * h, w, h)
            })
        }.getOrNull()
    }
}

@Composable
private fun SpgatmApp() {
    var tab by remember { mutableStateOf(AppTab.HOME) }
    var portal by remember { mutableStateOf(false) }
    var title by remember { mutableStateOf("Portal Rasmi SPGATM") }
    MaterialTheme(colorScheme = lightColorScheme(primary = Green, secondary = Gold, background = Canvas, surface = Color.White)) {
        Scaffold(containerColor = Canvas, bottomBar = {
            NavigationBar(containerColor = Color.White) {
                NavigationBarItem(!portal && tab == AppTab.HOME, { portal = false; tab = AppTab.HOME }, { Icon(Icons.Default.Home, null) }, label = { Text("Utama") })
                NavigationBarItem(!portal && tab == AppTab.SERVICES, { portal = false; tab = AppTab.SERVICES }, { Icon(Icons.Default.Description, null) }, label = { Text("Perkhidmatan") })
                NavigationBarItem(!portal && tab == AppTab.ACCOUNT, { portal = false; tab = AppTab.ACCOUNT }, { Icon(Icons.Default.AccountCircle, null) }, label = { Text("Akaun") })
            }
        }) { padding ->
            if (portal) PortalScreen(title, Modifier.padding(padding)) { portal = false }
            else when (tab) {
                AppTab.HOME -> HomeScreen(Modifier.padding(padding)) { title = it; portal = true }
                AppTab.SERVICES -> ServicesScreen(Modifier.padding(padding)) { title = it; portal = true }
                AppTab.ACCOUNT -> AccountScreen(Modifier.padding(padding)) { title = it; portal = true }
            }
        }
    }
}

@Composable
private fun BrandHeader() {
    Row(Modifier.fillMaxWidth().padding(bottom = 18.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(48.dp).clip(RoundedCornerShape(15.dp)).background(Brush.linearGradient(listOf(Gold, Color(0xFFE8D29A)))), contentAlignment = Alignment.Center) {
            Icon(Icons.Default.Shield, "SPGATM", tint = DeepGreen, modifier = Modifier.size(29.dp))
        }
        Column(Modifier.padding(start = 12.dp)) {
            Text("ANGKATAN TENTERA MALAYSIA", color = Muted, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            Text("SPGATM", color = Green, fontSize = 21.sp, fontWeight = FontWeight.Black, letterSpacing = 1.7.sp)
        }
        Spacer(Modifier.weight(1f))
        Text("RASMI", color = Gold, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.clip(RoundedCornerShape(20.dp)).background(Green).padding(horizontal = 12.dp, vertical = 7.dp))
    }
}

@Composable
private fun MilitaryShowcase() {
    val art = rememberArtwork()
    Column {
        if (art != null) {
            Box(Modifier.fillMaxWidth().height(184.dp).clip(RoundedCornerShape(23.dp))) {
                Image(art.full.asImageBitmap(), "Kolaj aset Angkatan Tentera Malaysia", Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xE6071F1A)))))
                Column(Modifier.align(Alignment.BottomStart).padding(17.dp)) {
                    Text("BERKHIDMAT DEMI NEGARA", color = Gold, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.6.sp)
                    Text("ANGKATAN TENTERA", color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Black)
                    Text("MALAYSIA", color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Black)
                }
            }
            Spacer(Modifier.height(15.dp))
            Text("TIGA DIMENSI • SATU ANGKATAN", color = Color(0xFF987D42), fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
            Spacer(Modifier.height(9.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(11.dp)) {
                itemsIndexed(art.tiles) { _, item ->
                    Column(Modifier.width(164.dp).clip(RoundedCornerShape(16.dp)).background(Color.White)) {
                        Image(item.second.asImageBitmap(), item.first, Modifier.fillMaxWidth().height(92.dp), contentScale = ContentScale.Crop)
                        Text(item.first, color = Ink, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(11.dp))
                    }
                }
            }
        } else {
            Box(Modifier.fillMaxWidth().height(150.dp).clip(RoundedCornerShape(22.dp)).background(Green), contentAlignment = Alignment.Center) {
                Text("ANGKATAN TENTERA MALAYSIA", color = Gold, fontWeight = FontWeight.Black)
            }
        }
    }
}

@Composable
private fun HomeScreen(modifier: Modifier = Modifier, onOpen: (String) -> Unit) {
    Column(modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp)) {
        BrandHeader()
        MilitaryShowcase()
        Spacer(Modifier.height(23.dp))
        Text("PORTAL WARGA ATM", color = Gold, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
        Text("Urusan perkhidmatan", color = Ink, fontSize = 22.sp, fontWeight = FontWeight.Black)
        Spacer(Modifier.height(13.dp))
        PortalActionCard("Log masuk SPGATM", "Akses sistem rasmi penyata gaji", "BUKA PORTAL") { onOpen("Portal Rasmi SPGATM") }
        Spacer(Modifier.height(11.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(11.dp)) {
            MiniActionCard("Penyata Gaji", "Rekod bulanan", Modifier.weight(1f)) { onOpen("Penyata Gaji • Portal SPGATM") }
            MiniActionCard("Borang EC", "Penyata tahunan", Modifier.weight(1f)) { onOpen("Borang EC • Portal SPGATM") }
        }
        Spacer(Modifier.height(17.dp))
        Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Color(0xFFE8EDE7)).padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Security, null, tint = Green)
            Spacer(Modifier.width(10.dp))
            Column {
                Text("Keselamatan maklumat", color = Green, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text("Data gaji kekal di portal rasmi UGAT.", color = Muted, fontSize = 10.sp)
            }
        }
    }
}

@Composable
private fun PortalActionCard(title: String, subtitle: String, action: String, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(19.dp)).background(Brush.horizontalGradient(listOf(Green, DeepGreen))).clickable(onClick = onClick).padding(17.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
            Spacer(Modifier.height(4.dp))
            Text(subtitle, color = Color(0xFFD2DDD5), fontSize = 11.sp)
            Spacer(Modifier.height(11.dp))
            Text(action, color = Gold, fontSize = 9.sp, fontWeight = FontWeight.Black, letterSpacing = 1.4.sp)
        }
        Icon(Icons.Default.ArrowForward, null, tint = Gold, modifier = Modifier.size(25.dp))
    }
}

@Composable
private fun MiniActionCard(title: String, subtitle: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Column(modifier.clip(RoundedCornerShape(17.dp)).background(Color.White).clickable(onClick = onClick).padding(15.dp)) {
        Icon(Icons.Default.Description, null, tint = Gold, modifier = Modifier.size(24.dp))
        Spacer(Modifier.height(12.dp))
        Text(title, color = Ink, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
        Text(subtitle, color = Muted, fontSize = 10.sp)
        Spacer(Modifier.height(10.dp))
        Text("BUKA  ›", color = Green, fontSize = 9.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
    }
}

@Composable
private fun ServicesScreen(modifier: Modifier = Modifier, onOpen: (String) -> Unit) {
    Column(modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp)) {
        BrandHeader()
        Text("KEMUDAHAN WARGA ATM", color = Gold, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
        Text("Perkhidmatan", color = Green, fontSize = 28.sp, fontWeight = FontWeight.Black)
        Text("Pilih urusan untuk diteruskan melalui portal rasmi.", color = Muted, fontSize = 12.sp)
        Spacer(Modifier.height(18.dp))
        PortalActionCard("Penyata Gaji", "Semakan rekod gaji dan dokumen PDF", "TERUSKAN") { onOpen("Penyata Gaji • Portal SPGATM") }
        Spacer(Modifier.height(11.dp))
        PortalActionCard("Borang EC", "Penyata pendapatan tahunan dan PDF", "TERUSKAN") { onOpen("Borang EC • Portal SPGATM") }
        Spacer(Modifier.height(11.dp))
        PortalActionCard("Portal Rasmi", "Log masuk dan urus akaun SPGATM", "BUKA PORTAL") { onOpen("Portal Rasmi SPGATM") }
        Spacer(Modifier.height(20.dp))
        Text("Pautan khusus Penyata Gaji dan Borang EC hanya boleh dipilih selepas log masuk. Aplikasi tidak mereka-reka pautan dalaman.", color = Muted, fontSize = 11.sp, lineHeight = 17.sp)
    }
}

@Composable
private fun AccountScreen(modifier: Modifier = Modifier, onOpen: (String) -> Unit) {
    Column(modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp)) {
        BrandHeader()
        Text("PENGURUSAN PENGGUNA", color = Gold, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
        Text("Akaun", color = Green, fontSize = 28.sp, fontWeight = FontWeight.Black)
        Spacer(Modifier.height(8.dp))
        Text("Urusan akaun dibuat melalui portal rasmi supaya pengesahan dan sesi pengguna kekal di sistem UGAT.", color = Muted, fontSize = 12.sp, lineHeight = 18.sp)
        Spacer(Modifier.height(20.dp))
        PortalActionCard("Buka akaun SPGATM", "Log masuk, semak profil atau daftar keluar", "BUKA PORTAL") { onOpen("Portal Akaun SPGATM") }
        Spacer(Modifier.height(15.dp))
        Text("PERLINDUNGAN DATA", color = Gold, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
        Text("Aplikasi ini tidak menyimpan kata laluan, nombor kad pengenalan atau dokumen penyata gaji.", color = Muted, fontSize = 11.sp, lineHeight = 17.sp)
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun PortalScreen(title: String, modifier: Modifier = Modifier, onClose: () -> Unit) {
    val context = LocalContext.current
    var webView by remember { mutableStateOf<WebView?>(null) }
    var loading by remember { mutableStateOf(true) }
    var pageError by remember { mutableStateOf<String?>(null) }

    fun openBrowser(url: String = PORTAL_URL) {
        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
            .onFailure { pageError = "Browser tidak dapat dibuka pada peranti ini." }
    }

    BackHandler(enabled = true) {
        if (webView?.canGoBack() == true) webView?.goBack() else onClose()
    }

    Column(modifier.fillMaxSize().background(Color.White)) {
        Row(Modifier.fillMaxWidth().background(Green).padding(horizontal = 14.dp, vertical = 13.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("‹", color = Color.White, fontSize = 28.sp, modifier = Modifier.clickable(onClick = onClose).padding(end = 12.dp))
            Column(Modifier.weight(1f)) {
                Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Text("Sambungan ke portal rasmi UGAT", color = Color(0xFFD1DED5), fontSize = 9.sp)
            }
            if (loading) CircularProgressIndicator(color = Gold, modifier = Modifier.size(19.dp), strokeWidth = 2.dp)
        }
        pageError?.let { message ->
            Column(Modifier.fillMaxWidth().background(Color(0xFFFFF5E8)).padding(13.dp)) {
                Text("Portal tidak dapat dipaparkan", color = Color(0xFF8C4A16), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Spacer(Modifier.height(4.dp))
                Text(message, color = Color(0xFF6F5540), fontSize = 11.sp, lineHeight = 16.sp)
                Spacer(Modifier.height(9.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { pageError = null; webView?.reload() }, colors = ButtonDefaults.buttonColors(containerColor = Green)) {
                        Icon(Icons.Default.Refresh, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("Cuba lagi")
                    }
                    OutlinedButton(onClick = { openBrowser() }) {
                        Icon(Icons.Default.OpenInBrowser, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("Buka browser")
                    }
                }
            }
        }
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
                            pageError = null
                        }
                        override fun onPageFinished(view: WebView?, url: String?) { loading = false }
                        override fun onReceivedError(view: WebView?, request: WebResourceRequest?, error: WebResourceError?) {
                            if (request?.isForMainFrame == true) {
                                loading = false
                                pageError = "Ralat rangkaian (" + (error?.errorCode ?: "?") + "). Semak internet atau buka melalui Chrome."
                            }
                        }
                        override fun onReceivedHttpError(view: WebView?, request: WebResourceRequest?, response: android.webkit.WebResourceResponse?) {
                            if (request?.isForMainFrame == true && (response?.statusCode ?: 200) >= 400) {
                                loading = false
                                pageError = "Portal memulangkan kod HTTP " + (response?.statusCode ?: 0) + ". Cuba lagi kemudian."
                            }
                        }
                        override fun onReceivedSslError(view: WebView?, handler: SslErrorHandler?, error: android.net.http.SslError?) {
                            handler?.cancel()
                            loading = false
                            pageError = "Pengesahan sijil HTTPS gagal pada peranti ini. Sambungan dihentikan demi keselamatan. Aplikasi tidak memintas amaran sijil."
                        }
                        override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                            val uri = request?.url ?: return true
                            val host = uri.host.orEmpty().lowercase()
                            val allowed = uri.scheme == "https" && (host == "spgatm.ugat.mil.my" || host.endsWith(".ugat.mil.my"))
                            if (allowed) return false
                            if (uri.scheme == "https") openBrowser(uri.toString()) else pageError = "Pautan tidak selamat telah disekat."
                            return true
                        }
                    }
                    loadUrl(PORTAL_URL)
                }
            },
            update = { webView = it }
        )
    }
}
