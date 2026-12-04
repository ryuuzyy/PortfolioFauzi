package com.example.portfolio_fauzi

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.DrawableRes
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.ScrollState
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
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.portfolio_fauzi.ui.theme.Portfolio_FauziTheme
import android.content.res.Resources
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.runtime.produceState
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

// =====================================================================
//  WARNA  (hitam + biru/cyan. Sengaja tanpa oranye/ungu.
//  Tab aktif dibedakan lewat garis + ketebalan teks, bukan cuma warna.)
// =====================================================================
private val Ink = Color(0xFF05060A)
private val White = Color(0xFFFFFFFF)
private val Muted = Color(0xFFA3A9B8)
private val Line = Color(0x33FFFFFF)
private val Blue = Color(0xFF3B82F6)
private val Cyan = Color(0xFF22D3EE)
private val Ice = Color(0xFFBFE9FF)
private val CardBg = Color(0xFF0E1118)

// =====================================================================
//  LINK  (ganti kalau perlu)
// =====================================================================
private const val EMAIL = "fauziakbar0502@gmail.com"
private const val LINKEDIN = "https://www.linkedin.com/in/fauzi-akbar-05fa02fa/"
private const val INSTAGRAM = "https://instagram.com/fauziakbar0502"

private const val DRIVE_VIDEO = "https://drive.google.com/drive/folders/1rW6Gyb68TVtfaFR36fHoesISJ1m8qRgo?usp=drive_link"
private const val DRIVE_DESAIN = "https://drive.google.com/drive/folders/1pMOj6Dntew8wKenrCTqnB5kzjhQe9Wxy?usp=drive_link"
private const val DRIVE_UIUX = "https://drive.google.com/drive/folders/1VVkToNZlWjBVclZv8pMedt2VTRWO7IuI?usp=drive_link"

// >>> TODO: tempel link folder "03_FILE PROJECT" di antara tanda kutip ini.
// Selama isinya bukan link (tidak diawali "http"), tombol buka Drive-nya otomatis disembunyikan.
private const val DRIVE_FILE_PROJECT = "ISI_LINK_FOLDER_03_FILE_PROJECT_DI_SINI"

// =====================================================================
//  MODEL DATA
// =====================================================================

// Satu gambar di galeri project: file gambar + keterangannya
private data class GalleryItem(@DrawableRes val res: Int, val caption: String)

// Isi halaman preview/detail. Dipakai oleh SEMUA yang bisa diklik.
private data class Detail(
    val title: String,
    val subtitle: String,
    val body: String,
    val tags: List<String> = emptyList(),
    @DrawableRes val image: Int? = null,          // satu foto besar (dipakai profil)
    val gallery: List<GalleryItem> = emptyList(), // banyak gambar (dipakai project)
    val link: String? = null                      // tombol "Buka di Google Drive"
)

private data class Project(
    val no: String,
    val title: String,
    val desc: String,
    val tag: String,
    val detail: String,
    val gallery: List<GalleryItem>
)

private data class Skill(val name: String, val desc: String)

private data class DriveFolder(val name: String, val desc: String, val link: String)

// =====================================================================
//  ISI PORTOFOLIO
// =====================================================================

private val skills = listOf(
    Skill("Desain Grafis", "Mengerjakan desain untuk berbagai kebutuhan visual, seperti poster, banner, logo, dan materi promosi."),
    Skill("Desain Feeds", "Membuat desain feeds media sosial yang konsisten, termasuk feeds struktural organisasi."),
    Skill("Poster & Banner", "Mendesain poster dan banner untuk acara dan promosi, termasuk x-banner."),
    Skill("Logo & Merchandise", "Mendesain logo dan merchandise seperti lanyard, serta mockup gelas dan pin."),
    Skill("Video Editing", "Mengedit video, termasuk konten reels dan short film."),
    Skill("Konten Reels", "Memproduksi konten reels dan konten media sosial lainnya."),
    Skill("Manipulasi Gambar", "Mengolah dan menggabungkan gambar untuk kebutuhan visual."),
    Skill("UI/UX Design", "Merancang tampilan dan alur pengguna, misalnya re-desain website D'Cika Bakery.")
)

