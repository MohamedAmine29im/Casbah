package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import com.example.ui.theme.CasbahDarkBg
import com.example.ui.theme.CasbahParchment
import com.example.ui.theme.CasbahCopperAccent
import com.example.ui.theme.CasbahDarkCard
import com.example.ui.theme.CasbahMutedBrown
import com.example.ui.theme.CasbahArchBorder
import com.example.ui.theme.CasbahNavDark
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CompassCalibration
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Scale
import androidx.compose.material.icons.filled.SoupKitchen
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GamePlayScreen(
    viewModel: GameViewModel,
    modifier: Modifier = Modifier
) {
    val levelId by viewModel.currentLevelId.collectAsStateWithLifecycle()
    val elapsedSeconds by viewModel.elapsedSeconds.collectAsStateWithLifecycle()
    val inventory by viewModel.inventory.collectAsStateWithLifecycle()
    val selectedItem by viewModel.selectedItem.collectAsStateWithLifecycle()
    val narrativeText by viewModel.narrativeText.collectAsStateWithLifecycle()
    val showVictoryDialog by viewModel.showVictoryDialog.collectAsStateWithLifecycle()
    val lastScore by viewModel.lastScore.collectAsStateWithLifecycle()
    val lastTimeTaken by viewModel.lastTimeTaken.collectAsStateWithLifecycle()

    // Wallet & overlay states
    val userPoints by viewModel.userPoints.collectAsStateWithLifecycle()
    val showHintConfirmDialog by viewModel.showHintConfirmDialog.collectAsStateWithLifecycle()
    val showInsufficientPointsDialog by viewModel.showInsufficientPointsDialog.collectAsStateWithLifecycle()
    val showAdOverlay by viewModel.showAdOverlay.collectAsStateWithLifecycle()
    val adCountdown by viewModel.adCountdown.collectAsStateWithLifecycle()
    val showPurchaseOverlay by viewModel.showPurchaseOverlay.collectAsStateWithLifecycle()

    // Level-specific puzzle overlays/sheets
    var activeSubPuzzle by remember { mutableStateOf<String?>(null) }
    var activeHintText by remember { mutableStateOf<String?>(null) }

    // Screen BG gradient
    val bgGradient = Brush.verticalGradient(
        colors = listOf(
            CasbahDarkBg,
            Color(0xFF1E140D)
        )
    )

    // Layout Root
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(bgGradient)
            .padding(14.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Header panel: Exit, Time, Bouqala Hints
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { viewModel.exitToMenu() },
                    modifier = Modifier
                        .size(44.dp)
                        .background(CasbahDarkCard, CircleShape)
                        .border(1.dp, CasbahMutedBrown, CircleShape)
                        .testTag("exit_game")
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "الخروج للقائمة",
                        tint = CasbahCopperAccent
                    )
                }

                // Level title card
                Card(
                    colors = CardDefaults.cardColors(containerColor = CasbahDarkCard),
                    border = BorderStroke(1.dp, CasbahCopperAccent),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = when (levelId) {
                            1 -> "وسط الدار 🌸"
                            2 -> "المطبخ العائلي 🍲"
                            3 -> "مقصورة الثورة 📜"
                            else -> "الغرفة العتيقة"
                        },
                        fontSize = 14.sp,
                        color = CasbahParchment,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }

                // Timing & Hint triggers
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Points collector box in play screen (gorgeous golden badge!)
                    Row(
                        modifier = Modifier
                            .background(CasbahDarkCard, RoundedCornerShape(8.dp))
                            .border(1.dp, CasbahCopperAccent.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Casino,
                            contentDescription = "gold points balance",
                            tint = Color(0xFFD4AF37),
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "$userPoints ن",
                            color = CasbahCopperAccent,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    // Timer label
                    Row(
                        modifier = Modifier
                            .background(CasbahDarkCard, RoundedCornerShape(8.dp))
                            .border(1.dp, CasbahMutedBrown, RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Timer,
                            contentDescription = "t",
                            tint = CasbahCopperAccent,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = formatTime(elapsedSeconds),
                            color = CasbahParchment,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    // Traditional Hint Button
                    IconButton(
                        onClick = { viewModel.onAttemptHint() },
                        modifier = Modifier
                            .size(36.dp)
                            .background(CasbahCopperAccent, CircleShape)
                            .testTag("hint_trigger_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lightbulb,
                            contentDescription = "بوقالة المساعدة",
                            tint = CasbahDarkBg,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Narrative banner at top of viewport
            Card(
                colors = CardDefaults.cardColors(containerColor = CasbahDarkCard.copy(alpha = 0.85f)),
                shape = RoundedCornerShape(12.dp),
                border = BorderIndicatorGold(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(90.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(10.dp)
                ) {
                    Text(
                        text = narrativeText,
                        color = CasbahParchment,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Right,
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState()),
                        style = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Rtl),
                        lineHeight = 16.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Main chamber Viewport: Tappable objects represent room structure
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E272C).copy(alpha = 0.4f)),
                border = BorderIndicatorLight(),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    when (levelId) {
                        1 -> Level1Chamber(
                            viewModel = viewModel,
                            onOpenPuzzle = { activeSubPuzzle = it }
                        )

                        2 -> Level2Chamber(
                            viewModel = viewModel,
                            onOpenPuzzle = { activeSubPuzzle = it }
                        )

                        3 -> Level3Chamber(
                            viewModel = viewModel,
                            onOpenPuzzle = { activeSubPuzzle = it }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Inventory tray
            InventoryTray(
                items = inventory,
                selectedItem = selectedItem,
                onSelect = { viewModel.selectInventoryItem(it) }
            )
        }

        // Overlays Layer (Zellij, Tea brewing, Spice scale, keys, maps)
        AnimatedVisibility(
            visible = activeSubPuzzle != null,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.82f))
                    .clickable { activeSubPuzzle = null }
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E272C)),
                    shape = RoundedCornerShape(20.dp),
                    border = BorderIndicatorGold(),
                    modifier = Modifier
                        .fillMaxWidth(0.95f)
                        .clickable(enabled = false) {}
                ) {
                    Column(
                        modifier = Modifier
                            .padding(16.dp)
                            .fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "إغلاق ❌",
                                color = Color.Gray,
                                fontSize = 12.sp,
                                modifier = Modifier
                                    .clickable { activeSubPuzzle = null }
                                    .testTag("close_active_sub_puzzle")
                            )

                            Text(
                                text = when (activeSubPuzzle) {
                                    "zellij" -> "مكعبات الزليج العاصمي 🔷"
                                    "tea" -> "إعداد شاي النعناع النحاسي 🍵"
                                    "casket" -> "صندوق المجوهرات الفضي 💎"
                                    "scales" -> "موازنة بهارات لالة ⚖️"
                                    "grandmacode" -> "شفرة البوابة التاريخية 🔒"
                                    "map" -> "شفرة خريطة المعالم الجزائرية 🗺️"
                                    "clock" -> "ترس الساعة التاريخية (1954) 🕰️"
                                    "parchment" -> "المخطوط التاريخي النادر 📜"
                                    else -> "لغز الغرفة"
                                },
                                color = Color(0xFFD4AF37),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Right
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Active subpuzzle implementation
                        when (activeSubPuzzle) {
                            "zellij" -> ZellijPuzzleView(viewModel = viewModel, onSolved = { activeSubPuzzle = null })
                            "tea" -> TeaBrewingPuzzleView(viewModel = viewModel, onSolved = { activeSubPuzzle = null })
                            "casket" -> CasketCodePuzzleView(viewModel = viewModel, onSolved = { activeSubPuzzle = null })
                            "scales" -> SpiceScalePuzzleView(viewModel = viewModel, onSolved = { activeSubPuzzle = null })
                            "grandmacode" -> GrandmaCodePuzzleView(viewModel = viewModel, onSolved = { activeSubPuzzle = null })
                            "map" -> MapMonumentsPuzzleView(viewModel = viewModel, onSolved = { activeSubPuzzle = null })
                            "clock" -> ClockTargetPuzzleView(viewModel = viewModel, onSolved = { activeSubPuzzle = null })
                            "parchment" -> ParchmentInspectPuzzleView(viewModel = viewModel)
                        }
                    }
                }
            }
        }

        // Traditional Bouqala dialog (Hint message)
        AnimatedVisibility(
            visible = activeHintText != null,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.8f))
                    .clickable { activeHintText = null }
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Color(0xFFD4AF37), RoundedCornerShape(16.dp))
                        .clickable(enabled = false) {},
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E272C)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "بوقالة المساعدة الفال 🕊️",
                            color = Color(0xFFD4AF37),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = activeHintText ?: "",
                            color = Color(0xFFFDFCFA),
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Rtl),
                            lineHeight = 22.sp,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = { activeHintText = null },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1A5235))
                        ) {
                            Text("جاري التنفيذ 🇩🇿", color = Color.White)
                        }
                    }
                }
            }
        }

        // 1. Hint Confirmation Dialog
        AnimatedVisibility(
            visible = showHintConfirmDialog,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.8f))
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, CasbahCopperAccent, RoundedCornerShape(16.dp)),
                    colors = CardDefaults.cardColors(containerColor = CasbahDarkCard),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "طلب مـسـاعـدة الـبـوقـالـة 🕊️",
                            color = CasbahCopperAccent,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "للحصول على تلميحة بوقالة عاصمية لحل اللغز الحالي، سيتم خصم 50 نقطة من رصيدك.\n\nرصيدك الحالي: $userPoints نقطة.",
                            color = CasbahParchment,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Rtl),
                            lineHeight = 20.sp
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = { viewModel.cancelHintConfirm() },
                                colors = ButtonDefaults.buttonColors(containerColor = Color.Gray.copy(alpha = 0.2f)),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("إلغاء ❌", color = CasbahParchment, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            Button(
                                onClick = { 
                                    val hint = viewModel.confirmSpendPointsForHint()
                                    if (hint != null) {
                                        activeHintText = hint
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = CasbahCopperAccent),
                                modifier = Modifier.weight(1.2f)
                            ) {
                                Text("تأكيد (50ن) 🔑", color = CasbahDarkBg, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // 2. Insufficient Points Dialog
        AnimatedVisibility(
            visible = showInsufficientPointsDialog,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.8f))
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, CasbahCopperAccent, RoundedCornerShape(16.dp)),
                    colors = CardDefaults.cardColors(containerColor = CasbahDarkCard),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "رصـيد الـنـقـاط لا يـكـفـي! 🪙",
                            color = Color(0xFFE59866),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "تحتاج إلى 50 نقطة للحصول على التلميحة الفعالة.\nرصيدك الحالي: $userPoints نقطة فقط.\n\nتتوفر خيارات شحن إضافية فورية لمساعدتك في فك شفرات القصبة:",
                            color = CasbahParchment,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Rtl),
                            lineHeight = 20.sp
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // Video Ad alternative
                            Button(
                                onClick = { 
                                    viewModel.startAdSimulation { hint ->
                                        activeHintText = hint
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1B4F72)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PlayArrow,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("فيديو إعلاني (+100ن مجانية) 📺", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }

                            // Paid option alternative
                            Button(
                                onClick = { viewModel.startPurchaseSimulation() },
                                colors = ButtonDefaults.buttonColors(containerColor = CasbahCopperAccent),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Casino,
                                    contentDescription = null,
                                    tint = CasbahDarkBg,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("شراء حزمة الذهب العاجلة (+250ن) 💳", color = CasbahDarkBg, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }

                            Button(
                                onClick = { viewModel.dismissInsufficientPoints() },
                                colors = ButtonDefaults.buttonColors(containerColor = Color.Gray.copy(alpha = 0.2f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("إلغاء ❌", color = CasbahParchment, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }

        // 3. Simulated Ad Overlay
        if (showAdOverlay) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.95f))
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .border(1.dp, CasbahCopperAccent, RoundedCornerShape(16.dp)),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF0F1A12)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Title
                        Text(
                            text = "جاري عرض الإعلان التجاري... 📺",
                            color = CasbahParchment,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(20.dp))

                        // Video Player Placeholder Box with dynamic animations and timer
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp)
                                .background(Color.Black, RoundedCornerShape(12.dp))
                                .border(1.dp, CasbahMutedBrown, RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.Default.Movie,
                                    contentDescription = null,
                                    tint = CasbahCopperAccent,
                                    modifier = Modifier.size(48.dp)
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = "إعلان رالي الجزائر السياحي العريق 🇩🇿",
                                    color = CasbahParchment.copy(alpha = 0.8f),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "استمتع بجمال جبال جرجرة والصحراء البهية فخر السياحة الجزائرية!",
                                    color = Color.LightGray.copy(alpha = 0.6f),
                                    fontSize = 10.sp,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 14.dp)
                                )
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(20.dp))

                        // Progress timer
                        CircularProgressIndicator(
                            progress = { (adCountdown.toFloat() / 3f) },
                            color = CasbahCopperAccent,
                            trackColor = Color.DarkGray,
                            strokeWidth = 4.dp,
                            modifier = Modifier.size(40.dp)
                        )
                        
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "سيتم منحنك المكافأة وتلقي التلميحة تلقائياً خلال $adCountdown ث...",
                            color = CasbahCopperAccent,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        // 4. Simulated Secure Purchase Dialog
        if (showPurchaseOverlay) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.85f))
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, CasbahCopperAccent, RoundedCornerShape(16.dp)),
                    colors = CardDefaults.cardColors(containerColor = CasbahDarkCard),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "بـوابـة الـشـراء الآمـنـة 💳",
                            color = CasbahCopperAccent,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "شحن حزمة: 250 نقطة ذهبية للاجتياز الفوري\nالقيمة: 1.99 دولار أمريكي فقط (محاكاة آمنة)",
                            color = CasbahParchment,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center,
                            lineHeight = 18.sp
                        )

                        Spacer(modifier = Modifier.height(18.dp))

                        // Credit Card Simulated form
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color.Black.copy(alpha = 0.5f)),
                            border = BorderStroke(1.dp, CasbahMutedBrown),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("شحن في غضون ثوانٍ", color = Color.Gray, fontSize = 10.sp)
                                    Icon(
                                        imageVector = Icons.Default.CreditCard,
                                        contentDescription = null,
                                        tint = CasbahCopperAccent,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("رقم البطاقة: **** **** **** 4818 (تجريبية)", color = CasbahParchment, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("الصلاحية: 12/29", color = Color.LightGray, fontSize = 11.sp)
                                    Text("CVV: ***", color = Color.LightGray, fontSize = 11.sp)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = { viewModel.cancelPurchaseSimulation() },
                                colors = ButtonDefaults.buttonColors(containerColor = Color.Gray.copy(alpha = 0.2f)),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("إلغاء ❌", color = CasbahParchment, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            Button(
                                onClick = { viewModel.completePurchaseSimulation() },
                                colors = ButtonDefaults.buttonColors(containerColor = CasbahCopperAccent),
                                modifier = Modifier.weight(1.3f)
                            ) {
                                Text("دفع ومحاكاة الشحن 👍", color = CasbahDarkBg, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // Victory Dialog
        AnimatedVisibility(
            visible = showVictoryDialog,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.88f))
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF0D281A)),
                    border = BorderIndicatorGold(),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .padding(24.dp)
                            .fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "صيحة نصر جزائرية! 🎉",
                            fontSize = 24.sp,
                            color = Color(0xFFD4AF37),
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "« لَقَدْ تَحرَّرْتَ وَهَرَبْتَ بِنَجاحْ مِنَ الغُرْفَة ذَاتِ التَّقاليِد الأصِيلَة! »",
                            fontSize = 13.sp,
                            color = Color.White,
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Rtl)
                        )
                        Spacer(modifier = Modifier.height(20.dp))

                        // Score metrics
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("الزمن كلي", color = Color.Gray, fontSize = 12.sp)
                                Text("$lastTimeTaken ثانية", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("التقدير النقطي", color = Color.Gray, fontSize = 12.sp)
                                Text("$lastScore نقطة", color = Color(0xFFD4AF37), fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        Row {
                            Icon(imageVector = Icons.Default.Star, contentDescription = "", tint = Color(0xFFD4AF37), modifier = Modifier.size(28.dp))
                            Icon(imageVector = Icons.Default.Star, contentDescription = "", tint = Color(0xFFD4AF37), modifier = Modifier.size(28.dp))
                            Icon(imageVector = Icons.Default.Star, contentDescription = "", tint = Color(0xFFD4AF37), modifier = Modifier.size(28.dp))
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        Text(
                            text = when (levelId) {
                                1 -> "« تفتحت ياسمينة وسط الدار لتفخر بذكائك الفذ! لقد انتقلت ببراعة لغرف المطبخ العتيق والوصفات السرية لالة! »"
                                2 -> "« ما شاء الله! كشفت بهارات لالة بالجرجير والنحاسيات، وحللت سنة المجاهد الثوري العظيم! البوابة الثالثة للمقصورة التاريخية فُتحت الآن! »"
                                3 -> "« مبروك عظيم بامتياز! فككت خريطة معالم تلمسان والجزائر ووهران، وتروس ساعة 1954 المجيدة. لقد أثبتت جدارتك بطلاً شعبياً للقصبة الجزائرية العريقة! »"
                                else -> "تهانينا الحارة!"
                            },
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.8f),
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Rtl),
                            lineHeight = 18.sp
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        Button(
                            onClick = { viewModel.dismissVictory() },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1A5235)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("dismiss_victory_button")
                        ) {
                            Text(
                                text = "موافق وتالي 👍",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

// FORMAT TIMING UTILS
private fun formatTime(seconds: Long): String {
    val mins = seconds / 60
    val secs = seconds % 60
    return String.format("%02d:%02d", mins, secs)
}

// LEVEL 1 CHAMBER VIEWPORT CONFIG (Traditional Courtyard)
@Composable
fun Level1Chamber(
    viewModel: GameViewModel,
    onOpenPuzzle: (String) -> Unit
) {
    val inventory by viewModel.inventory.collectAsStateWithLifecycle()
    val isCabinetUnlocked by viewModel.isLevel1CabinetUnlocked.collectAsStateWithLifecycle()
    val isZellijSolved by viewModel.level1ZellijSolved.collectAsStateWithLifecycle()
    val level1TeaSolved by viewModel.level1TeaSolved.collectAsStateWithLifecycle()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp)
    ) {
        // Courtyard fountain at the center (Zellij matching)
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top elements: Hanging jasmine & Wooden door (Finish escape)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(6.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Jasmine vase / Pot (gives key)
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF1E272C))
                        .border(1.dp, Color(0xFF1A5235))
                        .clickable {
                            if (!inventory.contains("مفتاح الخزنة البرونزي")) {
                                viewModel.pickItem("مفتاح الخزنة البرونزي")
                            } else {
                                viewModel.postNarrative("لقد فحصت شجرة الياسمين العاصمية البيضاء جيداً، لا يوجد بها شيء آخر غير عبير الياسمين الأخاذ.")
                            }
                        }
                        .testTag("jasmine_pot"),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("🌸", fontSize = 24.sp)
                        Text("ياسمينة الدار", fontSize = 10.sp, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }

                // Cedar Exit wood Gate
                Box(
                    modifier = Modifier
                        .size(90.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF5A2A18))
                        .border(2.dp, Color(0xFFD4AF37))
                        .clickable { viewModel.tryEscapeLevel1() }
                        .testTag("exit_gate_level_1"),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("🚪", fontSize = 24.sp)
                        Text("بوابة القصبة", fontSize = 10.sp, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Central fountain (Tap to launch Zellij puzzle grid)
            Box(
                modifier = Modifier
                    .size(110.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF1B4F72))
                    .border(2.dp, Color(0xFFD4AF37), CircleShape)
                    .clickable { onOpenPuzzle("zellij") }
                    .testTag("central_fountain_zellij"),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("⛲", fontSize = 32.sp)
                    Text(if (isZellijSolved) "مكتملة ✅" else "نافورة وسجل", fontSize = 10.sp, color = Color.White, fontWeight = FontWeight.Bold)
                    Text("نقش الزليج", fontSize = 8.sp, color = Color(0xFFD4AF37))
                }
            }

            // Bottom elements: Mahogany cabinet (Key usage) & copper tray teapot (ingredients input)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(6.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Teapot Tray (Brewing sequence solver)
                Box(
                    modifier = Modifier
                        .size(90.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF1E272C))
                        .border(1.dp, Color(0xFFD4AF37))
                        .clickable {
                            if (inventory.contains("أوراق الشاي الأخضر") && inventory.contains("سكر القالب") && inventory.contains("جرة ماء فخارية")) {
                                onOpenPuzzle("tea")
                            } else {
                                viewModel.postNarrative("هذا إبريق شاي فضي تقليدي فارغ! لتشغيله وصناعة شاي بالنعناع، تحتاج لجمع: جرة ماء، أوراق الشاي، ونعناع وسكر قالب.")
                            }
                        }
                        .testTag("brass_teapot_tray"),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("🫖", fontSize = 24.sp)
                        Text("إبريق الفضة", fontSize = 9.sp, color = Color.White, fontWeight = FontWeight.Bold)
                        Text(if (level1TeaSolved) "مكتمل ✅" else "مشروب الشاي", fontSize = 8.sp, color = Color.Gray)
                    }
                }

                // Casket Casket (numeric entry chest)
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF1E272C))
                        .border(1.dp, Color(0xFFD4AF37))
                        .clickable { onOpenPuzzle("casket") }
                        .testTag("silver_casket"),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("🧰", fontSize = 24.sp)
                        Text("صندوق كركار", fontSize = 10.sp, color = Color.White, fontWeight = FontWeight.Bold)
                        Text("رقم سري", fontSize = 8.sp, color = Color.Gray)
                    }
                }

                // Wooden Cabinet
                Box(
                    modifier = Modifier
                        .size(90.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF1E272C))
                        .border(1.dp, Color(0xFFD4AF37))
                        .clickable { viewModel.useBronzeKeyOnCabinet() }
                        .testTag("wooden_cabinet"),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(if (isCabinetUnlocked) "🔓" else "🔒", fontSize = 24.sp)
                        Text("الخزانة القديمة", fontSize = 9.sp, color = Color.White, fontWeight = FontWeight.Bold)
                        Text(if (isCabinetUnlocked) "فارغة" else "مقفلة", fontSize = 8.sp, color = Color.Gray)
                    }
                }
            }
        }
    }
}

