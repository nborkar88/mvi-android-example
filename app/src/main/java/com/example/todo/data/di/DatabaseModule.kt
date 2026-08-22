package com.example.todo.data.di

import android.content.Context
import androidx.room.Room
import com.example.todo.data.local.TaskDao
import com.example.todo.data.local.TodoDatabase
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
    fun provideDatabase(@ApplicationContext context: Context): TodoDatabase =
        Room.databaseBuilder(context, TodoDatabase::class.java, "todo.db").build()

    @Provides
    fun provideTaskDao(db: TodoDatabase): TaskDao = db.taskDao()
}