private val projects = listOf(
    // ---------------------------------------------------------------
    // PROJECT 01 - Re-desain UI/UX Website D'Cika Bakery (8 gambar)
    // File asli -> nama di res/drawable:
    //   Home D'cika -> dcika_home | ALL menu D'cika -> dcika_menu | About Us D'cika -> dcika_about
    //   Gallery D'cika -> dcika_gallery | Cart D'cika -> dcika_cart | Contact D'cika -> dcika_contact
    //   Location Outlet D'cika -> dcika_lokasi | Login D'cika -> dcika_login
    // Gambar PERTAMA di daftar dipakai juga sebagai thumbnail di kartu.
    // ---------------------------------------------------------------
    Project(
        "01", "Re-desain UI/UX Website D'Cika Bakery",
        "Perancangan ulang tampilan dan pengalaman pengguna website toko roti.", "UI/UX",
        "Perancangan ulang tampilan (UI) dan pengalaman pengguna (UX) website toko roti D'Cika Bakery. " +
                "Mencakup halaman beranda, menu, tentang kami, galeri, keranjang, kontak, lokasi outlet, dan login.",
        listOf(
            GalleryItem(R.drawable.dcika_home, "Halaman Home"),
            GalleryItem(R.drawable.dcika_menu, "Halaman Semua Menu"),
            GalleryItem(R.drawable.dcika_about, "Halaman About Us"),
            GalleryItem(R.drawable.dcika_gallery, "Halaman Gallery"),
            GalleryItem(R.drawable.dcika_cart, "Halaman Keranjang (Cart)"),
            GalleryItem(R.drawable.dcika_contact, "Halaman Contact"),
            GalleryItem(R.drawable.dcika_lokasi, "Halaman Lokasi Outlet"),
            GalleryItem(R.drawable.dcika_login, "Halaman Login")
        )
    ),
    // ---------------------------------------------------------------
    // PROJECT 02 - Poster Workshop (1 gambar)
    //   poster International Guest -> poster_guest
    // Cek lagi: apakah ini poster yang kamu maksud sebagai "poster workshop"?
    // ---------------------------------------------------------------
    Project(
        "02", "Poster Workshop",
        "Desain poster promosi untuk acara workshop.", "Graphic Design",
        "Desain poster untuk mempromosikan acara, mencakup tata letak, pemilihan huruf, dan hierarki informasi.",
        listOf(
            GalleryItem(R.drawable.poster_guest, "Poster International Guest Lecturer")
        )
    ),
    // ---------------------------------------------------------------
    // PROJECT 03 - Feeds Struktural (1 gambar)
    //   Feeds Struktural Himasi 2026&2027 -> feeds_himasi
    // ---------------------------------------------------------------
    Project(
        "03", "Feeds Struktural",
        "Rangkaian desain feeds media sosial untuk struktur kepengurusan.", "Social Media",
        "Rangkaian desain feeds media sosial untuk memperkenalkan struktur kepengurusan HIMASI, dibuat dengan gaya visual yang konsisten.",
        listOf(
            GalleryItem(R.drawable.feeds_himasi, "Feeds Struktural HIMASI 2026 & 2027")
        )
    ),
    // ---------------------------------------------------------------
    // PROJECT 04 - Maskot Minsi (7 gambar)
    //   MINSI DEPAN -> minsi_depan | MINSI BELAKANG -> minsi_belakang | MINSI SAMPING -> minsi_samping
    //   MINSI FUN 1 -> minsi_fun | MINSI EDU1 -> minsi_edu | MINSI INTERAKSI1 -> minsi_interaksi
    //   MINSI GUIDELINES fix bgt -> minsi_guidelines
    // ---------------------------------------------------------------
    Project(
        "04", "Maskot Minsi",
        "Perancangan karakter maskot Minsi.", "Ilustrasi & Branding",
        "Perancangan karakter maskot Minsi sebagai identitas visual, lengkap dengan tampak depan, samping, belakang, " +
                "variasi ekspresi dan pose, serta panduan penggunaan (guidelines).",
        listOf(
            GalleryItem(R.drawable.minsi_depan, "Tampak Depan"),
            GalleryItem(R.drawable.minsi_samping, "Tampak Samping"),
            GalleryItem(R.drawable.minsi_belakang, "Tampak Belakang"),
            GalleryItem(R.drawable.minsi_fun, "Variasi: Fun (versi HIMASI)"),
            GalleryItem(R.drawable.minsi_edu, "Variasi: Edu"),
            GalleryItem(R.drawable.minsi_interaksi, "Variasi: Interaksi"),
            GalleryItem(R.drawable.minsi_guidelines, "Guidelines Maskot")
        )
    ),
    // ---------------------------------------------------------------
    // PROJECT 05 - X-Banner, Backdrop & Photobooth (3 gambar)
    //   Backdrop Photobooth (Acc) -> backdrop_photobooth | banner atrium -> banner_atrium
    //   Xbanner classroom 3 -> xbanner_classroom3
    // ---------------------------------------------------------------
    Project(
        "05", "X-Banner, Backdrop & Photobooth",
        "Desain media cetak dan properti untuk kebutuhan acara.", "Print & Event",
        "Desain backdrop photobooth, banner atrium, dan x-banner untuk kebutuhan acara, disesuaikan dengan ukuran cetak masing-masing.",
        listOf(
            GalleryItem(R.drawable.backdrop_photobooth, "Backdrop Photobooth"),
            GalleryItem(R.drawable.banner_atrium, "Banner Atrium"),
            GalleryItem(R.drawable.xbanner_classroom3, "X-Banner Classroom #3")
        )
    )
)

