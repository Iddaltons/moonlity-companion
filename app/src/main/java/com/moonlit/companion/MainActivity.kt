package com.moonlit.companion

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Bg = Color(0xFF090B14)
private val Panel = Color(0xFF141827)
private val Purple = Color(0xFF9B7BFF)
private val Cyan = Color(0xFF5CE1E6)
private val Muted = Color(0xFF929AB3)
private val Amber = Color(0xFFFFC078)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MoonlitApp() }
    }
}

data class GameEntry(val name: String, val packageName: String, val note: String)

@Composable
fun MoonlitApp() {
    var page by remember { mutableStateOf("Home") }
    var showInfo by remember { mutableStateOf(false) }
    var games by remember { mutableStateOf(listOf<GameEntry>()) }
    MaterialTheme(colorScheme = darkColorScheme(background = Bg, surface = Panel, primary = Purple, secondary = Cyan)) {
        Row(Modifier.fillMaxSize().background(Bg)) {
            NavigationRail(page) { page = it }
            Box(Modifier.weight(1f).fillMaxHeight()) {
                when (page) {
                    "Home" -> HomeScreen({ page = it }, { showInfo = true }, games.size)
                    "Games" -> GamesScreen(games, { games = it })
                    "Controls" -> ControlsScreen()
                    "Device" -> DeviceScreen()
                    "Diagnostics" -> DiagnosticsScreen()
                    else -> SettingsScreen()
                }
            }
        }
        if (showInfo) AlertDialog(
            onDismissRequest = { showInfo = false },
            title = { Text("About this build") },
            text = { Text("This is a standalone companion dashboard. It does not inject code into games or claim unsupported features work. A real ADB connection and verified game compatibility data still need to be integrated.") },
            confirmButton = { TextButton(onClick = { showInfo = false }) { Text("Close") } },
            containerColor = Panel, titleContentColor = Color.White, textContentColor = Muted
        )
    }
}

