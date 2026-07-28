package com.zyudev.mydaily.di

import android.content.Context
import com.zyudev.mydaily.data.StorageManager
import com.zyudev.mydaily.data.db.AppDatabase
import com.zyudev.mydaily.data.db.FocusGoalDao
import com.zyudev.mydaily.data.db.NoteDao
import com.zyudev.mydaily.data.db.TaskDao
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
        return AppDatabase.getDatabase(context)
    }

    @Provides
    fun provideTaskDao(database: AppDatabase): TaskDao {
        return database.taskDao()
    }

    @Provides
    fun provideNoteDao(database: AppDatabase): NoteDao {
        return database.noteDao()
    }

    @Provides
    fun provideFocusGoalDao(database: AppDatabase): FocusGoalDao {
        return database.focusGoalDao()
    }

    @Provides
    @Singleton
    fun provideStorageManager(@ApplicationContext context: Context): StorageManager {
        return StorageManager(context)
    }
}