private val driveFolders = listOf(
    DriveFolder("01 · Video & Animasi", "Kumpulan hasil video dan animasi: konten reels, short film, dan hasil editing lainnya.", DRIVE_VIDEO),
    DriveFolder("02 · Desain & Gambar", "Kumpulan hasil desain grafis, logo, mockup, cetak, dan konten media sosial.", DRIVE_DESAIN),
    DriveFolder("03 · File Project", "File project asli (source file) dari aplikasi desain dan editing seperti Affinity, Photoshop, Illustrator, dan Premiere.", DRIVE_FILE_PROJECT),
    DriveFolder("04 · UI/UX Designer", "Kumpulan karya desain UI/UX.", DRIVE_UIUX)
)

// 3 folder untuk tab Keahlian (video, desain, UI/UX) dan 1 folder file project untuk tab Project
private val driveFileProject = driveFolders[2]
private val driveSkillFolders = listOf(driveFolders[0], driveFolders[1], driveFolders[3])

private const val ABOUT_TEXT =
    "Melamar sebagai desainer grafis dan video editor. Terbiasa mengerjakan desain feeds, " +
            "banner, poster, logo, merchandise, backdrop, dan konten reels. " +
            "Pernah juga membuat short film, mockup, manipulasi gambar, dan desain UI/UX."

// >>> FOTO PROFIL: file res/drawable/fauzi_profile.jpeg (foto kamu)
private val aboutDetail = Detail(
    title = "Fauzi Akbar",
    subtitle = "Profil",
    body = ABOUT_TEXT,
    tags = listOf("Sistem Informasi", "Desainer", "Video Editor"),
    image = R.drawable.fauzi_profile
)

private fun Skill.toDetail() = Detail(title = name, subtitle = "Keahlian", body = desc)

private fun Project.toDetail() = Detail(
    title = title,
    subtitle = "Project $no",
    body = detail,
    tags = listOf(tag),
    gallery = gallery
)

private fun DriveFolder.toDetail() = Detail(
    title = name,
    subtitle = "Google Drive",
    body = desc,
    link = link
)

// =====================================================================
//  ACTIVITY
// =====================================================================
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            Portfolio_FauziTheme {
                PortfolioRoot()
            }
        }
    }
}

// =====================================================================
//  ROOT: Cover  ->  Aplikasi utama (dengan navigation bar)
// =====================================================================
@Composable
private fun PortfolioRoot() {
    // false = tampilkan cover, true = masuk ke aplikasi. rememberSaveable: tidak balik ke cover saat layar diputar.
    var started by rememberSaveable { mutableStateOf(false) }

    Box(
        Modifier
            .fillMaxSize()
            .background(Ink)
    ) {
        Crossfade(targetState = started, label = "root") { s ->
            if (!s) CoverScreen(onStart = { started = true }) else MainScreen()
        }
    }
}

