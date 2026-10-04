package com.bansi.hisaab.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.bansi.hisaab.data.local.entity.AdvanceEntity
import com.bansi.hisaab.data.local.entity.CustomerEntity
import com.bansi.hisaab.data.local.entity.HistoryEntity
import com.bansi.hisaab.data.local.entity.OrderEntity

@Database(
    entities = [CustomerEntity::class, OrderEntity::class, AdvanceEntity::class, HistoryEntity::class],
    version = 2,
    exportSchema = false
)
abstract class HisaabDatabase : RoomDatabase() {
    abstract fun hisaabDao(): HisaabDao

    companion object {
        const val DATABASE_NAME = "hisaab_db"
    }
}
