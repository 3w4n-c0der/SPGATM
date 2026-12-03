SpgatmClient.kt


package my.gov.mindef.spgatm

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.CookieJar
import okhttp3.FormBody
import okhttp3.JavaNetCookieJar
import okhttp3.OkHttpClient
import okhttp3.Request
import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import org.jsoup.nodes.Element
import java.net.CookieManager
import java.net.CookiePolicy
import java.net.URL
import java.security.KeyStore
import java.security.cert.CertificateFactory
import java.security.cert.X509Certificate
import javax.net.ssl.SSLContext
import javax.net.ssl.TrustManagerFactory
import javax.net.ssl.X509TrustManager
import java.util.concurrent.TimeUnit

data class SpgatmPageInfo(
    val statusCode: Int = 0,
    val pageTitle: String = "",
    val formAction: String = "",
    val hiddenFieldNames: List<String> = emptyList(),
    val usernameFieldFound: Boolean = false,
    val usernameButtonFound: Boolean = false,
    val formFieldDetails: List<String> = emptyList(),
    val buttonDetails: List<String> = emptyList(),
    val labelDetails: List<String> = emptyList(),
    val securityPhrase: String = "",
    val securityImageUrl: String = "",
    val securityPromptFound: Boolean = false,
    val captchaYesAvailable: Boolean = false,
    val captchaNoAvailable: Boolean = false,
    val passwordFieldFound: Boolean = false,
    val imageCandidates: List<String> = emptyList(),
    val navigationDetails: List<String> = emptyList()
)

// Maklumat pemeriksaan halaman portal selepas login.
data class SpgatmPortalPageInfo(
    val pageName: String = "",
    val statusCode: Int = 0,
    val pageTitle: String = "",
    val finalUrl: String = "",
    val formAction: String = "",
    val hiddenFieldNames: List<String> = emptyList(),
    val formFieldDetails: List<String> = emptyList(),
    val selectOptions: List<String> = emptyList(),
    val buttonDetails: List<String> = emptyList(),
    val tableDetails: List<String> = emptyList(),
    val documentLinks: List<String> = emptyList(),
    val navigationDetails: List<String> = emptyList(),
    val pageText: String = ""
)