// LEVEL 2 CHAMBER VIEWPORT CONFIG (Traditional Kitchen)
@Composable
fun Level2Chamber(
    viewModel: GameViewModel,
    onOpenPuzzle: (String) -> Unit
) {
    val inventory by viewModel.inventory.collectAsStateWithLifecycle()
    val isDrawerPryUnlocked by viewModel.isLevel2DrawerPryUnlocked.collectAsStateWithLifecycle()
    val isScaleBalanced by viewModel.level2ScaleSolved.collectAsStateWithLifecycle()
    val isCodeSolved by viewModel.level2CodeSolved.collectAsStateWithLifecycle()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top level: Traditional Plate wall & Vault doorway
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(6.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Hanging brass plates (gives spoon)
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF1E272C))
                        .border(1.dp, Color(0xFF3E2723))
                        .clickable {
                            if (!inventory.contains("ملعقة نحاسية قديمة")) {
                                viewModel.pickItem("ملعقة نحاسية قديمة")
                            } else {
                                viewModel.postNarrative("اللوحات النحاسية المعلقة برداء المذبح تلمع بقوة، تذكرنا بطراز طهو الأجداد.")
                            }
                        }
                        .testTag("brass_plates_rack"),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("🏺", fontSize = 24.sp)
                        Text("اللوحات والرف", fontSize = 10.sp, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }

                // Steam exit Gate
                Box(
                    modifier = Modifier
                        .size(90.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF1B4F72))
                        .border(2.dp, Color(0xFFD4AF37))
                        .clickable { viewModel.tryEscapeLevel2() }
                        .testTag("exit_gate_level_2"),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("🚪", fontSize = 24.sp)
                        Text("درج المخرج السري", fontSize = 10.sp, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Central Scale (Touch to balance)
            Box(
                modifier = Modifier
                    .size(105.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF3E2723))
                    .border(2.dp, Color(0xFFD4AF37), CircleShape)
                    .clickable {
                        if (inventory.contains("كيس بهارات الذهب")) {
                            onOpenPuzzle("scales")
                        } else {
                            viewModel.postNarrative("هذا ميزان طهي نحاسي ذو كفتين تقليديتين! تحتاجه لوزن بهارات رأس الحانوت وإيجاد وزن مقابل. ابحث في الدرج السري الملتصق أولاً.")
                        }
                    }
                    .testTag("brass_scale_center"),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("⚖️", fontSize = 32.sp)
                    Text("ميزان رأس الحانوت", fontSize = 10.sp, color = Color.White, fontWeight = FontWeight.Bold)
                    Text(if (isScaleBalanced) "متوازن ✅" else "مفتوح بوزن", fontSize = 8.sp, color = Color(0xFFD4AF37))
                }
            }

            // Bottom row: stuck drawer & mechanical vault combination box
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(6.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Mechanical vault combinations box
                Box(
                    modifier = Modifier
                        .size(90.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF1E272C))
                        .border(1.dp, Color(0xFFD4AF37))
                        .clickable { onOpenPuzzle("grandmacode") }
                        .testTag("grandma_code_locker"),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("🔏", fontSize = 24.sp)
                        Text("قفل العائلة لالة", fontSize = 10.sp, color = Color.White, fontWeight = FontWeight.Bold)
                        Text(if (isCodeSolved) "مفتوح ✅" else "شفرة تاريخية", fontSize = 8.sp, color = Color.Gray)
                    }
                }

                // Mint spice tray (gives mint item)
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF1E272C))
                        .border(1.dp, Color(0xFF1A5235))
                        .clickable {
                            if (!inventory.contains("نعناع طازج")) {
                                viewModel.pickItem("نعناع طازج")
                            } else {
                                viewModel.postNarrative("هذا حوض خشبي طازج ينمو فيه النعناع الجزائري العطري والمغذي!")
                            }
                        }
                        .testTag("cooking_herbs_tray"),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("🌿", fontSize = 24.sp)
                        Text("عقد النعناع", fontSize = 10.sp, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }

                // Stuck drawer
                Box(
                    modifier = Modifier
                        .size(90.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF1E272C))
                        .border(1.dp, Color(0xFF1B4F72))
                        .clickable { viewModel.pryOpenWallDrawer() }
                        .testTag("stuck_wall_drawer"),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(if (isDrawerPryUnlocked) "🔓" else "🔒", fontSize = 24.sp)
                        Text("الدرج المسدود", fontSize = 10.sp, color = Color.White, fontWeight = FontWeight.Bold)
                        Text(if (isDrawerPryUnlocked) "مفتح" else "يحتاج عتلة/ملعقة", fontSize = 8.sp, color = Color.Gray)
                    }
                }
            }
        }
    }
}