// =====================================================================
//  COVER
// =====================================================================
@Composable
private fun CoverScreen(onStart: () -> Unit) {
    // Animasi tombol mengambang: nilai naik-turun terus-menerus (0 -> -14 -> 0 ...)
    val transition = rememberInfiniteTransition(label = "float")
    val offsetY by transition.animateFloat(
        initialValue = 0f,
        targetValue = -14f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "offsetY"
    )

    Box(
        Modifier
            .fillMaxSize()
            .background(Ink)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 20.dp)
    ) {
        PrismArt(
            Modifier
                .align(Alignment.Center)
                .fillMaxWidth()
                .aspectRatio(1f)
        )

        Text("@fauziakbar0502", color = White, fontSize = 12.sp, modifier = Modifier.align(Alignment.TopStart))
        Text("Portofolio", color = White, fontSize = 12.sp, modifier = Modifier.align(Alignment.TopEnd))

        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Karya & project", color = White.copy(alpha = 0.8f), fontSize = 13.sp)
            Spacer(Modifier.height(10.dp))
            Text(
                buildAnnotatedString {
                    withStyle(SpanStyle(fontWeight = FontWeight.Light)) { append("Fauzi ") }
                    withStyle(
                        SpanStyle(
                            fontFamily = FontFamily.Serif,
                            fontStyle = FontStyle.Italic,
                            fontWeight = FontWeight.Bold
                        )
                    ) { append("Akbar") }
                },
                color = White, fontSize = 46.sp
            )
            Spacer(Modifier.height(14.dp))
            Box(
                Modifier
                    .width(180.dp)
                    .height(1.dp)
                    .background(Line)
            )
            Spacer(Modifier.height(14.dp))
            Text("2 0 2 6", color = White, fontSize = 20.sp, fontWeight = FontWeight.Light, letterSpacing = 4.sp)
            Spacer(Modifier.height(18.dp))
            Text(
                "DESAINER  ·  VIDEO EDITOR",
                color = White.copy(alpha = 0.6f), fontSize = 11.sp, letterSpacing = 3.sp
            )
        }

        // Tombol mengambang
        Text(
            "Lihat Portofolio  →",
            color = Ink, fontSize = 16.sp, fontWeight = FontWeight.Medium,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 56.dp)
                .graphicsLayer { translationY = offsetY.dp.toPx() }
                .clip(RoundedCornerShape(50))
                .background(Ice)
                .clickable(onClick = onStart)
                .padding(horizontal = 32.dp, vertical = 16.dp)
        )

        Text("Desain Grafis", color = White, fontSize = 12.sp, modifier = Modifier.align(Alignment.BottomStart))
        Text("Video Editing", color = White, fontSize = 12.sp, modifier = Modifier.align(Alignment.BottomEnd))
    }
}

// =====================================================================
//  APLIKASI UTAMA: 4 tab + halaman detail
// =====================================================================
private enum class Tab(val label: String) {
    HOME("Home"),
    SKILL("Keahlian"),
    PROJECT("Project"),
    PROFILE("Profile")
}

@Composable
private fun MainScreen() {
    var tab by remember { mutableStateOf(Tab.HOME) }
    var detail by remember { mutableStateOf<Detail?>(null) }   // null = tidak ada halaman detail terbuka
    val uri = LocalUriHandler.current

    // posisi scroll tiap tab disimpan di sini supaya tidak reset saat pindah tab / kembali dari detail
    val homeScroll = rememberScrollState()
    val skillScroll = rememberScrollState()
    val projectScroll = rememberScrollState()
    val profileScroll = rememberScrollState()

    // Tombol Back HP: tutup detail dulu; kalau tidak ada detail dan bukan di Home, pindah ke Home.
    BackHandler(enabled = detail != null || tab != Tab.HOME) {
        if (detail != null) detail = null else tab = Tab.HOME
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Ink,
        bottomBar = {
            // Navigation bar disembunyikan saat halaman detail terbuka
            if (detail == null) BottomBar(selected = tab, onSelect = { tab = it })
        }
    ) { innerPadding ->
        Box(
            Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            Crossfade(targetState = Pair(tab, detail), label = "halaman") { (t, d) ->
                if (d != null) {
                    DetailScreen(d = d, onBack = { detail = null }, onOpenLink = { uri.openUri(it) })
                } else {
                    when (t) {
                        Tab.HOME -> HomeTab(homeScroll, onOpen = { detail = it }, onGo = { tab = it })
                        Tab.SKILL -> SkillTab(skillScroll, onOpen = { detail = it }, onLink = { uri.openUri(it) })
                        Tab.PROJECT -> ProjectTab(projectScroll, onOpen = { detail = it }, onLink = { uri.openUri(it) })
                        Tab.PROFILE -> ProfileTab(profileScroll, onOpen = { detail = it }, onLink = { uri.openUri(it) })
                    }
                }
            }
        }
    }
}

