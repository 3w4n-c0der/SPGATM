package my.mil.ugat.spgatm

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Navy = Color(0xFF102A43)
private val DeepNavy = Color(0xFF071827)
private val Gold = Color(0xFFC6A15B)
private val Cream = Color(0xFFF5F3ED)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { SPGATMNativeApp() }
    }
}

private enum class LoginStage { USERNAME, SECURITY, PASSWORD, HOME }

@Composable
private fun SPGATMNativeApp() {
    var stage by remember { mutableStateOf(LoginStage.USERNAME) }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var securityAnswer by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("Sistem SPGATM") }

    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Navy,
            secondary = Gold,
            background = Cream,
            surface = Color.White
        )
    ) {
        Scaffold(
            containerColor = Cream,
            topBar = {
                Surface(color = DeepNavy, shadowElevation = 4.dp) {
                    Row(
                        Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 20.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text("SPG ATM", color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                            Text("Sistem Pengurusan Gaji Angkatan Tentera Malaysia", color = Gold, fontSize = 10.sp)
                        }
                        Icon(Icons.Default.AccountCircle, contentDescription = null, tint = Gold, modifier = Modifier.size(34.dp))
                    }
                }
            },
            bottomBar = {
                if (stage == LoginStage.HOME) {
                    NavigationBar(containerColor = DeepNavy) {
                        NavigationBarItem(selected = true, onClick = {}, icon = { Icon(Icons.Default.Home, null) }, label = { Text("Utama") })
                        NavigationBarItem(selected = false, onClick = { status = "Pilih menu perkhidmatan di bawah." }, icon = { Icon(Icons.Default.Description, null) }, label = { Text("Perkhidmatan") })
                        NavigationBarItem(selected = false, onClick = { status = "Maklumat akaun dipaparkan oleh sistem rasmi." }, icon = { Icon(Icons.Default.AccountCircle, null) }, label = { Text("Akaun") })
                    }
                }
            }
        ) { padding ->
            when (stage) {
                LoginStage.USERNAME -> LoginCard(Modifier.padding(padding), username, { username = it }, status) {
                    if (username.isBlank()) status = "Sila masukkan ID pengguna."
                    else {
                        // Login progression is deliberately not simulated. Backend integration must
                        // validate the username and return the real security challenge before continuing.
                        status = "Sambungan pengesahan SPGATM belum disambungkan. Tiada login palsu dilakukan."
                    }
                }
                LoginStage.SECURITY -> SecurityCard(Modifier.padding(padding), securityAnswer, { securityAnswer = it }, status) {
                    status = "Cabaran keselamatan mesti disahkan oleh pelayan SPGATM."
                }
                LoginStage.PASSWORD -> PasswordCard(Modifier.padding(padding), password, { password = it }, status) {
                    status = "Kata laluan tidak dihantar: sambungan pengesahan rasmi belum dipasang."
                }
                LoginStage.HOME -> HomeScreen(Modifier.padding(padding), username, status) {
                    stage = LoginStage.USERNAME
                    username = ""
                    password = ""
                    securityAnswer = ""
                    status = "Anda telah keluar."
                }
            }
        }
    }
}

@Composable
private fun LoginCard(
    modifier: Modifier,
    username: String,
    onUsername: (String) -> Unit,
    status: String,
    onContinue: () -> Unit
) {
    Column(modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(Modifier.height(28.dp))
        Surface(shape = RoundedCornerShape(24.dp), color = Navy, modifier = Modifier.size(82.dp)) {
            Box(contentAlignment = Alignment.Center) { Text("ATM", color = Gold, fontSize = 24.sp, fontWeight = FontWeight.Black) }
        }
        Spacer(Modifier.height(22.dp))
        Text("Log Masuk", fontSize = 25.sp, fontWeight = FontWeight.Bold, color = Navy)
        Text("Masukkan ID pengguna SPGATM", color = Color.Gray, fontSize = 13.sp)
        Spacer(Modifier.height(24.dp))
        OutlinedTextField(value = username, onValueChange = onUsername, modifier = Modifier.fillMaxWidth(), label = { Text("ID Pengguna") }, singleLine = true, leadingIcon = { Icon(Icons.Default.AccountCircle, null) })
        Spacer(Modifier.height(16.dp))
        Button(onClick = onContinue, modifier = Modifier.fillMaxWidth().height(52.dp), colors = ButtonDefaults.buttonColors(containerColor = Navy)) { Text("TERUSKAN") }
        StatusPanel(status)
        Spacer(Modifier.height(20.dp))
        Text("Aplikasi Android Native • Kotlin + Jetpack Compose", color = Color.Gray, fontSize = 11.sp)
    }
}

