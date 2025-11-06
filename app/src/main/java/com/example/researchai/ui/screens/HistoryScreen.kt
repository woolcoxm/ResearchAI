package com.example.researchai.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.researchai.data.model.ResearchReport
import com.example.researchai.ui.viewmodel.ResearchViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    viewModel: ResearchViewModel,
    navController: NavController
) {
    val historyItems = remember { mutableStateOf(viewModel.getHistory()) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Research History", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = Color.White
                ),
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            if (historyItems.value.isEmpty()) {
                EmptyHistoryState()
            } else {
                HistoryList(
                    historyItems = historyItems.value,
                    onItemClick = { query ->
                        viewModel.startResearch(query) // This will now load from cache
                        navController.navigate("results/$query")
                    },
                    onClearHistory = {
                        viewModel.clearHistory()
                        historyItems.value = emptyList() // Update UI
                    }
                )
            }
        }
    }
}

@Composable
fun HistoryList(
    historyItems: List<Pair<String, ResearchReport>>,
    onItemClick: (String) -> Unit,
    onClearHistory: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Button(
            onClick = onClearHistory,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Clear History")
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(historyItems) { item ->
                HistoryItemCard(
                    query = item.first,
                    onClick = { onItemClick(item.first) }
                )
            }
        }
    }
}

@Composable
fun HistoryItemCard(
    query: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(8.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = query,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun EmptyHistoryState() {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "📚",
            style = MaterialTheme.typography.displayMedium
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            "No Research History",
            style = MaterialTheme.typography.titleLarge
        )
        Text(
            "Your completed research will appear here.",
            textAlign = TextAlign.Center
        )
    }
}
