package com.example.portfolio_fauzi

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.portfolio_fauzi.ui.theme.Portfolio_FauziTheme

// ---------- Warna (hitam + keluarga biru/cyan, sengaja tanpa oranye/ungu) ----------
private val Ink = Color(0xFF05060A)
private val White = Color(0xFFFFFFFF)
private val Muted = Color(0xFFA3A9B8)
private val Line = Color(0x33FFFFFF)
private val Blue = Color(0xFF3B82F6)
private val Cyan = Color(0xFF22D3EE)
private val Ice = Color(0xFFBFE9FF)

// ---------- Data ----------
private data class Project(
    val no: String,
    val title: String,
    val desc: String,
    val tag: String
)

private val projects = listOf(
    Project("01", "Re-desain UI/UX Website D'Cika Bakery", "Perancangan ulang tampilan dan pengalaman pengguna website toko roti.", "UI/UX"),
    Project("02", "Poster Workshop", "Desain poster promosi untuk acara workshop.", "Graphic Design"),
    Project("03", "Feeds Struktural", "Rangkaian desain feeds media sosial untuk struktur kepengurusan.", "Social Media"),
    Project("04", "Maskot Minsi", "Perancangan karakter maskot Minsi.", "Ilustrasi & Branding"),
    Project("05", "X-Banner, Backdrop & Photobooth", "Desain media cetak dan properti untuk kebutuhan acara.", "Print & Event")
)

private val skills = listOf(
    "Desain Grafis", "Desain Feeds", "Poster & Banner", "Logo & Merchandise",
    "Video Editing", "Konten Reels", "Manipulasi Gambar", "UI/UX Design"
)

private const val EMAIL = "fauziakbar0502@gmail.com"
private const val LINKEDIN = "https://www.linkedin.com/in/fauzi-akbar-05fa02fa/"
private const val INSTAGRAM = "https://instagram.com/fauziakbar0502"

// ---------- Activity ----------
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            Portfolio_FauziTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = Ink
                ) { innerPadding ->
                    PortfolioScreen(Modifier.padding(innerPadding))
                }
            }
        }
    }
}

// ---------- Layar utama ----------
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PortfolioScreen(modifier: Modifier = Modifier) {
    val uri = LocalUriHandler.current

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Ink)
    ) {
        // 1. HERO (gaya poster)
        item {
            Hero(Modifier.fillParentMaxHeight())
        }

        // 2. TENTANG
        item {
            Section("01", "Tentang") {
                Image(
                    painter = painterResource(id = R.drawable.fauzi_profile),
                    contentDescription = "Foto Fauzi Akbar",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(4f / 5f)
                        .clip(RoundedCornerShape(20.dp))
                        .border(1.dp, Line, RoundedCornerShape(20.dp))
                )
                Spacer(Modifier.height(20.dp))
                Text(
                    "Fauzi Akbar",
                    color = White, fontSize = 22.sp, fontWeight = FontWeight.Medium
                )
                Text(
                    "Sistem Informasi · Semester 5 · NIM 2413080001\nUniversitas Trilogi",
                    color = Muted, fontSize = 13.sp, lineHeight = 20.sp
                )
                Spacer(Modifier.height(16.dp))
                Text(
                    "Melamar sebagai desainer grafis dan video editor. Terbiasa mengerjakan desain feeds, " +
                            "banner, poster, logo, merchandise, backdrop, dan konten reels. " +
                            "Pernah juga membuat short film, mockup, manipulasi gambar, dan desain UI/UX.",
                    color = White.copy(alpha = 0.85f), fontSize = 15.sp, lineHeight = 24.sp
                )
            }
        }

        // 3. KEAHLIAN
        item {
            Section("02", "Keahlian") {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    skills.forEach { Chip(it) }
                }
            }
        }

        // 4. PROJECT
        item {
            Section("03", "Project") {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    projects.forEach { ProjectCard(it) }
                }
            }
        }

        // 5. KONTAK
        item {
            Section("04", "Kontak") {
                ContactRow("Email", EMAIL) { uri.openUri("mailto:$EMAIL") }
                ContactRow("LinkedIn", "Fauzi Akbar") { uri.openUri(LINKEDIN) }
                ContactRow("Instagram", "@fauziakbar0502") { uri.openUri(INSTAGRAM) }
            }
        }

        item {
            Text(
                "© 2026 Fauzi Akbar",
                color = Muted, fontSize = 12.sp, letterSpacing = 2.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 40.dp),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}

// ---------- Hero ----------
@Composable
private fun Hero(modifier: Modifier = Modifier) {
    Box(
        modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 28.dp)
    ) {
        PrismArt(
            Modifier
                .align(Alignment.Center)
                .fillMaxWidth()
                .aspectRatio(1f)
        )

        CornerLabel("@fauziakbar0502", Modifier.align(Alignment.TopStart))
        CornerLabel("Portofolio", Modifier.align(Alignment.TopEnd))
        CornerLabel("Desain Grafis", Modifier.align(Alignment.BottomStart))
        CornerLabel("Video Editing", Modifier.align(Alignment.BottomEnd))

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
    }
}

@Composable
private fun CornerLabel(text: String, modifier: Modifier = Modifier) {
    Text(text, color = White, fontSize = 12.sp, modifier = modifier)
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

// ---------- Komponen kecil ----------
@Composable
private fun Section(number: String, title: String, content: @Composable () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 28.dp)
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(Line)
        )
        Spacer(Modifier.height(20.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(number, color = Muted, fontSize = 13.sp, letterSpacing = 2.sp)
            Spacer(Modifier.width(12.dp))
            Text(
                title,
                color = White,
                fontSize = 30.sp,
                fontFamily = FontFamily.Serif,
                fontStyle = FontStyle.Italic,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(Modifier.height(20.dp))
        content()
    }
}

@Composable
private fun Chip(text: String) {
    Text(
        text,
        color = White, fontSize = 13.sp,
        modifier = Modifier
            .border(1.dp, Line, RoundedCornerShape(50))
            .padding(horizontal = 14.dp, vertical = 8.dp)
    )
}

@Composable
private fun ProjectCard(p: Project) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF0E1118))
            .border(1.dp, Line, RoundedCornerShape(16.dp))
            .padding(18.dp)
    ) {
        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
            Text(p.no, color = Muted, fontSize = 13.sp, letterSpacing = 2.sp)
            Text(p.tag, color = Ice, fontSize = 12.sp)
        }
        Spacer(Modifier.height(10.dp))
        Text(p.title, color = White, fontSize = 18.sp, fontWeight = FontWeight.Medium)
        Spacer(Modifier.height(6.dp))
        Text(p.desc, color = Muted, fontSize = 14.sp, lineHeight = 21.sp)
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