package com.example.researchai.ui.screens

import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.researchai.R
import com.example.researchai.data.model.ResearchReport
import com.example.researchai.ui.viewmodel.ResearchUiState
import com.example.researchai.ui.viewmodel.ResearchViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultsScreen(
    query: String,
    viewModel: ResearchViewModel,
    navController: NavController
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Research Report", fontWeight = FontWeight.Bold) },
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
            when (val state = uiState) {
                is ResearchUiState.Idle, is ResearchUiState.Loading -> LoadingState(query)
                is ResearchUiState.Success -> ResearchReportContent(report = state.report)
                is ResearchUiState.Error -> ErrorState(
                    message = state.message,
                    onRetry = { viewModel.startResearch(query) }
                )
            }
        }
    }
}

@Composable
fun ResearchReportContent(report: ResearchReport) {
    val context = LocalContext.current
    val detailedAnalysisLines = report.detailedAnalysis.split("\n")

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Introduction Section
        item {
            SectionCard {
                SectionTitle(
                    text = "Introduction",
                    icon = ImageVector.vectorResource(id = R.drawable.ic_introduction)
                )
                MarkdownText(text = report.summary)
            }
        }

        // Key Findings Section
        item {
            SectionCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SectionTitle(
                        text = "Key Findings",
                        icon = ImageVector.vectorResource(id = R.drawable.ic_key_findings)
                    )
                    IconButton(onClick = {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        val clip = android.content.ClipData.newPlainText("Key Points", report.keyPoints.joinToString("\n"))
                        clipboard.setPrimaryClip(clip)
                    }) {
                        Icon(ImageVector.vectorResource(id = R.drawable.ic_copy), contentDescription = "Copy")
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    report.keyPoints.forEach { point ->
                        KeyPointItem(point = point)
                    }
                }
            }
        }

        // Detailed Analysis Section - Rendered line by line for performance
        item {
            SectionCard {
                SectionTitle(
                    text = "Detailed Analysis",
                    icon = ImageVector.vectorResource(id = R.drawable.ic_detailed_analysis)
                )
            }
        }
        items(detailedAnalysisLines) { line ->
            MarkdownLine(line = line)
        }
    }
}

@Composable
fun MarkdownLine(line: String) {
    when {
        line.startsWith("##") -> Text(
            text = line.removePrefix("## ").trim(),
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 8.dp)
        )
        line.startsWith("#") -> Text(
            text = line.removePrefix("# ").trim(),
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 24.dp, bottom = 12.dp)
        )
        line.startsWith("- ") -> Row(Modifier.padding(start = 32.dp, end = 16.dp, top = 4.dp)) {
            Text("\u2022", modifier = Modifier.padding(end = 8.dp))
            Text(line.removePrefix("- ").trim(), style = MaterialTheme.typography.bodyLarge)
        }
        line.isNotBlank() -> Text(
            text = line.trim(),
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 8.dp)
        )
    }
}

@Composable
fun MarkdownText(text: String) {
    Column {
        text.split("\n").forEach { line ->
            MarkdownLine(line = line)
        }
    }
}


@Composable
fun SectionCard(content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            content()
        }
    }
}

@Composable
fun SectionTitle(text: String, icon: ImageVector) {
    Column {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(28.dp)
            )
            Text(
                text = text,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Divider()
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
fun KeyPointItem(point: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Icon(
            imageVector = ImageVector.vectorResource(id = R.drawable.ic_check_circle),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(24.dp)
        )
        Text(
            text = point,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun LoadingState(query: String) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CircularProgressIndicator(modifier = Modifier.size(48.dp))
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            "Conducting research for: \"$query\"",
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center
        )
        Text(
            "This may take a moment...",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun ErrorState(message: String, onRetry: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            "Research Failed",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.error,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            message,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = onRetry) {
            Text("Try Again")
        }
    }
}
