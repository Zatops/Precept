package com.precept.app.di

import android.content.Context
import androidx.room.Room
import com.precept.app.data.local.database.PreceptDatabase
import com.precept.app.data.local.database.RecordDao
import com.precept.app.data.local.datastore.SettingsDataStore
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
    fun provideDatabase(@ApplicationContext context: Context): PreceptDatabase {
        return Room.databaseBuilder(
            context,
            PreceptDatabase::class.java,
            "precept_database"
        ).build()
    }

    @Provides
    @Singleton
    fun provideRecordDao(database: PreceptDatabase): RecordDao {
        return database.recordDao()
    }

    @Provides
    @Singleton
    fun provideSettingsDataStore(@ApplicationContext context: Context): SettingsDataStore {
        return SettingsDataStore(context)
    }
}
