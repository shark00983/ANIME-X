package com.animex.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Bg = Color(0xFF101014)
private val Panel = Color(0xFF1C1C24)
private val Accent = Color(0xFFFF6B35)
private val Muted = Color(0xFFAAAAB5)

data class Anime(val title: String, val genre: String, val year: String, val synopsis: String)

private val catalog = listOf(
    Anime("Skybound Legends", "Adventure • Fantasy", "2026", "A young explorer discovers a hidden world beyond the clouds."),
    Anime("Neon Ronin", "Action • Sci-Fi", "2025", "A lone swordsman protects a futuristic city from mysterious forces."),
    Anime("The Quiet Alchemist", "Drama • Fantasy", "2024", "A village apprentice learns that small acts can change a kingdom."),
    Anime("Moonlit Academy", "Comedy • School", "2025", "An unusual school club turns everyday life into an adventure."),
    Anime("Ocean of Stars", "Adventure • Drama", "2023", "Two friends set out to find a legendary island.")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { AnimeXApp() }
    }
}

@Composable
fun AnimeXApp() {
    var query by remember { mutableStateOf("") }
    var selectedTab by remember { mutableStateOf("Home") }
    var selectedAnime by remember { mutableStateOf<Anime?>(null) }
    val saved = remember { mutableStateListOf<String>() }
    val filtered = catalog.filter { it.title.contains(query, true) || it.genre.contains(query, true) }

    MaterialTheme(colorScheme = darkColorScheme(
        background = Bg, surface = Panel, primary = Accent,
        onBackground = Color.White, onSurface = Color.White
    )) {
        Surface(Modifier.fillMaxSize(), color = Bg) {
            if (selectedAnime != null) {
                DetailScreen(selectedAnime!!, saved.contains(selectedAnime!!.title),
                    onBack = { selectedAnime = null },
                    onSave = {
                        val title = selectedAnime!!.title
                        if (saved.contains(title)) saved.remove(title) else saved.add(title)
                    })
            } else {
                Scaffold(
                    containerColor = Bg,
                    bottomBar = {
                        NavigationBar(containerColor = Panel) {
                            listOf("Home", "Explore", "My List").forEach { tab ->
                                NavigationBarItem(
                                    selected = selectedTab == tab,
                                    onClick = { selectedTab = tab; query = "" },
                                    icon = {
                                        Icon(
                                            when(tab) {
                                                "Explore" -> Icons.Default.Search
                                                "My List" -> Icons.Default.Bookmark
                                                else -> Icons.Default.Home
                                            }, contentDescription = tab
                                        )
                                    },
                                    label = { Text(tab) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = Accent, selectedTextColor = Accent,
                                        indicatorColor = Color(0xFF39251F),
                                        unselectedIconColor = Muted, unselectedTextColor = Muted
                                    )
                                )
                            }
                        }
                    }
                ) { padding ->
                    LazyColumn(
                        modifier = Modifier.fillMaxSize().padding(padding),
                        contentPadding = PaddingValues(bottom = 20.dp)
                    ) {
                        item {
                            Column(Modifier.padding(horizontal = 18.dp).padding(top = 18.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("Anime", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
                                    Text("X", color = Accent, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
                                    Spacer(Modifier.weight(1f))
                                    Icon(Icons.Default.AccountCircle, null, tint = Muted, modifier = Modifier.size(30.dp))
                                }
                                Text("Discover your next adventure", color = Muted, fontSize = 13.sp)
                                Spacer(Modifier.height(18.dp))
                                OutlinedTextField(
                                    value = query, onValueChange = { query = it },
                                    modifier = Modifier.fillMaxWidth(),
                                    placeholder = { Text("Search anime or genre…", color = Muted) },
                                    leadingIcon = { Icon(Icons.Default.Search, null, tint = Muted) },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = Accent, unfocusedBorderColor = Panel,
                                        focusedContainerColor = Panel, unfocusedContainerColor = Panel
                                    )
                                )
                                Spacer(Modifier.height(20.dp))
                            }
                        }
                        if (selectedTab == "My List") {
                            item { SectionTitle("Your watchlist") }
                            val watchlist = catalog.filter { saved.contains(it.title) }
                            if (watchlist.isEmpty()) item {
                                Text("Your list is empty. Save an anime to find it here.",
                                    color = Muted, modifier = Modifier.padding(20.dp))
                            } else items(watchlist) { anime ->
                                AnimeRow(anime) { selectedAnime = anime }
                            }
                        } else {
                            if (selectedTab == "Home" && query.isBlank()) {
                                item {
                                    Box(
                                        Modifier.fillMaxWidth().padding(horizontal = 18.dp)
                                            .height(176.dp)
                                            .background(
                                                androidx.compose.ui.graphics.Brush.linearGradient(
                                                    listOf(Color(0xFF562A38), Color(0xFF202B48))
                                                ), RoundedCornerShape(20.dp)
                                            ).padding(18.dp),
                                        contentAlignment = Alignment.BottomStart
                                    ) {
                                        Column {
                                            Text("FEATURED COLLECTION", color = Color(0xFFFFC6A8), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                            Text("Stories beyond\nimagination", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.ExtraBold)
                                            Text("Explore the AnimeX catalogue", color = Color.White.copy(alpha = .8f), fontSize = 12.sp)
                                        }
                                    }
                                    Spacer(Modifier.height(22.dp))
                                    SectionTitle("Popular this week")
                                    LazyRow(contentPadding = PaddingValues(horizontal = 18.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                        items(catalog.take(4)) { anime ->
                                            PosterCard(anime) { selectedAnime = anime }
                                        }
                                    }
                                    Spacer(Modifier.height(20.dp))
                                    SectionTitle("Browse by genre")
                                    LazyRow(contentPadding = PaddingValues(horizontal = 18.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        listOf("Action", "Adventure", "Fantasy", "Drama", "Comedy").forEach { genre ->
                                            AssistChip(onClick = { query = genre; selectedTab = "Explore" }, label = { Text(genre) },
                                                colors = AssistChipDefaults.assistChipColors(labelColor = Color.White, containerColor = Panel))
                                        }
                                    }
                                    Spacer(Modifier.height(18.dp))
                                    SectionTitle("Recommended for you")
                                }
                            } else {
                                item { SectionTitle(if (query.isBlank()) "Explore anime" else "Search results") }
                            }
                            if (filtered.isEmpty()) item {
                                Text("No titles found.", color = Muted, modifier = Modifier.padding(20.dp))
                            } else items(if (selectedTab == "Home" && query.isBlank()) catalog.drop(1) else filtered) { anime ->
                                AnimeRow(anime) { selectedAnime = anime }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SectionTitle(title: String) {
    Text(title, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp))
}

@Composable
fun PosterCard(anime: Anime, onClick: () -> Unit) {
    Column(Modifier.width(132.dp).clickable { onClick() }) {
        Box(Modifier.fillMaxWidth().height(164.dp)
            .background(
                androidx.compose.ui.graphics.Brush.linearGradient(
                    listOf(Color(0xFF563B69), Color(0xFF172A43))
                ), RoundedCornerShape(14.dp)
            ), contentAlignment = Alignment.Center) {
            Text(anime.title.take(1), color = Color.White.copy(alpha = .85f), fontSize = 54.sp, fontWeight = FontWeight.Black)
        }
        Spacer(Modifier.height(7.dp))
        Text(anime.title, color = Color.White, fontWeight = FontWeight.SemiBold, maxLines = 1)
        Text(anime.genre, color = Muted, fontSize = 11.sp, maxLines = 1)
    }
}

@Composable
fun AnimeRow(anime: Anime, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clickable { onClick() }.padding(horizontal = 18.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(76.dp, 88.dp).background(
            androidx.compose.ui.graphics.Brush.linearGradient(listOf(Color(0xFF563B69), Color(0xFF172A43))),
            RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
            Text(anime.title.take(1), color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Bold)
        }
        Column(Modifier.weight(1f).padding(start = 12.dp)) {
            Text(anime.title, color = Color.White, fontWeight = FontWeight.Bold)
            Text(anime.genre, color = Muted, fontSize = 12.sp)
            Text(anime.year, color = Muted, fontSize = 11.sp)
        }
        Icon(Icons.Default.ChevronRight, null, tint = Muted)
    }
}

@Composable
fun DetailScreen(anime: Anime, isSaved: Boolean, onBack: () -> Unit, onSave: () -> Unit) {
    Column(Modifier.fillMaxSize().background(Bg)) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null, tint = Color.White) }
            Text("Anime details", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        }
        Box(Modifier.fillMaxWidth().padding(horizontal = 18.dp).height(220.dp)
            .background(androidx.compose.ui.graphics.Brush.linearGradient(listOf(Color(0xFF563B69), Color(0xFF172A43))), RoundedCornerShape(20.dp)),
            contentAlignment = Alignment.Center) {
            Text(anime.title.take(1), color = Color.White, fontSize = 84.sp, fontWeight = FontWeight.Black)
        }
        Text(anime.title, color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.padding(horizontal = 18.dp).padding(top = 18.dp))
        Text("${anime.genre}  •  ${anime.year}", color = Muted, modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp))
        Text(anime.synopsis, color = Color.White.copy(alpha = .85f), modifier = Modifier.padding(18.dp))
        Button(onClick = onSave, modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Accent)) {
            Icon(if (isSaved) Icons.Default.BookmarkRemove else Icons.Default.BookmarkAdd, null)
            Spacer(Modifier.width(8.dp))
            Text(if (isSaved) "Remove from My List" else "Add to My List")
        }
        Spacer(Modifier.height(16.dp))
        Text("Streaming links can be added here for titles you have the rights to distribute.",
            color = Muted, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 18.dp))
    }
}