// LEVEL 3 CHAMBER VIEWPORT CONFIG (Revolutionary Library)
@Composable
fun Level3Chamber(
    viewModel: GameViewModel,
    onOpenPuzzle: (String) -> Unit
) {
    val inventory by viewModel.inventory.collectAsStateWithLifecycle()
    val isMapSolved by viewModel.level3MapSolved.collectAsStateWithLifecycle()
    val isClockRepaired by viewModel.isLevel3ClockRepaired.collectAsStateWithLifecycle()
    val isClockSolved by viewModel.level3ClockSolved.collectAsStateWithLifecycle()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // First level: Algiers map & Exit street gate
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(6.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Algiers historical Map
                Box(
                    modifier = Modifier
                        .size(85.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF1E272C))
                        .border(1.dp, Color(0xFFD4AF37))
                        .clickable { onOpenPuzzle("map") }
                        .testTag("algiers_map_quadrant"),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("🗺️", fontSize = 24.sp)
                        Text("خرائط الثورة", fontSize = 10.sp, color = Color.White, fontWeight = FontWeight.Bold)
                        Text(if (isMapSolved) "موزعة ✅" else "ناقصة معالم", fontSize = 8.sp, color = Color.Gray)
                    }
                }

                // Big Exit Street Gate (La Casbah street)
                Box(
                    modifier = Modifier
                        .size(90.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF1A5235))
                        .border(2.dp, Color(0xFFD4AF37))
                        .clickable { viewModel.tryEscapeLevel3() }
                        .testTag("exit_gate_level_3"),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("🚪", fontSize = 24.sp)
                        Text("مخرج مدينة القصبة", fontSize = 10.sp, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Central: Antique 1954 Wall clock
            Box(
                modifier = Modifier
                    .size(110.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF3E2723))
                    .border(2.dp, Color(0xFFD4AF37), CircleShape)
                    .clickable {
                        if (isClockRepaired) {
                            onOpenPuzzle("clock")
                        } else if (inventory.contains("ترس الساعة السري")) {
                            viewModel.useGearOnClock()
                        } else {
                            viewModel.postNarrative("هذه ساعة حائط جدارية قديمة معطلة ويبدو بندولها يفتقد لترس تشغيل وسيط، ابحث عن الخريطة الأثرية لعلها تكشف الترس.")
                        }
                    }
                    .testTag("historical_clock_center"),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("🕰️", fontSize = 32.sp)
                    Text("الساعة التذكارية", fontSize = 10.sp, color = Color.White, fontWeight = FontWeight.Bold)
                    Text(if (isClockSolved) "1954 ✅" else if (isClockRepaired) "تحتاج دوزنة" else "مفتقدة ترس", fontSize = 8.sp, color = Color(0xFFD4AF37))
                }
            }

            // Bottom layer: desk drawer (magnifying glass) & old parchment roll (historical writing)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(6.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Mahogany Desk inside library
                Box(
                    modifier = Modifier
                        .size(85.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF1E272C))
                        .border(1.dp, Color(0xFF1B4F72))
                        .clickable {
                            if (!inventory.contains("عدسة مكبرة عتيقة")) {
                                viewModel.pickItem("عدسة مكبرة عتيقة")
                            } else {
                                viewModel.postNarrative("تفقدت مكتب قادة المجاهدين بالمقصورة جيداً، الخشب عابق بالتأثيرات الكلاسيكية ورائحة العرعر.")
                            }
                        }
                        .testTag("leader_desk_quadrant"),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("📥", fontSize = 24.sp)
                        Text("درج ووثائق مكتب", fontSize = 9.sp, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }

                // Parchment roll (Zoom to evaluate text using magnifying glass)
                Box(
                    modifier = Modifier
                        .size(90.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF1E272C))
                        .border(1.dp, Color(0xFFD4AF37))
                        .clickable { onOpenPuzzle("parchment") }
                        .testTag("parchment_riddle_quadrant"),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("📜", fontSize = 24.sp)
                        Text("الباقة العثمانية", fontSize = 10.sp, color = Color.White, fontWeight = FontWeight.Bold)
                        Text("مخطوط قديم", fontSize = 8.sp, color = Color.Gray)
                    }
                }
            }
        }
    }
}

