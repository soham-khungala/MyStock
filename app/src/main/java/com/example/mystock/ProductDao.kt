package com.example.mystock

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ProductDao {
    @Query("SELECT * FROM products")
    fun getAllProducts(): Flow<List<Product>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProduct(product: Product)

    @Delete
    suspend fun deleteProduct(product: Product)

    @Query("SELECT COUNT(*) FROM products")
    fun getProductCount(): Flow<Int>

    @Query("SELECT SUM(quantity) FROM products")
    fun getTotalQuantity(): Flow<Int>

    @Query("SELECT COUNT(*) FROM products WHERE quantity < 5")
    fun getLowStockCount(): Flow<Int>
}