// ---------- Navigation bar bawah ----------
@Composable
private fun BottomBar(selected: Tab, onSelect: (Tab) -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .background(Color(0xFF0A0C12))
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(Line)
        )
        Row(
            Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
        ) {
            Tab.values().forEach { t ->
                val active = t == selected
                Column(
                    Modifier
                        .weight(1f)
                        .clickable { onSelect(t) }
                        .padding(vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        Modifier
                            .width(24.dp)
                            .height(3.dp)
                            .clip(RoundedCornerShape(50))
                            .background(if (active) Cyan else Color.Transparent)
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        t.label,
                        color = if (active) White else Muted,
                        fontSize = 13.sp,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
        }
    }
}

// =====================================================================
//  TAB 1: HOME
// =====================================================================
@Composable
private fun HomeTab(scroll: ScrollState, onOpen: (Detail) -> Unit, onGo: (Tab) -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(scroll)
            .padding(horizontal = 24.dp, vertical = 20.dp)
    ) {
        Text("HOME", color = Muted, fontSize = 11.sp, letterSpacing = 3.sp)
        Spacer(Modifier.height(14.dp))

        // >>> FOTO PROFIL: res/drawable/fauzi_profile.jpeg (foto kamu, tampil di Home)
        Image(
            painter = safePainter(R.drawable.fauzi_profile),
            contentDescription = "Foto Fauzi Akbar",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(4f / 5f)
                .clip(RoundedCornerShape(20.dp))
                .border(1.dp, Line, RoundedCornerShape(20.dp))
                .clickable { onOpen(aboutDetail) }
        )
        Spacer(Modifier.height(22.dp))

        Column(Modifier.clickable { onOpen(aboutDetail) }) {
            Text(
                buildAnnotatedString {
                    withStyle(SpanStyle(fontWeight = FontWeight.Light)) { append("Fauzi ") }
                    withStyle(
                        SpanStyle(
                            fontFamily = FontFamily.Serif,
                            fontStyle = FontStyle.Italic,
                            fontWeight = FontWeight.Bold
                        )
                    ) { append("Akbar") }
                },
                color = White, fontSize = 36.sp
            )
            Spacer(Modifier.height(4.dp))
            Text("Desainer Grafis  ·  Video Editor", color = Ice, fontSize = 13.sp)
            Spacer(Modifier.height(18.dp))
            InfoRow("NIM", "2413080001")
            InfoRow("Prodi", "Sistem Informasi")
            InfoRow("Kampus", "Universitas Trilogi")
        }

        Spacer(Modifier.height(24.dp))
        Box(
            Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(Line)
        )
        Spacer(Modifier.height(24.dp))

        Text(
            "Tentang Saya",
            color = White, fontSize = 24.sp,
            fontFamily = FontFamily.Serif, fontStyle = FontStyle.Italic, fontWeight = FontWeight.Bold,
            modifier = Modifier.clickable { onOpen(aboutDetail) }
        )
        Spacer(Modifier.height(10.dp))
        Text(
            ABOUT_TEXT,
            color = White.copy(alpha = 0.85f), fontSize = 15.sp, lineHeight = 24.sp,
            modifier = Modifier.clickable { onOpen(aboutDetail) }
        )

        // Ringkasan angka (otomatis dihitung dari data, tidak perlu diedit manual)
        Spacer(Modifier.height(24.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatBox(projects.size.toString(), "Project", Modifier.weight(1f)) { onGo(Tab.PROJECT) }
            StatBox(skills.size.toString(), "Keahlian", Modifier.weight(1f)) { onGo(Tab.SKILL) }
            StatBox(driveFolders.size.toString(), "Folder Drive", Modifier.weight(1f)) { onGo(Tab.SKILL) }
        }

        // Tombol pintas
        Spacer(Modifier.height(20.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ActionButton("Lihat Project", filled = true, modifier = Modifier.weight(1f)) { onGo(Tab.PROJECT) }
            ActionButton("Hubungi Saya", filled = false, modifier = Modifier.weight(1f)) { onGo(Tab.PROFILE) }
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(Modifier.padding(vertical = 5.dp)) {
        Text(label, color = Muted, fontSize = 14.sp, modifier = Modifier.width(80.dp))
        Text(value, color = White, fontSize = 15.sp)
    }
}

@Composable
private fun StatBox(number: String, label: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Column(
        modifier
            .clip(RoundedCornerShape(14.dp))
            .background(CardBg)
            .border(1.dp, Line, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            number, color = White, fontSize = 26.sp,
            fontFamily = FontFamily.Serif, fontStyle = FontStyle.Italic, fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(2.dp))
        Text(label, color = Muted, fontSize = 12.sp)
    }
}

@Composable
private fun ActionButton(text: String, filled: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Text(
        text,
        color = if (filled) Ink else White,
        fontSize = 14.sp, fontWeight = FontWeight.Medium, textAlign = TextAlign.Center,
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .then(if (filled) Modifier.background(Ice) else Modifier.border(1.dp, Line, RoundedCornerShape(50)))
            .clickable(onClick = onClick)
            .padding(vertical = 14.dp)
    )
}

// =====================================================================
//  TAB 2: KEAHLIAN
// =====================================================================
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SkillTab(scroll: ScrollState, onOpen: (Detail) -> Unit, onLink: (String) -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(scroll)
            .padding(horizontal = 24.dp, vertical = 20.dp)
    ) {
        PageTitle("Keahlian", "Ketuk salah satu untuk melihat penjelasannya.")
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            skills.forEach { s -> Chip(s.name) { onOpen(s.toDetail()) } }
        }

        Spacer(Modifier.height(36.dp))
        Box(
            Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(Line)
        )
        Spacer(Modifier.height(24.dp))
        PageTitle("Hasil Kerja", "Koleksi lengkap per bidang di Google Drive.")
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            driveSkillFolders.forEach { f ->
                DriveCard(f, onClick = { onOpen(f.toDetail()) }, onOpenLink = onLink)
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

// =====================================================================
//  TAB 3: PROJECT (+ folder Google Drive di bagian bawah)
// =====================================================================
@Composable
private fun ProjectTab(scroll: ScrollState, onOpen: (Detail) -> Unit, onLink: (String) -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(scroll)
            .padding(horizontal = 24.dp, vertical = 20.dp)
    ) {
        PageTitle("Project", "Ketuk kartu untuk melihat semua gambar dan detailnya.")
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            projects.forEach { p -> ProjectCard(p) { onOpen(p.toDetail()) } }
        }

        Spacer(Modifier.height(36.dp))
        Box(
            Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(Line)
        )
        Spacer(Modifier.height(24.dp))
        PageTitle("File Project", "File asli dari aplikasi desain dan editing.")
        DriveCard(
            driveFileProject,
            onClick = { onOpen(driveFileProject.toDetail()) },
            onOpenLink = onLink
        )
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun ProjectCard(p: Project, onClick: () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(CardBg)
            .border(1.dp, Line, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        // >>> THUMBNAIL KARTU: otomatis memakai gambar PERTAMA di daftar gallery project ini
        Image(
            painter = safePainter(p.gallery.first().res, 720),
            contentDescription = p.title,
            contentScale = ContentScale.Crop,
            alignment = Alignment.TopCenter,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 10f)
        )
        Column(Modifier.padding(18.dp)) {
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text(p.no, color = Muted, fontSize = 13.sp, letterSpacing = 2.sp)
                Text(p.tag, color = Ice, fontSize = 12.sp)
            }
            Spacer(Modifier.height(10.dp))
            Text(p.title, color = White, fontSize = 18.sp, fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(6.dp))
            Text(p.desc, color = Muted, fontSize = 14.sp, lineHeight = 21.sp)
            Spacer(Modifier.height(12.dp))
            Text("Lihat ${p.gallery.size} gambar  ›", color = Ice, fontSize = 12.sp)
        }
    }
}

@Composable
private fun DriveCard(f: DriveFolder, onClick: () -> Unit, onOpenLink: (String) -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(CardBg)
            .border(1.dp, Line, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(18.dp)
    ) {
        Text(f.name, color = White, fontSize = 17.sp, fontWeight = FontWeight.Medium)
        Spacer(Modifier.height(6.dp))
        Text(f.desc, color = Muted, fontSize = 14.sp, lineHeight = 21.sp)
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(24.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("Lihat detail  ›", color = Ice, fontSize = 12.sp)
            if (f.link.startsWith("http")) {
                // tombol ini langsung membuka folder Google Drive
                Text(
                    "Buka Drive  ›",
                    color = Ice, fontSize = 12.sp, fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clickable { onOpenLink(f.link) }
                        .padding(vertical = 8.dp)
                )
            }
        }
    }
}

// =====================================================================
//  TAB 4: PROFILE (kontak)
// =====================================================================
@Composable
private fun ProfileTab(scroll: ScrollState, onOpen: (Detail) -> Unit, onLink: (String) -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(scroll)
            .padding(horizontal = 24.dp, vertical = 20.dp)
    ) {
        PageTitle("Profile", "Hubungi saya lewat kontak di bawah.")

        Row(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .clickable { onOpen(aboutDetail) },
            verticalAlignment = Alignment.CenterVertically
        ) {
            // >>> FOTO PROFIL (bulat kecil): res/drawable/fauzi_profile.jpeg
            Image(
                painter = safePainter(R.drawable.fauzi_profile),
                contentDescription = "Foto Fauzi Akbar",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .border(1.dp, Line, CircleShape)
            )
            Spacer(Modifier.width(16.dp))
            Column {
                Text("Fauzi Akbar", color = White, fontSize = 20.sp, fontWeight = FontWeight.Medium)
                Text("Desainer Grafis  ·  Video Editor", color = Muted, fontSize = 13.sp)
            }
        }

        Spacer(Modifier.height(16.dp))
        ContactRow("Email", EMAIL) { onLink("mailto:$EMAIL") }
        ContactRow("LinkedIn", "Fauzi Akbar") { onLink(LINKEDIN) }
        ContactRow("Instagram", "@fauziakbar0502") { onLink(INSTAGRAM) }

        Text(
            "© 2026 Fauzi Akbar",
            color = Muted, fontSize = 12.sp, letterSpacing = 2.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 32.dp)
        )
    }
}

@Composable
private fun ContactRow(label: String, value: String, onClick: () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 14.dp)
    ) {
        Text(label.uppercase(), color = Muted, fontSize = 11.sp, letterSpacing = 3.sp)
        Spacer(Modifier.height(4.dp))
        Text(value, color = White, fontSize = 17.sp)
        Spacer(Modifier.height(14.dp))
        Box(
            Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(Line)
        )
    }
}

