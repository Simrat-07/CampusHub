package com.example.campushub.di

import android.content.Context
import androidx.room.Room
import com.example.campushub.data.local.CampusHubDatabase
import com.example.campushub.data.local.EventDao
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
    fun provideDatabase(@ApplicationContext context: Context): CampusHubDatabase{
        return Room.databaseBuilder(context, CampusHubDatabase::class.java,"campushub.db").addMigrations(CampusHubDatabase.MIGRATION_1_2).build()
    }
    @Provides
    fun provideEventDao(database: CampusHubDatabase): EventDao{
        return database.eventDao()
    }
}