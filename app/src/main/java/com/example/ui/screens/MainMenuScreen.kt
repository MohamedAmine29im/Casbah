package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.MusicOff
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.VpnKey
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.database.LevelProgress
import com.example.ui.theme.CasbahDarkBg
import com.example.ui.theme.CasbahParchment
import com.example.ui.theme.CasbahCopperAccent
import com.example.ui.theme.CasbahDarkCard
import com.example.ui.theme.CasbahMutedBrown
import com.example.ui.theme.CasbahArchBorder
import com.example.ui.theme.CasbahNavDark

@Composable
fun MainMenuScreen(
    viewModel: GameViewModel,
    modifier: Modifier = Modifier
) {
    val levelsState by viewModel.allProgress.collectAsStateWithLifecycle()
    val soundEnabled by viewModel.soundEnabled.collectAsStateWithLifecycle()
    val userPoints by viewModel.userPoints.collectAsStateWithLifecycle()
    var showIntroDialog by remember { mutableStateOf(false) }

    val bgGradient = Brush.verticalGradient(
        colors = listOf(
            CasbahDarkBg,
            Color(0xFF1A140F),
            CasbahNavDark
        )
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(bgGradient)
            .padding(16.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header: Title & Music Switcher
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { viewModel.toggleSound() },
                    modifier = Modifier
                        .size(48.dp)
                        .background(CasbahDarkCard, CircleShape)
                        .border(1.dp, CasbahMutedBrown, CircleShape)
                        .testTag("sound_toggle")
                ) {
                    Icon(
                        imageVector = if (soundEnabled) Icons.Default.MusicNote else Icons.Default.MusicOff,
                        contentDescription = "قناة الصوتية",
                        tint = CasbahCopperAccent
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "المستوى 07",
                        fontSize = 10.sp,
                        color = CasbahCopperAccent,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp
                    )
                    Text(
                        text = "سر القصبة القديمة 🕌",
                        fontSize = 20.sp,
                        color = CasbahParchment,
                        fontWeight = FontWeight.Bold
                    )
                }

                IconButton(
                    onClick = { showIntroDialog = true },
                    modifier = Modifier
                        .size(48.dp)
                        .background(CasbahDarkCard, CircleShape)
                        .border(1.dp, CasbahMutedBrown, CircleShape)
                        .testTag("info_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "قصة القصبة واللعبة",
                        tint = CasbahCopperAccent
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Points indicator bar
            Row(
                modifier = Modifier
                    .background(CasbahDarkCard, RoundedCornerShape(12.dp))
                    .border(1.dp, CasbahCopperAccent.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Casino,
                    contentDescription = "رصيد النقاط",
                    tint = CasbahCopperAccent,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "رصيدك المجمع: $userPoints نقطة ذهبية 🪙",
                    color = CasbahParchment,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Main Logo/Banner Container
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .height(180.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .border(2.dp, CasbahCopperAccent, RoundedCornerShape(24.dp))
                    .drawBehind {
                        val brush = Brush.radialGradient(
                            colors = listOf(Color(0xFF3D2B1F), Color(0xFF1A140F)),
                            radius = size.width
                        )
                        drawRect(brush)
                    },
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "الهروب من القصبة",
                        color = CasbahParchment,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "أقوى ألعاب المغامرات والألغاز الجزائرية العتيقة",
                        color = CasbahCopperAccent,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(imageVector = Icons.Default.VpnKey, contentDescription = "S", tint = CasbahCopperAccent, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("3 غرف تاريخية عتيقة مغلقة", color = CasbahParchment.copy(alpha = 0.8f), fontSize = 12.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Traditional Quote
            Card(
                colors = CardDefaults.cardColors(containerColor = CasbahDarkCard.copy(alpha = 0.8f)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth(0.95f)
                    .border(1.dp, CasbahMutedBrown, RoundedCornerShape(12.dp))
                    .padding(horizontal = 8.dp)
            ) {
                Text(
                    text = "« حكاية مستلهمة من أزقة قصبة الجزائر العتيقة وصيحات الأجداد ومصانع المقاومة والثقافة الشعبية العظيمة »",
                    color = CasbahParchment.copy(alpha = 0.9f),
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Light,
                    lineHeight = 18.sp,
                    modifier = Modifier
                        .padding(12.dp)
                        .fillMaxWidth(),
                    style = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Rtl)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Levels List Header
            Row(
                modifier = Modifier.fillMaxWidth(0.95f),
                horizontalArrangement = Arrangement.End
            ) {
                Text(
                    text = "اختر غرفة المغامرات 🔑",
                    color = CasbahCopperAccent,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Right
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Levels Scrolling Checklist
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(0.95f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(levelsState) { level ->
                    LevelProgressItem(level = level, onStartLevel = { viewModel.startLevel(level.levelId) })
                }
            }
        }

        // Introduction & Story modal
        AnimatedVisibility(
            visible = showIntroDialog,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.82f))
                    .clickable { showIntroDialog = false }
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp)
                        .clickable(enabled = false) {},
                    colors = CardDefaults.cardColors(containerColor = CasbahDarkCard),
                    border = borderIndicator(),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .padding(20.dp)
                            .fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "تاريخ قصبة الجزائر 🇩🇿",
                            color = CasbahCopperAccent,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "القصبة هي الهيكل الحضاري والمصنع التاريخي لمدينة الجزائر العتيقة. شيدت على تلال الساحل قبل قرون ببيوتها الحجرية المتراصة ذات الفراغات والساحات المركزية المفتوحة (وسط الدار). \n\n" +
                                    "في هذه اللعبة الملحمية، ستتقمص دور باحث يكتشف أسرار البيوت والمقاصير العتيقة. لتخرج من كل غرفة، عليك حل الألغاز الشعبية وصناعة الشاي العاصمي بالنعناع وموازنة بهارات رأس الحانوت بدقة وفك شفرة المخطوط التاريخي النادر.\n\n" +
                                    "صُممت هذه اللعبة بمرجع ثقافي وتاريخي جزائري خالص بنسبة 100%. استمتع برحلتك العميقة!",
                            color = CasbahParchment.copy(alpha = 0.9f),
                            fontSize = 13.sp,
                            textAlign = TextAlign.Right,
                            style = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Rtl),
                            lineHeight = 20.sp
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        Button(
                            onClick = { showIntroDialog = false },
                            colors = ButtonDefaults.buttonColors(containerColor = CasbahCopperAccent),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.testTag("dismiss_intro_button")
                        ) {
                            Text("فهمت، لنبدأ المغامرة! 👍", color = CasbahDarkBg, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LevelProgressItem(
    level: LevelProgress,
    onStartLevel: () -> Unit
) {
    val outlineColor = if (level.isUnlocked) CasbahCopperAccent else Color.Gray.copy(alpha = 0.3f)
    val containerBg = if (level.isUnlocked) CasbahDarkCard else Color(0xFF0F0A06).copy(alpha = 0.5f)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, outlineColor, RoundedCornerShape(16.dp))
            .clickable(enabled = level.isUnlocked) { onStartLevel() }
            .testTag("level_card_${level.levelId}"),
        colors = CardDefaults.cardColors(containerColor = containerBg),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Unlocked action or lock icon
            if (level.isUnlocked) {
                IconButton(
                    onClick = onStartLevel,
                    modifier = Modifier
                        .size(42.dp)
                        .background(CasbahCopperAccent, CircleShape)
                        .testTag("play_level_${level.levelId}")
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "بدء المستوى",
                        tint = CasbahDarkBg
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .background(Color.Gray.copy(alpha = 0.15f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "مغلق",
                        tint = Color.Gray
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Details and Description
            Column(
                horizontalAlignment = Alignment.End,
                modifier = Modifier.weight(1f)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (level.isCompleted) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "تم الاكتمال",
                            tint = CasbahCopperAccent,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "تم الاجتياز",
                            color = CasbahCopperAccent,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    }

                    Text(
                        text = "المستوى ${level.levelId}",
                        color = CasbahCopperAccent.copy(alpha = 0.8f),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = level.nameAr,
                    color = if (level.isUnlocked) CasbahParchment else Color.Gray,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Right
                )
                Text(
                    text = level.nameEn,
                    color = if (level.isUnlocked) CasbahParchment.copy(alpha = 0.6f) else Color.Gray.copy(alpha = 0.6f),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Light,
                    textAlign = TextAlign.Right
                )

                // High score/time stats
                if (level.isCompleted) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${level.score} نقطة",
                            color = CasbahParchment.copy(alpha = 0.7f),
                            fontSize = 11.sp,
                            modifier = Modifier.padding(end = 8.dp)
                        )
                        Icon(imageVector = Icons.Default.Casino, contentDescription = "", tint = CasbahCopperAccent, modifier = Modifier.size(12.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "${level.bestTimeSeconds} ثانية",
                            color = CasbahParchment.copy(alpha = 0.7f),
                            fontSize = 11.sp,
                            modifier = Modifier.padding(end = 4.dp)
                        )
                        Icon(imageVector = Icons.Default.Timer, contentDescription = "", tint = CasbahCopperAccent, modifier = Modifier.size(12.dp))
                    }
                }
            }
        }
    }
}

fun borderIndicator(): BorderStroke = BorderStroke(2.dp, CasbahCopperAccent)
