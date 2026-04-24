package com.rork.inkscribeocr.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import com.rork.inkscribeocr.data.PendingScan
import com.rork.inkscribeocr.data.PendingScanData
import com.rork.inkscribeocr.models.Confidence
import com.rork.inkscribeocr.models.Language
import com.rork.inkscribeocr.models.Scan
import com.rork.inkscribeocr.ui.theme.InkBlue
import com.rork.inkscribeocr.ui.theme.InkBlueDeep
import com.rork.inkscribeocr.ui.theme.InkBlueSurface
import com.rork.inkscribeocr.ui.theme.PaperRule
import com.rork.inkscribeocr.viewmodels.HomeViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavController,
    viewModel: HomeViewModel = viewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val scans by viewModel.scans.collectAsStateWithLifecycle()

    val pickImage = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            PendingScan.current = PendingScanData(
                uri = uri,
                languages = state.selectedLanguages.toList(),
            )
            navController.navigate("scan")
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(InkBlue),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                "I",
                                color = Color.White,
                                fontWeight = FontWeight.Black,
                                fontStyle = FontStyle.Italic,
                                fontFamily = FontFamily.Serif,
                                fontSize = 18.sp,
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Text(
                            "Ink Scribe",
                            style = MaterialTheme.typography.titleLarge,
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                top = innerPadding.calculateTopPadding(),
                bottom = innerPadding.calculateBottomPadding() + 32.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            item {
                HeroCard(
                    onScanClick = {
                        pickImage.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    modifier = Modifier.padding(horizontal = 20.dp),
                )
            }

            item {
                LanguageSelector(
                    selected = state.selectedLanguages,
                    onToggle = viewModel::toggleLanguage,
                )
            }

            if (scans.isEmpty()) {
                item {
                    EmptyRecents(modifier = Modifier.padding(horizontal = 20.dp))
                }
            } else {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            "Recent transcriptions",
                            style = MaterialTheme.typography.titleMedium,
                            fontFamily = FontFamily.Serif,
                        )
                        Text(
                            "${scans.size}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                items(scans, key = { it.id }) { scan ->
                    ScanCard(
                        scan = scan,
                        modifier = Modifier.padding(horizontal = 20.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroCard(
    onScanClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ElevatedCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = InkBlueDeep,
        ),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 0.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            InkBlueDeep,
                            InkBlue,
                            Color(0xFF2A56D9),
                        ),
                        start = Offset(0f, 0f),
                        end = Offset(1200f, 1200f),
                    )
                )
        ) {
            InkSplatter(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(180.dp)
                    .graphicsLayer { alpha = 0.18f }
            )
            Column(
                modifier = Modifier.padding(24.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color.White.copy(alpha = 0.16f),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                Icons.Outlined.AutoAwesome,
                                null,
                                tint = Color(0xFFFFD966),
                                modifier = Modifier.size(14.dp),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                "AI OCR • 8 languages",
                                color = Color.White,
                                style = MaterialTheme.typography.labelMedium,
                            )
                        }
                    }
                }
                Spacer(Modifier.height(18.dp))
                Text(
                    "Read any\nhandwriting.",
                    color = Color.White,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Black,
                    fontSize = 38.sp,
                    lineHeight = 42.sp,
                    letterSpacing = (-1).sp,
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    "Even the messy blue-ink kind on scribbled paper. Point, tap, transcribe.",
                    color = Color.White.copy(alpha = 0.78f),
                    style = MaterialTheme.typography.bodyMedium,
                )
                Spacer(Modifier.height(22.dp))

                Surface(
                    onClick = onScanClick,
                    shape = RoundedCornerShape(18.dp),
                    color = Color.White,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            Icons.Outlined.PhotoLibrary,
                            null,
                            tint = InkBlueDeep,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            "New scan",
                            color = InkBlueDeep,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Spacer(Modifier.width(10.dp))
                        Icon(
                            Icons.Default.ArrowForward,
                            null,
                            tint = InkBlueDeep,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun InkSplatter(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        drawCircle(Color(0xFFFFD966), radius = w * 0.18f, center = Offset(w * 0.75f, w * 0.3f))
        drawCircle(Color.White, radius = w * 0.28f, center = Offset(w * 0.4f, w * 0.55f))
        drawCircle(Color(0xFF9AB4FF), radius = w * 0.14f, center = Offset(w * 0.85f, w * 0.75f))
    }
}

@Composable
private fun LanguageSelector(
    selected: Set<Language>,
    onToggle: (Language) -> Unit,
) {
    Column {
        Text(
            "Languages you're scanning",
            style = MaterialTheme.typography.titleMedium,
            fontFamily = FontFamily.Serif,
            modifier = Modifier.padding(horizontal = 20.dp),
        )
        Spacer(Modifier.height(10.dp))
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(horizontal = 20.dp),
        ) {
            items(Language.all, key = { it.id }) { lang ->
                LanguageChip(
                    language = lang,
                    selected = lang in selected,
                    onClick = { onToggle(lang) },
                )
            }
        }
    }
}