// INVENTORY ROW TRAY COMPONENT
@Composable
fun InventoryTray(
    items: List<String>,
    selectedItem: String?,
    onSelect: (String) -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF121A15)),
        shape = RoundedCornerShape(14.dp),
        border = BorderIndicatorLight(),
        modifier = Modifier
            .fillMaxWidth()
            .height(84.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(6.dp)
        ) {
            Text(
                text = "جعبة أدواتك المخفية 🎒",
                color = Color(0xFFD4AF37),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(4.dp))

            if (items.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "جعبة الأدوات فارغة! تفقد الغرفة جيدا للعثور على مفاتيح وعناصر التحرر.",
                        color = Color.Gray,
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    items.forEach { item ->
                        val isSelected = (selectedItem == item)
                        val itemBg = if (isSelected) CasbahCopperAccent else CasbahDarkCard
                        val itemBorder = if (isSelected) CasbahCopperAccent else CasbahMutedBrown

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(8.dp))
                                .background(itemBg)
                                .border(1.dp, itemBorder, RoundedCornerShape(8.dp))
                                .clickable { onSelect(item) }
                                .testTag("inventory_item_$item"),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = when (item) {
                                        "مفتاح الخزنة البرونزي" -> "🗝️"
                                        "جرة ماء فخارية" -> "🏺"
                                        "أوراق الشاي الأخضر" -> "🍃"
                                        "نعناع طازج" -> "🌿"
                                        "سكر القالب" -> "🪵"
                                        "مفتاح بوابة الدار" -> "🔑"
                                        "ملعقة نحاسية قديمة" -> "🥄"
                                        "كيس بهارات الذهب" -> "🎒"
                                        "وزن ميزان رصاصي" -> "🪙"
                                        "مفتاح الصندوق الحجري" -> "🗝️"
                                        "مفتاح مقصورة الأسرار" -> "🔑"
                                        "ترس الساعة السري" -> "⚙️"
                                        "عدسة مكبرة عتيقة" -> "🔍"
                                        "مفتاح الشهب الياقوتي" -> "🩸"
                                        else -> "📦"
                                    },
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = item.split(" ").firstOrNull() ?: item,
                                    fontSize = 8.sp,
                                    color = if (isSelected) CasbahDarkBg else CasbahParchment,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// SUBPUZZLE VIEW COMPONENT 1: Zellij puzzle view rotator
@Composable
fun ZellijPuzzleView(
    viewModel: GameViewModel,
    onSolved: () -> Unit
) {
    val rotationArray by viewModel.level1ZellijRotations.collectAsStateWithLifecycle()
    val isSolved by viewModel.level1ZellijSolved.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "قم بنقر القطع لتدوير مصفوفة الزليج حتى تصبح كلها بزاوية مستوية (0 درجة) وتكتمل النقشة التاريخية!",
            fontSize = 11.sp,
            color = Color.White.copy(alpha = 0.8f),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 12.dp)
        )

        Spacer(modifier = Modifier.height(18.dp))

        // Grid 2x2 zellij
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ZellijTile(index = 0, angle = rotationArray[0], onClick = { viewModel.rotateZellijTile(0) })
            ZellijTile(index = 1, angle = rotationArray[1], onClick = { viewModel.rotateZellijTile(1) })
        }
        Spacer(modifier = Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ZellijTile(index = 2, angle = rotationArray[2], onClick = { viewModel.rotateZellijTile(2) })
            ZellijTile(index = 3, angle = rotationArray[3], onClick = { viewModel.rotateZellijTile(3) })
        }

        Spacer(modifier = Modifier.height(20.dp))

        if (isSolved) {
            Text("✅ كفو! فزت بالمطابقة الموزائيكية وتم منحك جرة هيدروليكية ممتلئة!", color = Color(0xFFD4AF37), fontWeight = FontWeight.Bold, fontSize = 12.sp)
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = onSolved,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1A5235))
            ) {
                Text("تأصيل 👍", color = Color.White)
            }
        }
    }
}

