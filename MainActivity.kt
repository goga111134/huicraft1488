package com.blocklauncher.mobile

import android.content.Intent
import android.net.Uri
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import kotlin.concurrent.thread

private val Night = Color(0xFF07100C)
private val Panel = Color(0xFF121E17)
private val Panel2 = Color(0xFF1A2A20)
private val Neon = Color(0xFF5BE879)
private val Soft = Color(0xFFA8B8AD)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(
                primary = Neon, background = Night, surface = Panel,
                onPrimary = Color(0xFF061008), onBackground = Color.White,
                onSurface = Color.White
            )) {
                BlockLauncherApp(
                    openBedrock = { launchBedrock() },
                    showJavaNotice = { }
                )
            }
        }
    }

    private fun launchBedrock() {
        val intent = packageManager.getLaunchIntentForPackage("com.mojang.minecraftpe")
        if (intent != null) startActivity(intent)
        else startActivity(Intent(Intent.ACTION_VIEW,
            Uri.parse("https://play.google.com/store/apps/details?id=com.mojang.minecraftpe")))
    }
}

private data class GameVersion(val id: String, val type: String)

@Composable
private fun BlockLauncherApp(openBedrock: () -> Unit, showJavaNotice: () -> Unit) {
    var page by remember { mutableIntStateOf(0) }
    var edition by remember { mutableStateOf("Java Edition") }
    var selectedVersion by remember { mutableStateOf("1.21.4") }
    var versions by remember { mutableStateOf<List<GameVersion>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var notice by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        thread {
            val result = runCatching { fetchVersions() }.getOrElse { emptyList() }
            versions = result
            loading = false
            if (result.isNotEmpty() && result.none { it.id == selectedVersion }) {
                selectedVersion = result.firstOrNull { it.type == "release" }?.id ?: result.first().id
            }
        }
    }

    Scaffold(
        containerColor = Night,
        bottomBar = {
            NavigationBar(containerColor = Panel, contentColor = Neon) {
                NavigationBarItem(page == 0, { page = 0 }, icon = { Icon(Icons.Default.Home, null) }, label = { Text("Главная") })
                NavigationBarItem(page == 1, { page = 1 }, icon = { Icon(Icons.Default.ViewList, null) }, label = { Text("Версии") })
                NavigationBarItem(page == 2, { page = 2 }, icon = { Icon(Icons.Default.Settings, null) }, label = { Text("Настройки") })
            }
        }
    ) { padding ->
        Column(
            Modifier.fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color(0xFF14291B), Night, Night)))
                .padding(padding)
        ) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(Modifier.size(42.dp).clip(RoundedCornerShape(13.dp)).background(Neon), contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Grass, null, tint = Color(0xFF08200F), modifier = Modifier.size(28.dp))
                }
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text("BLOCKLAUNCHER", fontWeight = FontWeight.Black, letterSpacing = 1.5.sp, fontSize = 15.sp)
                    Text("MOBILE EDITION  •  v0.2.0", color = Soft, fontSize = 9.sp, letterSpacing = 1.sp)
                }
                Surface(color = Color(0xFF24351F), shape = CircleShape) {
                    Text("BETA", color = Neon, fontWeight = FontWeight.Bold, fontSize = 10.sp, modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp))
                }
            }

            when (page) {
                0 -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 18.dp, end = 18.dp, bottom = 22.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        Column(
                            Modifier.fillMaxWidth()
                                .clip(RoundedCornerShape(24.dp))
                                .background(Brush.linearGradient(listOf(Color(0xFF315C35), Color(0xFF15251B), Color(0xFF101A14))))
                                .padding(20.dp)
                        ) {
                            Text("ТВОЙ МИР.", fontSize = 29.sp, fontWeight = FontWeight.Black)
                            Text("ТВОИ ПРАВИЛА.", fontSize = 29.sp, fontWeight = FontWeight.Black, color = Neon)
                            Spacer(Modifier.height(7.dp))
                            Text("Один лаунчер — все версии Minecraft!", color = Color(0xFFD5E4D9), fontSize = 13.sp)
                            Spacer(Modifier.height(15.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(7.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Landscape, null, tint = Neon)
                                Text("JAVA  •  BEDROCK  •  MODS", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                            }
                        }
                    }
                    item {
                        Text("ВЫБЕРИ ИЗДАНИЕ", color = Soft, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.3.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                            EditionCard("Java Edition", edition == "Java Edition", Modifier.weight(1f)) { edition = "Java Edition" }
                            EditionCard("Bedrock", edition == "Bedrock", Modifier.weight(1f)) { edition = "Bedrock" }
                        }
                    }
                    item {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("ВЫБРАННАЯ ВЕРСИЯ", color = Soft, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                                Text(selectedVersion, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(onClick = { page = 1 }, colors = ButtonDefaults.outlinedButtonColors(contentColor = Neon)) {
                                Icon(Icons.Default.Tune, null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(5.dp))
                                Text("Выбрать")
                            }
                        }
                    }
                    item {
                        Button(
                            onClick = {
                                if (edition == "Bedrock") openBedrock()
                                else {
                                    notice = "Java-движок ещё подключается. Это пока демонстрационная сборка интерфейса."
                                    showJavaNotice()
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(62.dp),
                            shape = RoundedCornerShape(17.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Neon)
                        ) {
                            Icon(Icons.Default.PlayArrow, null, modifier = Modifier.size(29.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("ИГРАТЬ", fontSize = 21.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
                        }
                    }
                    if (notice.isNotBlank()) item {
                        Text(notice, color = Color(0xFFFFD27A), fontSize = 12.sp)
                    }
                    item {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Star, null, tint = Neon)
                            Spacer(Modifier.width(7.dp))
                            Text("ПОПУЛЯРНЫЕ ВЕРСИИ", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        }
                    }
                    items(listOf("1.21.4", "1.20.6", "1.12.2", "1.8.9", "Alpha 1.0.16")) { v ->
                        Surface(
                            modifier = Modifier.fillMaxWidth().clickable { selectedVersion = v },
                            color = if (selectedVersion == v) Color(0xFF1D3A25) else Panel,
                            shape = RoundedCornerShape(14.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, if (selectedVersion == v) Neon else Color(0xFF29382E))
                        ) {
                            Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Cube, null, tint = if (selectedVersion == v) Neon else Soft)
                                Spacer(Modifier.width(12.dp))
                                Text(v, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                if (selectedVersion == v) Icon(Icons.Default.CheckCircle, null, tint = Neon)
                                else Icon(Icons.Default.ChevronRight, null, tint = Soft)
                            }
                        }
                    }
                    item {
                        Text("Подсказка: каталог Java-версий загружается из официального манифеста Mojang. Старые версии доступны, если они присутствуют в манифесте.", color = Soft, fontSize = 11.sp)
                    }
                }
                1 -> {
                    Column(Modifier.fillMaxSize().padding(horizontal = 18.dp)) {
                        Text("КАТАЛОГ ВЕРСИЙ", fontSize = 24.sp, fontWeight = FontWeight.Black)
                        Text("Официальный список Java Edition", color = Soft, fontSize = 12.sp)
                        Spacer(Modifier.height(10.dp))
                        if (loading) LinearProgressIndicator(Modifier.fillMaxWidth(), color = Neon)
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                            items(versions) { v ->
                                Surface(
                                    Modifier.fillMaxWidth().clickable { selectedVersion = v.id; page = 0 },
                                    color = Panel, shape = RoundedCornerShape(12.dp)
                                ) {
                                    Row(Modifier.padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Column(Modifier.weight(1f)) {
                                            Text(v.id, fontWeight = FontWeight.Bold)
                                            Text(v.type.uppercase(), color = Soft, fontSize = 9.sp)
                                        }
                                        if (selectedVersion == v.id) Icon(Icons.Default.CheckCircle, null, tint = Neon)
                                    }
                                }
                            }
                        }
                    }
                }
                else -> Column(Modifier.fillMaxSize().padding(18.dp)) {
                    Text("НАСТРОЙКИ", fontSize = 24.sp, fontWeight = FontWeight.Black)
                    Spacer(Modifier.height(14.dp))
                    SettingTile("Память", "Настройка RAM появится после подключения Java-движка")
                    SettingTile("Моды и загрузчики", "Forge / Fabric — запланировано")
                    SettingTile("Текстуры", "Пакеты ресурсов — запланировано")
                    SettingTile("Аккаунт Microsoft", "Официальный вход — запланирован")
                    SettingTile("Bedrock Edition", "Открывает официально установленную игру")
                }
            }
        }
    }
}