@Composable
private fun LanguageChip(
    language: Language,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val scale by animateFloatAsState(if (selected) 1f else 0.98f, tween(180), label = "chipScale")
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = if (selected) InkBlue else MaterialTheme.colorScheme.surfaceContainer,
        border = if (selected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.graphicsLayer {
            scaleX = scale
            scaleY = scale
        },
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(language.flag, fontSize = 18.sp)
            Spacer(Modifier.width(8.dp))
            Column {
                Text(
                    language.nativeName,
                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    language.displayName,
                    color = if (selected) Color.White.copy(alpha = 0.7f)
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.labelSmall,
                )
            }
            AnimatedVisibility(visible = selected, enter = fadeIn(), exit = fadeOut()) {
                Row {
                    Spacer(Modifier.width(8.dp))
                    Icon(
                        Icons.Outlined.Check,
                        null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyRecents(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Box {
            RuledLinesBackground()
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Surface(
                    shape = CircleShape,
                    color = InkBlueSurface,
                ) {
                    Icon(
                        Icons.Outlined.Description,
                        null,
                        tint = InkBlueDeep,
                        modifier = Modifier
                            .padding(16.dp)
                            .size(28.dp),
                    )
                }
                Spacer(Modifier.height(14.dp))
                Text(
                    "A blank page, for now",
                    style = MaterialTheme.typography.titleMedium,
                    fontFamily = FontFamily.Serif,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "Your transcribed notes will appear here. Start a new scan to begin.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun RuledLinesBackground() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val lineColor = PaperRule.copy(alpha = 0.6f)
        var y = 40f
        while (y < size.height) {
            drawLine(lineColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
            y += 28f
        }
    }
}

@Composable
private fun ScanCard(
    scan: Scan,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AsyncImage(
                model = scan.imageUri,
                contentDescription = null,
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh),
            )
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    scan.preview.ifBlank { "(no text detected)" },
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ConfidenceBadge(scan.confidence)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        formatDate(scan.createdAt),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    scan.detectedLanguage?.takeIf { it.isNotBlank() }?.let {
                        Text(
                            " • $it",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ConfidenceBadge(confidence: Confidence) {
    val color = when (confidence) {
        Confidence.HIGH -> Color(0xFF1F7A4C)
        Confidence.MEDIUM -> Color(0xFFB08100)
        Confidence.LOW -> Color(0xFFB3261E)
    }
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = color.copy(alpha = 0.14f),
    ) {
        Text(
            confidence.label,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            color = color,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

private fun formatDate(millis: Long): String {
    val fmt = SimpleDateFormat("MMM d, h:mm a", Locale.getDefault())
    return fmt.format(Date(millis))
}

@Suppress("unused")
private fun Modifier.clickable(enabled: Boolean, onClick: () -> Unit): Modifier = this.clickable(
    enabled = enabled,
    onClick = onClick,
)
