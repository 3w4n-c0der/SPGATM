DashboardHomeScreen


package my.gov.mindef.spgatm

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Navy = Color(0xFF102A43)
private val DeepNavy = Color(0xFF071827)
private val Gold = Color(0xFFC6A15B)
private val Cream = Color(0xFFF5F3ED)
private val White = Color(0xFFFFFEFA)
private val Muted = Color(0xFF718096)

@Composable
fun DashboardHomeScreen(
    isSubmitting: Boolean,
    statusMessage: String,
    onOpenPayslip: () -> Unit,
    onOpenBorangEC: () -> Unit,
    onOpenSettings: () -> Unit
) {
    Scaffold(
        containerColor = Cream,
        bottomBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(62.dp)
                    .background(DeepNavy)
                    .navigationBarsPadding(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "⌂",
                        color = Gold,
                        fontSize = 25.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "UTAMA",
                        color = White,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.5.sp
                    )
                }
            }
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {

            // HEADER
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            listOf(DeepNavy, Navy, Color(0xFF183B59))
                        )
                    )
                    .padding(horizontal = 20.dp, vertical = 17.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Gold),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "ATM",
                        color = DeepNavy,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp
                    )
                }

                Spacer(Modifier.width(13.dp))

                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        "SPGATM",
                        color = Gold,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 2.5.sp
                    )
                    Text(
                        "SISTEM PENYATA GAJI ATM",
                        color = White.copy(alpha = 0.8f),
                        fontSize = 9.sp,
                        letterSpacing = 1.sp
                    )
                }

                Text(
                    "ATM",
                    color = White.copy(alpha = 0.12f),
                    fontSize = 25.sp,
                    fontWeight = FontWeight.Black
                )
            }

            // HERO BANNER
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 15.dp, vertical = 16.dp)
                    .height(245.dp)
                    .clip(RoundedCornerShape(20.dp))
            ) {
                MilitaryHeroArtwork(
                    modifier = Modifier.fillMaxSize()
                )

                Column(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .fillMaxWidth(0.67f)
                        .padding(start = 19.dp, end = 4.dp)
                ) {
                    Text(
                        "SELAMAT DATANG",
                        color = Gold,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.8.sp
                    )

                    Spacer(Modifier.height(12.dp))

                    Text(
                        "Sistem Penyata Gaji\nAngkatan Tentera Malaysia",
                        color = White,
                        fontSize = 19.sp,
                        lineHeight = 26.sp,
                        fontWeight = FontWeight.ExtraBold
                    )

                    Spacer(Modifier.height(12.dp))

                    Box(
                        modifier = Modifier
                            .width(48.dp)
                            .height(3.dp)
                            .background(Gold, RoundedCornerShape(5.dp))
                    )

                    Spacer(Modifier.height(12.dp))

                    Text(
                        "Perkhidmatan digital warga ATM",
                        color = White.copy(alpha = 0.78f),
                        fontSize = 10.sp,
                        lineHeight = 15.sp
                    )
                }

                Text(
                    "ATM",
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(13.dp),
                    color = White.copy(alpha = 0.12f),
                    fontSize = 31.sp,
                    fontWeight = FontWeight.Black
                )
            }

            // SERVICE SECTION
            Column(
                modifier = Modifier.padding(horizontal = 19.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            "PERKHIDMATAN",
                            color = Navy,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.5.sp
                        )
                        Text(
                            "Pilih perkhidmatan yang diperlukan",
                            color = Muted,
                            fontSize = 10.sp
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(35.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Gold.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "03",
                            color = Navy,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }

                Spacer(Modifier.height(17.dp))

                ServiceCard(
                    number = "01",
                    symbol = "SG",
                    title = "Slip Gaji",
                    description = "Penyata gaji bulanan anggota",
                    onClick = onOpenPayslip,
                    enabled = !isSubmitting
                )

                Spacer(Modifier.height(12.dp))

                ServiceCard(
                    number = "02",
                    symbol = "EC",
                    title = "Borang EC",
                    description = "Penyata pendapatan tahunan",
                    onClick = onOpenBorangEC,
                    enabled = !isSubmitting
                )

                Spacer(Modifier.height(12.dp))

                ServiceCard(
                    number = "03",
                    symbol = "⚙",
                    title = "Pengaturan",
                    description = "Maklumat dan keselamatan akaun",
                    onClick = onOpenSettings,
                    enabled = !isSubmitting
                )

                if (isSubmitting) {
                    Spacer(Modifier.height(20.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(19.dp),
                            color = Gold,
                            strokeWidth = 2.dp
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            "Sedang menghubungi portal...",
                            color = Muted,
                            fontSize = 11.sp
                        )
                    }
                }

                if (statusMessage.isNotBlank() && !isSubmitting) {
                    Spacer(Modifier.height(12.dp))
                    Text(
                        statusMessage,
                        color = Muted,
                        fontSize = 11.sp
                    )
                }

                Spacer(Modifier.height(25.dp))

                // GOLD CURVED DIVIDER
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(17.dp)
                ) {
                    val path = Path().apply {
                        moveTo(0f, 2f)
                        quadraticTo(
                            size.width * 0.5f,
                            size.height * 1.8f,
                            size.width,
                            2f
                        )
                    }
                    drawPath(
                        path = path,
                        color = Gold,
                        style = androidx.compose.ui.graphics.drawscope.Stroke(
                            width = 3f
                        )
                    )
                }

                // MILITARY SILHOUETTE FOOTER
                MilitaryFooterArtwork(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(105.dp)
                )

                Text(
                    "SISTEM PENYATA GAJI ANGKATAN TENTERA MALAYSIA",
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 15.dp),
                    color = Muted,
                    fontSize = 8.sp,
                    letterSpacing = 0.8.sp
                )
            }
        }
    }
}

