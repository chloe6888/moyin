package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.BookmarkAdded
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PlayCircleOutline
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.RecordVoiceOver
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.model.CharDiagnostic
import com.example.data.model.DiagnosticStatus
import com.example.data.model.PracticeItem
import com.example.data.model.PronunciationEvaluation
import com.example.ui.StudioPhase
import com.example.ui.StudioUiState
import com.example.ui.components.InkWaveformVisualizer
import com.example.ui.components.InteractiveArticulationCard
import com.example.ui.components.SampleModeNoticeBanner
import com.example.ui.components.ScoreRingBadge
import com.example.ui.components.VermilionSealStamp
import com.example.ui.theme.InkSerifFontFamily
import com.example.ui.theme.OchreAmber

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PracticeStudioScreen(
    state: StudioUiState,
    isSpeakingDemo: Boolean,
    isPlayingUserAudio: Boolean,
    ttsNotice: String?,
    onBack: () -> Unit,
    onToggleSpeed: (Boolean) -> Unit,
    onPlayStandardDemo: () -> Unit,
    onPlayUserRecording: () -> Unit,
    onStartRecording: () -> Unit,
    onStopRecording: () -> Unit,
    onSelectChar: (Int) -> Unit,
    onAddToMistakes: () -> Unit,
    onToggleInlineGuideSheet: (Boolean) -> Unit,
    onNextItem: () -> Unit
) {
    val item = state.activeItem ?: return
    val context = LocalContext.current

    BackHandler(onBack = onBack)

    var hasMicPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var permissionDeniedNotice by remember { mutableStateOf(false) }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasMicPermission = granted
        permissionDeniedNotice = !granted
        if (granted) {
            onStartRecording()
        }
    }

    var sheetShowConfused by remember(item.id) { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = if (state.activeChallengeStage != null) {
                                "今日闯关 · 第 ${state.activeChallengeStage} / 3 关"
                            } else {
                                item.category.displayName
                            },
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "重点：${item.focusPhoneme}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("studio_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back)
                        )
                    }
                },
                actions = {
                    TextButton(
                        onClick = { onToggleInlineGuideSheet(true) },
                        modifier = Modifier.testTag("studio_open_guide_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.RecordVoiceOver,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("口型图解")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Calligraphy Character & Pinyin Card
            CalligraphyPromptCard(item = item)

            // 2. Demo & Comparison Playback Controls
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "听示范 · 对比跟读",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = !state.slowDemoMode,
                                onClick = { onToggleSpeed(false) },
                                label = { Text("常速 1.0x", style = MaterialTheme.typography.labelMedium) },
                                modifier = Modifier.testTag("speed_normal_chip")
                            )
                            FilterChip(
                                selected = state.slowDemoMode,
                                onClick = { onToggleSpeed(true) },
                                label = { Text("慢速 0.7x", style = MaterialTheme.typography.labelMedium) },
                                modifier = Modifier.testTag("speed_slow_chip")
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FilledTonalButton(
                            onClick = onPlayStandardDemo,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("play_standard_demo_button"),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                            colors = if (isSpeakingDemo) {
                                ButtonDefaults.filledTonalButtonColors(
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            } else {
                                ButtonDefaults.filledTonalButtonColors()
                            }
                        ) {
                            Icon(
                                imageVector = if (isSpeakingDemo) Icons.Filled.Stop else Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(
                                    if (isSpeakingDemo) R.string.stop_standard_demo else R.string.play_standard_demo
                                ),
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        val canPlayRecording = state.lastRecordingFile != null && state.phase !is StudioPhase.Recording
                        OutlinedButton(
                            onClick = onPlayUserRecording,
                            enabled = canPlayRecording,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("play_user_recording_button"),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                            border = BorderStroke(
                                width = if (isPlayingUserAudio) 1.5.dp else 1.dp,
                                color = when {
                                    !canPlayRecording -> MaterialTheme.colorScheme.outlineVariant
                                    isPlayingUserAudio -> MaterialTheme.colorScheme.primary
                                    else -> MaterialTheme.colorScheme.outline
                                }
                            ),
                            colors = if (isPlayingUserAudio) {
                                ButtonDefaults.outlinedButtonColors(
                                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                                    contentColor = MaterialTheme.colorScheme.primary
                                )
                            } else {
                                ButtonDefaults.outlinedButtonColors()
                            }
                        ) {
                            Icon(
                                imageVector = if (isPlayingUserAudio) Icons.Filled.Stop else Icons.Filled.PlayCircleOutline,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(
                                    if (isPlayingUserAudio) R.string.stop_user_recording else R.string.play_user_recording
                                ),
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    if (!ttsNotice.isNullOrBlank()) {
                        Text(
                            text = ttsNotice,
                            style = MaterialTheme.typography.bodySmall,
                            color = OchreAmber
                        )
                    }
                }
            }

            // 3. Microphone Permission Rationale (if denied)
            AnimatedVisibility(visible = permissionDeniedNotice && !hasMicPermission) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.errorContainer
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = stringResource(R.string.mic_permission_rationale),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        TextButton(
                            onClick = { micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO) }
                        ) {
                            Text(stringResource(R.string.grant_mic_permission))
                        }
                    }
                }
            }

            // 4. Recording & Waveform Deck
            RecordingDeckCard(
                phase = state.phase,
                waveformBars = state.waveformBars,
                elapsedMs = state.recordingElapsedMs,
                onRecordButtonClick = {
                    if (state.phase is StudioPhase.Recording) {
                        onStopRecording()
                    } else if (hasMicPermission) {
                        onStartRecording()
                    } else {
                        micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    }
                }
            )

            // 5. Error Message Card
            if (state.phase is StudioPhase.Error) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.errorContainer
                ) {
                    Text(
                        text = state.phase.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }

            // 6. Evaluation Result Section
            AnimatedVisibility(visible = state.phase is StudioPhase.Evaluated) {
                val evaluated = (state.phase as? StudioPhase.Evaluated)?.result
                if (evaluated != null) {
                    EvaluationResultCard(
                        evaluation = evaluated,
                        selectedCharIndex = state.selectedCharIndex,
                        isAddedToMistakes = state.isAddedToMistakes,
                        activeChallengeStage = state.activeChallengeStage,
                        onSelectChar = onSelectChar,
                        onAddToMistakes = onAddToMistakes,
                        onOpenArticulationGuide = { onToggleInlineGuideSheet(true) },
                        onNextItem = onNextItem
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }

    // Inline Articulation Diagram Bottom Sheet
    if (state.showInlineGuideSheet) {
        ModalBottomSheet(
            onDismissRequest = { onToggleInlineGuideSheet(false) },
            containerColor = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 28.dp)
            ) {
                InteractiveArticulationCard(
                    guide = item.articulationGuideId,
                    showConfused = sheetShowConfused,
                    onToggleComparison = { sheetShowConfused = it }
                )
            }
        }
    }
}

@Composable
private fun CalligraphyPromptCard(item: PracticeItem) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val textColor = MaterialTheme.colorScheme.onSurface
    val highlightSet = item.highlightIndices.toSet()

    val styledText = buildAnnotatedString {
        item.text.forEachIndexed { idx, ch ->
            if (idx in highlightSet) {
                withStyle(SpanStyle(color = primaryColor, fontWeight = FontWeight.Bold)) {
                    append(ch)
                }
            } else {
                withStyle(SpanStyle(color = textColor)) {
                    append(ch)
                }
            }
        }
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = item.pinyin,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.secondary,
                textAlign = TextAlign.Center
            )

            Text(
                text = styledText,
                fontFamily = InkSerifFontFamily,
                fontSize = if (item.text.length <= 8) 32.sp else 24.sp,
                lineHeight = if (item.text.length <= 8) 42.sp else 34.sp,
                textAlign = TextAlign.Center
            )

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow
            ) {
                Text(
                    text = item.tip,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }
    }
}

