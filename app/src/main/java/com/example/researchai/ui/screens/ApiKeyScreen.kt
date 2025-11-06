package com.example.researchai.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.researchai.ui.viewmodel.ApiKeyEvent
import com.example.researchai.ui.viewmodel.ApiKeyViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ApiKeyScreen(
    viewModel: ApiKeyViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        viewModel.snackbarEvent.collectLatest { message ->
            scope.launch {
                snackbarHostState.showSnackbar(message)
            }
        }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("🔐 API Key Management") }) },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            InfoCard()

            if (uiState.isLoading) {
                LoadingIndicator()
            } else {
                SerperApiKeySection(
                    hasKey = uiState.hasSerperKey,
                    keyValue = uiState.serperApiKey,
                    onValueChange = { viewModel.onEvent(ApiKeyEvent.UpdateSerperKey(it)) },
                    onSave = { viewModel.onEvent(ApiKeyEvent.SaveSerperKey) },
                    onDelete = { viewModel.onEvent(ApiKeyEvent.DeleteSerperKey) }
                )

                DeepSeekApiKeySection(
                    hasKey = uiState.hasDeepSeekKey,
                    keyValue = uiState.deepSeekApiKey,
                    onValueChange = { viewModel.onEvent(ApiKeyEvent.UpdateDeepSeekKey(it)) },
                    onSave = { viewModel.onEvent(ApiKeyEvent.SaveDeepSeekKey) },
                    onDelete = { viewModel.onEvent(ApiKeyEvent.DeleteDeepSeekKey) }
                )

                if (uiState.hasSerperKey || uiState.hasDeepSeekKey) {
                    Button(
                        onClick = { viewModel.onEvent(ApiKeyEvent.ClearAllKeys) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("🗑️ Clear All API Keys")
                    }
                }
            }
        }
    }
}

@Composable
private fun InfoCard() {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("🔒 Secure API Key Storage", style = MaterialTheme.typography.headlineSmall)
            Text(
                "Your API keys are stored securely using Android's EncryptedSharedPreferences with AES-256 encryption. They are protected by the Android Keystore and never stored in plaintext.",
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
private fun LoadingIndicator() {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CircularProgressIndicator()
        Spacer(modifier = Modifier.height(8.dp))
        Text("Loading key status...")
    }
}

@Composable
private fun SerperApiKeySection(
    hasKey: Boolean,
    keyValue: String,
    onValueChange: (String) -> Unit,
    onSave: () -> Unit,
    onDelete: () -> Unit
) {
    ApiKeyInputCard(
        title = "🔍 Serper API Key",
        hasKey = hasKey,
        keyValue = keyValue,
        onValueChange = onValueChange,
        onSave = onSave,
        onDelete = onDelete,
        keyLabel = "Serper API Key",
        keyPlaceholder = "Enter your Serper API key"
    )
}

@Composable
private fun DeepSeekApiKeySection(
    hasKey: Boolean,
    keyValue: String,
    onValueChange: (String) -> Unit,
    onSave: () -> Unit,
    onDelete: () -> Unit
) {
    ApiKeyInputCard(
        title = "🤖 DeepSeek API Key",
        hasKey = hasKey,
        keyValue = keyValue,
        onValueChange = onValueChange,
        onSave = onSave,
        onDelete = onDelete,
        keyLabel = "DeepSeek API Key",
        keyPlaceholder = "Enter your DeepSeek API key"
    )
}

@Composable
private fun ApiKeyInputCard(
    title: String,
    hasKey: Boolean,
    keyValue: String,
    onValueChange: (String) -> Unit,
    onSave: () -> Unit,
    onDelete: () -> Unit,
    keyLabel: String,
    keyPlaceholder: String
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium)

            if (hasKey) {
                Text(
                    "✅ API key is securely stored",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Button(onClick = onDelete, modifier = Modifier.fillMaxWidth()) {
                    Text("🗑️ Delete Key")
                }
            } else {
                OutlinedTextField(
                    value = keyValue,
                    onValueChange = onValueChange,
                    label = { Text(keyLabel) },
                    placeholder = { Text(keyPlaceholder) },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = onSave,
                    modifier = Modifier.fillMaxWidth(),
                    enabled = keyValue.isNotBlank()
                ) {
                    Text("💾 Save Key")
                }
            }
        }
    }
}