@Composable
fun ZellijTile(
    index: Int,
    angle: Int,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(76.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF1B4F72))
            .border(2.dp, if (angle % 360 == 0) Color(0xFFD4AF37) else Color.DarkGray, RoundedCornerShape(12.dp))
            .rotate(angle.toFloat())
            .clickable { onClick() }
            .testTag("zellij_tile_$index"),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("💠", fontSize = 28.sp)
            Text("$angle°", fontSize = 10.sp, color = Color.White, fontWeight = FontWeight.Bold)
        }
    }
}

// SUBPUZZLE VIEW COMPONENT 2: Traditional Mint Tea Brew tray
@Composable
fun TeaBrewingPuzzleView(
    viewModel: GameViewModel,
    onSolved: () -> Unit
) {
    val sequence by viewModel.level1TeaSequence.collectAsStateWithLifecycle()
    val isSolved by viewModel.level1TeaSolved.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "رتب صنع إبريق الشاي العاصمي الممتاز لالة! عليك نقر المكونات بالترتيب الزمني الصحيح (الماء، ثم الشاي للتخمير، ثم النعناع، ثم السكر للقالب).",
            fontSize = 11.sp,
            color = Color.White.copy(alpha = 0.8f),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Display compiler tray
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF121A15)),
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .height(56.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (sequence.isEmpty()) {
                    Text("الإبريق فارغ حالياً...", color = Color.Gray, fontSize = 11.sp)
                } else {
                    sequence.forEachIndexed { i, ing ->
                        val emoji = when (ing) {
                            "ماء نقي" -> "💧"
                            "أوراق الشاي الأخضر" -> "🍃"
                            "نعناع طازج" -> "🌿"
                            "سكر القالب" -> "🪵"
                            else -> "❓"
                        }
                        Text("$emoji ", fontSize = 24.sp)
                        if (i < sequence.size - 1) {
                            Text("➡️ ", color = Color.Gray, fontSize = 11.sp)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Multi buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            IngredientTapButton(name = "ماء نقي", emoji = "💧", onClick = { viewModel.addToTeaSequence("ماء نقي") })
            IngredientTapButton(name = "شاي أخضر", emoji = "🍃", onClick = { viewModel.addToTeaSequence("أوراق الشاي الأخضر") })
            IngredientTapButton(name = "نعناع طازج", emoji = "🌿", onClick = { viewModel.addToTeaSequence("نعناع طازج") })
            IngredientTapButton(name = "سكر قالب", emoji = "🪵", onClick = { viewModel.addToTeaSequence("سكر القالب") })
        }

        Spacer(modifier = Modifier.height(18.dp))

        if (isSolved) {
            Text("✅ ممتاز وعاصمي! بخار الشاي الساخن كتب على النحاس بريق الفوز: '1962'", color = Color(0xFFD4AF37), fontWeight = FontWeight.Bold, fontSize = 12.sp)
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = onSolved,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1A5235))
            ) {
                Text("حفظ وسحب الملاحظة 👍", color = Color.White)
            }
        }
    }
}

