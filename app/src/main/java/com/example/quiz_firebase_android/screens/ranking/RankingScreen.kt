@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.example.quiz_firebase_android.screens.ranking

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.background
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.quiz_firebase_android.viewmodel.RankingViewModel

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun RankingScreen(
    onBack: () -> Unit,
    rankingViewModel: RankingViewModel = viewModel()
) {
    val top10 by rankingViewModel.top10.collectAsState()

    LaunchedEffect(Unit) { rankingViewModel.listenTop10Global() }

    val listState = rememberLazyListState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Ranking – Top 10") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Voltar")
                    }
                }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to Color(0xFFFBF8FF),
                        0.6f to Color(0xFFF0ECFF),
                        1f to Color(0xFFE7E2FF)
                    )
                )
                .padding(padding)
        ) {
            if (top10.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Sem resultados ainda.")
                }
            } else {
                Column(Modifier.fillMaxSize().padding(16.dp)) {
                    Text(
                        "Parabéns aos melhores!",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.height(8.dp))
                    Divider()
                    Spacer(Modifier.height(8.dp))

                    LazyColumn(
                        state = listState,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        itemsIndexed(top10) { index, entry ->
                            val medal = when (index) {
                                0 -> "🥇"
                                1 -> "🥈"
                                2 -> "🥉"
                                else -> "${index + 1}º"
                            }
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .animateItemPlacement(),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                            ) {
                                Row(
                                    Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        medal,
                                        modifier = Modifier.width(40.dp),
                                        fontWeight = FontWeight.Bold
                                    )
                                    Column(Modifier.weight(1f)) {
                                        Text(entry.name ?: "Usuário", fontWeight = FontWeight.SemiBold)
                                        Text(
                                            entry.email ?: "",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Text("${entry.score} pts", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
