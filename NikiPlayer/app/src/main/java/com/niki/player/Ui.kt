package com.niki.player

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.*
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.ui.PlayerView
import coil.compose.AsyncImage
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun FocusBox(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    content: @Composable BoxScope.() -> Unit
) {
    var focused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(12.dp)
    Box(
        modifier
            .onFocusChanged { focused = it.isFocused }
            .clip(shape)
            .background(
                when {
                    focused -> Color(0x40FFFFFF)
                    selected -> Color(0x30D0A650)
                    else -> Color(0x14FFFFFF)
                }
            )
            .border(
                if (focused) 3.dp else 1.dp,
                if (focused) Gold else Color(0x22FFFFFF),
                shape
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        content = content
    )
}

@Composable
fun NikiApp(store: Store) {
    val scope = rememberCoroutineScope()
    var playlists by remember { mutableStateOf(store.playlists()) }
    var channels by remember { mutableStateOf<List<Channel>>(emptyList()) }
    var currentName by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var inChannels by remember { mutableStateOf(false) }
    var playing by remember { mutableStateOf<Channel?>(null) }
    var queue by remember { mutableStateOf<List<Channel>>(emptyList()) }
    var favs by remember { mutableStateOf(store.favorites()) }
    var showAdd by remember { mutableStateOf(false) }

    BackHandler(enabled = playing != null || inChannels) {
        if (playing != null) playing = null else inChannels = false
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(BgTop, BgBottom)))
    ) {
        val p = playing
        when {
            p != null -> PlayerScreen(p, queue) { playing = null }
            inChannels -> ChannelsScreen(
                title = currentName,
                channels = channels,
                favs = favs,
                onFav = { favs = store.toggleFav(it.url) },
                onPlay = { ch, list -> queue = list; playing = ch },
                onBack = { inChannels = false }
            )
            else -> HomeScreen(
                playlists = playlists,
                error = error,
                onOpen = { pl ->
                    scope.launch {
                        loading = true
                        error = null
                        try {
                            channels = Net.load(pl.url)
                            currentName = pl.name
                            inChannels = true
                        } catch (e: Exception) {
                            error = "S'u ngarkua playlista: ${e.message}"
                        }
                        loading = false
                    }
                },
                onDelete = { pl ->
                    val l = playlists - pl
                    store.savePlaylists(l)
                    playlists = l
                },
                onAdd = { showAdd = true }
            )
        }
        if (loading) {
            Box(
                Modifier.fillMaxSize().background(Color(0xAA000000)),
                contentAlignment = Alignment.Center
            ) { CircularProgressIndicator(color = Gold) }
        }
        if (showAdd) {
            AddDialog(
                onDismiss = { showAdd = false },
                onSave = {
                    val l = playlists + it
                    store.savePlaylists(l)
                    playlists = l
                    showAdd = false
                }
            )
        }
    }
}

