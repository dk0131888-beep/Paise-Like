package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.content.GlossaryTerm
import com.example.data.content.LearningContent
import com.example.data.content.QuizTrack
import com.example.data.content.RegulatoryCard
import com.example.data.content.SarkariScheme
import com.example.data.content.SarkariSchemesContent
import com.example.data.local.QuizProgressEntity
import com.example.ui.components.EducationalBanner
import com.example.ui.theme.LocalCoinPathColors
import com.example.ui.viewmodel.ActiveQuizSession
import com.example.ui.viewmodel.LearnSectionTab
import com.example.ui.viewmodel.LearnUiState
import com.example.util.Formatters

@Composable
fun LearnScreen(
    uiState: LearnUiState,
    onSelectTab: (LearnSectionTab) -> Unit,
    onGlossaryQueryChange: (String) -> Unit,
    onSelectGlossaryCategory: (String) -> Unit,
    onSchemeQueryChange: (String) -> Unit,
    onSelectSchemeCategory: (String) -> Unit,
    onStartQuiz: (QuizTrack) -> Unit,
    onSelectAnswer: (Int) -> Unit,
    onAdvanceQuiz: () -> Unit,
    onRetryQuiz: () -> Unit,
    onCloseQuiz: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activeQuiz = uiState.activeQuiz
    if (activeQuiz != null) {
        BackHandler(onBack = onCloseQuiz)
        QuizSessionView(
            session = activeQuiz,
            onSelectAnswer = onSelectAnswer,
            onAdvance = onAdvanceQuiz,
            onRetry = onRetryQuiz,
            onClose = onCloseQuiz,
            modifier = modifier
        )
        return
    }

    val filteredGlossary by remember(uiState.glossaryQuery, uiState.glossaryCategory) {
        derivedStateOf {
            val q = uiState.glossaryQuery.trim().lowercase()
            LearningContent.glossaryTerms.filter { item ->
                val matchesCat = uiState.glossaryCategory == "All" || item.category == uiState.glossaryCategory
                val matchesQuery = q.isEmpty() ||
                    item.term.lowercase().contains(q) ||
                    item.definition.lowercase().contains(q)
                matchesCat && matchesQuery
            }
        }
    }

    val filteredSchemes by remember(uiState.schemeQuery, uiState.schemeCategory) {
        derivedStateOf {
            val q = uiState.schemeQuery.trim().lowercase()
            SarkariSchemesContent.schemes.filter { item ->
                val matchesCat = when (uiState.schemeCategory) {
                    "All" -> true
                    "New" -> item.isNew
                    else -> item.category == uiState.schemeCategory
                }
                val matchesQuery = q.isEmpty() ||
                    item.title.lowercase().contains(q) ||
                    item.summary.lowercase().contains(q) ||
                    item.shortTag.lowercase().contains(q)
                matchesCat && matchesQuery
            }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0)
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = innerPadding.calculateTopPadding()),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item(key = "learn_header") {
                Column {
                    Text(
                        text = stringResource(R.string.learn_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = stringResource(R.string.learn_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item(key = "learn_hero") {
                LearnHeroCard(uiState = uiState)
            }

            item(key = "learn_tabs") {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(vertical = 2.dp)
                ) {
                    items(LearnSectionTab.entries, key = { it.name }) { tab ->
                        FilterChip(
                            selected = uiState.selectedTab == tab,
                            onClick = { onSelectTab(tab) },
                            label = {
                                Text(
                                    text = if (tab == LearnSectionTab.SCHEMES) "Sarkari Schemes · New" else tab.label,
                                    maxLines = 1
                                )
                            },
                            modifier = Modifier.testTag("learn_tab_${tab.name.lowercase()}")
                        )
                    }
                }
            }

            when (uiState.selectedTab) {
                LearnSectionTab.QUIZZES -> {
                    items(LearningContent.quizTracks, key = { it.id }) { track ->
                        QuizTrackCard(
                            track = track,
                            progress = uiState.progressMap[track.id],
                            onStart = { onStartQuiz(track) }
                        )
                    }
                }

                LearnSectionTab.GLOSSARY -> {
                    item(key = "glossary_search") {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = uiState.glossaryQuery,
                                onValueChange = onGlossaryQueryChange,
                                placeholder = { Text("Search crypto terms (e.g. VDA, Seed)...") },
                                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                                trailingIcon = {
                                    if (uiState.glossaryQuery.isNotEmpty()) {
                                        IconButton(onClick = { onGlossaryQueryChange("") }) {
                                            Icon(Icons.Rounded.Clear, contentDescription = "Clear search")
                                        }
                                    }
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(16.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("glossary_search_input")
                            )

                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(LearningContent.glossaryCategories, key = { it }) { cat ->
                                    FilterChip(
                                        selected = uiState.glossaryCategory == cat,
                                        onClick = { onSelectGlossaryCategory(cat) },
                                        label = { Text(cat) }
                                    )
                                }
                            }
                        }
                    }

                    if (filteredGlossary.isEmpty()) {
                        item(key = "glossary_empty") {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surface
                            ) {
                                Text(
                                    text = "No glossary terms match \"${uiState.glossaryQuery}\".",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(24.dp),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    } else {
                        items(filteredGlossary, key = { "term_${it.term}" }) { term ->
                            GlossaryTermCard(term = term)
                        }
                    }
                }

                LearnSectionTab.INDIA -> {
                    item(key = "india_disclaimer_banner") {
                        EducationalBanner(text = stringResource(R.string.india_disclaimer))
                    }
                    items(LearningContent.indiaRegulatoryCards, key = { it.title }) { card ->
                        RegulatoryGuideCard(card = card)
                    }
                    item(key = "india_quiz_cta") {
                        val indiaTrack = LearningContent.quizTracks.firstOrNull { it.id == "india_awareness" }
                        if (indiaTrack != null) {
                            Button(
                                onClick = { onStartQuiz(indiaTrack) },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("start_india_quiz_button")
                            ) {
                                Icon(Icons.Rounded.Quiz, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Take the India Regulatory Quiz")
                            }
                        }
                    }
                }

                LearnSectionTab.SCHEMES -> {
                    item(key = "schemes_disclaimer") {
                        EducationalBanner(
                            text = "Educational awareness summary only. Verify current rules, interest rates, and eligibility on official .gov.in portals."
                        )
                    }
                    item(key = "schemes_search") {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = uiState.schemeQuery,
                                onValueChange = onSchemeQueryChange,
                                placeholder = { Text("Search schemes (PPF, NPS, Vidyalaxmi...)") },
                                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                                trailingIcon = {
                                    if (uiState.schemeQuery.isNotEmpty()) {
                                        IconButton(onClick = { onSchemeQueryChange("") }) {
                                            Icon(Icons.Rounded.Clear, contentDescription = "Clear search")
                                        }
                                    }
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(16.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("schemes_search_input")
                            )

                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(SarkariSchemesContent.categories, key = { "sc_$it" }) { cat ->
                                    FilterChip(
                                        selected = uiState.schemeCategory == cat,
                                        onClick = { onSelectSchemeCategory(cat) },
                                        label = { Text(cat) }
                                    )
                                }
                            }
                        }
                    }

                    if (filteredSchemes.isEmpty()) {
                        item(key = "schemes_empty") {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surface
                            ) {
                                Text(
                                    text = "No government schemes match \"${uiState.schemeQuery}\".",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(24.dp),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    } else {
                        items(filteredSchemes, key = { "scheme_${it.id}" }) { scheme ->
                            SarkariSchemeCard(
                                scheme = scheme,
                                onOpenPortal = { Formatters.openExternalUrl(context, scheme.officialUrl) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SarkariSchemeCard(
    scheme: SarkariScheme,
    onOpenPortal: () -> Unit
) {
    val ext = LocalCoinPathColors.current
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("scheme_card_${scheme.id}"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = scheme.shortTag,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    if (scheme.isNew) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = ext.warningContainer
                        ) {
                            Text(
                                text = "NEW",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = ext.warning,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
                Text(
                    text = scheme.category,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = scheme.title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = scheme.summary,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Eligibility: ${scheme.eligibility}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                scheme.highlights.forEach { point ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(top = 7.dp)
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary)
                        )
                        Text(
                            text = point,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            OutlinedButton(
                onClick = onOpenPortal,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Visit ${scheme.portalLabel}")
                Spacer(modifier = Modifier.width(6.dp))
                Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
private fun LearnHeroCard(uiState: LearnUiState) {
    val ext = LocalCoinPathColors.current
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_learn_hero_1798521217160)
    } else null
    val completionFraction = if (uiState.totalTracksCount > 0) {
        uiState.completedTracksCount.toFloat() / uiState.totalTracksCount.toFloat()
    } else 0f

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(16f / 7.5f)
            .clip(RoundedCornerShape(22.dp))
    ) {
        AsyncImage(
            model = R.drawable.img_learn_hero_1798521217160,
            contentDescription = "Crypto learning journey banner",
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(ext.heroScrimStart, ext.heroScrimEnd)
                    )
                )
        )
        Column(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .fillMaxWidth(0.72f)
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "LEARNING PROGRESS",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.85f)
            )
            Text(
                text = "${uiState.completedTracksCount} of ${uiState.totalTracksCount} tracks mastered",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = Color.White
            )
            LinearProgressIndicator(
                progress = { completionFraction },
                color = Color.White,
                trackColor = Color.White.copy(alpha = 0.25f),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(RoundedCornerShape(99.dp))
            )
            Text(
                text = if (uiState.overallAccuracyPercent > 0) {
                    "Best average accuracy: ${uiState.overallAccuracyPercent}%"
                } else {
                    "Complete a 3-minute quiz to build mastery"
                },
                style = MaterialTheme.typography.labelMedium,
                color = Color.White.copy(alpha = 0.9f)
            )
        }
    }
}

@Composable
private fun QuizTrackCard(
    track: QuizTrack,
    progress: QuizProgressEntity?,
    onStart: () -> Unit
) {
    val ext = LocalCoinPathColors.current
    val isDone = progress?.isCompleted == true

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onStart)
            .testTag("quiz_track_${track.id}"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = track.categoryTag,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Text(
                        text = "${track.difficulty} · ${track.estimatedMinutes} min · ${track.questions.size} Qs",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (isDone) {
                    Icon(
                        imageVector = Icons.Rounded.Verified,
                        contentDescription = "Completed",
                        tint = ext.gain,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Text(
                text = track.title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = track.subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (progress != null) {
                        "Best score: ${progress.bestScore}/${progress.totalQuestions}"
                    } else {
                        "Not attempted yet"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isDone) ext.gain else MaterialTheme.colorScheme.onSurfaceVariant
                )

                Surface(
                    shape = RoundedCornerShape(99.dp),
                    color = MaterialTheme.colorScheme.primary
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = if (progress != null) Icons.Rounded.Replay else Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (progress != null) "Retake" else "Start",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GlossaryTermCard(term: GlossaryTerm) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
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
                    Icon(
                        imageVector = Icons.Rounded.MenuBook,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = term.term,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        text = term.category,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
            Text(
                text = term.definition,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                modifier = Modifier.padding(vertical = 2.dp)
            )
            Text(
                text = "Example: ${term.example}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun RegulatoryGuideCard(card: RegulatoryCard) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AccountBalance,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column {
                    Text(
                        text = card.tag.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = card.title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Text(
                text = card.summary,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                card.keyPoints.forEach { point ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(top = 7.dp)
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary)
                        )
                        Text(
                            text = point,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuizSessionView(
    session: ActiveQuizSession,
    onSelectAnswer: (Int) -> Unit,
    onAdvance: () -> Unit,
    onRetry: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalCoinPathColors.current
    val total = session.track.questions.size

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = innerPadding.calculateTopPadding())
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onClose, modifier = Modifier.testTag("close_quiz_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back to Learn")
                }
                Text(
                    text = session.track.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = if (session.isFinished) "Done" else "${session.questionIndex + 1}/$total",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(end = 12.dp)
                )
            }

            if (session.isFinished) {
                val pct = if (total > 0) (session.score * 100) / total else 0
                val passed = pct >= 60
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(76.dp)
                                .clip(CircleShape)
                                .background(if (passed) ext.gainContainer else ext.warningContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.EmojiEvents,
                                contentDescription = "Quiz complete",
                                tint = if (passed) ext.gain else ext.warning,
                                modifier = Modifier.size(40.dp)
                            )
                        }
                        Text(
                            text = if (passed) "Track Mastered!" else "Good Practice Run",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "You scored ${session.score} out of $total ($pct%).",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = if (passed) {
                                "Your best score is saved locally on your device. Try another track or browse the glossary."
                            } else {
                                "Score 60% or higher to mark this track mastered. Review the explanations and give it another try!"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(onClick = onRetry, modifier = Modifier.weight(1f)) {
                                Icon(Icons.Rounded.Replay, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Retry")
                            }
                            Button(
                                onClick = onClose,
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Back to Learn")
                            }
                        }
                    }
                }
            } else {
                val question = session.track.questions[session.questionIndex]
                val progress = (session.questionIndex + if (session.isAnswerRevealed) 1 else 0).toFloat() / total.toFloat()

                LinearProgressIndicator(
                    progress = { progress },
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(99.dp))
                )

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Text(
                        text = question.prompt,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(20.dp)
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    question.options.forEachIndexed { idx, option ->
                        val isSelected = session.selectedOptionIndex == idx
                        val isCorrectOption = idx == question.correctIndex

                        val bg = when {
                            !session.isAnswerRevealed -> MaterialTheme.colorScheme.surface
                            isCorrectOption -> ext.gainContainer
                            isSelected && !isCorrectOption -> ext.lossContainer
                            else -> MaterialTheme.colorScheme.surface
                        }
                        val borderColor = when {
                            !session.isAnswerRevealed -> MaterialTheme.colorScheme.outlineVariant
                            isCorrectOption -> ext.gain
                            isSelected && !isCorrectOption -> ext.loss
                            else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                        }

                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .border(1.5.dp, borderColor, RoundedCornerShape(16.dp))
                                .clickable(enabled = !session.isAnswerRevealed) { onSelectAnswer(idx) }
                                .testTag("quiz_option_$idx"),
                            color = bg,
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = option,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                                if (session.isAnswerRevealed && isCorrectOption) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = "Correct", tint = ext.gain)
                                } else if (session.isAnswerRevealed && isSelected) {
                                    Icon(Icons.Rounded.Cancel, contentDescription = "Incorrect", tint = ext.loss)
                                }
                            }
                        }
                    }
                }

                AnimatedVisibility(
                    visible = session.isAnswerRevealed,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    val wasCorrect = session.selectedOptionIndex == question.correctIndex
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (wasCorrect) ext.gainContainer else ext.warningContainer
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = if (wasCorrect) "Correct!" else "Not quite — here's why:",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (wasCorrect) ext.gain else ext.warning
                            )
                            Text(
                                text = question.explanation,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                if (session.isAnswerRevealed) {
                    Button(
                        onClick = onAdvance,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("quiz_next_button")
                    ) {
                        Text(
                            if (session.questionIndex >= total - 1) "See Results" else "Next Question"
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