@Composable
private fun ServiceCard(
    number: String,
    symbol: String,
    title: String,
    description: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(91.dp)
            .clickable(
                enabled = enabled,
                onClick = onClick
            ),
        shape = RoundedCornerShape(15.dp),
        colors = CardDefaults.cardColors(
            containerColor = White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 3.dp
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(53.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(Navy),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    symbol,
                    color = Gold,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            Spacer(Modifier.width(13.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    number,
                    color = Gold,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    title,
                    color = Navy,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    description,
                    color = Muted,
                    fontSize = 10.sp
                )
            }

            Text(
                "›",
                color = Gold,
                fontSize = 32.sp,
                fontWeight = FontWeight.Light
            )
        }
    }
}

// HERO GRAPHIC DRAWN DIRECTLY IN COMPOSE
@Composable
private fun MilitaryHeroArtwork(
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(
                    Color(0xFF183B59),
                    Color(0xFF0A1C2C),
                    Color(0xFF263D4D)
                ),
                start = Offset(0f, 0f),
                end = Offset(w, h)
            )
        )

        // Atmospheric glow
        drawCircle(
            color = Gold.copy(alpha = 0.16f),
            radius = h * 0.32f,
            center = Offset(w * 0.82f, h * 0.28f)
        )

        // Distant hills
        val hill = Path().apply {
            moveTo(w * 0.42f, h)
            lineTo(w * 0.58f, h * 0.69f)
            lineTo(w * 0.72f, h * 0.81f)
            lineTo(w * 0.88f, h * 0.60f)
            lineTo(w, h * 0.72f)
            lineTo(w, h)
            close()
        }
        drawPath(hill, Color(0xFF152F3C))

        // Helicopter silhouette
        val hx = w * 0.78f
        val hy = h * 0.36f

        drawOval(
            color = DeepNavy,
            topLeft = Offset(hx - 34f, hy - 10f),
            size = Size(67f, 25f)
        )
        drawCircle(
            color = Color(0xFF071827),
            radius = 13f,
            center = Offset(hx + 26f, hy)
        )
        drawLine(
            color = DeepNavy,
            start = Offset(hx - 30f, hy),
            end = Offset(hx - 70f, hy - 17f),
            strokeWidth = 5f
        )
        drawLine(
            color = DeepNavy,
            start = Offset(hx - 70f, hy - 17f),
            end = Offset(hx - 78f, hy - 17f),
            strokeWidth = 3f
        )
        drawLine(
            color = Gold.copy(alpha = 0.8f),
            start = Offset(hx - 8f, hy - 15f),
            end = Offset(hx - 8f, hy - 24f),
            strokeWidth = 3f
        )
        drawLine(
            color = DeepNavy,
            start = Offset(hx - 52f, hy - 24f),
            end = Offset(hx + 38f, hy - 24f),
            strokeWidth = 3f
        )
        drawLine(
            color = DeepNavy,
            start = Offset(hx + 2f, hy - 24f),
            end = Offset(hx + 2f, hy - 39f),
            strokeWidth = 3f
        )

        // Soldier silhouettes
        drawCircle(
            color = DeepNavy,
            radius = 13f,
            center = Offset(w * 0.82f, h * 0.70f)
        )
        drawRect(
            color = DeepNavy,
            topLeft = Offset(w * 0.82f - 15f, h * 0.70f + 9f),
            size = Size(30f, 49f)
        )
        drawLine(
            color = DeepNavy,
            start = Offset(w * 0.82f - 8f, h * 0.78f),
            end = Offset(w * 0.82f - 17f, h * 0.98f),
            strokeWidth = 9f
        )
        drawLine(
            color = DeepNavy,
            start = Offset(w * 0.82f + 8f, h * 0.78f),
            end = Offset(w * 0.82f + 17f, h * 0.98f),
            strokeWidth = 9f
        )

        drawCircle(
            color = Color(0xFF0A1C2C),
            radius = 10f,
            center = Offset(w * 0.94f, h * 0.76f)
        )
        drawRect(
            color = Color(0xFF0A1C2C),
            topLeft = Offset(w * 0.94f - 12f, h * 0.76f + 7f),
            size = Size(24f, 41f)
        )

        // Ground
        drawRect(
            color = DeepNavy,
            topLeft = Offset(0f, h * 0.93f),
            size = Size(w, h * 0.07f)
        )

        // Gold horizon
        drawLine(
            color = Gold.copy(alpha = 0.65f),
            start = Offset(w * 0.55f, h * 0.93f),
            end = Offset(w, h * 0.93f),
            strokeWidth = 2f
        )
    }
}

