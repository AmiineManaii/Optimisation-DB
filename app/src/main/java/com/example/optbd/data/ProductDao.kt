package com.example.optbd.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ProductDao {
    // Non-optimized queries (without indexes, load all data)
    @Query("SELECT * FROM products")
    suspend fun getAllProductsNonOptimized(): List<Product>

    @Query("SELECT * FROM products WHERE category = :category")
    suspend fun getProductsByCategoryNonOptimized(category: String): List<Product>

    @Query("SELECT * FROM products WHERE price BETWEEN :minPrice AND :maxPrice")
    suspend fun getProductsByPriceRangeNonOptimized(minPrice: Double, maxPrice: Double): List<Product>

    // Optimized queries (with pagination and targeted queries)
    @Query("SELECT * FROM products LIMIT :limit OFFSET :offset")
    suspend fun getProductsPaginated(limit: Int, offset: Int): List<Product>

    @Query("SELECT * FROM products WHERE category = :category LIMIT :limit OFFSET :offset")
    suspend fun getProductsByCategoryPaginated(category: String, limit: Int, offset: Int): List<Product>

    @Query("SELECT * FROM products WHERE price BETWEEN :minPrice AND :maxPrice LIMIT :limit OFFSET :offset")
    suspend fun getProductsByPriceRangePaginated(minPrice: Double, maxPrice: Double, limit: Int, offset: Int): List<Product>

    @Query("SELECT COUNT(*) FROM products")
    suspend fun getProductCount(): Int

    @Query("SELECT COUNT(*) FROM products WHERE category = :category")
    suspend fun getProductCountByCategory(category: String): Int

    @Insert
    suspend fun insertAll(products: List<Product>)

    @Query("DELETE FROM products")
    suspend fun deleteAll()

    // Flow for real-time updates (optimized)
    @Query("SELECT * FROM products LIMIT :limit")
    fun getProductsFlow(limit: Int): Flow<List<Product>>
}
