package com.ironmeddie.stogramm.data.di

import android.content.Context
import androidx.room.Room
import com.ironmeddie.data.data.repository.MyRepositoryImpl
import com.ironmeddie.stogramm.data.data.dao.UserDB
import com.ironmeddie.stogramm.data.data.dao.UserDao
import com.ironmeddie.stogramm.data.data.remote.FirebaseAuthApp
import com.ironmeddie.stogramm.data.data.remote.FirebaseStorageApp
import com.ironmeddie.stogramm.data.data.remote.MyFireStore
import com.ironmeddie.stogramm.data.domain.repository.MyRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module()
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    fun firebaseStorage(): FirebaseStorageApp =
        FirebaseStorageApp() // что делать, если это устройтво без сервисов? надо бы предотвратить креши и выводить ошибку в интерфейсе

    @Provides
    fun provideRepo(): FirebaseAuthApp = FirebaseAuthApp()
    // что делать, если это устройтво без сервисов? надо бы предотвратить креши и выводить ошибку в интерфейсе

    @Provides
    fun provideFireStore(): MyFireStore =
        MyFireStore() // что делать, если это устройтво без сервисов? надо бы предотвратить креши и выводить ошибку в интерфейсе

    @Provides
    @Singleton
    fun providerepository(
        userDao: UserDao,
        firebaseAuth: FirebaseAuthApp,
        storage: FirebaseStorageApp,
        fireStore: MyFireStore
    ): MyRepository = MyRepositoryImpl(userDao, firebaseAuth, storage, fireStore)

    @Provides
    @Singleton
    fun provideArticleDataBase(@ApplicationContext context: Context) =
        Room.databaseBuilder(context, UserDB::class.java, "profile_database").build()

    @Provides
    fun provideArticleDao(appDatabase: UserDB): UserDao = appDatabase.getUserDAO()


}