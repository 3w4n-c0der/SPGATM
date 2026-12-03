MainActivity


package my.gov.mindef.spgatm

import android.os.Bundle
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import kotlinx.coroutines.launch
import android.webkit.WebView
import android.webkit.WebViewClient
import android.webkit.WebResourceRequest
import android.webkit.CookieManager as AndroidCookieManager
import androidx.compose.ui.viewinterop.AndroidView

private val NavyBlue = Color(0xFF102A43)
private val ChampagneGold = Color(0xFFC6A15B)
private val WarmWhite = Color(0xFFF7F5EF)
private val SoftWhite = Color(0xFFFFFEFA)
private val DarkText = Color(0xFF243746)
private val MutedText = Color(0xFF718096)

private enum class LoginStage {
    USERNAME,
    SECURITY,
    PASSWORD
}

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            SPGATMApp()
        }
    }
}

@Composable
fun SPGATMApp() {

    var connectionStatus by remember {
        mutableStateOf("Belum diuji")
    }

    var copyMessage by remember {
        mutableStateOf("")
    }

    var isSubmitting by remember {
        mutableStateOf(false)
    }

    var loginStage by remember {
        mutableStateOf(LoginStage.USERNAME)
    }

    var pageInfo by remember {
        mutableStateOf<SpgatmPageInfo?>(null)
    }

    var securityBitmap by remember {
        mutableStateOf<android.graphics.Bitmap?>(null)
    }

    var showDiagnostics by remember {
        mutableStateOf(false)
    }

    // Status login dan navigasi dashboard.
    var isLoggedIn by remember {
        mutableStateOf(false)
    }

    var activePortalPage by remember {
        mutableStateOf("Utama")
    }

    var portalPageInfo by remember {
        mutableStateOf<SpgatmPortalPageInfo?>(null)
    }

    var portalStatus by remember {
        mutableStateOf("")
    }

    val context = LocalContext.current

    val clipboard = remember(context) {
        context.getSystemService(Context.CLIPBOARD_SERVICE)
                as ClipboardManager
    }

    val client = remember(context) {
        SpgatmClient(context)
    }

    val scope = rememberCoroutineScope()

    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = NavyBlue,
            secondary = ChampagneGold,
            background = WarmWhite,
            surface = SoftWhite,
            onPrimary = Color.White,
            onSecondary = NavyBlue,
            onBackground = DarkText,
            onSurface = DarkText
        )
    ) {

        Box(
            modifier = Modifier.fillMaxSize()
        ) {

            if (isLoggedIn) {

                if (portalPageInfo == null) {

                    DashboardHomeScreen(
                        isSubmitting = isSubmitting,
                        statusMessage = portalStatus,

                        onOpenPayslip = {

                            if (!isSubmitting) {

                                activePortalPage = "Slip Gaji"
                                isSubmitting = true
                                portalStatus =
                                    "Sedang mendapatkan halaman Slip Gaji..."

                                scope.launch {

                                    try {

                                        val result =
                                            client.inspectPayslipPage()

                                        portalPageInfo = result

                                        portalStatus =
                                            "Pemeriksaan halaman Slip Gaji selesai."

                                    } catch (error: Exception) {

                                        portalStatus =
                                            "Gagal membuka Slip Gaji: " +
                                                    "${error::class.simpleName} - ${error.message}"

                                    } finally {

                                        isSubmitting = false
                                    }
                                }
                            }
                        },

                        onOpenBorangEC = {

                            if (!isSubmitting) {

                                activePortalPage = "Borang EC"
                                isSubmitting = true
                                portalStatus =
                                    "Sedang mendapatkan halaman Borang EC..."

                                scope.launch {

                                    try {

                                        val result =
                                            client.inspectBorangECPage()

                                        portalPageInfo = result

                                        portalStatus =
                                            "Pemeriksaan halaman Borang EC selesai."

                                    } catch (error: Exception) {

                                        portalStatus =
                                            "Gagal membuka Borang EC: " +
                                                    "${error::class.simpleName} - ${error.message}"

                                    } finally {

                                        isSubmitting = false
                                    }
                                }
                            }
                        },

                        onOpenSettings = {

                            if (!isSubmitting) {

                                activePortalPage = "Pengaturan"
                                isSubmitting = true
                                portalStatus =
                                    "Sedang mendapatkan halaman Pengaturan..."

                                scope.launch {

                                    try {

                                        val result =
                                            client.inspectUserInfoPage()

                                        portalPageInfo = result

                                        portalStatus =
                                            "Pemeriksaan halaman Pengaturan selesai."

                                    } catch (error: Exception) {

                                        portalStatus =
                                            "Gagal membuka Pengaturan: " +
                                                    "${error::class.simpleName} - ${error.message}"

                                    } finally {

                                        isSubmitting = false
                                    }
                                }
                            }
                        }
                    )

                } else {

                    if (
                        activePortalPage == "Slip Gaji" ||
                        activePortalPage == "Borang EC"
                    ) {
                        val targetUrl = client.portalPageUrl(activePortalPage)
                        PortalWebViewScreen(
                            pageName = activePortalPage,
                            pageUrl = targetUrl,
                            sessionCookies = client.webViewCookies(targetUrl),
                            onBack = {
                                portalPageInfo = null
                                activePortalPage = "Utama"
                                portalStatus = ""
                            }
                        )
                    } else {
                        PortalPageScreen(
                            pageName = activePortalPage,
                            pageInfo = portalPageInfo!!,
                            statusMessage = portalStatus,
                            isSubmitting = isSubmitting,
                            onBack = {
                                portalPageInfo = null
                                activePortalPage = "Utama"
                                portalStatus = ""
                            }
                        )
                    }
                }

            } else {

                LoginScreen(
                    stage = loginStage,
                    pageInfo = pageInfo,
                    securityBitmap = securityBitmap,
                    isSubmitting = isSubmitting,

                    onSubmitUsername = { username ->

                        if (username.isBlank()) {

                            connectionStatus =
                                "Sila masukkan nama pengguna."

                        } else if (!isSubmitting) {

                            isSubmitting = true
                            copyMessage = ""
                            securityBitmap = null

                            connectionStatus =
                                "Sedang menghantar nama pengguna ke portal..."

                            scope.launch {

                                try {

                                    val info = client.submitUsername(
                                        username.trim()
                                    )

                                    pageInfo = info

                                    if (info.securityPromptFound) {

                                        loginStage = LoginStage.SECURITY

                                        connectionStatus =
                                            "Username diterima. Memuatkan gambar keselamatan..."

                                        try {

                                            securityBitmap =
                                                client.loadSecurityImage()

                                            connectionStatus =
                                                if (securityBitmap != null) {
                                                    "Gambar keselamatan berjaya dimuatkan."
                                                } else {
                                                    "Gambar keselamatan tidak dapat dimuatkan."
                                                }

                                        } catch (error: Exception) {

                                            connectionStatus =
                                                "Gambar gagal dimuatkan: ${error.message}"
                                        }

                                    } else if (info.passwordFieldFound) {

                                        loginStage = LoginStage.PASSWORD

                                        connectionStatus =
                                            "Portal memaparkan ruangan kata laluan."

                                    } else {

                                        loginStage = LoginStage.USERNAME

                                        connectionStatus =
                                            "Portal tidak memaparkan peringkat pengesahan keselamatan."
                                    }

                                    connectionStatus +=
                                        "\n\n" + formatDiagnostics(info)

                                } catch (error: Exception) {

                                    connectionStatus =
                                        "Penghantaran gagal: " +
                                                "${error::class.simpleName} - ${error.message}"

                                } finally {

                                    isSubmitting = false
                                }
                            }
                        }
                    },

                    onConfirmSecurity = { isCorrect ->

                        if (!isSubmitting) {

                            isSubmitting = true

                            connectionStatus =
                                if (isCorrect) {
                                    "Sedang menghantar pengesahan YA ke portal..."
                                } else {
                                    "Sedang menghantar pengesahan TIDAK ke portal..."
                                }

                            scope.launch {

                                try {

                                    val info =
                                        client.confirmSecurityImage(isCorrect)

                                    pageInfo = info

                                    when {

                                        info.passwordFieldFound -> {

                                            loginStage =
                                                LoginStage.PASSWORD

                                            connectionStatus =
                                                "Pengesahan diterima. Ruangan kata laluan telah dipaparkan."
                                        }

                                        info.securityPromptFound -> {

                                            loginStage =
                                                LoginStage.SECURITY

                                            connectionStatus =
                                                "Portal masih memaparkan pengesahan keselamatan."

                                            securityBitmap =
                                                client.loadSecurityImage()
                                        }

                                        info.usernameFieldFound -> {

                                            loginStage =
                                                LoginStage.USERNAME

                                            securityBitmap = null

                                            connectionStatus =
                                                "Portal kembali ke halaman username."
                                        }

                                        else -> {

                                            connectionStatus =
                                                "Portal telah memberikan respons. Semak diagnostik."
                                        }
                                    }

                                    connectionStatus +=
                                        "\n\n" + formatDiagnostics(info)

                                } catch (error: Exception) {

                                    connectionStatus =
                                        "Pengesahan gagal: " +
                                                "${error::class.simpleName} - ${error.message}"

                                } finally {

                                    isSubmitting = false
                                }
                            }
                        }
                    },

                    onSubmitPassword = { password ->

                        if (password.isBlank()) {

                            connectionStatus =
                                "Sila masukkan kata laluan."

                        } else if (!isSubmitting) {

                            isSubmitting = true
                            copyMessage = ""

                            connectionStatus =
                                "Sedang menghantar permintaan log masuk ke portal..."

                            scope.launch {

                                try {

                                    val info =
                                        client.submitPassword(password)

                                    pageInfo = info

                                    connectionStatus = when {

                                        info.passwordFieldFound -> {

                                            "Portal masih memaparkan ruangan kata laluan. " +
                                                    "Log masuk belum disahkan. Semak respons portal."
                                        }

                                        info.securityPromptFound -> {

                                            loginStage = LoginStage.SECURITY

                                            securityBitmap =
                                                client.loadSecurityImage()

                                            "Portal kembali ke peringkat pengesahan keselamatan."
                                        }

                                        info.usernameFieldFound -> {

                                            loginStage = LoginStage.USERNAME

                                            securityBitmap = null

                                            "Portal kembali ke halaman nama pengguna. " +
                                                    "Log masuk belum disahkan."
                                        }

                                        else -> {

                                            if (isAuthenticatedDashboard(info)) {

                                                isLoggedIn = true
                                                activePortalPage = "Utama"
                                                portalPageInfo = null
                                                portalStatus = ""

                                                "Log masuk berjaya. Selamat datang ke SPGATM."

                                            } else {

                                                "Respons log masuk diterima, tetapi dashboard belum dapat disahkan. " +
                                                        "Sila semak diagnostik."
                                            }
                                        }
                                    }

                                    connectionStatus +=
                                        "\n\n" + formatDiagnostics(info)

                                } catch (error: Exception) {

                                    connectionStatus =
                                        "Log masuk gagal dihantar: " +
                                                "${error::class.simpleName} - ${error.message}"

                                } finally {

                                    isSubmitting = false
                                }
                            }
                        }
                    }
                )

                // Butang diagnostik hanya dipaparkan pada skrin login.
                if (!isLoggedIn) {

                    OutlinedButton(
                        onClick = {
                            showDiagnostics = true
                        },

                        enabled = !isSubmitting,

                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 8.dp),

                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = SoftWhite,
                            contentColor = NavyBlue
                        ),

                        border = ButtonDefaults.outlinedButtonBorder(
                            enabled = !isSubmitting
                        )
                    ) {

                        Text(
                            text = "DIAGNOSTIK",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // TETINGKAP DIAGNOSTIK

        if (showDiagnostics) {

            AlertDialog(

                onDismissRequest = {
                    showDiagnostics = false
                },

                containerColor = SoftWhite,

                title = {

                    Text(
                        text = "Ujian Sambungan SPGATM",
                        color = NavyBlue,
                        fontWeight = FontWeight.Bold
                    )
                },

                text = {

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 420.dp)
                    ) {

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f, fill = false)
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 4.dp)
                        ) {

                            Text(
                                text = connectionStatus,
                                color = DarkText,
                                fontSize = 11.sp
                            )
                        }

                        if (copyMessage.isNotEmpty()) {

                            Spacer(
                                modifier = Modifier.height(8.dp)
                            )

                            Text(
                                text = copyMessage,
                                color = NavyBlue,
                                fontSize = 11.sp
                            )
                        }
                    }
                },

                confirmButton = {

                    Button(
                        onClick = {

                            if (!isSubmitting) {

                                copyMessage = ""

                                isSubmitting = true

                                connectionStatus =
                                    "Sedang menghubungi portal..."

                                scope.launch {

                                    try {

                                        val info =
                                            client.checkPortalConnection()

                                        connectionStatus =
                                            "Sambungan berjaya\n\n" +
                                                    formatDiagnostics(info)

                                    } catch (error: Exception) {

                                        connectionStatus =
                                            "Sambungan gagal: " +
                                                    "${error::class.simpleName} - ${error.message}"

                                    } finally {

                                        isSubmitting = false
                                    }
                                }
                            }
                        },

                        enabled = !isSubmitting,

                        colors = ButtonDefaults.buttonColors(
                            containerColor = NavyBlue
                        )
                    ) {

                        Text(
                            if (isSubmitting) {
                                "SEDANG DIUJI..."
                            } else {
                                "UJI SAMBUNGAN"
                            }
                        )
                    }
                },

                dismissButton = {

                    Row {

                        TextButton(
                            onClick = {

                                clipboard.setPrimaryClip(
                                    ClipData.newPlainText(
                                        "Diagnostik SPGATM",
                                        connectionStatus
                                    )
                                )

                                copyMessage =
                                    "Diagnostik telah disalin."
                            },

                            enabled = connectionStatus != "Belum diuji" &&
                                    !connectionStatus.startsWith("Sedang")
                        ) {

                            Text("SALIN DIAGNOSTIK")
                        }

                        TextButton(
                            onClick = {
                                showDiagnostics = false
                            }
                        ) {

                            Text(
                                text = "TUTUP",
                                color = NavyBlue
                            )
                        }
                    }
                }
            )
        }
    }
}