@Composable
fun NavigationRail(current: String, onSelect: (String) -> Unit) {
    val items = listOf(
        Triple("Home", Icons.Default.Dashboard, "Home"),
        Triple("Games", Icons.Default.SportsEsports, "Games"),
        Triple("Controls", Icons.Default.Tune, "Controls"),
        Triple("Device", Icons.Default.Cable, "Device"),
        Triple("Diagnostics", Icons.Default.MonitorHeart, "Diagnostics"),
        Triple("Settings", Icons.Default.Settings, "Settings")
    )
    Column(Modifier.width(72.dp).fillMaxHeight().background(Color(0xFF0D1020)).padding(vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(9.dp)) {
        Box(Modifier.size(40.dp).background(Brush.linearGradient(listOf(Purple, Cyan)), RoundedCornerShape(13.dp)), contentAlignment = Alignment.Center) {
            Icon(Icons.Default.NightlightRound, null, tint = Bg)
        }
        Spacer(Modifier.height(5.dp))
        items.forEach { (label, icon, _) ->
            val selected = current == label
            Column(Modifier.width(62.dp).background(if (selected) Color(0xFF24213B) else Color.Transparent, RoundedCornerShape(13.dp))
                .clickable { onSelect(label) }.padding(vertical = 9.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(icon, null, tint = if (selected) Purple else Muted, modifier = Modifier.size(20.dp))
                Spacer(Modifier.height(3.dp))
                Text(label, fontSize = 9.sp, color = if (selected) Color.White else Muted)
            }
        }
        Spacer(Modifier.weight(1f))
        Text("v0.2", color = Muted, fontSize = 10.sp)
    }
}

@Composable
fun PageTitle(title: String, subtitle: String) {
    Column(Modifier.padding(bottom = 16.dp)) {
        Text(title, color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(4.dp))
        Text(subtitle, color = Muted, fontSize = 12.sp)
    }
}

@Composable
fun HomeScreen(onNavigate: (String) -> Unit, onInfo: () -> Unit, gameCount: Int) {
    LazyColumn(Modifier.fillMaxSize().padding(22.dp), verticalArrangement = Arrangement.spacedBy(15.dp)) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("MOONLIT / COMPANION", color = Cyan, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                    Text("Control center", color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.Bold)
                }
                IconButton(onClick = onInfo) { Icon(Icons.Default.Info, null, tint = Muted) }
            }
        }
        item {
            Box(Modifier.fillMaxWidth().background(Brush.linearGradient(listOf(Color(0xFF29214B), Color(0xFF142A3B))), RoundedCornerShape(22.dp)).padding(18.dp)) {
                Column {
                    Text("QUEST COMPANION", color = Cyan, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                    Spacer(Modifier.height(9.dp))
                    Text("Your headset.\nOne dashboard.", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold, lineHeight = 30.sp)
                    Spacer(Modifier.height(7.dp))
                    Text("Manage your game list, review compatibility and check device tools.", color = Color(0xFFD0D5E7), fontSize = 12.sp)
                    Spacer(Modifier.height(14.dp))
                    Button(onClick = { onNavigate("Games") }, colors = ButtonDefaults.buttonColors(containerColor = Purple)) {
                        Text("Open game library"); Spacer(Modifier.width(6.dp)); Icon(Icons.Default.ArrowForward, null, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
        item {
            Text("OVERVIEW", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
            Spacer(Modifier.height(9.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                MetricCard("ADB", "Not connected", Icons.Default.Cable, Modifier.weight(1f))
                MetricCard("GAMES", "$gameCount added", Icons.Default.SportsEsports, Modifier.weight(1f))
            }
        }
        item {
            Text("QUICK ACCESS", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
            Spacer(Modifier.height(9.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                QuickCard("Controls", "Feature status", Icons.Default.Tune, Modifier.weight(1f)) { onNavigate("Controls") }
                QuickCard("Diagnostics", "Device overview", Icons.Default.MonitorHeart, Modifier.weight(1f)) { onNavigate("Diagnostics") }
            }
        }
        item { Notice("ADB and game compatibility integrations are not connected yet. The app does not fake live status.") }
    }
}

@Composable
fun MetricCard(label: String, value: String, icon: ImageVector, modifier: Modifier = Modifier) {
    Column(modifier.background(Panel, RoundedCornerShape(15.dp)).padding(13.dp)) {
        Icon(icon, null, tint = Purple, modifier = Modifier.size(19.dp))
        Spacer(Modifier.height(10.dp))
        Text(value, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        Text(label, color = Muted, fontSize = 10.sp)
    }
}

@Composable
fun QuickCard(title: String, desc: String, icon: ImageVector, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Column(modifier.clickable { onClick() }.background(Panel, RoundedCornerShape(15.dp)).padding(13.dp)) {
        Icon(icon, null, tint = Cyan, modifier = Modifier.size(19.dp))
        Spacer(Modifier.height(8.dp))
        Text(title, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
        Text(desc, color = Muted, fontSize = 10.sp)
    }
}

@Composable
fun ScreenFrame(title: String, subtitle: String, content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxSize().padding(22.dp)) {
        PageTitle(title, subtitle)
        Column(verticalArrangement = Arrangement.spacedBy(11.dp), content = content)
    }
}

@Composable
fun GamesScreen(games: List<GameEntry>, onGamesChange: (List<GameEntry>) -> Unit) {
    var name by remember { mutableStateOf("") }
    var packageName by remember { mutableStateOf("") }
    var search by remember { mutableStateOf("") }
    LazyColumn(Modifier.fillMaxSize().padding(22.dp), verticalArrangement = Arrangement.spacedBy(11.dp)) {
        item { PageTitle("Game library", "Keep track of games you want to check for compatibility") }
        item {
            Column(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(16.dp)).padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("ADD A GAME", color = Cyan, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.3.sp)
                OutlinedTextField(name, { name = it }, label = { Text("Game name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(packageName, { packageName = it }, label = { Text("Package ID (optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Button(onClick = {
                    if (name.isNotBlank()) {
                        onGamesChange(games + GameEntry(name.trim(), packageName.trim(), "Compatibility not verified"))
                        name = ""; packageName = ""
                    }
                }, enabled = name.isNotBlank(), modifier = Modifier.fillMaxWidth()) { Text("Add to library") }
            }
        }
        item { OutlinedTextField(search, { search = it }, label = { Text("Search games") }, singleLine = true, modifier = Modifier.fillMaxWidth()) }
        if (games.isEmpty()) {
            item { Notice("Your library is empty. Add a game above. Adding a title does not mean Moonlit supports it.") }
        } else {
            items(games.filter { it.name.contains(search, true) || it.packageName.contains(search, true) }) { game ->
                Column(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(14.dp)).padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.SportsEsports, null, tint = Purple)
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(game.name, color = Color.White, fontWeight = FontWeight.SemiBold)
                            if (game.packageName.isNotBlank()) Text(game.packageName, color = Muted, fontSize = 10.sp)
                        }
                        Text("UNVERIFIED", color = Amber, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text("No verified compatibility profile loaded for this game.", color = Muted, fontSize = 11.sp)
                    TextButton(onClick = { onGamesChange(games - game) }) { Text("Remove", color = Muted) }
                }
            }
        }
        item { Text("Compatibility profiles must come from a documented source. This build does not guess which games Moonlit supports.", color = Muted, fontSize = 10.sp) }
    }
}

@Composable
fun ControlsScreen() {
    val features = listOf(
        "Flying" to "Requires a verified game integration",
        "Long arms" to "Requires a verified game integration",
        "Locomotion" to "Requires a verified game integration",
        "Hand platforms" to "Requires a verified game integration",
        "Auto clicker" to "Requires an approved input integration",
        "Gem / ore tools" to "Not included for online inventory manipulation"
    )
    ScreenFrame("Feature controls", "Compatibility-aware controls • no unsupported toggles") {
        features.forEach { (name, desc) ->
            Row(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(14.dp)).padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(name, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    Spacer(Modifier.height(3.dp))
                    Text(desc, color = Muted, fontSize = 10.sp)
                }
                Text("NOT CONNECTED", color = Amber, fontSize = 8.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun DeviceScreen() {
    ScreenFrame("Device connection", "Quest and ADB connection status") {
        Column(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(16.dp)).padding(15.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Cable, null, tint = Purple)
                Spacer(Modifier.width(9.dp))
                Text("ADB transport", color = Color.White, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.weight(1f))
                Text("OFFLINE", color = Amber, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(9.dp))
            Text("The ADB client has not been integrated. ADB pairing and transport need a supported implementation; this button will not pretend to connect.", color = Muted, fontSize = 11.sp)
        }
        InfoRow("Headset", "Not detected")
        InfoRow("Model", "Unavailable")
        InfoRow("Android version", "Unavailable")
        InfoRow("Connection", "Not configured")
    }
}

@Composable
fun DiagnosticsScreen() {
    ScreenFrame("Diagnostics", "Read-only device status • live data not connected") {
        InfoRow("CPU load", "Unavailable")
        InfoRow("Memory", "Unavailable")
        InfoRow("Temperature", "Unavailable")
        InfoRow("Controller tracking", "XR integration needed")
        InfoRow("Frame rate", "XR integration needed")
        Notice("No diagnostic values are simulated or presented as live measurements.")
    }
}

@Composable
fun SettingsScreen() {
    ScreenFrame("Settings", "Companion preferences") {
        InfoRow("App version", "0.2.0")
        InfoRow("Theme", "Midnight / violet")
        InfoRow("Target device", "Meta Quest 2")
        InfoRow("Compatibility source", "Not configured")
        Notice("This is an Android Studio source project, not a compiled APK.")
    }
}

@Composable
fun InfoRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(13.dp)).padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = Muted, fontSize = 11.sp, modifier = Modifier.weight(1f))
        Text(value, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun Notice(message: String) {
    Row(Modifier.fillMaxWidth().background(Color(0xFF1E1B2D), RoundedCornerShape(13.dp)).padding(13.dp), verticalAlignment = Alignment.Top) {
        Icon(Icons.Default.Info, null, tint = Purple, modifier = Modifier.size(17.dp))
        Spacer(Modifier.width(8.dp))
        Text(message, color = Muted, fontSize = 11.sp)
    }
}