// =====================================================================
//  HALAMAN DETAIL / PREVIEW  (tombol Kembali + galeri gambar)
// =====================================================================
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DetailScreen(d: Detail, onBack: () -> Unit, onOpenLink: (String) -> Unit) {
    val validLink = d.link?.takeIf { it.startsWith("http") }

    Column(
        Modifier
            .fillMaxSize()
            .background(Ink)
    ) {
        // Bar atas dengan tombol Kembali
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "←  Kembali",
                color = White, fontSize = 14.sp,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .border(1.dp, Line, RoundedCornerShape(50))
                    .clickable(onClick = onBack)
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            )
        }

        // LazyColumn: gambar galeri hanya dimuat saat terlihat (hemat memori)
        LazyColumn(
            Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(bottom = 48.dp)
        ) {
            item {
                Column(Modifier.padding(horizontal = 24.dp, vertical = 8.dp)) {
                    if (d.image != null) {
                        Image(
                            painter = safePainter(d.image),
                            contentDescription = d.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(4f / 5f)
                                .clip(RoundedCornerShape(20.dp))
                                .border(1.dp, Line, RoundedCornerShape(20.dp))
                        )
                        Spacer(Modifier.height(20.dp))
                    }

                    Text(d.subtitle.uppercase(), color = Muted, fontSize = 11.sp, letterSpacing = 3.sp)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        d.title,
                        color = White, fontSize = 30.sp, lineHeight = 36.sp,
                        fontFamily = FontFamily.Serif, fontStyle = FontStyle.Italic, fontWeight = FontWeight.Bold
                    )

                    if (d.tags.isNotEmpty()) {
                        Spacer(Modifier.height(16.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            d.tags.forEach { tag ->
                                Text(
                                    tag, color = Ice, fontSize = 12.sp,
                                    modifier = Modifier
                                        .border(1.dp, Line, RoundedCornerShape(50))
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(20.dp))
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(Line)
                    )
                    Spacer(Modifier.height(20.dp))
                    Text(d.body, color = White.copy(alpha = 0.85f), fontSize = 16.sp, lineHeight = 26.sp)

                    if (validLink != null) {
                        Spacer(Modifier.height(24.dp))
                        Text(
                            "Buka di Google Drive  ›",
                            color = Ink, fontSize = 15.sp, fontWeight = FontWeight.Medium,
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(Ice)
                                .clickable { onOpenLink(validLink) }
                                .padding(horizontal = 24.dp, vertical = 14.dp)
                        )
                    }

                    if (d.gallery.isNotEmpty()) {
                        Spacer(Modifier.height(28.dp))
                        Text("HASIL DESAIN  ·  ${d.gallery.size}", color = Muted, fontSize = 11.sp, letterSpacing = 3.sp)
                    }
                }
            }

            // Galeri gambar: satu gambar per baris, lebar penuh, tinggi mengikuti rasio asli gambar
            items(d.gallery) { g ->
                Column(Modifier.padding(horizontal = 24.dp, vertical = 12.dp)) {
                    // >>> GAMBAR PROJECT: file diambil dari g.res (lihat daftar `projects` di atas)
                    Image(
                        painter = safePainter(g.res),
                        contentDescription = g.caption,
                        contentScale = ContentScale.FillWidth,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .border(1.dp, Line, RoundedCornerShape(12.dp))
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(g.caption, color = Muted, fontSize = 13.sp)
                }
            }
        }
    }
}

// =====================================================================
//  KOMPONEN KECIL
// =====================================================================
@Composable
private fun PageTitle(title: String, subtitle: String) {
    Text(
        title,
        color = White, fontSize = 34.sp,
        fontFamily = FontFamily.Serif, fontStyle = FontStyle.Italic, fontWeight = FontWeight.Bold
    )
    Spacer(Modifier.height(6.dp))
    Text(subtitle, color = Muted, fontSize = 14.sp)
    Spacer(Modifier.height(20.dp))
}

@Composable
private fun Chip(text: String, onClick: () -> Unit) {
    Text(
        text,
        color = White, fontSize = 14.sp,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .border(1.dp, Line, RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp)
    )
}

// ---------- Pemuat gambar AMAN ----------
// Masalah: gambar besar di res/drawable diperbesar otomatis mengikuti kerapatan layar HP
// (bisa jadi ratusan MB) sehingga aplikasi crash "terus berhenti".
// Solusi: gambar dibaca TANPA diperbesar, diperkecil sesuai kebutuhan layar, dibaca di thread
// terpisah, dan disimpan sementara (cache) supaya tidak dibaca ulang.
private val bitmapCache = object : LruCache<String, ImageBitmap>(48 * 1024 * 1024) {
    override fun sizeOf(key: String, value: ImageBitmap): Int = value.width * value.height * 4
}

// Kotak abu-abu sementara selagi gambar dimuat (punya ukuran supaya tata letak tidak melompat)
private val PlaceholderPainter = object : Painter() {
    override val intrinsicSize: Size = Size(1080f, 600f)
    override fun DrawScope.onDraw() {
        drawRect(CardBg)
    }
}

private fun decodeSampled(res: Resources, id: Int, maxWidth: Int): ImageBitmap? {
    return try {
        // langkah 1: baca ukuran saja (tanpa memuat gambar)
        val bounds = BitmapFactory.Options().apply {
            inJustDecodeBounds = true
            inScaled = false
        }
        BitmapFactory.decodeResource(res, id, bounds)

        // langkah 2: tentukan faktor pengecilan (kelipatan 2) sampai ukurannya aman
        var sample = 1
        while (
            bounds.outWidth / sample > maxWidth ||
            bounds.outHeight / sample > 4096 ||
            (bounds.outWidth / sample).toLong() * (bounds.outHeight / sample) > 6_000_000L
        ) {
            sample *= 2
        }

        // langkah 3: muat gambar yang sudah diperkecil
        val opts = BitmapFactory.Options().apply {
            inSampleSize = sample
            inScaled = false
        }
        BitmapFactory.decodeResource(res, id, opts)?.asImageBitmap()
    } catch (e: Throwable) {
        null
    }
}

@Composable
private fun safePainter(@DrawableRes res: Int, maxWidthPx: Int = 1080): Painter {
    val resources = LocalContext.current.resources
    val key = "$res-$maxWidthPx"
    val bitmap by produceState<ImageBitmap?>(bitmapCache.get(key), key) {
        if (value == null) {
            val decoded = withContext(Dispatchers.IO) { decodeSampled(resources, res, maxWidthPx) }
            if (decoded != null) bitmapCache.put(key, decoded)
            value = decoded
        }
    }
    val bmp = bitmap
    return if (bmp != null) BitmapPainter(bmp) else PlaceholderPainter
}

// ---------- Prisma gradasi (digambar pakai kode, tanpa file gambar) ----------
@Composable
private fun PrismArt(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height

        val body = Path().apply {
            moveTo(w * 0.50f, h * 0.04f)
            lineTo(w * 0.96f, h * 0.46f)
            lineTo(w * 0.56f, h * 0.96f)
            lineTo(w * 0.04f, h * 0.56f)
            close()
        }
        drawPath(
            body,
            Brush.linearGradient(
                colors = listOf(Blue.copy(0.05f), Blue.copy(0.55f), Cyan.copy(0.35f), Color.Transparent),
                start = Offset.Zero,
                end = Offset(w, h)
            )
        )

        val facet = Path().apply {
            moveTo(w * 0.50f, h * 0.04f)
            lineTo(w * 0.56f, h * 0.96f)
            lineTo(w * 0.96f, h * 0.46f)
            close()
        }
        drawPath(
            facet,
            Brush.linearGradient(
                colors = listOf(Ice.copy(0.45f), Color.Transparent),
                start = Offset(w * 0.5f, 0f),
                end = Offset(w * 0.9f, h)
            )
        )

        drawPath(body, Ice.copy(0.35f), style = Stroke(width = 1.5.dp.toPx()))

        val glowCenter = Offset(w * 0.38f, h * 0.78f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Cyan.copy(0.35f), Color.Transparent),
                center = glowCenter,
                radius = w * 0.5f
            ),
            radius = w * 0.5f,
            center = glowCenter
        )
    }
}