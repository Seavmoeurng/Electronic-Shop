package com.example.phoneshopsm.ui.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.Icons
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QrPaymentSettingsScreen(
    navController: NavController,
    viewModel: QrPaymentSettingsViewModel = hiltViewModel()
) {
    val bakongId by viewModel.bakongId.collectAsState()
    val merchantName by viewModel.merchantName.collectAsState()
    val telegramBotToken by viewModel.telegramBotToken.collectAsState()
    val telegramChatId by viewModel.telegramChatId.collectAsState()

    var inputBakongId by remember { mutableStateOf("") }
    var inputMerchantName by remember { mutableStateOf("") }
    var inputTelegramBotToken by remember { mutableStateOf("") }
    var inputTelegramChatId by remember { mutableStateOf("") }
    
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(bakongId, merchantName, telegramBotToken, telegramChatId) {
        if (inputBakongId.isBlank()) inputBakongId = bakongId
        if (inputMerchantName.isBlank()) inputMerchantName = merchantName
        if (inputTelegramBotToken.isBlank()) inputTelegramBotToken = telegramBotToken
        if (inputTelegramChatId.isBlank()) inputTelegramChatId = telegramChatId
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("App Settings") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("KHQR Payment Configuration", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            
            OutlinedTextField(
                value = inputBakongId,
                onValueChange = { inputBakongId = it },
                label = { Text("Bakong Account ID (e.g. sreyroth@acleda)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = inputMerchantName,
                onValueChange = { inputMerchantName = it },
                label = { Text("Merchant Name") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            
            Button(
                onClick = {
                    viewModel.saveKhqrSettings(inputBakongId, inputMerchantName)
                    scope.launch {
                        snackbarHostState.showSnackbar("KHQR Settings saved")
                    }
                },
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Text("Save KHQR Settings")
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))

            Text("Telegram Notifications", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            
            OutlinedTextField(
                value = inputTelegramBotToken,
                onValueChange = { inputTelegramBotToken = it },
                label = { Text("Telegram Bot Token") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = inputTelegramChatId,
                onValueChange = { inputTelegramChatId = it },
                label = { Text("Telegram Chat ID") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            
            Button(
                onClick = {
                    viewModel.saveTelegramSettings(inputTelegramBotToken, inputTelegramChatId)
                    scope.launch {
                        snackbarHostState.showSnackbar("Telegram Settings saved")
                    }
                },
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Text("Save Telegram Settings")
            }
            
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
