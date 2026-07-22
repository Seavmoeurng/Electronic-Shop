package com.example.phoneshopsm

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.lifecycleScope
import com.example.phoneshopsm.data.local.datastore.SessionManager
import com.example.phoneshopsm.navigation.AppNavGraph
import com.example.phoneshopsm.theme.PhoneShopSMTheme
import com.example.phoneshopsm.utils.DatabaseSeeder
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Main entry point activity.
 * Annotated with @AndroidEntryPoint for Hilt dependency injection.
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject
    lateinit var sessionManager: SessionManager
    
    @Inject
    lateinit var databaseSeeder: DatabaseSeeder

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        // Seed database if empty
        lifecycleScope.launch {
            databaseSeeder.seedDatabaseIfEmpty()
        }
        setContent {
            PhoneShopSMTheme(sessionManager = sessionManager) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavGraph(sessionManager = sessionManager)
                }
            }
        }
    }
}
