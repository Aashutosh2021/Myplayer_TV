package com.myplayer.app.tv

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.myplayer.app.data.local.entity.PlaylistEntity
import com.myplayer.app.data.online.InnertubeApi
import com.myplayer.app.data.repository.PlayableSong
import com.myplayer.app.ui.screens.home.HomeViewModel
import com.myplayer.app.ui.screens.library.LibraryViewModel
import com.myplayer.app.ui.screens.library.PlaylistDetailViewModel
import com.myplayer.app.ui.screens.main.MainViewModel
import com.myplayer.app.ui.screens.settings.SettingsViewModel
import com.myplayer.app.ui.screens.settings.SpotifyLoginDialog
import com.myplayer.app.ui.screens.settings.YouTubeLoginDialog
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val TV_MOOD_GENRES = listOf(
    "All", "Bollywood", "Punjabi", "Lo-Fi", "Chill", "Workout",
    "Party", "Romantic", "Focus", "Pop", "Hip-Hop", "Rock", "Devotional", "Retro"
)

@Composable
fun TvHotlistAndGenresTab(
    homeViewModel: HomeViewModel,
    onOpenNowPlaying: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val hotlistSongs by homeViewModel.hotlistSongs.collectAsStateWithLifecycle()
    val recommendations by homeViewModel.recommendations.collectAsStateWithLifecycle()
    val selectedCategory by homeViewModel.selectedCategory.collectAsStateWithLifecycle()
    val selectedLanguages by homeViewModel.selectedLanguages.collectAsStateWithLifecycle()
    val selectedGenres by homeViewModel.selectedGenres.collectAsStateWithLifecycle()
    val selectedArtists by homeViewModel.selectedArtists.collectAsStateWithLifecycle()
    val currentSong by homeViewModel.currentSong.collectAsStateWithLifecycle()

    var remoteMoods by remember { mutableStateOf<List<InnertubeApi.ExploreMoodGenre>>(emptyList()) }
    var genreShelves by remember { mutableStateOf<List<InnertubeApi.ExploreGenreShelf>>(emptyList()) }
    var loadingShelves by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        val fetched = runCatching { homeViewModel.innertubeApi.fetchMoodsAndGenres() }.getOrDefault(emptyList())
        if (fetched.isNotEmpty()) {
            remoteMoods = fetched
        }
    }

    val genreOptions = remember(remoteMoods) {
        val out = mutableListOf(InnertubeApi.ExploreMoodGenre(title = "All"))
        val seen = hashSetOf("all")
        remoteMoods.forEach { mood ->
            if (seen.add(mood.title.trim().lowercase())) out.add(mood)
        }
        TV_MOOD_GENRES.forEach { fallback ->
            if (seen.add(fallback.lowercase())) {
                out.add(InnertubeApi.ExploreMoodGenre(title = fallback))
            }
        }
        out
    }

    LaunchedEffect(selectedCategory, genreOptions, selectedLanguages, selectedGenres, selectedArtists) {
        if (selectedCategory.equals("All", ignoreCase = true)) {
            genreShelves = emptyList()
            loadingShelves = false
            return@LaunchedEffect
        }
        val match = genreOptions.firstOrNull { it.title.equals(selectedCategory, ignoreCase = true) }
        val cached = homeViewModel.innertubeApi.getCachedGenreShelves(
            genreTitle = selectedCategory,
            preferredLanguages = selectedLanguages,
            preferredGenres = selectedGenres,
            preferredArtists = selectedArtists
        )
        if (!cached.isNullOrEmpty()) {
            genreShelves = cached
            loadingShelves = false
        } else {
            loadingShelves = true
            genreShelves = runCatching {
                homeViewModel.innertubeApi.fetchGenreOrMoodShelves(
                    genreTitle = selectedCategory,
                    browseId = match?.browseId?.takeIf { it.isNotBlank() },
                    params = match?.params,
                    preferredLanguages = selectedLanguages,
                    preferredGenres = selectedGenres,
                    preferredArtists = selectedArtists
                )
            }.getOrDefault(emptyList())
            loadingShelves = false
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(22.dp),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        item {
            TvSectionHeader(
                title = "Moods & Genres Explorer",
                subtitle = "Select any vibe with D-Pad — press Play Mix to start instant radio",
                trailing = {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        TvActionChip(
                            label = "Play $selectedCategory Mix",
                            icon = Icons.Rounded.PlayArrow,
                            selected = true,
                            accentColor = TvAccentPurple,
                            onClick = {
                                homeViewModel.playCategory(selectedCategory) { onOpenNowPlaying() }
                            }
                        )
                        TvActionChip(
                            label = "Refresh Hotlist",
                            icon = Icons.Rounded.Refresh,
                            onClick = { homeViewModel.refreshTrendingMusic() }
                        )
                    }
                }
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(genreOptions, key = { "${it.title}_${it.params}" }) { genre ->
                    TvActionChip(
                        label = genre.title,
                        selected = selectedCategory.equals(genre.title, ignoreCase = true),
                        accentColor = TvAccentPink,
                        onClick = { homeViewModel.selectCategory(genre.title) }
                    )
                }
            }
        }

        if (!selectedCategory.equals("All", ignoreCase = true)) {
            if (loadingShelves && genreShelves.isEmpty()) {
                item {
                    Text(
                        "Loading $selectedCategory playlists & mixes...",
                        color = Color.White.copy(alpha = 0.65f),
                        fontSize = 14.sp
                    )
                }
            }
            items(genreShelves, key = { it.title }) { shelf ->
                Column {
                    TvSectionHeader(
                        title = shelf.title,
                        subtitle = shelf.subtitle.ifBlank { "$selectedCategory • YouTube Music" }
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        items(shelf.items.take(18), key = { "${shelf.title}_${it.title}_${it.browseId}_${it.videoId}" }) { shelfItem ->
                            TvPosterCard(
                                title = shelfItem.title,
                                subtitle = shelfItem.subtitle.ifBlank { selectedCategory },
                                artworkUrl = shelfItem.thumbnailUrl,
                                badge = if (shelfItem.videoId != null) "TRACK" else "MIX",
                                onClick = {
                                    val directSong = shelfItem.toOnlineSongOrNull()
                                    if (directSong != null) {
                                        homeViewModel.playOnlineSongs(listOf(directSong), 0)
                                        onOpenNowPlaying()
                                    } else {
                                        scope.launch {
                                            val page = runCatching {
                                                homeViewModel.innertubeApi.fetchCollectionSongs(shelfItem)
                                            }.getOrNull()
                                            if (page != null && page.songs.isNotEmpty()) {
                                                homeViewModel.playOnlineSongs(page.songs, 0)
                                                onOpenNowPlaying()
                                            }
                                        }
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }

        if (selectedCategory != "All" && recommendations.isNotEmpty()) {
            item {
                TvSectionHeader(
                    title = "$selectedCategory Picks",
                    subtitle = "${recommendations.size} curated tracks"
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    itemsIndexed(recommendations.take(24)) { idx, song ->
                        TvPosterCard(
                            title = song.title,
                            subtitle = song.artist,
                            artworkUrl = song.thumbnailUrl,
                            badge = selectedCategory,
                            isActive = currentSong?.id == song.videoId,
                            onClick = {
                                homeViewModel.playRecommendedSongs(recommendations, idx)
                                onOpenNowPlaying()
                            }
                        )
                    }
                }
            }
        }

        item {
            TvSectionHeader(
                title = "World Trending Top 50",
                subtitle = "Live global & regional chart toppers"
            )
        }

        if (hotlistSongs.isEmpty()) {
            item {
                Text(
                    "Loading World Trending Hotlist...",
                    color = Color.White.copy(alpha = 0.6f),
                    fontSize = 15.sp
                )
            }
        } else {
            itemsIndexed(hotlistSongs.take(50)) { idx, song ->
                TvCompactTrackRow(
                    title = song.title,
                    subtitle = song.artist,
                    artworkUrl = song.thumbnailUrl,
                    indexBadge = "#${idx + 1}",
                    isPlaying = currentSong?.id == song.videoId,
                    onClick = {
                        homeViewModel.playRecommendedSongs(hotlistSongs, idx)
                        onOpenNowPlaying()
                    }
                )
            }
        }
    }
}

@Composable
fun TvLibraryTab(
    mainViewModel: MainViewModel,
    libraryViewModel: LibraryViewModel,
    playlistDetailViewModel: PlaylistDetailViewModel,
    settingsViewModel: SettingsViewModel,
    onOpenNowPlaying: () -> Unit
) {
    val playlists by libraryViewModel.playlists.collectAsStateWithLifecycle()
    val playlistStats by libraryViewModel.playlistStats.collectAsStateWithLifecycle()
    val favorites by libraryViewModel.favoriteSongs.collectAsStateWithLifecycle()
    val downloads by libraryViewModel.downloadedSongs.collectAsStateWithLifecycle()
    val localSongs by libraryViewModel.localSongs.collectAsStateWithLifecycle()
    val recentHistory by libraryViewModel.recentHistory.collectAsStateWithLifecycle()
    val isScanningLocal by libraryViewModel.isScanningLocal.collectAsStateWithLifecycle()
    val importStatus by libraryViewModel.importStatusMessage.collectAsStateWithLifecycle()
    val currentSong by mainViewModel.currentSong.collectAsStateWithLifecycle()

    val isSpotifyLoggedIn by settingsViewModel.isSpotifyLoggedIn.collectAsStateWithLifecycle()
    val spotifyUsername by settingsViewModel.spotifyUsername.collectAsStateWithLifecycle()
    val isSpotifySyncing by settingsViewModel.isSpotifySyncing.collectAsStateWithLifecycle()
    val isYouTubeLoggedIn by settingsViewModel.isYouTubeLoggedIn.collectAsStateWithLifecycle()
    val youtubeUsername by settingsViewModel.youtubeUsername.collectAsStateWithLifecycle()
    val isYouTubeSyncing by settingsViewModel.isYouTubeSyncing.collectAsStateWithLifecycle()
    val syncMessage by settingsViewModel.spotifySyncMessage.collectAsStateWithLifecycle()

    var selectedSubTab by remember { mutableStateOf(0) } // 0=Playlists, 1=Favorites, 2=Offline, 3=Local, 4=History, 5=Sync & Stats
    var selectedPlaylistSource by remember { mutableStateOf("ALL") }
    var openedPlaylistId by remember { mutableStateOf<Long?>(null) }
    var showCreateOrImportDialog by remember { mutableStateOf(false) }
    var playlistDialogInput by remember { mutableStateOf("") }
    var showYouTubeLoginDialog by remember { mutableStateOf(false) }
    var youtubeDialogInitialTab by remember { mutableIntStateOf(0) }
    var showSpotifyLoginDialog by remember { mutableStateOf(false) }

    LaunchedEffect(syncMessage) {
        if (!syncMessage.isNullOrBlank()) {
            delay(6000L)
            settingsViewModel.clearSpotifySyncMessage()
        }
    }

    if (showYouTubeLoginDialog) {
        YouTubeLoginDialog(
            youtubeManager = settingsViewModel.youtubeManager,
            initialTab = youtubeDialogInitialTab,
            onDismiss = { showYouTubeLoginDialog = false },
            onLoginSuccess = { info ->
                settingsViewModel.showStatusMessage(
                    if (youtubeDialogInitialTab == 1) "Imported YouTube playlist: $info"
                    else "YouTube Music connected ($info)! Syncing playlists..."
                )
                showYouTubeLoginDialog = false
            }
        )
    }

    if (showSpotifyLoginDialog) {
        SpotifyLoginDialog(
            spotifyManager = settingsViewModel.spotifyManager,
            onDismiss = { showSpotifyLoginDialog = false },
            onLoginSuccess = { info ->
                settingsViewModel.showStatusMessage("Spotify connected ($info)! Syncing library...")
                settingsViewModel.syncSpotify()
                showSpotifyLoginDialog = false
            }
        )
    }

    if (showCreateOrImportDialog) {
        val trimmedInput = playlistDialogInput.trim()
        val isSpotifyInput = trimmedInput.contains("spotify.com") ||
            trimmedInput.contains("spotify:playlist") ||
            (trimmedInput.length == 22 && !trimmedInput.contains(" "))
        val isYouTubeInput = trimmedInput.contains("youtube.com") ||
            trimmedInput.contains("youtu.be") ||
            trimmedInput.contains("list=") ||
            trimmedInput.startsWith("PL") ||
            trimmedInput.startsWith("VLPL") ||
            trimmedInput.startsWith("OLAK5uy_")

        AlertDialog(
            onDismissRequest = {
                showCreateOrImportDialog = false
                playlistDialogInput = ""
            },
            containerColor = TvCardBg,
            titleContentColor = Color.White,
            textContentColor = Color.White,
            title = {
                Text(
                    when {
                        isYouTubeInput -> "Import YouTube Playlist"
                        isSpotifyInput -> "Import Spotify Playlist"
                        else -> "New / Import Playlist"
                    },
                    fontWeight = FontWeight.ExtraBold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = playlistDialogInput,
                        onValueChange = { playlistDialogInput = it },
                        label = { Text("Playlist name, YouTube link, or Spotify link") },
                        placeholder = { Text("e.g. Living Room Mix or https://music.youtube.com/playlist?list=...") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = TvAccentPurple,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.25f),
                            focusedLabelColor = Color.White,
                            unfocusedLabelColor = Color.White.copy(alpha = 0.65f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        "Paste any YouTube Music / Spotify playlist link to import, or enter a name to create a Normal playlist.",
                        color = Color.White.copy(alpha = 0.68f),
                        fontSize = 12.sp
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (trimmedInput.isNotBlank()) {
                            when {
                                isYouTubeInput -> libraryViewModel.importYouTubePlaylist(trimmedInput)
                                isSpotifyInput -> libraryViewModel.importSpotifyPlaylist(trimmedInput)
                                else -> libraryViewModel.createPlaylist(trimmedInput)
                            }
                            playlistDialogInput = ""
                            showCreateOrImportDialog = false
                        }
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = TvAccentGreen)
                ) {
                    Text(if (isYouTubeInput || isSpotifyInput) "Import" else "Create", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showCreateOrImportDialog = false
                        playlistDialogInput = ""
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = Color.White.copy(alpha = 0.7f))
                ) { Text("Cancel") }
            }
        )
    }

    val activePlaylist by playlistDetailViewModel.playlist.collectAsStateWithLifecycle()
    val activePlaylistSongs by playlistDetailViewModel.songs.collectAsStateWithLifecycle()

    BackHandler(enabled = openedPlaylistId != null) {
        openedPlaylistId = null
    }

    // ── PLAYLIST DETAIL VIEW (D-Pad friendly) ──
    if (openedPlaylistId != null) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    TvActionChip(
                        label = "Back to Library",
                        icon = Icons.Rounded.ArrowBack,
                        onClick = { openedPlaylistId = null }
                    )
                    Column {
                        Text(
                            text = activePlaylist?.name ?: "Playlist",
                            color = Color.White,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "${activePlaylistSongs.size} tracks",
                            color = Color.White.copy(alpha = 0.65f),
                            fontSize = 13.sp
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    TvActionChip(
                        label = "Play All",
                        icon = Icons.Rounded.PlayArrow,
                        selected = true,
                        accentColor = TvAccentPurple,
                        onClick = {
                            if (activePlaylistSongs.isNotEmpty()) {
                                mainViewModel.playPlaylist(activePlaylistSongs, 0)
                                onOpenNowPlaying()
                            }
                        }
                    )
                    TvActionChip(
                        label = "Shuffle",
                        icon = Icons.Rounded.Shuffle,
                        accentColor = TvAccentPink,
                        onClick = {
                            if (activePlaylistSongs.isNotEmpty()) {
                                mainViewModel.playPlaylist(activePlaylistSongs.shuffled(), 0)
                                onOpenNowPlaying()
                            }
                        }
                    )
                    TvActionChip(
                        label = "Save Offline",
                        icon = Icons.Rounded.Download,
                        accentColor = TvAccentGreen,
                        onClick = { playlistDetailViewModel.toggleDownloadRemainingSongs() }
                    )
                }
            }

            if (activePlaylistSongs.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No songs in this playlist yet.", color = Color.White.copy(alpha = 0.6f))
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 32.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    itemsIndexed(activePlaylistSongs) { idx, song ->
                        TvCompactTrackRow(
                            title = song.title,
                            subtitle = song.artist,
                            artworkUrl = song.thumbnailUrl,
                            indexBadge = "${idx + 1}",
                            isPlaying = currentSong?.id == song.id,
                            onClick = {
                                mainViewModel.playPlaylist(activePlaylistSongs, idx)
                                onOpenNowPlaying()
                            },
                            trailingAction = {
                                TvActionChip(
                                    label = "MP3",
                                    icon = Icons.Rounded.SaveAlt,
                                    onClick = { playlistDetailViewModel.exportSongAsFile(song, "mp3") }
                                )
                            }
                        )
                    }
                }
            }
        }
        return
    }

    // ── MAIN LIBRARY VIEW ──
    Column(modifier = Modifier.fillMaxSize()) {
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(bottom = 18.dp)
        ) {
            val tabs = listOf(
                "Playlists (${playlists.size})" to Icons.Rounded.QueueMusic,
                "Favorites (${favorites.size})" to Icons.Rounded.Favorite,
                "Offline (${downloads.size})" to Icons.Rounded.DownloadDone,
                "Local Storage (${localSongs.size})" to Icons.Rounded.Folder,
                "Recent (${recentHistory.size})" to Icons.Rounded.History,
                "Sync & Stats" to Icons.Rounded.CloudSync
            )
            itemsIndexed(tabs) { idx, (label, icon) ->
                TvActionChip(
                    label = label,
                    icon = icon,
                    selected = selectedSubTab == idx,
                    accentColor = TvAccentPurple,
                    onClick = { selectedSubTab = idx }
                )
            }
        }

        if (!importStatus.isNullOrBlank()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(TvAccentGreen.copy(alpha = 0.2f))
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Text(importStatus.orEmpty(), color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
        }

        when (selectedSubTab) {
            0 -> {
                val normalPlaylists = remember(playlists) { playlists.filter { it.source == PlaylistEntity.SOURCE_MANUAL } }
                val youtubePlaylists = remember(playlists) { playlists.filter { it.source == PlaylistEntity.SOURCE_YOUTUBE } }
                val spotifyPlaylists = remember(playlists) { playlists.filter { it.source == PlaylistEntity.SOURCE_SPOTIFY } }

                val filterTabs = listOf(
                    Triple("ALL", "All (${playlists.size})", TvAccentPurple),
                    Triple(PlaylistEntity.SOURCE_MANUAL, "Normal (${normalPlaylists.size})", TvAccentBlue),
                    Triple(PlaylistEntity.SOURCE_YOUTUBE, "YouTube (${youtubePlaylists.size})", Color(0xFFFF0033)),
                    Triple(PlaylistEntity.SOURCE_SPOTIFY, "Spotify (${spotifyPlaylists.size})", Color(0xFF1DB954))
                )
                val groupedSections = remember(selectedPlaylistSource, normalPlaylists, youtubePlaylists, spotifyPlaylists) {
                    when (selectedPlaylistSource) {
                        PlaylistEntity.SOURCE_MANUAL -> listOf(Triple("NORMAL PLAYLISTS", PlaylistEntity.SOURCE_MANUAL, normalPlaylists))
                        PlaylistEntity.SOURCE_YOUTUBE -> listOf(Triple("YOUTUBE PLAYLISTS", PlaylistEntity.SOURCE_YOUTUBE, youtubePlaylists))
                        PlaylistEntity.SOURCE_SPOTIFY -> listOf(Triple("SPOTIFY PLAYLISTS", PlaylistEntity.SOURCE_SPOTIFY, spotifyPlaylists))
                        else -> buildList {
                            if (normalPlaylists.isNotEmpty()) add(Triple("NORMAL PLAYLISTS", PlaylistEntity.SOURCE_MANUAL, normalPlaylists))
                            if (youtubePlaylists.isNotEmpty()) add(Triple("YOUTUBE PLAYLISTS", PlaylistEntity.SOURCE_YOUTUBE, youtubePlaylists))
                            if (spotifyPlaylists.isNotEmpty()) add(Triple("SPOTIFY PLAYLISTS", PlaylistEntity.SOURCE_SPOTIFY, spotifyPlaylists))
                        }
                    }
                }

                Column(modifier = Modifier.fillMaxSize()) {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(bottom = 14.dp)
                    ) {
                        item {
                            TvActionChip(
                                label = "New / Import Playlist",
                                icon = Icons.Rounded.Add,
                                selected = true,
                                accentColor = TvAccentPurple,
                                onClick = { showCreateOrImportDialog = true }
                            )
                        }
                        items(filterTabs, key = { it.first }) { (key, label, accent) ->
                            val icon = when (key) {
                                PlaylistEntity.SOURCE_YOUTUBE -> Icons.Rounded.PlayCircle
                                PlaylistEntity.SOURCE_SPOTIFY -> Icons.Rounded.GraphicEq
                                PlaylistEntity.SOURCE_MANUAL -> Icons.Rounded.QueueMusic
                                else -> Icons.Rounded.LibraryMusic
                            }
                            TvActionChip(
                                label = label,
                                icon = icon,
                                selected = selectedPlaylistSource == key,
                                accentColor = accent,
                                onClick = { selectedPlaylistSource = key }
                            )
                        }
                    }

                    val shownCount = groupedSections.sumOf { it.third.size }
                    if (shownCount == 0) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(
                                when (selectedPlaylistSource) {
                                    PlaylistEntity.SOURCE_YOUTUBE -> "No YouTube playlists yet — sign in under Sync & Stats or press New / Import Playlist."
                                    PlaylistEntity.SOURCE_SPOTIFY -> "No Spotify playlists yet — sign in under Sync & Stats or press New / Import Playlist."
                                    PlaylistEntity.SOURCE_MANUAL -> "No normal playlists yet — press New / Import Playlist to create one."
                                    else -> "No playlists yet — create one or import from Spotify/YouTube."
                                },
                                color = Color.White.copy(alpha = 0.65f)
                            )
                        }
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(bottom = 32.dp)
                        ) {
                            groupedSections.forEach { (sectionHeader, sectionSource, sectionItems) ->
                                if (sectionItems.isEmpty()) return@forEach
                                item(key = "tv_pl_hdr_$sectionSource") {
                                    Text(
                                        text = "$sectionHeader (${sectionItems.size})",
                                        color = Color.White.copy(alpha = 0.65f),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        modifier = Modifier.padding(top = 6.dp, bottom = 2.dp)
                                    )
                                }
                                items(sectionItems, key = { "tv_pl_${it.id}" }) { pl ->
                                    val stats = playlistStats[pl.id]
                                    val (srcIcon, srcTint, srcTag) = when (pl.source) {
                                        PlaylistEntity.SOURCE_YOUTUBE -> Triple(Icons.Rounded.PlayCircle, Color(0xFFFF0033), "YouTube")
                                        PlaylistEntity.SOURCE_SPOTIFY -> Triple(Icons.Rounded.GraphicEq, Color(0xFF1DB954), "Spotify")
                                        else -> Triple(Icons.Rounded.QueueMusic, TvAccentPurple, "Normal")
                                    }
                                    val sub = if (stats != null) {
                                        "$srcTag • ${stats.totalCount} tracks • ${stats.downloadedCount} offline"
                                    } else {
                                        "$srcTag • Open playlist"
                                    }
                                    TvFocusableSurface(
                                        onClick = {
                                            playlistDetailViewModel.setPlaylistId(pl.id)
                                            openedPlaylistId = pl.id
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                        focusedScale = 1.02f
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(16.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(48.dp)
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .background(srcTint.copy(alpha = 0.22f)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(srcIcon, contentDescription = null, tint = srcTint)
                                            }
                                            Spacer(Modifier.width(14.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    pl.name,
                                                    color = Color.White,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 16.sp,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(sub, color = Color.White.copy(alpha = 0.65f), fontSize = 13.sp)
                                            }
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(50))
                                                    .background(srcTint.copy(alpha = 0.20f))
                                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                                            ) {
                                                Text(
                                                    text = srcTag,
                                                    color = Color.White,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                            Spacer(Modifier.width(8.dp))
                                            Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = Color.White.copy(alpha = 0.7f))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            1 -> PlayableSongTvList(
                songs = favorites,
                emptyMessage = "No favorite songs yet — press ♥ in Now Playing.",
                currentSongId = currentSong?.id,
                onPlay = { list, idx ->
                    mainViewModel.playPlaylist(list, idx)
                    onOpenNowPlaying()
                },
                onExportMp3 = { libraryViewModel.exportSongAsFile(it, "mp3") }
            )
            2 -> PlayableSongTvList(
                songs = downloads,
                emptyMessage = "No offline downloads yet — save any song from Search or Now Playing.",
                currentSongId = currentSong?.id,
                onPlay = { list, idx ->
                    mainViewModel.playPlaylist(list, idx)
                    onOpenNowPlaying()
                },
                onExportMp3 = { libraryViewModel.exportSongAsFile(it, "mp3") }
            )
            3 -> {
                Column(modifier = Modifier.fillMaxSize()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Local Storage & USB Drive Audio",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp
                        )
                        TvActionChip(
                            label = if (isScanningLocal) "Scanning..." else "Rescan Local Storage",
                            icon = Icons.Rounded.Refresh,
                            accentColor = TvAccentBlue,
                            onClick = { libraryViewModel.rescanLocalSongs() }
                        )
                    }
                    PlayableSongTvList(
                        songs = localSongs,
                        emptyMessage = "No local audio files found. Plug in a USB drive or add music to TV storage and press Rescan.",
                        currentSongId = currentSong?.id,
                        onPlay = { list, idx ->
                            mainViewModel.playPlaylist(list, idx)
                            onOpenNowPlaying()
                        },
                        onExportMp3 = null
                    )
                }
            }
            4 -> {
                if (recentHistory.isEmpty()) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("No recently played history yet.", color = Color.White.copy(alpha = 0.6f))
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(bottom = 32.dp)
                    ) {
                        itemsIndexed(recentHistory.take(40)) { idx, item ->
                            TvCompactTrackRow(
                                title = item.title,
                                subtitle = item.artist,
                                artworkUrl = item.thumbnailUrl,
                                indexBadge = "${idx + 1}",
                                isPlaying = currentSong?.id == item.id,
                                onClick = {
                                    mainViewModel.playSong(
                                        PlayableSong.Online(
                                            id = item.id,
                                            title = item.title,
                                            artist = item.artist,
                                            durationMs = item.durationMs,
                                            thumbnailUrl = item.thumbnailUrl
                                        )
                                    )
                                    onOpenNowPlaying()
                                }
                            )
                        }
                    }
                }
            }
            5 -> {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    contentPadding = PaddingValues(bottom = 32.dp)
                ) {
                    item {
                        TvSectionHeader(
                            title = "Cloud Sync & Listening Stats",
                            subtitle = "Sync playlists from YouTube Music & Spotify directly to your TV"
                        )
                    }
                    if (!syncMessage.isNullOrBlank()) {
                        item {
                            val sanitizedSync = formatTvStatusMessage(syncMessage.orEmpty(), "Sync failed. Please try again.")
                            val isSyncErr = sanitizedSync.contains("failed", ignoreCase = true) ||
                                sanitizedSync.contains("error", ignoreCase = true)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isSyncErr) TvAccentAmber.copy(alpha = 0.22f) else TvAccentGreen.copy(alpha = 0.22f))
                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = sanitizedSync,
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(Modifier.width(10.dp))
                                TvActionChip(
                                    label = "Dismiss",
                                    onClick = { settingsViewModel.clearSpotifySyncMessage() }
                                )
                            }
                        }
                    }
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            TvStatBox("Playlists", "${playlists.size}", TvAccentPurple, Modifier.weight(1f))
                            TvStatBox("Favorites", "${favorites.size}", TvAccentPink, Modifier.weight(1f))
                            TvStatBox("Offline Tracks", "${downloads.size}", TvAccentGreen, Modifier.weight(1f))
                            TvStatBox("Local Files", "${localSongs.size}", TvAccentBlue, Modifier.weight(1f))
                        }
                    }
                    item {
                        TvFocusableSurface(
                            onClick = {
                                if (isYouTubeLoggedIn) {
                                    settingsViewModel.syncYouTube()
                                } else {
                                    youtubeDialogInitialTab = 0
                                    showYouTubeLoginDialog = true
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            focusedScale = 1.02f
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.PlayCircle, contentDescription = null, tint = Color(0xFFFF4444), modifier = Modifier.size(30.dp))
                                Spacer(Modifier.width(14.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("YouTube Music Sync", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    Text(
                                        text = if (isYouTubeLoggedIn) {
                                            "Connected as ${youtubeUsername ?: "YouTube User"} • Click to Sync Playlists"
                                        } else {
                                            "Not signed in on TV — press to Sign In or Paste Cookie / URL"
                                        },
                                        color = Color.White.copy(alpha = 0.68f),
                                        fontSize = 13.sp
                                    )
                                }
                                Text(
                                    text = when {
                                        isYouTubeSyncing -> "Syncing..."
                                        isYouTubeLoggedIn -> "Sync Now"
                                        else -> "Sign In"
                                    },
                                    color = TvAccentGreen,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    item {
                        TvFocusableSurface(
                            onClick = {
                                if (isSpotifyLoggedIn) {
                                    settingsViewModel.syncSpotify()
                                } else {
                                    showSpotifyLoginDialog = true
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            focusedScale = 1.02f
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.LibraryMusic, contentDescription = null, tint = Color(0xFF1DB954), modifier = Modifier.size(30.dp))
                                Spacer(Modifier.width(14.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Spotify Sync", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    Text(
                                        text = if (isSpotifyLoggedIn) {
                                            "Connected as ${spotifyUsername ?: "Spotify User"} • Click to Sync Library"
                                        } else {
                                            "Not signed in on TV — press to Sign In or Paste Cookie"
                                        },
                                        color = Color.White.copy(alpha = 0.68f),
                                        fontSize = 13.sp
                                    )
                                }
                                Text(
                                    text = when {
                                        isSpotifySyncing -> "Syncing..."
                                        isSpotifyLoggedIn -> "Sync Now"
                                        else -> "Sign In"
                                    },
                                    color = TvAccentGreen,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            item {
                                TvActionChip(
                                    label = "Import Playlist URL",
                                    icon = Icons.Rounded.PlaylistAdd,
                                    accentColor = TvAccentPurple,
                                    onClick = { showCreateOrImportDialog = true }
                                )
                            }
                            if (!isYouTubeLoggedIn) {
                                item {
                                    TvActionChip(
                                        label = "Sign In to YouTube Music",
                                        icon = Icons.Rounded.PlayCircle,
                                        accentColor = Color(0xFFFF0033),
                                        onClick = {
                                            youtubeDialogInitialTab = 0
                                            showYouTubeLoginDialog = true
                                        }
                                    )
                                }
                            } else {
                                item {
                                    TvActionChip(
                                        label = "Import YTM Link",
                                        icon = Icons.Rounded.Link,
                                        accentColor = Color(0xFFFF0033),
                                        onClick = {
                                            youtubeDialogInitialTab = 1
                                            showYouTubeLoginDialog = true
                                        }
                                    )
                                }
                            }
                            if (!isSpotifyLoggedIn) {
                                item {
                                    TvActionChip(
                                        label = "Sign In to Spotify",
                                        icon = Icons.Rounded.GraphicEq,
                                        accentColor = Color(0xFF1DB954),
                                        onClick = { showSpotifyLoginDialog = true }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TvStatBox(label: String, value: String, accent: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(accent.copy(alpha = 0.18f))
            .padding(16.dp)
    ) {
        Text(value, color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
        Spacer(Modifier.height(4.dp))
        Text(label, color = Color.White.copy(alpha = 0.72f), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun PlayableSongTvList(
    songs: List<PlayableSong>,
    emptyMessage: String,
    currentSongId: String?,
    onPlay: (List<PlayableSong>, Int) -> Unit,
    onExportMp3: ((PlayableSong) -> Unit)?
) {
    if (songs.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(emptyMessage, color = Color.White.copy(alpha = 0.6f), fontSize = 15.sp)
        }
        return
    }
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(bottom = 32.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        itemsIndexed(songs) { idx, song ->
            TvCompactTrackRow(
                title = song.title,
                subtitle = song.artist,
                artworkUrl = song.thumbnailUrl,
                indexBadge = "${idx + 1}",
                isPlaying = currentSongId == song.id,
                onClick = { onPlay(songs, idx) },
                trailingAction = onExportMp3?.let { exporter ->
                    {
                        TvActionChip(
                            label = "MP3",
                            icon = Icons.Rounded.SaveAlt,
                            onClick = { exporter(song) }
                        )
                    }
                }
            )
        }
    }
}