@Composable
fun IngredientTapButton(
    name: String,
    emoji: String,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E272C)),
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier
            .size(76.dp)
            .border(1.dp, Color.Gray, RoundedCornerShape(8.dp))
            .testTag("tea_ingredient_$name")
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(emoji, fontSize = 18.sp)
            Text(name.split(" ").firstOrNull() ?: name, fontSize = 8.sp, color = Color.White, textAlign = TextAlign.Center)
        }
    }
}

// SUBPUZZLE VIEW COMPONENT 3: Casket locks combination code
@Composable
fun CasketCodePuzzleView(
    viewModel: GameViewModel,
    onSolved: () -> Unit
) {
    val isSolved by viewModel.level1ChestPasscodeSolved.collectAsStateWithLifecycle()
    var codeText by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "هذا القفل الفضي مشفر بأربعة أرقام تاريخية ترمز لسنة الاستقلال والتحرر الكبرى للجزائر العميقة!",
            fontSize = 11.sp,
            color = Color.White.copy(alpha = 0.8f),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = codeText,
            onValueChange = { if (it.length <= 4) codeText = it },
            label = { Text("أدخل رمز العلبة السري") },
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedBorderColor = Color(0xFFD4AF37),
                unfocusedBorderColor = Color.Gray
            ),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier
                .fillMaxWidth(0.8f)
                .testTag("casket_code_entry")
        )

        Spacer(modifier = Modifier.height(14.dp))

        Button(
            onClick = { viewModel.submitLevel1ChestCode(codeText) },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1A5235)),
            modifier = Modifier.testTag("submit_casket_code")
        ) {
            Text("فتح القفل 🔐", color = Color.White, fontWeight = FontWeight.Bold)
        }

        if (isSolved) {
            Spacer(modifier = Modifier.height(16.dp))
            Text("✅ فتح الصندوق! عثرت على مقبض ومفتاح بوابة الدار الرائعة للهروب!", color = Color(0xFFD4AF37), fontWeight = FontWeight.Bold, fontSize = 12.sp)
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = onSolved,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1F618D))
            ) {
                Text("إلى البوابة 👍", color = Color.White)
            }
        }
    }
}

