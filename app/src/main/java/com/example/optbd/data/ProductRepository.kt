package com.example.optbd.data

import kotlinx.coroutines.flow.Flow

class ProductRepository(private val productDao: ProductDao) {

    // Cache for optimized mode
    private val cache = mutableMapOf<String, List<Product>>()

    // Non-optimized operations
    suspend fun getAllProductsNonOptimized(): List<Product> {
        return productDao.getAllProductsNonOptimized()
    }

    suspend fun getProductsByCategoryNonOptimized(category: String): List<Product> {
        return productDao.getProductsByCategoryNonOptimized(category)
    }

    suspend fun getProductsByPriceRangeNonOptimized(minPrice: Double, maxPrice: Double): List<Product> {
        return productDao.getProductsByPriceRangeNonOptimized(minPrice, maxPrice)
    }

    // Optimized operations with pagination
    suspend fun getProductsPaginated(page: Int, pageSize: Int): List<Product> {
        val offset = page * pageSize
        return productDao.getProductsPaginated(pageSize, offset)
    }

    suspend fun getProductsByCategoryPaginated(category: String, page: Int, pageSize: Int): List<Product> {
        val cacheKey = "category_${category}_${page}_${pageSize}"

        // Check cache first
        cache[cacheKey]?.let { return it }

        val offset = page * pageSize
        val products = productDao.getProductsByCategoryPaginated(category, pageSize, offset)

        // Store in cache
        cache[cacheKey] = products
        return products
    }

    suspend fun getProductsByPriceRangePaginated(minPrice: Double, maxPrice: Double, page: Int, pageSize: Int): List<Product> {
        val cacheKey = "price_${minPrice}_${maxPrice}_${page}_${pageSize}"

        // Check cache first
        cache[cacheKey]?.let { return it }

        val offset = page * pageSize
        val products = productDao.getProductsByPriceRangePaginated(minPrice, maxPrice, pageSize, offset)

        // Store in cache
        cache[cacheKey] = products
        return products
    }

    suspend fun getProductCount(): Int {
        return productDao.getProductCount()
    }

    suspend fun getProductCountByCategory(category: String): Int {
        return productDao.getProductCountByCategory(category)
    }

    fun getProductsFlow(limit: Int): Flow<List<Product>> {
        return productDao.getProductsFlow(limit)
    }

    suspend fun insertProducts(products: List<Product>) {
        productDao.insertAll(products)
        clearCache()
    }

    suspend fun deleteAllProducts() {
        productDao.deleteAll()
        clearCache()
    }

    fun clearCache() {
        cache.clear()
    }
}