@Composable
private fun SecurityCard(modifier: Modifier, answer: String, onAnswer: (String) -> Unit, status: String, onContinue: () -> Unit) {
    Column(modifier.fillMaxSize().padding(22.dp), verticalArrangement = Arrangement.Center) {
        Text("Pengesahan Keselamatan", color = Navy, fontSize = 23.sp, fontWeight = FontWeight.Bold)
        Text("Cabaran keselamatan sebenar perlu dimuatkan daripada pelayan SPGATM.", color = Color.Gray)
        Spacer(Modifier.height(20.dp))
        OutlinedTextField(answer, onAnswer, modifier = Modifier.fillMaxWidth(), label = { Text("Jawapan pengesahan") })
        Spacer(Modifier.height(14.dp))
        Button(onClick = onContinue, modifier = Modifier.fillMaxWidth()) { Text("SAHKAN") }
        StatusPanel(status)
    }
}

@Composable
private fun PasswordCard(modifier: Modifier, password: String, onPassword: (String) -> Unit, status: String, onContinue: () -> Unit) {
    Column(modifier.fillMaxSize().padding(22.dp), verticalArrangement = Arrangement.Center) {
        Text("Kata Laluan", color = Navy, fontSize = 23.sp, fontWeight = FontWeight.Bold)
        OutlinedTextField(password, onPassword, modifier = Modifier.fillMaxWidth(), label = { Text("Kata Laluan") }, singleLine = true, visualTransformation = PasswordVisualTransformation(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password), leadingIcon = { Icon(Icons.Default.Lock, null) })
        Spacer(Modifier.height(14.dp))
        Button(onClick = onContinue, modifier = Modifier.fillMaxWidth()) { Text("LOG MASUK") }
        StatusPanel(status)
    }
}

@Composable
private fun HomeScreen(modifier: Modifier, username: String, status: String, onLogout: () -> Unit) {
    Column(modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp)) {
        Text("Dashboard", color = Navy, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Text("Selamat datang, $username", color = Color.Gray)
        Spacer(Modifier.height(18.dp))
        NativeMenuCard("Penyata Gaji", "Semakan penyata gaji bulanan", Icons.Default.ReceiptLong)
        NativeMenuCard("Borang EC", "Penyata saraan tahunan", Icons.Default.Description)
        NativeMenuCard("Maklumat Pengguna", "Maklumat profil dan akaun", Icons.Default.AccountCircle)
        StatusPanel(status)
        OutlinedButton(onClick = onLogout, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Default.Logout, null); Spacer(Modifier.width(8.dp)); Text("LOG KELUAR")
        }
    }
}

@Composable
private fun NativeMenuCard(title: String, subtitle: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Card(Modifier.fillMaxWidth().padding(vertical = 7.dp), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = Gold, modifier = Modifier.size(30.dp))
            Spacer(Modifier.width(14.dp))
            Column { Text(title, color = Navy, fontWeight = FontWeight.Bold); Text(subtitle, color = Color.Gray, fontSize = 12.sp) }
        }
    }
}

@Composable
private fun StatusPanel(message: String) {
    if (message.isNotBlank()) {
        Surface(Modifier.fillMaxWidth().padding(top = 18.dp), color = Color(0xFFFFF4DD), shape = RoundedCornerShape(12.dp)) {
            Text(message, Modifier.padding(14.dp), color = Color(0xFF684A16), fontSize = 12.sp)
        }
    }
}
