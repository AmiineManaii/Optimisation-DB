package com.example.optbd.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.optbd.data.AppDatabase
import com.example.optbd.data.Product
import com.example.optbd.data.ProductRepository
import com.example.optbd.utils.DataGenerator
import com.example.optbd.utils.PerformanceMetrics
import com.example.optbd.utils.PerformanceMonitor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class UiState(
    val products: List<Product> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val performanceMetrics: PerformanceMetrics? = null,
    val isOptimizedMode: Boolean = true,
    val currentPage: Int = 0,
    val totalProducts: Int = 0,
    val selectedCategory: String = "All",
    val isDatabaseInitialized: Boolean = false
)

class ProductViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getDatabase(application)
    private val repository = ProductRepository(database.productDao())

    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    private val pageSize = 100

    init {
        checkDatabaseStatus()
    }

    private fun checkDatabaseStatus() {
        viewModelScope.launch {
            val count = withContext(Dispatchers.IO) {
                repository.getProductCount()
            }
            _uiState.value = _uiState.value.copy(
                isDatabaseInitialized = count > 0,
                totalProducts = count
            )
        }
    }

    fun initializeDatabase(productCount: Int = 10000) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            try {
                withContext(Dispatchers.IO) {
                    // Clear existing data
                    repository.deleteAllProducts()

                    // Generate and insert products in batches
                    val batchSize = 1000
                    for (i in 0 until productCount step batchSize) {
                        val batch = DataGenerator.generateProducts(
                            minOf(batchSize, productCount - i)
                        )
                        repository.insertProducts(batch)
                    }
                }

                val totalCount = withContext(Dispatchers.IO) {
                    repository.getProductCount()
                }

                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    isDatabaseInitialized = true,
                    totalProducts = totalCount,
                    error = null
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Failed to initialize database: ${e.message}"
                )
            }
        }
    }

    fun loadProducts() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            try {
                val (products, metrics) = withContext(Dispatchers.IO) {
                    if (_uiState.value.isOptimizedMode) {
                        loadProductsOptimized()
                    } else {
                        loadProductsNonOptimized()
                    }
                }

                _uiState.value = _uiState.value.copy(
                    products = products,
                    isLoading = false,
                    performanceMetrics = metrics,
                    error = null
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Failed to load products: ${e.message}"
                )
            }
        }
    }

    private suspend fun loadProductsOptimized(): Pair<List<Product>, PerformanceMetrics> {
        val (products, metrics) = PerformanceMonitor.measurePerformance {
            val category = _uiState.value.selectedCategory
            if (category == "All") {
                repository.getProductsPaginated(_uiState.value.currentPage, pageSize)
            } else {
                repository.getProductsByCategoryPaginated(
                    category,
                    _uiState.value.currentPage,
                    pageSize
                )
            }
        }

        // Update total count after loading
        val totalCount = withContext(Dispatchers.IO) {
            repository.getProductCount()
        }
        _uiState.value = _uiState.value.copy(totalProducts = totalCount)

        return Pair(products, metrics)
    }

    private suspend fun loadProductsNonOptimized(): Pair<List<Product>, PerformanceMetrics> {
        // Force garbage collection for accurate measurement
        System.gc()
        Thread.sleep(100)

        val runtime = Runtime.getRuntime()
        val memoryBefore = runtime.totalMemory() - runtime.freeMemory()
        val startTime = System.currentTimeMillis()

        val category = _uiState.value.selectedCategory

        // ❌ NON OPTIMIZED: Load ALL products from database
        val allProducts = if (category == "All") {
            repository.getAllProductsNonOptimized()
        } else {
            repository.getProductsByCategoryNonOptimized(category)
        }

        val endTime = System.currentTimeMillis()
        val memoryAfter = runtime.totalMemory() - runtime.freeMemory()

        // Calculate actual memory used for ALL loaded products
        val memoryUsed = (memoryAfter - memoryBefore) / (1024.0 * 1024.0)
        val estimatedMemory = (allProducts.size * 200.0) / (1024.0 * 1024.0)
        val actualMemory = maxOf(memoryUsed, estimatedMemory)

        // ❌ Inefficient: Paginate in memory AFTER loading everything
        val startIndex = _uiState.value.currentPage * pageSize
        val endIndex = minOf(startIndex + pageSize, allProducts.size)
        val products = if (startIndex < allProducts.size) {
            allProducts.subList(startIndex, endIndex)
        } else {
            emptyList()
        }

        // Create metrics showing the REAL number of items loaded from DB
        val metrics = PerformanceMetrics(
            loadTimeMs = endTime - startTime,
            memoryUsedMb = maxOf(0.0, actualMemory),
            itemsLoaded = allProducts.size  // ✅ Show ALL items loaded, not just displayed
        )

        // Update total count after loading
        val totalCount = withContext(Dispatchers.IO) {
            repository.getProductCount()
        }
        _uiState.value = _uiState.value.copy(totalProducts = totalCount)

        return Pair(products, metrics)
    }

    fun toggleOptimizationMode() {
        _uiState.value = _uiState.value.copy(
            isOptimizedMode = !_uiState.value.isOptimizedMode,
            currentPage = 0,
            products = emptyList(),
            performanceMetrics = null
        )
        repository.clearCache()
    }

    fun selectCategory(category: String) {
        _uiState.value = _uiState.value.copy(
            selectedCategory = category,
            currentPage = 0,
            products = emptyList()
        )
        repository.clearCache()
    }

    fun loadNextPage() {
        _uiState.value = _uiState.value.copy(currentPage = _uiState.value.currentPage + 1)
        loadProducts()
    }

    fun loadPreviousPage() {
        if (_uiState.value.currentPage > 0) {
            _uiState.value = _uiState.value.copy(currentPage = _uiState.value.currentPage - 1)
            loadProducts()
        }
    }

    fun clearDatabase() {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                repository.deleteAllProducts()
            }
            _uiState.value = UiState()
        }
    }
}