// TANK, HELICOPTER AND NAVAL SHIP SILHOUETTES
@Composable
private fun MilitaryFooterArtwork(
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val silhouette = Navy.copy(alpha = 0.85f)

        // Background ground line
        drawLine(
            color = Gold.copy(alpha = 0.7f),
            start = Offset(0f, h * 0.88f),
            end = Offset(w, h * 0.88f),
            strokeWidth = 2f
        )

        // Tank on left
        drawRoundRect(
            color = silhouette,
            topLeft = Offset(w * 0.08f, h * 0.48f),
            size = Size(w * 0.25f, h * 0.29f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(12f)
        )
        drawCircle(
            color = DeepNavy,
            radius = h * 0.11f,
            center = Offset(w * 0.20f, h * 0.76f)
        )
        drawLine(
            color = silhouette,
            start = Offset(w * 0.23f, h * 0.50f),
            end = Offset(w * 0.38f, h * 0.37f),
            strokeWidth = 8f
        )

        // Helicopter in middle
        drawOval(
            color = silhouette,
            topLeft = Offset(w * 0.43f, h * 0.38f),
            size = Size(w * 0.14f, h * 0.13f)
        )
        drawLine(
            color = silhouette,
            start = Offset(w * 0.44f, h * 0.39f),
            end = Offset(w * 0.38f, h * 0.32f),
            strokeWidth = 5f
        )
        drawLine(
            color = silhouette,
            start = Offset(w * 0.42f, h * 0.29f),
            end = Offset(w * 0.59f, h * 0.29f),
            strokeWidth = 3f
        )
        drawLine(
            color = silhouette,
            start = Offset(w * 0.50f, h * 0.29f),
            end = Offset(w * 0.50f, h * 0.20f),
            strokeWidth = 3f
        )

        // Naval ship on right
        val ship = Path().apply {
            moveTo(w * 0.68f, h * 0.65f)
            lineTo(w * 0.96f, h * 0.65f)
            lineTo(w * 0.91f, h * 0.81f)
            lineTo(w * 0.73f, h * 0.81f)
            close()
        }
        drawPath(ship, silhouette)

        drawRect(
            color = silhouette,
            topLeft = Offset(w * 0.78f, h * 0.43f),
            size = Size(w * 0.09f, h * 0.22f)
        )
        drawLine(
            color = silhouette,
            start = Offset(w * 0.82f, h * 0.43f),
            end = Offset(w * 0.82f, h * 0.26f),
            strokeWidth = 3f
        )
    }
}