@Composable
private fun RecordingDeckCard(
    phase: StudioPhase,
    waveformBars: List<Float>,
    elapsedMs: Long,
    onRecordButtonClick: () -> Unit
) {
    val isRecording = phase is StudioPhase.Recording
    val isAnalyzing = phase is StudioPhase.Analyzing

    val infiniteTransition = rememberInfiniteTransition(label = "record_pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.14f,
        animationSpec = infiniteRepeatable(
            animation = tween(750),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(
            width = if (isRecording) 1.5.dp else 1.dp,
            color = if (isRecording) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            InkWaveformVisualizer(
                bars = waveformBars,
                isRecording = isRecording
            )

            val secondsText = String.format("%.1fs", elapsedMs / 1000f)
            Text(
                text = when (phase) {
                    is StudioPhase.Recording -> "正在录音 $secondsText · 请清晰朗读上方词句"
                    is StudioPhase.Analyzing -> stringResource(R.string.analyzing_audio)
                    else -> stringResource(R.string.start_recording)
                },
                style = MaterialTheme.typography.bodyMedium,
                color = if (isRecording) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
            )

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(92.dp)
            ) {
                if (isRecording) {
                    Box(
                        modifier = Modifier
                            .size(86.dp)
                            .scale(pulseScale)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.18f))
                    )
                }

                Surface(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .clickable(enabled = !isAnalyzing, onClick = onRecordButtonClick)
                        .testTag("studio_record_button"),
                    shape = CircleShape,
                    color = if (isRecording) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
                    shadowElevation = 4.dp
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (isAnalyzing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(28.dp),
                                strokeWidth = 3.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        } else {
                            Icon(
                                imageVector = if (isRecording) Icons.Filled.Stop else Icons.Filled.Mic,
                                contentDescription = stringResource(R.string.cd_record_button),
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EvaluationResultCard(
    evaluation: PronunciationEvaluation,
    activeChallengeStage: Int?,
    selectedCharIndex: Int?,
    isAddedToMistakes: Boolean,
    onSelectChar: (Int) -> Unit,
    onAddToMistakes: () -> Unit,
    onOpenArticulationGuide: () -> Unit,
    onNextItem: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("evaluation_result_card"),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (evaluation.isSampleMode) {
                SampleModeNoticeBanner()
            }

            // Header Score + Vermilion Seal Stamp
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "综合正音评分",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = "${evaluation.overallScore}",
                            fontFamily = InkSerifFontFamily,
                            fontSize = 42.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "/ 100",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }
                }
                VermilionSealStamp(text = evaluation.sealTitle)
            }

            // Four Dimensional Score Rings
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                ScoreRingBadge(
                    label = "声母",
                    score = evaluation.initialScore,
                    accentColor = MaterialTheme.colorScheme.primary
                )
                ScoreRingBadge(
                    label = "韵母",
                    score = evaluation.finalScore,
                    accentColor = MaterialTheme.colorScheme.secondary
                )
                ScoreRingBadge(
                    label = "声调",
                    score = evaluation.toneScore,
                    accentColor = MaterialTheme.colorScheme.tertiary
                )
                ScoreRingBadge(
                    label = "流利度",
                    score = evaluation.fluencyScore,
                    accentColor = OchreAmber
                )
            }

            // Summary Feedback
            Text(
                text = evaluation.summaryFeedback,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            // Character-by-character Interactive Breakdown
            if (evaluation.charDiagnostics.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "逐字诊断（点击汉字查看发力细节）",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        evaluation.charDiagnostics.forEachIndexed { idx, diag ->
                            CharDiagnosticChip(
                                diagnostic = diag,
                                selected = selectedCharIndex == idx,
                                onClick = { onSelectChar(idx) }
                            )
                        }
                    }

                    val selectedDiag = selectedCharIndex?.let { evaluation.charDiagnostics.getOrNull(it) }
                    if (selectedDiag != null) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "「${selectedDiag.charText}」",
                                        fontFamily = InkSerifFontFamily,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "目标 ${selectedDiag.targetPinyin}  ·  听感 ${selectedDiag.heardPinyin}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = when (selectedDiag.status) {
                                            DiagnosticStatus.ACCURATE -> MaterialTheme.colorScheme.tertiary
                                            DiagnosticStatus.NEEDS_WORK -> OchreAmber
                                            DiagnosticStatus.MISPRONOUNCED -> MaterialTheme.colorScheme.primary
                                        }
                                    )
                                }
                                Text(
                                    text = selectedDiag.advice,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // Step-by-Step Correction Plan
            if (evaluation.correctionSteps.isNotEmpty()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.32f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "分步矫正练习建议",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        evaluation.correctionSteps.forEach { step ->
                            Text(
                                text = "• $step",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onAddToMistakes,
                    enabled = !isAddedToMistakes,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("add_to_mistakes_button"),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Icon(
                        imageVector = if (isAddedToMistakes) Icons.Filled.BookmarkAdded else Icons.Outlined.BookmarkAdd,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isAddedToMistakes) {
                            stringResource(R.string.in_mistake_book)
                        } else {
                            stringResource(R.string.add_to_mistakes)
                        },
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Button(
                    onClick = onNextItem,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("studio_next_item_button"),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.secondary
                    )
                ) {
                    val nextLabel = when (activeChallengeStage) {
                        3 -> "查看徽章与海报"
                        1, 2 -> "进入下一关"
                        else -> "下一句练习"
                    }
                    Text(
                        text = nextLabel,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            FilledTonalButton(
                onClick = onOpenArticulationGuide,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("result_view_articulation_button"),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(vertical = 12.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.RecordVoiceOver,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.view_articulation_guide))
            }
        }
    }
}

@Composable
private fun CharDiagnosticChip(
    diagnostic: CharDiagnostic,
    selected: Boolean,
    onClick: () -> Unit
) {
    val accent = when (diagnostic.status) {
        DiagnosticStatus.ACCURATE -> MaterialTheme.colorScheme.tertiary
        DiagnosticStatus.NEEDS_WORK -> OchreAmber
        DiagnosticStatus.MISPRONOUNCED -> MaterialTheme.colorScheme.primary
    }

    Surface(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = if (selected) accent.copy(alpha = 0.2f) else accent.copy(alpha = 0.09f),
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) accent else accent.copy(alpha = 0.35f)
        )
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = diagnostic.targetPinyin,
                style = MaterialTheme.typography.labelSmall,
                color = accent
            )
            Text(
                text = diagnostic.charText,
                fontFamily = InkSerifFontFamily,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
