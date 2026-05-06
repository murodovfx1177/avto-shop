package com.example.autoshop.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.autoshop.data.db.dao.CartDao
import com.example.autoshop.data.db.dao.ProductDao
import com.example.autoshop.data.db.entity.CartItemEntity
import com.example.autoshop.data.db.entity.CachedProductEntity

@Database(
    entities = [CartItemEntity::class, CachedProductEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun cartDao(): CartDao
    abstract fun productDao(): ProductDao
}
