package com.xiaoya.alisttv.di

import com.xiaoya.alisttv.data.repository.AuthRepository
import com.xiaoya.alisttv.data.repository.AuthRepositoryImpl
import com.xiaoya.alisttv.data.repository.FileRepository
import com.xiaoya.alisttv.data.repository.FileRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository

    @Binds
    @Singleton
    abstract fun bindFileRepository(impl: FileRepositoryImpl): FileRepository
}