// SUBPUZZLE VIEW COMPONENT 4: Spice scale weighing puzzle
@Composable
fun SpiceScalePuzzleView(
    viewModel: GameViewModel,
    onSolved: () -> Unit
) {
    val balancedState by viewModel.level2ScaleSolved.collectAsStateWithLifecycle()
    val spiceWeight by viewModel.level2ScaleLeft.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "موازنة ميزان رأس الحانوت النحاسي! يحمل الكيل القديم وزناً بمقدار 150 جراماً. اسحب منظم الميزان برفق حتى يتوازن المقياس تماماً عند 150 جرام لتفتح الصندوق الحجري!",
            fontSize = 11.sp,
            color = Color.White.copy(alpha = 0.8f),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 12.dp)
        )

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = "المكيال الحالي بالجرام: ${spiceWeight} جرام",
            fontSize = 14.sp,
            color = if (spiceWeight == 150) Color(0xFFD4AF37) else Color.White,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        Slider(
            value = spiceWeight.toFloat(),
            onValueChange = { viewModel.adjustSpiceWeight(it.toInt()) },
            valueRange = 0f..300f,
            steps = 59, // 5 grams increments (0 to 300)
            colors = SliderDefaults.colors(
                thumbColor = Color(0xFFD4AF37),
                activeTrackColor = Color(0xFF1A5235)
            ),
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .testTag("spice_weight_slider")
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Sided gauges
        Row(
            modifier = Modifier.fillMaxWidth(0.9f),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(if (spiceWeight < 150) "👈 الكفة خفيفة" else if (spiceWeight > 150) "👈 الكفة ثقيلة" else "✅ متوازن", color = Color.Gray, fontSize = 10.sp)
            Text("هدف متوازن: 150 جرام", color = Color(0xFFD4AF37), fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(20.dp))

        if (balancedState) {
            Text("✅ توازن نحاسي أصيل! انفتحت القاعدة السرية للموازنة وفتحت الصندوق الحجري بنجاح!", color = Color(0xFFD4AF37), fontWeight = FontWeight.Bold, fontSize = 12.sp)
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = onSolved,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1A5235))
            ) {
                Text("شكراً كملت 👍", color = Color.White)
            }
        }
    }
}

// SUBPUZZLE VIEW COMPONENT 5: Grandma vault passcode
@Composable
fun GrandmaCodePuzzleView(
    viewModel: GameViewModel,
    onSolved: () -> Unit
) {
    val isSolved by viewModel.level2CodeSolved.collectAsStateWithLifecycle()
    var vaultCodeText by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "درب لالة المغلق مشفر ببرج معالجة عتيق. الرمز السري يمثل سنة انطلاق ثورة التحرير الكبرى المظفرة بالجزائر الفتية!",
            fontSize = 11.sp,
            color = Color.White.copy(alpha = 0.8f),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = vaultCodeText,
            onValueChange = { if (it.length <= 4) vaultCodeText = it },
            label = { Text("أدخل الأربعة أرقام التاريخية") },
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedBorderColor = Color(0xFFD4AF37),
                unfocusedBorderColor = Color.Gray
            ),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier
                .fillMaxWidth(0.8f)
                .testTag("grandma_code_entry")
        )

        Spacer(modifier = Modifier.height(14.dp))

        Button(
            onClick = { viewModel.submitLevel2GrandmaCode(vaultCodeText) },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1A5235)),
            modifier = Modifier.testTag("submit_grandma_code")
        ) {
            Text("فك الشفرة 🔓", color = Color.White, fontWeight = FontWeight.Bold)
        }

        if (isSolved) {
            Spacer(modifier = Modifier.height(14.dp))
            Text("✅ رنين ممتاز! فتح القفل ومنح المقاصف مفتاح مغلق!", color = Color(0xFFD4AF37), fontWeight = FontWeight.Bold, fontSize = 12.sp)
            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = onSolved,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1B4F72))
            ) {
                Text("مواصلة المغامرة 👍", color = Color.White)
            }
        }
    }
}