// ---------------------------------------------------------
// AUTHENTICATION CHECK
// ---------------------------------------------------------

private fun isAuthenticatedDashboard(
    info: SpgatmPageInfo
): Boolean {

    val hasDashboardTitle =
        info.pageTitle.contains(
            "Paparan Utama",
            ignoreCase = true
        )

    val hasPayslipLink =
        info.navigationDetails.any {
            it.contains("lnkPayslip", ignoreCase = true)
        }

    val hasBorangECLink =
        info.navigationDetails.any {
            it.contains("lnkBorangEC", ignoreCase = true)
        }

    return hasDashboardTitle &&
            hasPayslipLink &&
            hasBorangECLink
}

// ---------------------------------------------------------
// LOGIN DIAGNOSTICS
// ---------------------------------------------------------

private fun formatDiagnostics(
    info: SpgatmPageInfo
): String {

    return """
        HTTP: ${info.statusCode}
        Tajuk: ${info.pageTitle}
        Form Action: ${info.formAction}

        Username field: ${info.usernameFieldFound}
        Username button: ${info.usernameButtonFound}

        Security prompt: ${info.securityPromptFound}
        Security image: ${info.securityImageUrl.isNotBlank()}
        Security image URL: ${info.securityImageUrl}

        YA available: ${info.captchaYesAvailable}
        TIDAK available: ${info.captchaNoAvailable}
        Password field: ${info.passwordFieldFound}

        Hidden fields:
        ${info.hiddenFieldNames.joinToString("\n")}

        FORM FIELDS:
        ${info.formFieldDetails.joinToString("\n")}

        BUTTONS:
        ${info.buttonDetails.joinToString("\n")}

        LABELS:
        ${info.labelDetails.joinToString("\n")}

        IMAGE CANDIDATES:
        ${info.imageCandidates.joinToString("\n")}

        PORTAL NAVIGATION:
        ${info.navigationDetails.joinToString("\n")}
    """.trimIndent()
}

