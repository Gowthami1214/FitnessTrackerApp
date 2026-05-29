package com.example.fitnesstrackerapp.di

import android.content.Context
import androidx.room.Room
import com.example.fitnesstrackerapp.data.local.AppDatabase
import com.example.fitnesstrackerapp.data.local.dao.FitnessDao
import com.example.fitnesstrackerapp.data.local.dao.SleepDao
import com.example.fitnesstrackerapp.data.local.dao.WaterDao
import com.example.fitnesstrackerapp.data.repository.FitnessRepositoryImpl
import com.example.fitnesstrackerapp.data.repository.SleepRepositoryImpl
import com.example.fitnesstrackerapp.data.repository.UserRepositoryImpl
import com.example.fitnesstrackerapp.data.repository.WaterRepositoryImpl
import com.example.fitnesstrackerapp.domain.repository.FitnessRepository
import com.example.fitnesstrackerapp.domain.repository.SleepRepository
import com.example.fitnesstrackerapp.domain.repository.UserRepository
import com.example.fitnesstrackerapp.domain.repository.WaterRepository
import dagger.Binds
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
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "fitness_tracker_db"
        ).fallbackToDestructiveMigration().build()
    }

    @Provides
    @Singleton
    fun provideFitnessDao(database: AppDatabase): FitnessDao = database.fitnessDao()

    @Provides
    @Singleton
    fun provideWaterDao(database: AppDatabase): WaterDao = database.waterDao()

    @Provides
    @Singleton
    fun provideSleepDao(database: AppDatabase): SleepDao = database.sleepDao()
}

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindUserRepository(impl: UserRepositoryImpl): UserRepository

    @Binds
    @Singleton
    abstract fun bindFitnessRepository(impl: FitnessRepositoryImpl): FitnessRepository

    @Binds
    @Singleton
    abstract fun bindWaterRepository(impl: WaterRepositoryImpl): WaterRepository

    @Binds
    @Singleton
    abstract fun bindSleepRepository(impl: SleepRepositoryImpl): SleepRepository
}