@Composable
private fun EditionCard(label: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Surface(
        modifier = modifier.height(58.dp).clickable(onClick = onClick),
        color = if (selected) Color(0xFF244B2C) else Panel,
        shape = RoundedCornerShape(15.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, if (selected) Neon else Color(0xFF2A382F))
    ) {
        Row(Modifier.padding(horizontal = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
            Icon(Icons.Default.Cube, null, tint = if (selected) Neon else Soft)
            Spacer(Modifier.width(7.dp))
            Text(label, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = if (selected) Neon else Color.White)
        }
    }
}

@Composable
private fun SettingTile(title: String, description: String) {
    Surface(Modifier.fillMaxWidth().padding(bottom = 9.dp), color = Panel, shape = RoundedCornerShape(14.dp)) {
        Column(Modifier.padding(15.dp)) {
            Text(title, fontWeight = FontWeight.Bold)
            Text(description, color = Soft, fontSize = 11.sp)
        }
    }
}

private fun fetchVersions(): List<GameVersion> {
    val c = URL("https://piston-meta.mojang.com/mc/game/version_manifest_v2.json").openConnection() as HttpURLConnection
    c.connectTimeout = 10000
    c.readTimeout = 10000
    return try {
        val json = JSONObject(c.inputStream.bufferedReader().use { it.readText() })
        val array = json.getJSONArray("versions")
        (0 until array.length()).map { i ->
            val item = array.getJSONObject(i)
            GameVersion(item.getString("id"), item.getString("type"))
        }
    } finally { c.disconnect() }
}