// ---------------------------------------------------------
// DASHBOARD SCREEN
// ---------------------------------------------------------

@Composable
private fun DashboardScreen(
    isSubmitting: Boolean,
    statusMessage: String,
    onOpenPayslip: () -> Unit,
    onOpenBorangEC: () -> Unit,
    onOpenSettings: () -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmWhite)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 28.dp)
    ) {

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Image(
                painter = painterResource(
                    id = R.drawable.logo_atm
                ),
                contentDescription = "Logo Angkatan Tentera Malaysia",
                modifier = Modifier.size(66.dp),
                contentScale = ContentScale.Fit
            )

            Spacer(
                modifier = Modifier.width(14.dp)
            )

            Column {

                Text(
                    text = "SPGATM",
                    fontSize = 25.sp,
                    fontWeight = FontWeight.Bold,
                    color = NavyBlue,
                    letterSpacing = 1.5.sp
                )

                Text(
                    text = "SISTEM PENYATA GAJI ATM",
                    fontSize = 10.sp,
                    color = MutedText,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        Spacer(
            modifier = Modifier.height(30.dp)
        )

        Text(
            text = "Dashboard Utama",
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold,
            color = NavyBlue
        )

        Spacer(
            modifier = Modifier.height(6.dp)
        )

        Text(
            text = "Selamat datang ke aplikasi SPGATM.",
            fontSize = 13.sp,
            color = MutedText
        )

        Spacer(
            modifier = Modifier.height(26.dp)
        )

        DashboardMenuCard(
            title = "Slip Gaji",
            description = "Lihat dan semak penyata gaji bulanan.",
            symbol = "SG",
            enabled = !isSubmitting,
            onClick = onOpenPayslip
        )

        Spacer(
            modifier = Modifier.height(14.dp)
        )

        DashboardMenuCard(
            title = "Borang EC",
            description = "Lihat dan semak penyata pendapatan tahunan.",
            symbol = "EC",
            enabled = !isSubmitting,
            onClick = onOpenBorangEC
        )

        Spacer(
            modifier = Modifier.height(14.dp)
        )

        DashboardMenuCard(
            title = "Pengaturan",
            description = "Urus maklumat dan tetapan akaun SPGATM.",
            symbol = "⚙",
            enabled = !isSubmitting,
            onClick = onOpenSettings
        )

        if (isSubmitting) {

            Spacer(
                modifier = Modifier.height(24.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {

                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = ChampagneGold,
                    strokeWidth = 2.dp
                )

                Spacer(
                    modifier = Modifier.width(12.dp)
                )

                Text(
                    text = "Sedang menghubungi portal...",
                    color = MutedText,
                    fontSize = 12.sp
                )
            }
        }

        if (statusMessage.isNotBlank() && !isSubmitting) {

            Spacer(
                modifier = Modifier.height(16.dp)
            )

            Text(
                text = statusMessage,
                color = MutedText,
                fontSize = 11.sp
            )
        }

        Spacer(
            modifier = Modifier.height(36.dp)
        )

        HorizontalDivider(
            color = ChampagneGold.copy(alpha = 0.5f)
        )

        Spacer(
            modifier = Modifier.height(16.dp)
        )

        Text(
            text = "Sistem Penyata Gaji Angkatan Tentera Malaysia",
            fontSize = 10.sp,
            color = MutedText
        )

        Spacer(
            modifier = Modifier.height(6.dp)
        )

        Text(
            text = "Aplikasi ini dibangunkan oleh Kapt (PTT) Ridzwan - RSD",
            fontSize = 10.sp,
            color = MutedText
        )
    }
}

// ---------------------------------------------------------
// DASHBOARD MENU CARD
// ---------------------------------------------------------

@Composable
private fun DashboardMenuCard(
    title: String,
    description: String,
    symbol: String,
    enabled: Boolean,
    onClick: () -> Unit
) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                enabled = enabled,
                onClick = onClick
            ),

        shape = RoundedCornerShape(18.dp),

        colors = CardDefaults.cardColors(
            containerColor = SoftWhite
        ),

        elevation = CardDefaults.cardElevation(
            defaultElevation = 3.dp
        )
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),

            verticalAlignment = Alignment.CenterVertically
        ) {

            Box(
                modifier = Modifier
                    .size(54.dp)
                    .background(
                        NavyBlue,
                        RoundedCornerShape(14.dp)
                    ),

                contentAlignment = Alignment.Center
            ) {

                Text(
                    text = symbol,
                    color = ChampagneGold,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(
                modifier = Modifier.width(16.dp)
            )

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    text = title,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = NavyBlue
                )

                Spacer(
                    modifier = Modifier.height(4.dp)
                )

                Text(
                    text = description,
                    fontSize = 12.sp,
                    color = MutedText
                )
            }

            Text(
                text = "›",
                fontSize = 28.sp,
                color = ChampagneGold,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

// ---------------------------------------------------------
// PORTAL WEB VIEW - render halaman asal SPGATM tanpa pecahkan HTML
// ---------------------------------------------------------

@Composable
private fun PortalWebViewScreen(
    pageName: String,
    pageUrl: String,
    sessionCookies: List<String>,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(NavyBlue)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onBack) {
                Text("‹ Utama", color = ChampagneGold, fontWeight = FontWeight.Bold)
            }
            Text(
                text = pageName,
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }

        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { context ->
                WebView(context).apply {
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    settings.loadWithOverviewMode = true
                    settings.useWideViewPort = true
                    settings.builtInZoomControls = true
                    settings.displayZoomControls = false
                    settings.javaScriptCanOpenWindowsAutomatically = false
                    settings.allowFileAccess = false
                    settings.allowContentAccess = false
                    webViewClient = WebViewClient()
                    val manager = AndroidCookieManager.getInstance()
                    manager.setAcceptCookie(true)
                    if (sessionCookies.isEmpty()) {
                        loadUrl(pageUrl)
                    } else {
                        val pending = java.util.concurrent.atomic.AtomicInteger(sessionCookies.size)
                        sessionCookies.forEach { cookie ->
                            manager.setCookie(pageUrl, "$cookie; Path=/; Secure") {
                                if (pending.decrementAndGet() == 0) {
                                    manager.flush()
                                    post { loadUrl(pageUrl) }
                                }
                            }
                        }
                    }
                }
            },
            update = { view ->
                if (view.url == null) view.loadUrl(pageUrl)
            }
        )
    }
}

