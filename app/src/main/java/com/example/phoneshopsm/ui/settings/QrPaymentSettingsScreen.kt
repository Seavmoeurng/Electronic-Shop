package com.example.phoneshopsm.ui.settings

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.phoneshopsm.ui.components.ProductImage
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
    val qrImageUri by viewModel.qrImageUri.collectAsState()

    var inputBakongId by remember { mutableStateOf("") }
    var inputMerchantName by remember { mutableStateOf("") }
    var inputTelegramBotToken by remember { mutableStateOf("") }
    var inputTelegramChatId by remember { mutableStateOf("") }
    var inputQrImageUri by remember { mutableStateOf("") }
    
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            inputQrImageUri = uri.toString()
        }
    }

    LaunchedEffect(bakongId, merchantName, telegramBotToken, telegramChatId, qrImageUri) {
        if (inputBakongId.isBlank()) inputBakongId = bakongId
        if (inputMerchantName.isBlank()) inputMerchantName = merchantName
        if (inputTelegramBotToken.isBlank()) inputTelegramBotToken = telegramBotToken
        if (inputTelegramChatId.isBlank()) inputTelegramChatId = telegramChatId
        if (inputQrImageUri.isBlank()) inputQrImageUri = qrImageUri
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
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.primary,
                    navigationIconContentColor = MaterialTheme.colorScheme.primary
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
            
            // QR Image Picker
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clickable {
                        photoPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                    if (inputQrImageUri.isNotBlank()) {
                        ProductImage(
                            imageUri = inputQrImageUri,
                            modifier = Modifier.fillMaxSize()
                        )
                        Surface(
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                            modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                        ) {
                            Text(
                                "Tap to change QR Image",
                                color = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.padding(4.dp),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    } else {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Filled.Image, contentDescription = null, modifier = Modifier.size(48.dp))
                            Text("Tap to select KHQR Image")
                        }
                    }
                }
            }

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
                    viewModel.saveKhqrSettings(inputBakongId, inputMerchantName, inputQrImageUri)
                    scope.launch {
                        snackbarHostState.showSnackbar("KHQR Settings saved")
                    }
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = MaterialTheme.shapes.medium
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
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = MaterialTheme.shapes.medium
            ) {
                Text("Save Telegram Settings")
            }
            
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
