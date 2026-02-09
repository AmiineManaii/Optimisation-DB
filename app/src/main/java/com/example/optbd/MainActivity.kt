package com.example.optbd

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.optbd.ui.screens.ProductListScreen
import com.example.optbd.ui.theme.OptBDTheme
import com.example.optbd.viewmodel.ProductViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            OptBDTheme {
                val viewModel: ProductViewModel = viewModel()
                val uiState by viewModel.uiState.collectAsState()

                ProductListScreen(
                    uiState = uiState,
                    onInitializeDatabase = { count -> viewModel.initializeDatabase(count) },
                    onLoadProducts = { viewModel.loadProducts() },
                    onToggleOptimization = { viewModel.toggleOptimizationMode() },
                    onSelectCategory = { category -> viewModel.selectCategory(category) },
                    onNextPage = { viewModel.loadNextPage() },
                    onPreviousPage = { viewModel.loadPreviousPage() },
                    onClearDatabase = { viewModel.clearDatabase() },
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}