class SpgatmClient(
    private val context: Context
) {

    companion object {
        private const val BASE_URL =
            "https://spgatm.ugat.mil.my/"

        private const val PAYSLIP_URL =
            "https://spgatm.ugat.mil.my/OnlineApp/Payslip/PaparanPayslipIndividu.aspx"

        private const val BORANG_EC_URL =
            "https://spgatm.ugat.mil.my/OnlineApp/BorangEC/PaparanBorangECIndividu.aspx"

        private const val USER_INFO_URL =
            "https://spgatm.ugat.mil.my/Aplikasi/UserInfo/TukarMaklumat.aspx"

        private const val USERNAME_FIELD =
            "_ctl0:MainContent:txtusername"

        private const val USERNAME_BUTTON =
            "_ctl0:MainContent:btncheckusername"

        private const val YES_BUTTON =
            "_ctl0:MainContent:btnCaptchaYes"

        private const val NO_BUTTON =
            "_ctl0:MainContent:btnCaptchaNo"

        private const val PASSWORD_FIELD =
            "_ctl0:MainContent:txtpassword"

        private const val LOGIN_EVENT_TARGET =
            "_ctl0:MainContent:btnlogin"
    }

    private var currentPageUrl = BASE_URL
    private var currentFormAction = BASE_URL

    private var currentHiddenFields =
        linkedMapOf<String, String>()

    private var currentYesButton = YES_BUTTON
    private var currentNoButton = NO_BUTTON

    private var currentSecurityImageUrl = ""

    private val cookieManager = CookieManager().apply {
        setCookiePolicy(CookiePolicy.ACCEPT_ALL)
    }

    private val cookieJar: CookieJar =
        JavaNetCookieJar(cookieManager)

    private val okHttpClient: OkHttpClient by lazy {
        createHttpClient()
    }

    private fun createHttpClient(): OkHttpClient {

        val trustManagerFactory =
            TrustManagerFactory.getInstance(
                TrustManagerFactory.getDefaultAlgorithm()
            )

        trustManagerFactory.init(null as KeyStore?)

        val systemTrustManager =
            trustManagerFactory.trustManagers
                .filterIsInstance<X509TrustManager>()
                .first()

        val certificateFactory =
            CertificateFactory.getInstance("X.509")

        val keyStore = KeyStore.getInstance(
            KeyStore.getDefaultType()
        )

        keyStore.load(null, null)

        val certificateResources = listOf(
            R.raw.sectigo_root_r46,
            R.raw.sectigo_intermediate_r36
        )

        certificateResources.forEachIndexed { index, resourceId ->

            context.resources.openRawResource(resourceId).use {
                val certificate =
                    certificateFactory.generateCertificate(it)

                keyStore.setCertificateEntry(
                    "sectigo_$index",
                    certificate
                )
            }
        }

        val customTrustManagerFactory =
            TrustManagerFactory.getInstance(
                TrustManagerFactory.getDefaultAlgorithm()
            )

        customTrustManagerFactory.init(keyStore)

        val customTrustManager =
            customTrustManagerFactory.trustManagers
                .filterIsInstance<X509TrustManager>()
                .first()

        val combinedTrustManager =
            CombinedTrustManager(
                systemTrustManager,
                customTrustManager
            )

        val sslContext = SSLContext.getInstance("TLS")

        sslContext.init(
            null,
            arrayOf(combinedTrustManager),
            null
        )

        return OkHttpClient.Builder()
            .sslSocketFactory(
                sslContext.socketFactory,
                combinedTrustManager
            )
            .cookieJar(cookieJar)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .build()
    }

    private class CombinedTrustManager(
        private val systemTrustManager: X509TrustManager,
        private val customTrustManager: X509TrustManager
    ) : X509TrustManager {

        override fun getAcceptedIssuers(): Array<X509Certificate> {
            return (
                    systemTrustManager.acceptedIssuers +
                            customTrustManager.acceptedIssuers
                    ).distinctBy {
                    it.subjectX500Principal.name
                }.toTypedArray()
        }

        override fun checkClientTrusted(
            chain: Array<X509Certificate>,
            authType: String
        ) {
            systemTrustManager.checkClientTrusted(
                chain,
                authType
            )
        }

        override fun checkServerTrusted(
            chain: Array<X509Certificate>,
            authType: String
        ) {
            try {
                systemTrustManager.checkServerTrusted(
                    chain,
                    authType
                )
            } catch (systemException: Exception) {
                customTrustManager.checkServerTrusted(
                    chain,
                    authType
                )
            }
        }
    }

    // ---------------------------------------------------------
    // CONNECTION TEST
    // ---------------------------------------------------------

    suspend fun checkPortalConnection(): SpgatmPageInfo =
        withContext(Dispatchers.IO) {

            val request = Request.Builder()
                .url(BASE_URL)
                .get()
                .build()

            okHttpClient.newCall(request).execute().use { response ->

                val html = response.body?.string().orEmpty()

                val document = Jsoup.parse(
                    html,
                    response.request.url.toString()
                )

                currentPageUrl =
                    response.request.url.toString()

                parsePageInfo(
                    document,
                    response.code
                )
            }
        }

    // ---------------------------------------------------------
    // SUBMIT USERNAME
    // ---------------------------------------------------------

    suspend fun submitUsername(
        username: String
    ): SpgatmPageInfo = withContext(Dispatchers.IO) {

        require(username.isNotBlank()) {
            "Sila masukkan username."
        }

        val getRequest = Request.Builder()
            .url(BASE_URL)
            .get()
            .build()

        val initialHtml = okHttpClient
            .newCall(getRequest)
            .execute()
            .use { response ->

                if (!response.isSuccessful) {
                    throw Exception(
                        "Gagal membuka portal. HTTP ${response.code}"
                    )
                }

                currentPageUrl =
                    response.request.url.toString()

                response.body?.string().orEmpty()
            }

        val initialDocument = Jsoup.parse(
            initialHtml,
            currentPageUrl
        )

        updateCurrentPageState(initialDocument)

        val hiddenFields = extractHiddenFields(
            initialDocument
        )

        val formAction = resolveFormAction(
            initialDocument
        )

        val formBodyBuilder = FormBody.Builder()

        hiddenFields.forEach { (key, value) ->
            formBodyBuilder.add(key, value)
        }

        formBodyBuilder.add(
            USERNAME_FIELD,
            username
        )

        formBodyBuilder.add(
            USERNAME_BUTTON,
            "Teruskan"
        )

        val postRequest = Request.Builder()
            .url(formAction)
            .header("Referer", currentPageUrl)
            .header(
                "Content-Type",
                "application/x-www-form-urlencoded"
            )
            .post(formBodyBuilder.build())
            .build()

        okHttpClient.newCall(postRequest)
            .execute()
            .use { response ->

                val html = response.body?.string().orEmpty()

                val document = Jsoup.parse(
                    html,
                    response.request.url.toString()
                )

                currentPageUrl =
                    response.request.url.toString()

                parsePageInfo(
                    document,
                    response.code
                )
            }
    }

    // ---------------------------------------------------------
    // CONFIRM SECURITY IMAGE: YES / NO
    // ---------------------------------------------------------

    suspend fun confirmSecurityImage(
        isCorrect: Boolean
    ): SpgatmPageInfo = withContext(Dispatchers.IO) {

        val buttonName = if (isCorrect) {
            currentYesButton
        } else {
            currentNoButton
        }

        val buttonValue = if (isCorrect) {
            "Ya"
        } else {
            "Tidak"
        }

        val formBodyBuilder = FormBody.Builder()

        currentHiddenFields.forEach { (key, value) ->
            formBodyBuilder.add(key, value)
        }

        formBodyBuilder.add(
            buttonName,
            buttonValue
        )

        val request = Request.Builder()
            .url(currentFormAction)
            .header("Referer", currentPageUrl)
            .header(
                "Content-Type",
                "application/x-www-form-urlencoded"
            )
            .post(formBodyBuilder.build())
            .build()

        okHttpClient.newCall(request)
            .execute()
            .use { response ->

                val html = response.body?.string().orEmpty()

                val document = Jsoup.parse(
                    html,
                    response.request.url.toString()
                )

                currentPageUrl =
                    response.request.url.toString()

                parsePageInfo(
                    document,
                    response.code
                )
            }
    }

    // ---------------------------------------------------------
    // SUBMIT PASSWORD / LOGIN
    // ---------------------------------------------------------

    suspend fun submitPassword(
        password: String
    ): SpgatmPageInfo = withContext(Dispatchers.IO) {

        require(password.isNotBlank()) {
            "Sila masukkan kata laluan."
        }

        require(
            currentHiddenFields.isNotEmpty()
        ) {
            "Sesi portal tiada. Sila ulang proses pengesahan keselamatan."
        }

        require(
            currentHiddenFields.containsKey("__VIEWSTATE")
        ) {
            "Maklumat sesi portal tidak lengkap. Sila ulang proses log masuk."
        }

        val formBodyBuilder = FormBody.Builder()

        currentHiddenFields.forEach { (key, value) ->

            if (
                key != "__EVENTTARGET" &&
                key != "__EVENTARGUMENT"
            ) {
                formBodyBuilder.add(key, value)
            }
        }

        formBodyBuilder.add(
            PASSWORD_FIELD,
            password
        )

        formBodyBuilder.add(
            "__EVENTTARGET",
            LOGIN_EVENT_TARGET
        )

        formBodyBuilder.add(
            "__EVENTARGUMENT",
            ""
        )

        val request = Request.Builder()
            .url(currentFormAction)
            .header("Referer", currentPageUrl)
            .header(
                "Content-Type",
                "application/x-www-form-urlencoded"
            )
            .post(formBodyBuilder.build())
            .build()

        okHttpClient.newCall(request)
            .execute()
            .use { response ->

                val html = response.body?.string().orEmpty()

                val document = Jsoup.parse(
                    html,
                    response.request.url.toString()
                )

                currentPageUrl =
                    response.request.url.toString()

                parsePageInfo(
                    document,
                    response.code
                )
            }
    }

    // ---------------------------------------------------------
    // DOWNLOAD SECURITY IMAGE
    // ---------------------------------------------------------

    suspend fun loadSecurityImage(): Bitmap? =
        withContext(Dispatchers.IO) {

            val imageUrl = currentSecurityImageUrl

            if (imageUrl.isBlank()) {
                return@withContext null
            }

            val request = Request.Builder()
                .url(imageUrl)
                .header("Referer", currentPageUrl)
                .get()
                .build()

            okHttpClient.newCall(request)
                .execute()
                .use { response ->

                    if (!response.isSuccessful) {
                        return@withContext null
                    }

                    response.body?.byteStream()?.use {
                        BitmapFactory.decodeStream(it)
                    }
                }
        }

    // ---------------------------------------------------------
    // INSPECT PAYSLIP PAGE
    // ---------------------------------------------------------

    suspend fun inspectPayslipPage(): SpgatmPortalPageInfo {
        return inspectPortalPage(
            pageName = "Penyata Gaji",
            pageUrl = PAYSLIP_URL
        )
    }

    // ---------------------------------------------------------
    // INSPECT BORANG EC PAGE
    // ---------------------------------------------------------

    suspend fun inspectBorangECPage(): SpgatmPortalPageInfo {
        return inspectPortalPage(
            pageName = "Borang EC",
            pageUrl = BORANG_EC_URL
        )
    }

    // ---------------------------------------------------------
    // INSPECT USER INFORMATION PAGE
    // ---------------------------------------------------------

    suspend fun inspectUserInfoPage(): SpgatmPortalPageInfo {
        return inspectPortalPage(
            pageName = "Tukar Maklumat",
            pageUrl = USER_INFO_URL
        )
    }

    // ---------------------------------------------------------
    // COMMON PORTAL PAGE INSPECTOR
    // ---------------------------------------------------------

    private suspend fun inspectPortalPage(
        pageName: String,
        pageUrl: String
    ): SpgatmPortalPageInfo = withContext(Dispatchers.IO) {

        val parsedUrl = URL(pageUrl)

        require(
            parsedUrl.protocol == "https" &&
                    parsedUrl.host.equals(
                        "spgatm.ugat.mil.my",
                        ignoreCase = true
                    )
        ) {
            "Alamat halaman portal tidak dibenarkan."
        }

        val allowedPaths = setOf(
            "/OnlineApp/Payslip/PaparanPayslipIndividu.aspx",
            "/OnlineApp/BorangEC/PaparanBorangECIndividu.aspx",
            "/Aplikasi/UserInfo/TukarMaklumat.aspx"
        )

        require(parsedUrl.path in allowedPaths) {
            "Halaman ini tidak termasuk dalam senarai pemeriksaan."
        }

        val request = Request.Builder()
            .url(pageUrl)
            .header("Referer", currentPageUrl)
            .get()
            .build()

        okHttpClient.newCall(request)
            .execute()
            .use { response ->

                val html = response.body?.string().orEmpty()

                val finalUrl =
                    response.request.url.toString()

                val document = Jsoup.parse(
                    html,
                    finalUrl
                )

                parsePortalPage(
                    pageName = pageName,
                    document = document,
                    statusCode = response.code,
                    finalUrl = finalUrl
                )
            }
    }

    // ---------------------------------------------------------
    // PARSE PAYSLIP / EC / USER INFORMATION PAGE
    // ---------------------------------------------------------

    private fun parsePortalPage(
        pageName: String,
        document: Document,
        statusCode: Int,
        finalUrl: String
    ): SpgatmPortalPageInfo {

        val formAction = document
            .selectFirst("form")
            ?.let { form ->
                resolveElementUrl(
                    document,
                    form.attr("action")
                )
            }
            .orEmpty()

        val hiddenFields = document
            .select("input[type=hidden]")
            .map { it.attr("name") }
            .filter { it.isNotBlank() }

        val formFieldDetails = document
            .select("input, select, textarea")
            .map { element ->

                val name = element.attr("name")
                    .ifBlank { element.attr("id") }

                val type = when (element.tagName()) {
                    "select" -> "select"
                    "textarea" -> "textarea"
                    else -> element.attr("type")
                        .ifBlank { "text" }
                }

                val value = when (element.tagName()) {
                    "textarea" -> element.text()
                    "select" -> element
                        .selectFirst("option[selected]")
                        ?.text()
                        .orEmpty()
                    else -> element.attr("value")
                }

                val label = findFieldLabel(
                    document,
                    element
                )

                "$type: name=$name label=$label value=${value.take(100)}"
            }

        val selectOptions = mutableListOf<String>()

        document.select("select").forEach { select ->

            val selectName = select.attr("name")
                .ifBlank { select.attr("id") }

            val selectLabel = findFieldLabel(
                document,
                select
            )

            selectOptions.add(
                "SELECT name=$selectName label=$selectLabel"
            )

            select.select("option").forEach { option ->

                selectOptions.add(
                    "  OPTION text=${option.text().trim()} " +
                            "value=${option.attr("value")} " +
                            "selected=${option.hasAttr("selected")}"
                )
            }
        }

        val buttonDetails = document
            .select(
                """
                input[type=submit],
                input[type=button],
                input[type=image],
                button,
                [role=button],
                a[onclick]
                """.trimIndent()
            )
            .map { element ->

                val label = element.text()
                    .trim()
                    .ifBlank {
                        element.attr("value")
                    }
                    .ifBlank {
                        element.attr("alt")
                    }

                "tag=${element.tagName()} " +
                        "id=${element.attr("id")} " +
                        "name=${element.attr("name")} " +
                        "type=${element.attr("type")} " +
                        "label=$label " +
                        "onclick=${element.attr("onclick").take(200)}"
            }

        val tableDetails = mutableListOf<String>()

        document.select("table").forEachIndexed { tableIndex, table ->

            tableDetails.add(
                "TABLE[$tableIndex] id=${table.attr("id")} " +
                        "class=${table.className()}"
            )

            table.select("tr").take(20).forEachIndexed { rowIndex, row ->

                val cells = row.select("th, td")
                    .map {
                        it.text()
                            .trim()
                            .replace(Regex("\\s+"), " ")
                            .take(100)
                    }

                if (cells.isNotEmpty()) {
                    tableDetails.add(
                        "  ROW[$rowIndex]: ${cells.joinToString(" | ")}"
                    )
                }
            }
        }

        val documentLinks = mutableListOf<String>()
        val navigationDetails = mutableListOf<String>()

        document.select("a[href]").forEach { link ->

            val label = link.text()
                .trim()
                .replace(Regex("\\s+"), " ")
                .take(120)

            val href = resolveElementUrl(
                document,
                link.attr("href")
            )

            if (href.isBlank()) {
                return@forEach
            }

            val lowerHref = href.lowercase()
            val lowerLabel = label.lowercase()

            val looksLikeDocument =
                lowerHref.contains(".pdf") ||
                        lowerHref.contains(".doc") ||
                        lowerHref.contains(".xls") ||
                        lowerHref.contains("download") ||
                        lowerHref.contains("print") ||
                        lowerLabel.contains("muat turun") ||
                        lowerLabel.contains("download") ||
                        lowerLabel.contains("pdf") ||
                        lowerLabel.contains("cetak") ||
                        lowerLabel.contains("print") ||
                        lowerLabel.contains("penyata") ||
                        lowerLabel.contains("borang")

            val linkDetail =
                "LINK label=$label href=$href"

            navigationDetails.add(linkDetail)

            if (looksLikeDocument) {
                documentLinks.add(linkDetail)
            }
        }

        // Kenal pasti kawalan yang mungkin memulakan muat turun.
        document.select(
            "input[type=submit], input[type=button], button"
        ).forEach { element ->

            val label = element.text()
                .trim()
                .ifBlank {
                    element.attr("value")
                }
                .lowercase()

            if (
                label.contains("papar") ||
                label.contains("muat turun") ||
                label.contains("download") ||
                label.contains("cetak") ||
                label.contains("print") ||
                label.contains("lihat")
            ) {
                documentLinks.add(
                    "DOCUMENT_BUTTON " +
                            "label=$label " +
                            "name=${element.attr("name")} " +
                            "id=${element.attr("id")} " +
                            "type=${element.attr("type")}"
                )
            }
        }

        // Maklumat form untuk mengenal pasti struktur WebForms.
        document.select("form").forEachIndexed { index, form ->

            navigationDetails.add(
                "FORM[$index] " +
                        "id=${form.attr("id")} " +
                        "name=${form.attr("name")} " +
                        "method=${form.attr("method")} " +
                        "action=${resolveElementUrl(document, form.attr("action"))}"
            )
        }

        val bodyText = document.body()
            .text()
            .replace(Regex("\\s+"), " ")
            .take(3000)

        return SpgatmPortalPageInfo(
            pageName = pageName,
            statusCode = statusCode,
            pageTitle = document.title(),
            finalUrl = finalUrl,
            formAction = formAction,
            hiddenFieldNames = hiddenFields,
            formFieldDetails = formFieldDetails,
            selectOptions = selectOptions,
            buttonDetails = buttonDetails,
            tableDetails = tableDetails,
            documentLinks = documentLinks.distinct(),
            navigationDetails = navigationDetails,
            pageText = bodyText
        )
    }

    // ---------------------------------------------------------
    // RESOLVE URL
    // ---------------------------------------------------------

    private fun resolveElementUrl(
        document: Document,
        rawUrl: String
    ): String {

        if (rawUrl.isBlank()) {
            return ""
        }

        if (rawUrl.startsWith("javascript:", true)) {
            return "javascript: (postback)"
        }

        return try {
            URL(
                URL(document.baseUri()),
                rawUrl
            ).toString()
        } catch (_: Exception) {
            rawUrl.take(300)
        }
    }

    // ---------------------------------------------------------
    // FIND FIELD LABEL
    // ---------------------------------------------------------

    private fun findFieldLabel(
        document: Document,
        element: Element
    ): String {

        val id = element.attr("id")
        val name = element.attr("name")

        if (id.isNotBlank()) {
            val label = document.selectFirst(
                "label[for=${cssEscape(id)}]"
            )

            if (label != null) {
                return label.text().trim()
            }
        }

        val parentLabel = element.parents()
            .firstOrNull {
                it.tagName() == "label"
            }

        if (parentLabel != null) {
            return parentLabel.text().trim()
        }

        return element.attr("aria-label")
            .ifBlank {
                element.attr("title")
            }
            .ifBlank {
                name
            }
    }

    private fun cssEscape(value: String): String {
        return value.replace("\\", "\\\\")
            .replace("\"", "\\\"")
    }

    // ---------------------------------------------------------
    // PARSE LOGIN PORTAL RESPONSE
    // ---------------------------------------------------------

    private fun parsePageInfo(
        document: Document,
        statusCode: Int
    ): SpgatmPageInfo {

        updateCurrentPageState(document)

        val usernameField = document.selectFirst(
            "input[name*='txtusername'], input[id*='txtusername']"
        )

        val usernameButton = document.selectFirst(
            "input[name*='btncheckusername'], button[name*='btncheckusername']"
        )

        val passwordField = document.selectFirst(
            "input[type=password]"
        )

        val securityPhrase =
            findSecurityPhrase(document)

        val securityImage =
            findSecurityImage(document).orEmpty()

        val securityPromptFound =
            document.body()
                .text()
                .contains(
                    "Adakah Ini Gambar dan Frasa Keselamatan Anda?",
                    ignoreCase = true
                )

        val yesAvailable = document.selectFirst(
            "[name*='btnCaptchaYes']"
        ) != null

        val noAvailable = document.selectFirst(
            "[name*='btnCaptchaNo']"
        ) != null

        val hiddenFieldNames = document
            .select("input[type=hidden]")
            .map { it.attr("name") }
            .filter { it.isNotBlank() }

        val formFieldDetails = document
            .select("input, select, textarea")
            .map { element ->

                val name = element.attr("name")
                    .ifBlank { element.attr("id") }

                val type = element.attr("type")
                    .ifBlank { element.tagName() }

                "$type: $name"
            }

        val buttonDetails = mutableListOf<String>()

        document.select(
            """
            input[type=submit],
            input[type=button],
            input[type=image],
            button,
            [role=button],
            a[onclick],
            input[onclick],
            button[onclick]
            """.trimIndent()
        ).distinct().forEach { element ->

            val tag = element.tagName()
            val id = element.attr("id")
            val name = element.attr("name")
            val type = element.attr("type")
            val role = element.attr("role")

            val label = when {
                tag == "input" &&
                        (type.equals("submit", true) ||
                                type.equals("button", true)) ->
                    element.attr("value")

                tag == "input" &&
                        type.equals("image", true) ->
                    element.attr("alt")

                else ->
                    element.text().trim()
                        .ifBlank { element.attr("value") }
            }

            val onclick = element.attr("onclick")
                .take(200)

            val href = if (tag == "a") {
                element.attr("href").take(200)
            } else {
                ""
            }

            buttonDetails.add(
                "tag=$tag id=$id name=$name type=$type " +
                        "label=$label role=$role " +
                        "onclick=${element.hasAttr("onclick")} " +
                        "onclickCode=$onclick href=$href"
            )
        }

        document.getAllElements()
            .filter { element ->

                element.text().trim()
                    .equals("Log Masuk", ignoreCase = true) ||

                        element.attr("value").trim()
                            .equals("Log Masuk", ignoreCase = true) ||

                        element.attr("aria-label").trim()
                            .equals("Log Masuk", ignoreCase = true)
            }
            .distinct()
            .forEach { element ->

                var currentElement: Element? = element
                var level = 0

                while (currentElement != null && level < 5) {

                    buttonDetails.add(
                        "LOGIN_CONTROL[$level] " +
                                "tag=${currentElement.tagName()} " +
                                "id=${currentElement.attr("id")} " +
                                "name=${currentElement.attr("name")} " +
                                "type=${currentElement.attr("type")} " +
                                "class=${currentElement.className()} " +
                                "role=${currentElement.attr("role")} " +
                                "onclick=${currentElement.attr("onclick").take(200)} " +
                                "href=${currentElement.attr("href").take(200)}"
                    )

                    currentElement = currentElement.parent()
                    level++
                }
            }

        document.select("form").forEachIndexed { index, form ->

            buttonDetails.add(
                "FORM[$index] " +
                        "id=${form.attr("id")} " +
                        "name=${form.attr("name")} " +
                        "method=${form.attr("method")} " +
                        "action=${form.attr("action")} " +
                        "onsubmit=${form.attr("onsubmit").take(200)}"
            )
        }

        document.select(
            "[onclick]:not(input):not(button):not(a)"
        ).forEach { element ->

            buttonDetails.add(
                "CLICKABLE tag=${element.tagName()} " +
                        "id=${element.attr("id")} " +
                        "class=${element.className()} " +
                        "onclick=${element.attr("onclick").take(200)}"
            )
        }

        val labelDetails = document
            .select("label")
            .map {
                it.text().trim()
            }
            .filter {
                it.isNotBlank()
            }

        val imageCandidates = document
            .select("img[src]")
            .map { image ->

                "id=${image.attr("id")} " +
                        "alt=${image.attr("alt")} " +
                        "src=${image.absUrl("src")}"
            }

        val navigationDetails = mutableListOf<String>()

        document.select("a[href]").forEach { element ->

            val label = element.text()
                .trim()
                .replace(Regex("\\s+"), " ")
                .take(100)

            val rawHref = element.attr("href")

            val safeHref = when {
                rawHref.isBlank() -> ""

                rawHref.startsWith("javascript:", true) ->
                    "javascript: (postback)"

                else -> {
                    try {
                        val parsedUrl = URL(
                            URL(document.baseUri()),
                            rawHref
                        )

                        "${parsedUrl.protocol}://${parsedUrl.host}${parsedUrl.path}"
                    } catch (_: Exception) {
                        rawHref.substringBefore("?").take(200)
                    }
                }
            }

            navigationDetails.add(
                "LINK label=$label href=$safeHref " +
                        "id=${element.attr("id")} " +
                        "class=${element.className()}"
            )
        }

        document.getAllElements()
            .filter { element ->

                val id = element.attr("id").lowercase()
                val className = element.className().lowercase()

                id.contains("menu") ||
                        id.contains("nav") ||
                        className.contains("menu") ||
                        className.contains("nav") ||
                        element.hasAttr("data-toggle") ||
                        element.hasAttr("data-target") ||
                        element.hasAttr("aria-controls")
            }
            .distinct()
            .forEach { element ->

                navigationDetails.add(
                    "MENU_CONTROL " +
                            "tag=${element.tagName()} " +
                            "id=${element.attr("id")} " +
                            "class=${element.className()} " +
                            "text=${element.text().trim().take(100)} " +
                            "data-toggle=${element.attr("data-toggle")} " +
                            "data-target=${element.attr("data-target")} " +
                            "aria-controls=${element.attr("aria-controls")} " +
                            "onclick=${element.hasAttr("onclick")}"
                )
            }

        document.select("script[src]").forEach { script ->

            val src = script.absUrl("src")

            if (src.isNotBlank()) {

                val safeSrc = try {
                    val parsedUrl = URL(src)

                    "${parsedUrl.protocol}://${parsedUrl.host}${parsedUrl.path}"
                } catch (_: Exception) {
                    src.substringBefore("?").take(200)
                }

                navigationDetails.add(
                    "SCRIPT src=$safeSrc"
                )
            }
        }

        return SpgatmPageInfo(
            statusCode = statusCode,
            pageTitle = document.title(),
            formAction = currentFormAction,
            hiddenFieldNames = hiddenFieldNames,
            usernameFieldFound = usernameField != null,
            usernameButtonFound = usernameButton != null,
            formFieldDetails = formFieldDetails,
            buttonDetails = buttonDetails,
            labelDetails = labelDetails,
            securityPhrase = securityPhrase,
            securityImageUrl = securityImage,
            securityPromptFound = securityPromptFound,
            captchaYesAvailable = yesAvailable,
            captchaNoAvailable = noAvailable,
            passwordFieldFound = passwordField != null,
            imageCandidates = imageCandidates,
            navigationDetails = navigationDetails
        )
    }

    // ---------------------------------------------------------
    // UPDATE CURRENT FORM STATE
    // ---------------------------------------------------------

    private fun updateCurrentPageState(
        document: Document
    ) {

        currentFormAction =
            resolveFormAction(document)

        currentHiddenFields =
            extractHiddenFields(document)

        val yesButton = document.selectFirst(
            "[name*='btnCaptchaYes']"
        )

        val noButton = document.selectFirst(
            "[name*='btnCaptchaNo']"
        )

        if (yesButton != null) {
            currentYesButton = yesButton.attr("name")
        }

        if (noButton != null) {
            currentNoButton = noButton.attr("name")
        }

        currentSecurityImageUrl =
            findSecurityImage(document).orEmpty()
    }

    private fun extractHiddenFields(
        document: Document
    ): LinkedHashMap<String, String> {

        val fields = linkedMapOf<String, String>()

        document.select("input[type=hidden]").forEach {

            val name = it.attr("name")

            if (name.isNotBlank()) {
                fields[name] = it.attr("value")
            }
        }

        return fields
    }

    private fun resolveFormAction(
        document: Document
    ): String {

        val action = document
            .selectFirst("form")
            ?.attr("action")
            .orEmpty()

        return if (action.isBlank()) {
            currentPageUrl.ifBlank {
                BASE_URL
            }
        } else {
            URL(
                URL(document.baseUri()),
                action
            ).toString()
        }
    }

    // ---------------------------------------------------------
    // FIND SECURITY PHRASE
    // ---------------------------------------------------------

    private fun findSecurityPhrase(
        document: Document
    ): String {

        val bodyText = document.body().text()

        val regex = Regex(
            "Frasa Keselamatan Anda\\s*:\\s*(.*?)\\s*" +
                    "Adakah Ini Gambar",
            RegexOption.IGNORE_CASE
        )

        return regex.find(bodyText)
            ?.groupValues
            ?.getOrNull(1)
            ?.trim()
            .orEmpty()
    }

    // ---------------------------------------------------------
    // FIND SECURITY IMAGE
    // ---------------------------------------------------------

    private fun findSecurityImage(
        document: Document
    ): String? {

        val knownSecurityImage = document.selectFirst(
            "img#_ctl0_MainContent_imgctr, img[id*=imgctr]"
        )

        if (knownSecurityImage != null) {
            val imageUrl =
                knownSecurityImage.absUrl("src")

            if (imageUrl.isNotBlank()) {
                return imageUrl
            }
        }

        val phraseElement = document.selectFirst(
            ":contains(Frasa Keselamatan Anda)"
        )

        val phraseContainer = phraseElement?.parent()

        return document.select("img[src]")
            .mapNotNull { image ->

                val description = listOf(
                    image.attr("id"),
                    image.attr("class"),
                    image.attr("alt"),
                    image.attr("title"),
                    image.attr("src")
                ).joinToString(" ").lowercase()

                var score = 0

                if (description.contains("captcha")) score += 5
                if (description.contains("capcha")) score += 5
                if (description.contains("security")) score += 5
                if (description.contains("keselamatan")) score += 5
                if (description.contains("imgctr")) score += 10

                if (
                    phraseContainer != null &&
                    phraseContainer.select("img").contains(image)
                ) {
                    score += 10
                }

                if (
                    description.contains("logo") ||
                    description.contains("banner")
                ) {
                    score -= 10
                }

                val url = image.absUrl("src")

                if (score >= 3 && url.isNotBlank()) {
                    Pair(score, url)
                } else {
                    null
                }
            }
            .maxByOrNull { it.first }
            ?.second
    }
}

