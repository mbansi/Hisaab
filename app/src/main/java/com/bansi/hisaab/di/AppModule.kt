package com.bansi.hisaab.di

import android.content.Context
import androidx.room.Room
import com.bansi.hisaab.data.local.HisaabDao
import com.bansi.hisaab.data.local.HisaabDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideHisaabDatabase(
        @ApplicationContext context: Context
    ): HisaabDatabase {
        return Room.databaseBuilder(
            context,
            HisaabDatabase::class.java,
            HisaabDatabase.DATABASE_NAME
        ).fallbackToDestructiveMigration().build()
    }

    @Provides
    @Singleton
    fun provideHisaabDao(
        database: HisaabDatabase
    ): HisaabDao {
        return database.hisaabDao()
    }
}
