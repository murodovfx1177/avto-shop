package com.example.autoshop.data.db.dao

import androidx.room.*
import com.example.autoshop.data.db.entity.CachedProductEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ProductDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(product: CachedProductEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(products: List<CachedProductEntity>)

    @Delete
    suspend fun delete(product: CachedProductEntity)

    @Update
    suspend fun update(product: CachedProductEntity)

    @Query("SELECT * FROM cached_products")
    fun getAll(): Flow<List<CachedProductEntity>>

    @Query("SELECT * FROM cached_products WHERE id = :id")
    suspend fun getById(id: Int): CachedProductEntity?

    @Query("SELECT * FROM cached_products WHERE category = :category")
    fun getByCategory(category: String): Flow<List<CachedProductEntity>>

    @Query("DELETE FROM cached_products")
    suspend fun clearAll()

    @Query("SELECT * FROM cached_products WHERE name LIKE '%' || :query || '%'")
    fun search(query: String): Flow<List<CachedProductEntity>>
}
