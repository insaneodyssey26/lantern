package com.masum.lantern.feature.control

import android.app.Activity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.rounded.DragHandle
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.graphics.drawable.toBitmap
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.Dns
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.PauseCircleFilled
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Storage
import com.masum.lantern.feature.control.pause.PauseProtectionBottomSheet
import com.masum.lantern.feature.settings.benchmark.DnsBenchmarkBottomSheet
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilledTonalToggleButton
import androidx.compose.material3.FilledTonalToggleButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SplitButtonDefaults
import androidx.compose.material3.SplitButtonLayout
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.material3.SheetValue
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.PopupProperties
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import com.masum.lantern.feature.whatsnew.WhatsNewContent
import kotlinx.coroutines.launch
import com.masum.lantern.core.ui.components.LanternHero
import com.masum.lantern.core.ui.components.SpotlightStep
import com.masum.lantern.core.ui.components.SpotlightTourOverlay
import com.masum.lantern.core.ui.haptics.rememberLanternHaptics
import com.masum.lantern.core.ui.theme.LanternAmber
import com.masum.lantern.domain.model.MonitoringState
import com.masum.lantern.feature.util.formatDuration

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ControlScreen(
    onSettingsClick: () -> Unit,
    onNavigateToTraffic: (String) -> Unit = {},
    onNavigateToInsights: () -> Unit = {},
    onNavigateToAppInsights: (String) -> Unit = {},
    onNavigateToDomainRules: () -> Unit = {},
    viewModel: ControlViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val activeSession = uiState.monitoringState as? MonitoringState.Active
    val isActive = activeSession != null
    val haptics = rememberLanternHaptics()
    val scope = rememberCoroutineScope()
    val whatsNewSheetState = rememberBottomSheetState(initialValue = SheetValue.Hidden)
    var showBenchmarkSheet by remember { mutableStateOf(false) }
    var showArrangeSheet by remember { mutableStateOf(false) }
    val benchmarkSheetState = rememberBottomSheetState(initialValue = SheetValue.Hidden)
    var showPauseSheet by remember { mutableStateOf(false) }
    val pauseSheetState = rememberBottomSheetState(initialValue = SheetValue.Hidden)
    var currentTimeMs by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(activeSession?.isPaused) {
        if (activeSession?.isPaused == true) {
            while (true) {
                currentTimeMs = System.currentTimeMillis()
                delay(1000)
            }
        }
    }

    var shieldRect by remember { mutableStateOf<Rect?>(null) }
    var snapshotRect by remember { mutableStateOf<Rect?>(null) }
    var currentTourStepIndex by remember { mutableIntStateOf(0) }

    val tourSteps = listOf(
        SpotlightStep(
            title = "Tap to Protect",
            description = "Tap the shield anytime to turn on protection and block ads & trackers on your phone.",
            targetRect = shieldRect,
            isBottomTarget = false
        ),
        SpotlightStep(
            title = "Protection Summary",
            description = "See how many trackers were blocked today and customize protection anytime in Settings.",
            targetRect = snapshotRect,
            isBottomTarget = false
        )
    )

    val consentLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) viewModel.onConsentGranted()
        else viewModel.onConsentDismissed()
    }

    LaunchedEffect(uiState.pendingConsentIntent) {
        uiState.pendingConsentIntent?.let { consentLauncher.launch(it) }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Lantern",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.75).sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                },
                actions = {
                    val shareContext = LocalContext.current
                    val shareColors = MaterialTheme.colorScheme
                    FilledTonalIconButton(
                        onClick = {
                            haptics.tap()
                            val pct = if (uiState.totalQueries > 0) ((uiState.trackerQueries * 100f) / uiState.totalQueries).toInt() else 0
                            com.masum.lantern.feature.stats.StatsShareHelper.shareStatsImage(
                                context = shareContext,
                                totalQueries = uiState.totalQueries,
                                blockedQueries = uiState.blockedQueries,
                                trackerPercentage = pct,
                                topApps = uiState.topTrackedApps.map { it.second to it.third },
                                bgColor = shareColors.background.toArgb(),
                                cardColor = shareColors.surfaceContainer.toArgb(),
                                rowColor = shareColors.surfaceContainerHigh.toArgb(),
                                primaryColor = shareColors.primary.toArgb(),
                                primaryContainerColor = shareColors.primaryContainer.toArgb(),
                                onPrimaryContainerColor = shareColors.onPrimaryContainer.toArgb(),
                                onSurfaceColor = shareColors.onSurface.toArgb(),
                                onSurfaceVariantColor = shareColors.onSurfaceVariant.toArgb(),
                                errorColor = shareColors.error.toArgb()
                            )
                        },
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                        ),
                        modifier = Modifier
                            .padding(end = 6.dp)
                            .size(38.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = "Share Summary",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    FilledTonalIconButton(
                        onClick = {
                            haptics.tap()
                            showArrangeSheet = true
                        },
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                        ),
                        modifier = Modifier
                            .padding(end = 6.dp)
                            .size(38.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = "Arrange Home",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    FilledTonalIconButton(
                        onClick = {
                            haptics.tap()
                            onSettingsClick()
                        },
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                        ),
                        modifier = Modifier
                            .padding(end = 12.dp)
                            .size(38.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = "Settings",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 4.dp,
                bottom = 96.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Box(modifier = Modifier.onGloballyPositioned { coordinates ->
                    shieldRect = coordinates.boundsInRoot()
                }) {
                    val isPaused = activeSession?.isPaused == true
                    val pauseUntil = activeSession?.pauseUntilTimestamp
                    val remainingSecs = if (isPaused && pauseUntil != null) {
                        ((pauseUntil - currentTimeMs) / 1000).coerceAtLeast(0)
                    } else null

                    LanternHero(
                        isActive = isActive,
                        onToggle = { viewModel.onToggleClick() },
                        isBlockingEnabled = uiState.isBlockingEnabled,
                        isPaused = isPaused,
                        remainingPauseSeconds = remainingSecs,
                        onPauseClick = {
                            showPauseSheet = true
                        },
                        onResumeClick = { viewModel.resumeProtection() },
                        onPresetSelected = { preset ->
                            when (preset) {
                                "blocking" -> viewModel.setBlockingEnabled(true)
                                "audit" -> viewModel.setBlockingEnabled(false)
                            }
                        }
                    )
                }
            }

            uiState.homeCardOrder.forEach { cardId ->
                when (cardId) {
                    "activity" -> {
            item {
                Text(
                    text = "Today's Activity",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(start = 4.dp, top = 4.dp)
                )
            }
            item {
                val cleanQueries = (uiState.totalQueries - uiState.trackerQueries).coerceAtLeast(0)
                val animatedTotal by animateIntAsState(
                    targetValue = uiState.totalQueries,
                    animationSpec = tween(450),
                    label = "animatedTotal"
                )
                val animatedTrackers by animateIntAsState(
                    targetValue = uiState.trackerQueries,
                    animationSpec = tween(450),
                    label = "animatedTrackers"
                )
                val animatedClean by animateIntAsState(
                    targetValue = cleanQueries,
                    animationSpec = tween(450),
                    label = "animatedClean"
                )
                val trackerPercent = if (uiState.totalQueries > 0) ((uiState.trackerQueries * 100f) / uiState.totalQueries).toInt() else 0
                val total = uiState.totalQueries.coerceAtLeast(1)
                val trackerRatio by animateFloatAsState(
                    targetValue = if (uiState.totalQueries > 0) (uiState.trackerQueries.toFloat() / total).coerceIn(0f, 1f) else 0f,
                    animationSpec = spring(stiffness = Spring.StiffnessLow),
                    label = "trackerRatio"
                )
                val accentColor = when {
                    trackerPercent <= 15 -> androidx.compose.ui.graphics.Color(0xFF16A34A)
                    trackerPercent <= 40 -> androidx.compose.ui.graphics.Color(0xFFEAB308)
                    trackerPercent <= 70 -> androidx.compose.ui.graphics.Color(0xFFF97316)
                    else -> MaterialTheme.colorScheme.error
                }

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = animatedTotal.toString(),
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = accentColor.copy(alpha = 0.14f)
                                ) {
                                    Text(
                                        text = if (uiState.isBlockingEnabled) "$trackerPercent% blocked" else "$trackerPercent% trackers",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = accentColor,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }

                        var selectedBarIndex by remember { mutableStateOf<Int?>(null) }
                        val barItems = listOf(
                            Triple(
                                "Clean",
                                if (uiState.totalQueries > 0) (cleanQueries.toFloat() / total).coerceIn(0.2f, 1f) else 0.2f,
                                "$animatedClean safe requests allowed today"
                            ),
                            Triple(
                                if (uiState.isBlockingEnabled) "Blocked" else "Trackers",
                                if (uiState.totalQueries > 0) (uiState.trackerQueries.toFloat() / total).coerceIn(0.2f, 1f) else 0.2f,
                                "$animatedTrackers trackers ${if (uiState.isBlockingEnabled) "blocked" else "logged"} ($trackerPercent% of traffic)"
                            ),
                            Triple(
                                "Rules",
                                if (uiState.blocklistCount > 0) 0.72f else 0.2f,
                                "${uiState.blocklistCount} active filter rules loaded"
                            ),
                            Triple(
                                "Total",
                                if (uiState.totalQueries > 0) 1f else 0.2f,
                                "$animatedTotal total DNS requests today"
                            )
                        )
                        val barColors = listOf(
                            MaterialTheme.colorScheme.primary,
                            accentColor,
                            MaterialTheme.colorScheme.tertiary,
                            MaterialTheme.colorScheme.secondary
                        )

                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(84.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.Bottom
                            ) {
                                barItems.forEachIndexed { idx, (label, fraction, _) ->
                                    val isSelected = selectedBarIndex == idx
                                    val barColor = barColors[idx]
                                    val animatedFraction by animateFloatAsState(
                                        targetValue = fraction,
                                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                                        label = "barFraction_$idx"
                                    )
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxHeight()
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable(
                                                interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                                                indication = null
                                            ) {
                                                haptics.tap()
                                                selectedBarIndex = if (isSelected) null else idx
                                            },
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Bottom
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .weight(1f),
                                            contentAlignment = Alignment.BottomCenter
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .fillMaxHeight(animatedFraction)
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .background(
                                                        if (isSelected) barColor
                                                        else barColor.copy(alpha = 0.28f)
                                                    )
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isSelected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }

                            var lastDetailText by remember { mutableStateOf("") }
                            selectedBarIndex?.let { idx ->
                                barItems.getOrNull(idx)?.third?.let { lastDetailText = it }
                            }
                            AnimatedVisibility(visible = selectedBarIndex != null) {
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 12.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerHigh
                                ) {
                                    Text(
                                        text = lastDetailText,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        haptics.tap()
                                        onNavigateToTraffic("Trackers")
                                    }
                                    .padding(vertical = 4.dp)
                            ) {
                                Text(
                                    text = if (uiState.isBlockingEnabled) "Blocked" else "Trackers",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = animatedTrackers.toString(),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        haptics.tap()
                                        onNavigateToTraffic("Clean")
                                    }
                                    .padding(vertical = 4.dp)
                            ) {
                                Text(
                                    text = "Clean",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = animatedClean.toString(),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        haptics.tap()
                                        onNavigateToDomainRules()
                                    }
                                    .padding(vertical = 4.dp)
                            ) {
                                Text(
                                    text = "Filter Rules",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = uiState.blocklistCount.toString(),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
                    }
                    "health" -> {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Shield,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = when (uiState.dnsProtocol) {
                                    "DOH" -> "Encrypted (HTTPS)"
                                    "DOT" -> "Encrypted (TLS)"
                                    else -> "Standard DNS"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Text(
                            text = "${uiState.blocklistCount} rules active",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
                    }
                    "top_apps" -> {
            if (uiState.topTrackedApps.isNotEmpty()) {
                item {
                    var topAppsExpanded by remember { mutableStateOf(true) }
                    val topAppsArrowRotation by animateFloatAsState(
                        targetValue = if (topAppsExpanded) 180f else 0f,
                        label = "topAppsArrowRotation"
                    )
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        haptics.tap()
                                        topAppsExpanded = !topAppsExpanded
                                    },
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Top Tracked Apps",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Icon(
                                    imageVector = Icons.Rounded.KeyboardArrowDown,
                                    contentDescription = "Toggle Top Tracked Apps",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.graphicsLayer { rotationZ = topAppsArrowRotation }
                                )
                            }
                            AnimatedVisibility(visible = topAppsExpanded) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 12.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    val pm = LocalContext.current.packageManager
                                    uiState.topTrackedApps.take(3).forEach { (pkg, appName, count) ->
                                        val iconBitmap = remember(pkg) {
                                            runCatching {
                                                pm.getApplicationIcon(pkg).toBitmap(64, 64).asImageBitmap()
                                            }.getOrNull()
                                        }
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(12.dp))
                                                .clickable {
                                                    haptics.tap()
                                                    onNavigateToAppInsights(pkg)
                                                }
                                                .padding(vertical = 4.dp, horizontal = 4.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                modifier = Modifier.weight(1f),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                if (iconBitmap != null) {
                                                    androidx.compose.foundation.Image(
                                                        bitmap = iconBitmap,
                                                        contentDescription = null,
                                                        modifier = Modifier
                                                            .size(28.dp)
                                                            .clip(CircleShape)
                                                    )
                                                }
                                                Text(
                                                    text = appName,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                            }
                                            Text(
                                                text = count.toString(),
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.error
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
                    "quick_actions" -> {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    haptics.tap()
                                    onNavigateToDomainRules()
                                }
                                .padding(horizontal = 20.dp, vertical = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Custom Rules",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Allow or block specific domains",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 20.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    haptics.tap()
                                    showBenchmarkSheet = true
                                    scope.launch { benchmarkSheetState.show() }
                                }
                                .padding(horizontal = 20.dp, vertical = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Speed Test",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Find fastest DNS",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
                    }
                    "advanced" -> {
            item {
                Box(modifier = Modifier.onGloballyPositioned { coordinates ->
                    snapshotRect = coordinates.boundsInRoot()
                }) {
                    QuickSecuritySnapshot(
                        upstreamDns = uiState.upstreamDns,
                        isBlockingEnabled = uiState.isBlockingEnabled,
                        isActive = isActive,
                        onSelectDns = { dns ->
                            viewModel.setUpstreamDns(dns)
                        },
                        onSelectBlockingEnabled = { enabled ->
                            viewModel.setBlockingEnabled(enabled)
                        },
                        onOpenBenchmark = {
                            showBenchmarkSheet = true
                            scope.launch { benchmarkSheetState.show() }
                        }
                    )
                }
            }
                    }
                }
            }


            item {
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }

    if (!uiState.isFeatureGuideCompleted && currentTourStepIndex < tourSteps.size) {
        SpotlightTourOverlay(
            step = tourSteps[currentTourStepIndex],
            stepIndex = currentTourStepIndex,
            totalSteps = tourSteps.size,
            onNext = {
                if (currentTourStepIndex < tourSteps.size - 1) {
                    currentTourStepIndex++
                } else {
                    viewModel.completeFeatureGuide()
                }
            },
            onSkip = {
                viewModel.completeFeatureGuide()
            }
        )
    }

    if (uiState.showWhatsNewSheet) {
        ModalBottomSheet(
            onDismissRequest = {
                viewModel.dismissWhatsNew()
            },
            sheetState = whatsNewSheetState,
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ) {
        val dialogView = androidx.compose.ui.platform.LocalView.current
        androidx.compose.runtime.SideEffect {
            (dialogView.parent as? androidx.compose.ui.window.DialogWindowProvider)?.window?.addFlags(
                android.view.WindowManager.LayoutParams.FLAG_ALT_FOCUSABLE_IM
            )
        }
            WhatsNewContent(
                onDismiss = {
                    scope.launch {
                        whatsNewSheetState.hide()
                        viewModel.dismissWhatsNew()
                    }
                }
            )
        }
    }

    if (showArrangeSheet) {
        val arrangeSheetState = androidx.compose.material3.rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showArrangeSheet = false },
            sheetState = arrangeSheetState,
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ) {
            val dialogView = LocalView.current
            SideEffect {
                (dialogView.parent as? androidx.compose.ui.window.DialogWindowProvider)?.window?.addFlags(
                    android.view.WindowManager.LayoutParams.FLAG_ALT_FOCUSABLE_IM
                )
            }
            val labels = mapOf(
                "activity" to "Today's Activity",
                "health" to "Protection Health",
                "top_apps" to "Top Tracked Apps",
                "quick_actions" to "Custom Rules & Speed Test",
                "advanced" to "Advanced"
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Arrange Home",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    TextButton(
                        onClick = {
                            haptics.tap()
                            viewModel.setHomeCardOrder(listOf("activity", "health", "top_apps", "quick_actions", "advanced"))
                        }
                    ) {
                        Text("Reset")
                    }
                }
                androidx.compose.foundation.lazy.LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(
                        items = uiState.homeCardOrder,
                        key = { it }
                    ) { id ->
                        val idx = uiState.homeCardOrder.indexOf(id)
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .animateItem(),
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    var dragAccumulator by remember(id) { mutableStateOf(0f) }
                                    val currentIdx by androidx.compose.runtime.rememberUpdatedState(idx)
                                    val currentOrder by androidx.compose.runtime.rememberUpdatedState(uiState.homeCardOrder)
                                    Icon(
                                        imageVector = Icons.Rounded.DragHandle,
                                        contentDescription = "Reorder",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier
                                            .size(22.dp)
                                            .pointerInput(id) {
                                                detectVerticalDragGestures(
                                                    onDragStart = { dragAccumulator = 0f },
                                                    onVerticalDrag = { change, dragAmount ->
                                                        change.consume()
                                                        dragAccumulator += dragAmount
                                                        val i = currentIdx
                                                        val order = currentOrder
                                                        if (dragAccumulator > 70f && i in 0 until order.lastIndex) {
                                                            dragAccumulator = 0f
                                                            haptics.tap()
                                                            val mutable = order.toMutableList()
                                                            val moved = mutable.removeAt(i)
                                                            mutable.add(i + 1, moved)
                                                            viewModel.setHomeCardOrder(mutable)
                                                        } else if (dragAccumulator < -70f && i > 0) {
                                                            dragAccumulator = 0f
                                                            haptics.tap()
                                                            val mutable = order.toMutableList()
                                                            val moved = mutable.removeAt(i)
                                                            mutable.add(i - 1, moved)
                                                            viewModel.setHomeCardOrder(mutable)
                                                        }
                                                    }
                                                )
                                            }
                                    )
                                    Text(
                                        text = labels[id] ?: id,
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                    IconButton(
                                        onClick = {
                                            if (idx > 0) {
                                                haptics.tap()
                                                val mutable = uiState.homeCardOrder.toMutableList()
                                                val item = mutable.removeAt(idx)
                                                mutable.add(idx - 1, item)
                                                viewModel.setHomeCardOrder(mutable)
                                            }
                                        },
                                        enabled = idx > 0
                                    ) {
                                        Icon(Icons.Rounded.KeyboardArrowUp, contentDescription = "Move Up")
                                    }
                                    IconButton(
                                        onClick = {
                                            if (idx < uiState.homeCardOrder.lastIndex) {
                                                haptics.tap()
                                                val mutable = uiState.homeCardOrder.toMutableList()
                                                val item = mutable.removeAt(idx)
                                                mutable.add(idx + 1, item)
                                                viewModel.setHomeCardOrder(mutable)
                                            }
                                        },
                                        enabled = idx < uiState.homeCardOrder.lastIndex
                                    ) {
                                        Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Move Down")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showBenchmarkSheet) {
        DnsBenchmarkBottomSheet(
            onDismiss = {
                scope.launch {
                    benchmarkSheetState.hide()
                    showBenchmarkSheet = false
                }
            },
            items = uiState.benchmarkResults,
            isBenchmarking = uiState.isBenchmarking,
            activeDns = uiState.upstreamDns,
            dnsProtocol = uiState.dnsProtocol,
            onRunBenchmark = { viewModel.runBenchmark(uiState.dnsProtocol) },
            onApplyDns = { ip -> viewModel.setUpstreamDns(ip) },
            sheetState = benchmarkSheetState
        )
    }

    if (showPauseSheet) {
        PauseProtectionBottomSheet(
            onDismiss = {
                scope.launch {
                    pauseSheetState.hide()
                    showPauseSheet = false
                }
            },
            onSelectDuration = { durationMs ->
                viewModel.pauseProtection(durationMs)
            },
            sheetState = pauseSheetState
        )
    }
}
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ExpressiveLivePulseStrip(
    startedAt: Long,
    totalQueries: Int,
    isPaused: Boolean = false,
    pauseUntil: Long? = null,
    currentTimeMs: Long = System.currentTimeMillis()
) {
    val activeColor = if (isPaused) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(activeColor)
                    )
                    Text(
                        text = if (isPaused) "Protection Paused" else "Live Protection Active",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = activeColor
                    )
                }
                Text(
                    text = if (isPaused && pauseUntil != null) {
                        val remainingSecs = ((pauseUntil - currentTimeMs) / 1000).coerceAtLeast(0)
                        val m = remainingSecs / 60
                        val s = remainingSecs % 60
                        String.format("%02d:%02d remaining", m, s)
                    } else {
                        formatDuration(startedAt, currentTimeMs)
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            LinearProgressIndicator(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .clip(CircleShape),
                color = activeColor,
                trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (isPaused) "Transparent pass-through active" else "Inspecting on-device traffic",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "$totalQueries processed",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
private fun ExpressiveSegmentedMetrics(
    totalQueries: Int,
    trackerQueries: Int,
    blockedQueries: Int,
    blocklistCount: Int,
    isBlockingEnabled: Boolean,
    onBlockedClick: () -> Unit = {},
    onCleanClick: () -> Unit = {},
    onTotalAuditedClick: () -> Unit = {},
    onRulesetClick: () -> Unit = {}
) {
    val cleanQueries = (totalQueries - trackerQueries).coerceAtLeast(0)
    val auditedQueries = (trackerQueries - blockedQueries).coerceAtLeast(0)

    val (tileTitle, tileCount, tileLabel, tileIcon, showSplitPills) = when {
        blockedQueries > 0 && auditedQueries == 0 -> Quintuple(
            "Blocked Trackers",
            blockedQueries.toString(),
            "Threats silenced",
            Icons.Rounded.Block,
            false
        )
        blockedQueries == 0 && auditedQueries > 0 -> Quintuple(
            "Trackers Detected",
            auditedQueries.toString(),
            "Logged only",
            Icons.Rounded.Shield,
            false
        )
        blockedQueries > 0 && auditedQueries > 0 -> Quintuple(
            "Trackers Handled",
            trackerQueries.toString(),
            "",
            Icons.Rounded.Block,
            true
        )
        isBlockingEnabled -> Quintuple(
            "Blocked Trackers",
            "0",
            "Threats silenced",
            Icons.Rounded.Block,
            false
        )
        else -> Quintuple(
            "Trackers Detected",
            "0",
            "Logged only",
            Icons.Rounded.Shield,
            false
        )
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            MetricTile(
                title = tileTitle,
                count = tileCount,
                label = tileLabel,
                icon = tileIcon,
                containerColor = MaterialTheme.colorScheme.errorContainer,
                contentColor = MaterialTheme.colorScheme.onErrorContainer,
                onClick = onBlockedClick,
                modifier = Modifier.weight(1f),
                customBottomContent = if (showSplitPills) {
                    {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ExpressiveSubPill(
                                label = "$blockedQueries blocked",
                                contentColor = MaterialTheme.colorScheme.onErrorContainer,
                                containerColor = MaterialTheme.colorScheme.error.copy(alpha = 0.15f)
                            )
                            ExpressiveSubPill(
                                label = "$auditedQueries audited",
                                contentColor = MaterialTheme.colorScheme.onErrorContainer,
                                containerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
                            )
                        }
                    }
                } else null
            )

            MetricTile(
                title = "Clean Requests",
                count = cleanQueries.toString(),
                label = "Resolved safely",
                icon = Icons.Rounded.CheckCircleOutline,
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                onClick = onCleanClick,
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            MetricTile(
                title = "Logged Only",
                count = totalQueries.toString(),
                label = "Network inquiries",
                icon = Icons.Rounded.Speed,
                containerColor = MaterialTheme.colorScheme.surfaceContainer,
                contentColor = MaterialTheme.colorScheme.onSurface,
                onClick = onTotalAuditedClick,
                modifier = Modifier.weight(1f)
            )

            MetricTile(
                title = "Ruleset Engine",
                count = blocklistCount.formatCount(),
                label = "Trie domain filters",
                icon = Icons.Rounded.Dns,
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                contentColor = MaterialTheme.colorScheme.onSurface,
                onClick = onRulesetClick,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun MetricTile(
    title: String,
    count: String,
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
    customBottomContent: (@Composable () -> Unit)? = null
) {
    Card(
        onClick = onClick,
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = containerColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    color = contentColor.copy(alpha = 0.8f),
                    fontWeight = FontWeight.Medium
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = contentColor.copy(alpha = 0.7f),
                        modifier = Modifier.size(17.dp)
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = null,
                        tint = contentColor.copy(alpha = 0.4f),
                        modifier = Modifier.size(15.dp)
                    )
                }
            }

            Text(
                text = count,
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = contentColor
            )

            if (customBottomContent != null) {
                customBottomContent()
            } else {
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodySmall,
                    color = contentColor.copy(alpha = 0.7f)
                )
            }
        }
    }
}

@Composable
private fun ExpressiveSubPill(
    label: String,
    contentColor: Color,
    containerColor: Color
) {
    Box(
        modifier = Modifier
            .clip(MaterialTheme.shapes.extraSmall)
            .background(containerColor)
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = contentColor
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun QuickSecuritySnapshot(
    upstreamDns: String,
    isBlockingEnabled: Boolean,
    isActive: Boolean,
    onSelectDns: (String) -> Unit = {},
    onSelectBlockingEnabled: (Boolean) -> Unit = {},
    onOpenBenchmark: () -> Unit = {}
) {
    val haptics = rememberLanternHaptics()
    var dnsExpanded by remember { mutableStateOf(false) }
    val lastDnsDismissTime = remember { androidx.compose.runtime.mutableLongStateOf(0L) }
    var modeExpanded by remember { mutableStateOf(false) }
    var showBlockingInfoDialog by remember { mutableStateOf(false) }
    var advancedExpanded by remember { mutableStateOf(false) }

    val dnsName = when (upstreamDns) {
        "1.1.1.1" -> "Cloudflare"
        "9.9.9.9" -> "Quad9"
        "8.8.8.8" -> "Google"
        "94.140.14.14" -> "AdGuard"
        else -> upstreamDns
    }

    val dnsArrowRotation by animateFloatAsState(
        targetValue = if (dnsExpanded) 180f else 0f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "dnsArrowRotation"
    )

    val modeArrowRotation by animateFloatAsState(
        targetValue = if (modeExpanded) 180f else 0f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "modeArrowRotation"
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    haptics.tap()
                    advancedExpanded = !advancedExpanded
                }
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Advanced",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "$dnsName · ${if (isBlockingEnabled) "Blocking ads & trackers" else "Log only"}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = Icons.Rounded.KeyboardArrowDown,
                contentDescription = "Toggle Advanced",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.graphicsLayer { rotationZ = if (advancedExpanded) 180f else 0f }
            )
        }
        AnimatedVisibility(visible = advancedExpanded) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier
                        .clip(MaterialTheme.shapes.small)
                        .clickable {
                            haptics.tap()
                            onOpenBenchmark()
                        },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceContainerHighest),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Dns,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "DNS Provider",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = upstreamDns,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Box {
                    SplitButtonLayout(
                        leadingButton = {
                            SplitButtonDefaults.TonalLeadingButton(
                                onClick = {
                                    haptics.tap()
                                    dnsExpanded = !dnsExpanded
                                }
                            ) {
                                Text(
                                    text = dnsName,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1
                                )
                            }
                        },
                        trailingButton = {
                            SplitButtonDefaults.TonalTrailingButton(
                                checked = dnsExpanded,
                                onCheckedChange = {
                                    haptics.tap()
                                    if (System.currentTimeMillis() - lastDnsDismissTime.longValue > 200L) {
                                        dnsExpanded = it
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.KeyboardArrowDown,
                                    contentDescription = "Choose DNS Resolver",
                                    modifier = Modifier
                                        .size(SplitButtonDefaults.TrailingIconSize)
                                        .graphicsLayer { rotationZ = dnsArrowRotation }
                                )
                            }
                        }
                    )

                    DropdownMenu(
                        expanded = dnsExpanded,
                        onDismissRequest = {
                            lastDnsDismissTime.longValue = System.currentTimeMillis()
                            dnsExpanded = false
                        },
                        properties = PopupProperties(focusable = false),
                        shape = MaterialTheme.shapes.large,
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                    ) {
                        val dnsOptions = listOf(
                            Pair("Cloudflare", "1.1.1.1"),
                            Pair("Quad9", "9.9.9.9"),
                            Pair("Google", "8.8.8.8"),
                            Pair("AdGuard", "94.140.14.14")
                        )

                        dnsOptions.forEach { (name, ip) ->
                            val isSelected = upstreamDns == ip
                            DropdownMenuItem(
                                text = {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = name,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "($ip)",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                },
                                trailingIcon = if (isSelected) {
                                    {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = "Selected",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                } else null,
                                onClick = {
                                    haptics.heavy()
                                    onSelectDns(ip)
                                    dnsExpanded = false
                                }
                            )
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .height(1.dp)
                                .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                        )

                        DropdownMenuItem(
                            text = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "Test Resolver Speeds...",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Speed,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            onClick = {
                                haptics.tap()
                                dnsExpanded = false
                                onOpenBenchmark()
                            }
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceContainerHighest),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isBlockingEnabled) Icons.Rounded.Shield else Icons.Rounded.Security,
                            contentDescription = null,
                            tint = if (isBlockingEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f, fill = false)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Protection Mode",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            if (isBlockingEnabled) {
                                IconButton(
                                    onClick = {
                                        haptics.tap()
                                        showBlockingInfoDialog = true
                                    },
                                    modifier = Modifier.size(20.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Info,
                                        contentDescription = "Block Mode Information",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                            }
                        }
                        Text(
                            text = if (isBlockingEnabled) "Block ads & trackers" else "Log only (no blocking)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween)
                ) {
                    val modeOptions = listOf(
                        Triple(true, "Block", Icons.Rounded.Shield),
                        Triple(false, "Audit", Icons.Rounded.Security)
                    )
                    modeOptions.forEachIndexed { index, (enabled, label, icon) ->
                        val isSelected = isBlockingEnabled == enabled
                        val shapes = when (index) {
                            0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                            else -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                        }
                        FilledTonalToggleButton(
                            checked = isSelected,
                            onCheckedChange = {
                                if (it && !isSelected) {
                                    haptics.toggle()
                                    onSelectBlockingEnabled(enabled)
                                }
                            },
                            shapes = shapes,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            colors = FilledTonalToggleButtonDefaults.colors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                checkedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                checkedContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = label,
                                maxLines = 1,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                            )
                        }
                    }
                }
            }
        }
        }
    }

    if (showBlockingInfoDialog) {
        AlertDialog(
            onDismissRequest = { showBlockingInfoDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Rounded.Shield,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp)
                )
            },
            title = {
                Text(
                    text = "Active Protection Mode",
                    fontWeight = FontWeight.SemiBold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Lantern blocks ads and trackers on your phone before they can connect.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Because some websites and apps bundle functional features (such as shopping cashback, promotional checkout links, or login verification) with tracker domains, active blocking may occasionally prevent them from loading.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "If an app misbehaves, you can temporarily pause protection for 5m, 15m, or 1h, or bypass the app entirely under Settings → App Whitelist.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        haptics.tap()
                        showBlockingInfoDialog = false
                    }
                ) {
                    Text("Got it")
                }
            }
        )
    }
}

@Composable
private fun PrivateDnsExpressiveWarning(
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .clickable(onClick = onClick),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.error),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Info,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onError,
                    modifier = Modifier.size(20.dp)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Android Private DNS Active",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Android's Private DNS is turned on, which bypasses Lantern. Turn it off in Android Settings so Lantern can protect all apps.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.85f)
                )
            }
        }
    }
}

private data class Quintuple<A, B, C, D, E>(
    val first: A,
    val second: B,
    val third: C,
    val fourth: D,
    val fifth: E
)

private fun Int.formatCount(): String = when {
    this >= 1_000_000 -> "${this / 1_000_000}M"
    this >= 1_000 -> "${this / 1_000}k"
    else -> toString()
}
