package com.pricehuntai.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [SearchHistoryEntity::class, WishlistEntity::class], version = 1, exportSchema = false)
abstract class PriceHuntDatabase : RoomDatabase() {
    abstract fun dao(): PriceHuntDao

    companion object {
        @Volatile private var instance: PriceHuntDatabase? = null

        fun getInstance(context: Context): PriceHuntDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(context.applicationContext, PriceHuntDatabase::class.java, "pricehunt_ai.db")
                .fallbackToDestructiveMigration()
                .build()
                .also { instance = it }
        }
    }
}
