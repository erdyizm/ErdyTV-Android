package com.example.erdytv.di

import android.content.Context
import androidx.room.Room
import com.example.erdytv.data.local.AppDatabase
import com.example.erdytv.data.local.dao.BlockedDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "erdytv_database"
        ).fallbackToDestructiveMigration()
        .build()
    }

    @Provides
    fun provideBlockedDao(database: AppDatabase): BlockedDao {
        return database.blockedDao()
    }

    @Provides
    fun provideCategorySortDao(database: AppDatabase): com.example.erdytv.data.local.dao.CategorySortDao {
        return database.categorySortDao()
    }
}