// ---------------------------------------------------------
// PORTAL PAGE SCREEN
// ---------------------------------------------------------

@Composable
private fun PortalPageScreen(
    pageName: String,
    pageInfo: SpgatmPortalPageInfo,
    statusMessage: String,
    isSubmitting: Boolean,
    onBack: () -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmWhite)
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(NavyBlue)
                .padding(
                    horizontal = 18.dp,
                    vertical = 16.dp
                ),

            verticalAlignment = Alignment.CenterVertically
        ) {

            TextButton(
                onClick = onBack
            ) {

                Text(
                    text = "‹ Utama",
                    color = ChampagneGold,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(
                modifier = Modifier.width(8.dp)
            )

            Text(
                text = pageName,
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {

            if (isSubmitting) {

                CircularProgressIndicator(
                    color = ChampagneGold
                )

            } else {

                Text(
                    text = statusMessage,
                    color = MutedText,
                    fontSize = 12.sp
                )

                Spacer(
                    modifier = Modifier.height(16.dp)
                )

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = SoftWhite
                    )
                ) {

                    Column(
                        modifier = Modifier.padding(18.dp)
                    ) {

                        Text(
                            text = "Maklumat Halaman Portal",
                            color = NavyBlue,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(
                            modifier = Modifier.height(12.dp)
                        )

                        PortalInfoLine(
                            label = "Tajuk",
                            value = pageInfo.pageTitle
                        )

                        PortalInfoLine(
                            label = "HTTP",
                            value = pageInfo.statusCode.toString()
                        )

                        PortalInfoLine(
                            label = "Alamat halaman",
                            value = pageInfo.finalUrl
                        )

                        PortalInfoLine(
                            label = "Form Action",
                            value = pageInfo.formAction
                        )
                    }
                }

                Spacer(
                    modifier = Modifier.height(16.dp)
                )

                if (pageInfo.pageText.isNotBlank()) {

                    PortalDetailsCard(
                        title = "Kandungan Halaman",
                        items = listOf(pageInfo.pageText)
                    )
                }

                if (pageInfo.formFieldDetails.isNotEmpty()) {

                    PortalDetailsCard(
                        title = "Ruangan Borang",
                        items = pageInfo.formFieldDetails
                    )
                }

                if (pageInfo.selectOptions.isNotEmpty()) {

                    PortalDetailsCard(
                        title = "Pilihan Dropdown",
                        items = pageInfo.selectOptions
                    )
                }

                if (pageInfo.buttonDetails.isNotEmpty()) {

                    PortalDetailsCard(
                        title = "Butang Portal",
                        items = pageInfo.buttonDetails
                    )
                }

                if (pageInfo.tableDetails.isNotEmpty()) {

                    PortalDetailsCard(
                        title = "Struktur Jadual",
                        items = pageInfo.tableDetails
                    )
                }

                if (pageInfo.documentLinks.isNotEmpty()) {

                    PortalDetailsCard(
                        title = "Pautan Dokumen",
                        items = pageInfo.documentLinks
                    )
                }

                if (pageInfo.navigationDetails.isNotEmpty()) {

                    PortalDetailsCard(
                        title = "Navigasi Portal",
                        items = pageInfo.navigationDetails
                    )
                }

                if (
                    pageInfo.formFieldDetails.isEmpty() &&
                    pageInfo.tableDetails.isEmpty() &&
                    pageInfo.documentLinks.isEmpty()
                ) {

                    Text(
                        text = "Tiada struktur borang atau dokumen dikenal pasti pada halaman ini. Semak alamat halaman dan status sesi portal.",
                        color = MutedText,
                        fontSize = 12.sp
                    )
                }
            }

            Spacer(
                modifier = Modifier.height(24.dp)
            )

            Button(
                onClick = onBack,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = NavyBlue
                ),
                shape = RoundedCornerShape(12.dp)
            ) {

                Text(
                    text = "KEMBALI KE DASHBOARD",
                    color = ChampagneGold,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

// ---------------------------------------------------------
// PORTAL INFO LINE
// ---------------------------------------------------------

@Composable
private fun PortalInfoLine(
    label: String,
    value: String
) {

    Column(
        modifier = Modifier.padding(bottom = 10.dp)
    ) {

        Text(
            text = label,
            color = MutedText,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold
        )

        Text(
            text = value.ifBlank { "-" },
            color = DarkText,
            fontSize = 12.sp
        )
    }
}

// ---------------------------------------------------------
// PORTAL DETAILS CARD
// ---------------------------------------------------------

@Composable
private fun PortalDetailsCard(
    title: String,
    items: List<String>
) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 14.dp),

        shape = RoundedCornerShape(16.dp),

        colors = CardDefaults.cardColors(
            containerColor = SoftWhite
        )
    ) {

        Column(
            modifier = Modifier.padding(18.dp)
        ) {

            Text(
                text = title,
                color = NavyBlue,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(
                modifier = Modifier.height(10.dp)
            )

            items.forEach { item ->

                Text(
                    text = item,
                    color = DarkText,
                    fontSize = 11.sp
                )

                Spacer(
                    modifier = Modifier.height(7.dp)
                )
            }
        }
    }
}

// ---------------------------------------------------------
// LOGIN SCREEN
// ---------------------------------------------------------

@Composable
private fun LoginScreen(
    stage: LoginStage,
    pageInfo: SpgatmPageInfo?,
    securityBitmap: android.graphics.Bitmap?,
    isSubmitting: Boolean,
    onSubmitUsername: (String) -> Unit,
    onConfirmSecurity: (Boolean) -> Unit,
    onSubmitPassword: (String) -> Unit
) {

    var username by remember {
        mutableStateOf("")
    }

    var password by remember {
        mutableStateOf("")
    }

    var passwordVisible by remember {
        mutableStateOf(false)
    }

    var showForgotUsername by remember {
        mutableStateOf(false)
    }

    var serviceNumber by remember {
        mutableStateOf("")
    }

    var icNumber by remember {
        mutableStateOf("")
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmWhite)
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.Center)
                .verticalScroll(rememberScrollState())
                .padding(
                    horizontal = 28.dp,
                    vertical = 24.dp
                ),

            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Image(
                painter = painterResource(
                    id = R.drawable.logo_atm
                ),

                contentDescription =
                    "Logo Angkatan Tentera Malaysia",

                modifier = Modifier.size(110.dp),

                contentScale = ContentScale.Fit
            )

            Spacer(
                modifier = Modifier.height(14.dp)
            )

            Text(
                text = "SPGATM",
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                color = NavyBlue,
                letterSpacing = 2.sp
            )

            Spacer(
                modifier = Modifier.height(6.dp)
            )

            Text(
                text = "SISTEM PENYATA GAJI ANGKATAN TENTERA MALAYSIA",
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                color = MutedText,
                letterSpacing = 0.5.sp
            )

            Spacer(
                modifier = Modifier.height(30.dp)
            )

            Card(
                modifier = Modifier.fillMaxWidth(),

                shape = RoundedCornerShape(20.dp),

                colors = CardDefaults.cardColors(
                    containerColor = SoftWhite
                ),

                elevation = CardDefaults.cardElevation(
                    defaultElevation = 4.dp
                )
            ) {

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp)
                ) {

                    Text(
                        text = when (stage) {
                            LoginStage.USERNAME -> "Log Masuk"
                            LoginStage.SECURITY -> "Pengesahan Keselamatan"
                            LoginStage.PASSWORD -> "Kata Laluan"
                        },

                        fontSize = 23.sp,
                        fontWeight = FontWeight.Bold,
                        color = NavyBlue
                    )

                    Spacer(
                        modifier = Modifier.height(6.dp)
                    )

                    Text(
                        text = when (stage) {

                            LoginStage.USERNAME ->
                                "Sila masukkan nama pengguna anda."

                            LoginStage.SECURITY ->
                                "Sila pastikan gambar dan frasa keselamatan adalah betul."

                            LoginStage.PASSWORD ->
                                "Pengesahan keselamatan berjaya. Sila masukkan kata laluan."
                        },

                        fontSize = 13.sp,
                        color = MutedText
                    )

                    Spacer(
                        modifier = Modifier.height(22.dp)
                    )

                    when (stage) {

                        LoginStage.USERNAME -> {

                            Text(
                                text = "Nama Pengguna",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = DarkText
                            )

                            Spacer(
                                modifier = Modifier.height(8.dp)
                            )

                            OutlinedTextField(
                                value = username,

                                onValueChange = {
                                    username = it
                                },

                                modifier = Modifier.fillMaxWidth(),

                                placeholder = {
                                    Text("Masukkan nama pengguna")
                                },

                                singleLine = true,
                                enabled = !isSubmitting,

                                shape = RoundedCornerShape(12.dp),

                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Text
                                ),

                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = ChampagneGold,
                                    unfocusedBorderColor = Color.LightGray,
                                    cursorColor = NavyBlue
                                )
                            )

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 8.dp),

                                horizontalArrangement =
                                    Arrangement.End
                            ) {

                                TextButton(
                                    onClick = {
                                        showForgotUsername = true
                                    },

                                    enabled = !isSubmitting
                                ) {

                                    Text(
                                        text = "Lupa Nama Pengguna?",
                                        color = NavyBlue,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }

                            Spacer(
                                modifier = Modifier.height(16.dp)
                            )

                            Button(
                                onClick = {
                                    onSubmitUsername(username)
                                },

                                enabled = !isSubmitting,

                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp),

                                shape = RoundedCornerShape(12.dp),

                                colors = ButtonDefaults.buttonColors(
                                    containerColor = NavyBlue,
                                    contentColor = ChampagneGold
                                )
                            ) {

                                Text(
                                    text = if (isSubmitting) {
                                        "SEDANG DIPROSES..."
                                    } else {
                                        "TERUSKAN"
                                    },

                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp
                                )
                            }
                        }

                        LoginStage.SECURITY -> {

                            Text(
                                text = "Gambar Keselamatan",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = DarkText
                            )

                            Spacer(
                                modifier = Modifier.height(12.dp)
                            )

                            if (securityBitmap != null) {

                                Image(
                                    bitmap = securityBitmap.asImageBitmap(),

                                    contentDescription =
                                        "Gambar keselamatan akaun SPGATM",

                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(170.dp),

                                    contentScale = ContentScale.Fit
                                )

                            } else {

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(120.dp)
                                        .background(
                                            WarmWhite,
                                            RoundedCornerShape(12.dp)
                                        ),

                                    contentAlignment = Alignment.Center
                                ) {

                                    Text(
                                        text = "Gambar keselamatan belum dapat dimuatkan.",
                                        color = MutedText,
                                        fontSize = 12.sp
                                    )
                                }
                            }

                            Spacer(
                                modifier = Modifier.height(20.dp)
                            )

                            Text(
                                text = "Frasa Keselamatan Anda:",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = DarkText
                            )

                            Spacer(
                                modifier = Modifier.height(8.dp)
                            )

                            Text(
                                text = pageInfo?.securityPhrase
                                    ?.ifBlank {
                                        "Frasa tidak ditemui."
                                    }
                                    ?: "Frasa tidak ditemui.",

                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = NavyBlue
                            )

                            Spacer(
                                modifier = Modifier.height(18.dp)
                            )

                            Text(
                                text = "Adakah ini gambar dan frasa keselamatan anda?",
                                fontSize = 13.sp,
                                color = DarkText
                            )

                            Spacer(
                                modifier = Modifier.height(18.dp)
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),

                                horizontalArrangement =
                                    Arrangement.spacedBy(12.dp)
                            ) {

                                Button(
                                    onClick = {
                                        onConfirmSecurity(true)
                                    },

                                    enabled = !isSubmitting,

                                    modifier = Modifier
                                        .weight(1f)
                                        .height(50.dp),

                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = NavyBlue
                                    )
                                ) {

                                    Text(
                                        "YA",
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                OutlinedButton(
                                    onClick = {
                                        onConfirmSecurity(false)
                                    },

                                    enabled = !isSubmitting,

                                    modifier = Modifier
                                        .weight(1f)
                                        .height(50.dp),

                                    colors = ButtonDefaults.outlinedButtonColors(
                                        contentColor = NavyBlue
                                    )
                                ) {

                                    Text(
                                        "TIDAK",
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        LoginStage.PASSWORD -> {

                            Text(
                                text = "Nama Pengguna",
                                fontSize = 12.sp,
                                color = MutedText
                            )

                            Text(
                                text = username,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = NavyBlue
                            )

                            Spacer(
                                modifier = Modifier.height(18.dp)
                            )

                            Text(
                                text = "Kata Laluan",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = DarkText
                            )

                            Spacer(
                                modifier = Modifier.height(8.dp)
                            )

                            OutlinedTextField(
                                value = password,

                                onValueChange = {
                                    password = it
                                },

                                modifier = Modifier.fillMaxWidth(),

                                placeholder = {
                                    Text("Masukkan kata laluan")
                                },

                                singleLine = true,
                                enabled = !isSubmitting,

                                visualTransformation = if (passwordVisible) {
                                    VisualTransformation.None
                                } else {
                                    PasswordVisualTransformation()
                                },

                                trailingIcon = {

                                    IconButton(
                                        onClick = {
                                            passwordVisible = !passwordVisible
                                        }
                                    ) {

                                        Icon(
                                            imageVector = if (passwordVisible) {
                                                Icons.Filled.VisibilityOff
                                            } else {
                                                Icons.Filled.Visibility
                                            },

                                            contentDescription = if (passwordVisible) {
                                                "Sembunyikan kata laluan"
                                            } else {
                                                "Paparkan kata laluan"
                                            },

                                            tint = NavyBlue
                                        )
                                    }
                                },

                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Password
                                ),

                                shape = RoundedCornerShape(12.dp),

                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = ChampagneGold,
                                    unfocusedBorderColor = Color.LightGray,
                                    cursorColor = NavyBlue
                                )
                            )

                            Spacer(
                                modifier = Modifier.height(16.dp)
                            )

                            Button(
                                onClick = {
                                    onSubmitPassword(password)
                                },

                                enabled = !isSubmitting,

                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp),

                                shape = RoundedCornerShape(12.dp),

                                colors = ButtonDefaults.buttonColors(
                                    containerColor = NavyBlue,
                                    contentColor = ChampagneGold
                                )
                            ) {

                                Text(
                                    text = if (isSubmitting) {
                                        "SEDANG LOG MASUK..."
                                    } else {
                                        "LOG MASUK"
                                    },

                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp
                                )
                            }

                            Spacer(
                                modifier = Modifier.height(8.dp)
                            )

                            Text(
                                text = "Pastikan kata laluan anda betul sebelum meneruskan.",
                                fontSize = 11.sp,
                                color = MutedText
                            )
                        }
                    }

                    Spacer(
                        modifier = Modifier.height(18.dp)
                    )

                    HorizontalDivider(
                        color = ChampagneGold.copy(alpha = 0.5f),
                        thickness = 1.dp
                    )

                    Spacer(
                        modifier = Modifier.height(14.dp)
                    )

                    Text(
                        text = "Sistem Penyata Gaji Angkatan Tentera Malaysia",
                        fontSize = 10.sp,
                        color = MutedText
                    )
                }
            }

            Spacer(
                modifier = Modifier.height(22.dp)
            )

            Text(
                text = "Aplikasi ini dibangunkan oleh Kapt (PTT) Ridzwan - RSD",
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                color = MutedText,
                letterSpacing = 1.sp
            )
        }
    }

    // FORGOT USERNAME DIALOG

    if (showForgotUsername) {

        AlertDialog(

            onDismissRequest = {
                showForgotUsername = false
            },

            containerColor = SoftWhite,

            title = {
                Text(
                    text = "Terlupa Nama Pengguna",
                    color = NavyBlue,
                    fontWeight = FontWeight.Bold
                )
            },

            text = {

                Column {

                    Text(
                        text = "Sila masukkan maklumat berikut.",
                        color = MutedText,
                        fontSize = 13.sp
                    )

                    Spacer(
                        modifier = Modifier.height(16.dp)
                    )

                    Text(
                        text = "Nombor Tentera",
                        color = DarkText,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp
                    )

                    Spacer(
                        modifier = Modifier.height(6.dp)
                    )

                    OutlinedTextField(
                        value = serviceNumber,

                        onValueChange = {
                            serviceNumber = it.take(8)
                        },

                        modifier = Modifier.fillMaxWidth(),

                        placeholder = {
                            Text("Nombor Tentera")
                        },

                        singleLine = true,

                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number
                        ),

                        shape = RoundedCornerShape(10.dp),

                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ChampagneGold,
                            unfocusedBorderColor = Color.LightGray
                        )
                    )

                    Spacer(
                        modifier = Modifier.height(14.dp)
                    )

                    Text(
                        text = "Nombor Kad Pengenalan",
                        color = DarkText,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp
                    )

                    Spacer(
                        modifier = Modifier.height(6.dp)
                    )

                    OutlinedTextField(
                        value = icNumber,

                        onValueChange = {
                            icNumber = it.take(12)
                        },

                        modifier = Modifier.fillMaxWidth(),

                        placeholder = {
                            Text("Nombor Kad Pengenalan")
                        },

                        singleLine = true,

                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number
                        ),

                        shape = RoundedCornerShape(10.dp),

                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ChampagneGold,
                            unfocusedBorderColor = Color.LightGray
                        )
                    )
                }
            },

            confirmButton = {

                Button(
                    onClick = {
                        // Fungsi pemulihan username
                        // belum disambungkan.
                    },

                    colors = ButtonDefaults.buttonColors(
                        containerColor = NavyBlue,
                        contentColor = ChampagneGold
                    )
                ) {

                    Text("HANTAR")
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {
                        showForgotUsername = false
                    }
                ) {

                    Text(
                        text = "BATAL",
                        color = NavyBlue
                    )
                }
            }
        )
    }
}