@Composable
fun HomeScreen(
    playlists: List<PlaylistRef>,
    error: String?,
    onOpen: (PlaylistRef) -> Unit,
    onDelete: (PlaylistRef) -> Unit,
    onAdd: () -> Unit
) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        TvLogo(Modifier.size(width = 110.dp, height = 92.dp))
        Spacer(Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            AlbanianFlag(Modifier.width(64.dp))
            Spacer(Modifier.width(16.dp))
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("NIKI", fontSize = 40.sp, fontWeight = FontWeight.Black, color = Color.White, letterSpacing = 6.sp)
                Text("PLAYER", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Gold, letterSpacing = 10.sp)
            }
            Spacer(Modifier.width(16.dp))
            KosovoFlag(Modifier.width(64.dp))
        }
        Text("Shqipëri  ❤  Kosovë", color = Color(0xB3FFFFFF), modifier = Modifier.padding(top = 8.dp))
        Spacer(Modifier.height(20.dp))

        error?.let {
            Text(it, color = AlbRed, textAlign = TextAlign.Center, modifier = Modifier.padding(bottom = 10.dp))
        }

        Column(Modifier.widthIn(max = 640.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            playlists.forEach { p ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    FocusBox(onClick = { onOpen(p) }, modifier = Modifier.weight(1f)) {
                        Column {
                            Text(p.name, fontWeight = FontWeight.Bold, color = Color.White)
                            Text(p.url, fontSize = 11.sp, color = Color(0x99FFFFFF), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    FocusBox(onClick = { onDelete(p) }) { Text("✕", color = AlbRed) }
                }
            }
        }
        if (playlists.isEmpty()) {
            Text(
                "Shto playlistën tënde M3U ose hyrjen Xtream për të filluar.",
                color = Color(0xCCFFFFFF), textAlign = TextAlign.Center
            )
        }
        Spacer(Modifier.height(14.dp))
        FocusBox(onClick = onAdd) {
            Text("＋  Shto playlistë", fontWeight = FontWeight.Bold, color = Gold)
        }
        Spacer(Modifier.height(24.dp))
        Text(
            "Niki Player nuk ofron kanale. Përdor vetëm listat që ke të drejtë t'i përdorësh.",
            fontSize = 11.sp, color = Color(0x80FFFFFF), textAlign = TextAlign.Center
        )
    }
}

@Composable
fun ChannelsScreen(
    title: String,
    channels: List<Channel>,
    favs: Set<String>,
    onFav: (Channel) -> Unit,
    onPlay: (Channel, List<Channel>) -> Unit,
    onBack: () -> Unit
) {
    var group by remember { mutableStateOf("Të gjitha") }
    var query by remember { mutableStateOf("") }
    val groups = remember(channels) {
        listOf("Të preferuarat", "Të gjitha") + channels.map { it.group }.distinct().sorted()
    }
    val shown = remember(channels, group, query, favs) {
        channels.filter { ch ->
            val inGroup = when (group) {
                "Të gjitha" -> true
                "Të preferuarat" -> ch.url in favs
                else -> ch.group == group
            }
            inGroup && (query.isBlank() || ch.name.contains(query, ignoreCase = true))
        }
    }
    val narrow = LocalConfiguration.current.screenWidthDp < 600

    Row(Modifier.fillMaxSize().padding(16.dp)) {
        Column(Modifier.width(if (narrow) 130.dp else 240.dp)) {
            FocusBox(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text("‹ Kthehu", color = Gold) }
            Spacer(Modifier.height(8.dp))
            LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                items(groups) { g ->
                    FocusBox(onClick = { group = g }, modifier = Modifier.fillMaxWidth(), selected = g == group) {
                        Text(g, maxLines = 1, overflow = TextOverflow.Ellipsis, color = Color.White, fontSize = 14.sp)
                    }
                }
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(title, fontWeight = FontWeight.Bold, color = Gold, fontSize = 18.sp, modifier = Modifier.weight(1f), maxLines = 1)
                Text("${shown.size} kanale", color = Color(0x99FFFFFF), fontSize = 12.sp)
            }
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                singleLine = true,
                placeholder = { Text("Kërko kanal…") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                items(shown) { ch ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        FocusBox(onClick = { onPlay(ch, shown) }, modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (ch.logo != null) {
                                    AsyncImage(
                                        model = ch.logo,
                                        contentDescription = null,
                                        modifier = Modifier.size(36.dp).clip(RoundedCornerShape(6.dp))
                                    )
                                } else {
                                    Box(
                                        Modifier.size(36.dp).clip(CircleShape).background(KosBlue),
                                        contentAlignment = Alignment.Center
                                    ) { Text(ch.name.take(1).uppercase(), color = Color.White, fontWeight = FontWeight.Bold) }
                                }
                                Spacer(Modifier.width(12.dp))
                                Text(ch.name, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                        Spacer(Modifier.width(6.dp))
                        FocusBox(onClick = { onFav(ch) }) {
                            Text(if (ch.url in favs) "★" else "☆", color = Gold, fontSize = 18.sp)
                        }
                    }
                }
            }
        }
    }
}

@androidx.annotation.OptIn(UnstableApi::class)
@Composable
fun PlayerScreen(start: Channel, queue: List<Channel>, onExit: () -> Unit) {
    val ctx = LocalContext.current
    var cur by remember { mutableStateOf(start) }
    var err by remember { mutableStateOf<String?>(null) }
    var overlay by remember { mutableStateOf(true) }
    var tick by remember { mutableStateOf(0) }

    val exo = remember {
        val ds = DefaultHttpDataSource.Factory()
            .setAllowCrossProtocolRedirects(true)
            .setUserAgent("NikiPlayer/1.0")
        ExoPlayer.Builder(ctx).setMediaSourceFactory(DefaultMediaSourceFactory(ds)).build()
    }

    DisposableEffect(exo) {
        val l = object : Player.Listener {
            override fun onPlayerError(error: PlaybackException) {
                err = "Kanali nuk luan. Provo një tjetër."
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == Player.STATE_READY) err = null
            }
        }
        exo.addListener(l)
        onDispose {
            exo.removeListener(l)
            exo.release()
        }
    }

    LaunchedEffect(cur.url) {
        err = null
        exo.setMediaItem(MediaItem.fromUri(cur.url))
        exo.prepare()
        exo.playWhenReady = true
    }
    LaunchedEffect(cur.url, tick) {
        overlay = true
        delay(4000)
        overlay = false
    }

    fun go(d: Int) {
        val i = queue.indexOfFirst { it.url == cur.url }
        if (i >= 0 && queue.isNotEmpty()) cur = queue[(i + d + queue.size) % queue.size]
    }

    fun toggle() {
        exo.playWhenReady = !exo.playWhenReady
        tick++
    }

    val fr = remember { FocusRequester() }
    LaunchedEffect(Unit) { fr.requestFocus() }

    Box(
        Modifier
            .fillMaxSize()
            .background(Color.Black)
            .focusRequester(fr)
            .onPreviewKeyEvent { e ->
                if (e.type != KeyEventType.KeyDown) false
                else when (e.key) {
                    Key.DirectionUp, Key.ChannelUp, Key.MediaPrevious -> { go(-1); true }
                    Key.DirectionDown, Key.ChannelDown, Key.MediaNext -> { go(1); true }
                    Key.DirectionCenter, Key.Enter, Key.NumPadEnter, Key.MediaPlayPause -> { toggle(); true }
                    else -> false
                }
            }
            .clickable { tick++ }
    ) {
        AndroidView(
            factory = { c ->
                PlayerView(c).apply {
                    player = exo
                    useController = false
                    keepScreenOn = true
                    isFocusable = false
                    isFocusableInTouchMode = false
                }
            },
            modifier = Modifier.fillMaxSize()
        )

        err?.let {
            Text(
                it, color = Color.White,
                modifier = Modifier.align(Alignment.Center).background(Color(0xAA000000)).padding(16.dp)
            )
        }

        if (overlay) {
            Row(
                Modifier.align(Alignment.TopStart).fillMaxWidth().background(Color(0x99000000)).padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AlbanianFlag(Modifier.width(28.dp))
                Spacer(Modifier.width(10.dp))
                Text(cur.name, color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                Spacer(Modifier.width(10.dp))
                KosovoFlag(Modifier.width(28.dp))
            }
            Row(
                Modifier.align(Alignment.BottomCenter).padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FocusBox(onClick = { go(-1) }) { Text("‹ Para", color = Color.White) }
                FocusBox(onClick = { toggle() }) { Text("⏯", color = Gold) }
                FocusBox(onClick = { go(1) }) { Text("Tjetri ›", color = Color.White) }
                FocusBox(onClick = onExit) { Text("✕", color = AlbRed) }
            }
        }
    }
}

@Composable
fun AddDialog(onDismiss: () -> Unit, onSave: (PlaylistRef) -> Unit) {
    var mode by remember { mutableStateOf(0) }
    var name by remember { mutableStateOf("") }
    var url by remember { mutableStateOf("") }
    var server by remember { mutableStateOf("") }
    var user by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }
    var err by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Shto playlistë") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FocusBox(onClick = { mode = 0 }, selected = mode == 0) { Text("M3U URL") }
                    FocusBox(onClick = { mode = 1 }, selected = mode == 1) { Text("Xtream") }
                }
                OutlinedTextField(name, { name = it }, label = { Text("Emri") }, singleLine = true)
                if (mode == 0) {
                    OutlinedTextField(url, { url = it }, label = { Text("Linku M3U (http…)") }, singleLine = true)
                } else {
                    OutlinedTextField(server, { server = it }, label = { Text("Serveri (p.sh. http://host:8080)") }, singleLine = true)
                    OutlinedTextField(user, { user = it }, label = { Text("Përdoruesi") }, singleLine = true)
                    OutlinedTextField(
                        pass, { pass = it }, label = { Text("Fjalëkalimi") }, singleLine = true,
                        visualTransformation = PasswordVisualTransformation()
                    )
                }
                err?.let { Text(it, color = AlbRed) }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val finalUrl: String?
                if (mode == 0) {
                    finalUrl = if (url.trim().startsWith("http")) url.trim() else null
                } else {
                    finalUrl = if (server.isNotBlank() && user.isNotBlank() && pass.isNotBlank())
                        xtreamUrl(server, user, pass) else null
                }
                if (finalUrl == null) {
                    err = "Plotëso fushat saktë."
                } else {
                    onSave(PlaylistRef(name.trim().ifBlank { "Playlista" }, finalUrl))
                }
            }) { Text("Ruaj") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Anulo") } }
    )
}