// SUBPUZZLE VIEW COMPONENT 6: Geographic map matching landmarks
@Composable
fun MapMonumentsPuzzleView(
    viewModel: GameViewModel,
    onSolved: () -> Unit
) {
    val matches by viewModel.level3Matches.collectAsStateWithLifecycle()
    val isSolved by viewModel.level3MapSolved.collectAsStateWithLifecycle()

    val monumentsList = listOf("مقام الشهيد", "جسر سيدي مسيد", "صومعة المنصورة", "قلعة سانتا كروز")

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "توزيع المعالم الأثرية لمدن الجزائر الجميلة على الخريطة لتفتح الدرج السري وتحصل على الترس النمساوي المتين!",
            fontSize = 11.sp,
            color = Color.White.copy(alpha = 0.8f),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 8.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Column(
            modifier = Modifier.fillMaxWidth(0.95f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Row Algiers
            MapMatchRow(
                cityNameAr = "العاصمة 🏰",
                cityNameEn = "Algiers",
                currentMatch = matches["Algiers"] ?: "",
                options = monumentsList,
                onMatchSelected = { viewModel.matchMonument("Algiers", it) }
            )

            // Row Constantine
            MapMatchRow(
                cityNameAr = "قسنطينة 🌉",
                cityNameEn = "Constantine",
                currentMatch = matches["Constantine"] ?: "",
                options = monumentsList,
                onMatchSelected = { viewModel.matchMonument("Constantine", it) }
            )

            // Row Tlemcen
            MapMatchRow(
                cityNameAr = "تلمسان 🕌",
                cityNameEn = "Tlemcen",
                currentMatch = matches["Tlemcen"] ?: "",
                options = monumentsList,
                onMatchSelected = { viewModel.matchMonument("Tlemcen", it) }
            )

            // Row Oran
            MapMatchRow(
                cityNameAr = "وهران الباهية 🏖️",
                cityNameEn = "Oran",
                currentMatch = matches["Oran"] ?: "",
                options = monumentsList,
                onMatchSelected = { viewModel.matchMonument("Oran", it) }
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        if (isSolved) {
            Text("✅ عبقرية جغرافية وتاريخية مثالية! سقط الترس الميكانيكي الذهبي من خلف الخارطة الكارتوغرافية!", color = Color(0xFFD4AF37), fontWeight = FontWeight.Bold, fontSize = 12.sp)
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = onSolved,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1A5235))
            ) {
                Text("إلى ساعة التذكر 👍", color = Color.White)
            }
        }
    }
}

@Composable
fun MapMatchRow(
    cityNameAr: String,
    cityNameEn: String,
    currentMatch: String,
    options: List<String>,
    onMatchSelected: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF1E272C).copy(alpha = 0.6f), RoundedCornerShape(10.dp))
            .border(1.dp, Color.Gray.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
            .padding(10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Option select columns
        Row(
            modifier = Modifier.weight(1.5f),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            options.forEach { opt ->
                val active = (currentMatch == opt)
                val bg = if (active) Color(0xFF1A5235) else Color(0xFF2E4053)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(6.dp))
                        .background(bg)
                        .clickable { onMatchSelected(opt) }
                        .padding(vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = opt.split(" ").lastOrNull() ?: opt,
                        color = Color.White,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        Spacer(modifier = Modifier.width(10.dp))

        Column(
            horizontalAlignment = Alignment.End,
            modifier = Modifier.weight(1f)
        ) {
            Text(cityNameAr, fontSize = 13.sp, color = Color.White, fontWeight = FontWeight.Bold)
            Text(cityNameEn, fontSize = 10.sp, color = Color.Gray)
        }
    }
}

// SUBPUZZLE VIEW COMPONENT 7: Clock hands alignment with number dials
@Composable
fun ClockTargetPuzzleView(
    viewModel: GameViewModel,
    onSolved: () -> Unit
) {
    val clockValue by viewModel.level3ClockValue.collectAsStateWithLifecycle()
    val isSolved by viewModel.level3ClockSolved.collectAsStateWithLifecycle()
    var clockText by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "الساعة النحاسية الضخمة تدور تروسها الميكانيكية الآن بامتياز. اضبط الساعة بدقة عند الأرقام اللفظية المجيدة التي ترمز لإنطلاقة جبهة التحرير الوطنية وبدء الثورة الجزائرية!",
            fontSize = 11.sp,
            color = Color.White.copy(alpha = 0.8f),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 8.dp)
        )

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = "الرقم المنقوش حالياً: $clockValue",
            fontSize = 20.sp,
            color = Color(0xFFD4AF37),
            fontWeight = FontWeight.ExtraBold
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = clockText,
            onValueChange = { if (it.length <= 4) clockText = it },
            label = { Text("أدخل الأرقام الأربعة الزمنية") },
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedBorderColor = Color(0xFFD4AF37),
                unfocusedBorderColor = Color.Gray
            ),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier
                .fillMaxWidth(0.8f)
                .testTag("clock_time_entry")
        )

        Spacer(modifier = Modifier.height(14.dp))

        Button(
            onClick = { viewModel.setClockTime(clockText) },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1A5235)),
            modifier = Modifier.testTag("submit_clock_time")
        ) {
            Text("دوزنة عقارب الزمن ⏱️", color = Color.White, fontWeight = FontWeight.Bold)
        }

        if (isSolved) {
            Spacer(modifier = Modifier.height(14.dp))
            Text("✅ مذهل! انفتح مخبأ سري خلف ترس الساعة وكشف عن: مفتاح الشهب الياقوتي لمدخل الحُّرية الفسيح!", color = Color(0xFFD4AF37), fontWeight = FontWeight.Bold, fontSize = 12.sp)
            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = onSolved,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1B4F72))
            ) {
                Text("إلى البوابة الكبرى للهروب 👍", color = Color.White)
            }
        }
    }
}

// SUBPUZZLE VIEW COMPONENT 8: Parchment roll inspection viewer
@Composable
fun ParchmentInspectPuzzleView(
    viewModel: GameViewModel
) {
    val isInspected by viewModel.isParchmentInspected.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "مخطوط أثري عتيق ومكتوب بحبر دقيق وغامض يحكي قصة الساحة القديمة والهروب التاريخي. لقراءتها بذكاء، اختر 'العدسة المكبرة العتيقة' من جعبتك ثم تفحصها!",
            fontSize = 11.sp,
            color = Color.White.copy(alpha = 0.8f),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(14.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .height(140.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFFEAF2F8))
                .border(1.dp, Color(0xFFE59866), RoundedCornerShape(12.dp))
                .clickable { viewModel.inspectParchment() }
                .testTag("parchment_touch_box"),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(14.dp)
            ) {
                if (isInspected) {
                    Text(
                        text = "« ... وتتحرك عقارب المعركة في الساعة الجدارية الكبرى بقوة، إن أسرار الكنز المحفوظ تنجلي فقط حين تضبط ذراع السنة العظمى للثورة الكبرى والتحرر الخالد (1954)... »",
                        color = Color(0xFF1B4F72),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Right,
                        style = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Rtl)
                    )
                } else {
                    Text("🔍 المس المخطوط بالعدسة المقربة لقراءته...", color = Color.Gray, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("📜 المخطوط العثماني العتيق", color = Color(0xFF8E44AD), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// BORDERS UTILS
fun BorderIndicatorGold(): BorderStroke = BorderStroke(2.dp, CasbahCopperAccent)
fun BorderIndicatorLight(): BorderStroke = BorderStroke(1.dp, CasbahMutedBrown)
