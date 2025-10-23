package com.example.lostandfound.di

import com.example.lostandfound.data.repository.ClaimRepository
import com.example.lostandfound.data.repository.ClaimRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class ClaimModule {

    @Binds
    @Singleton
    abstract fun bindClaimRepository(claimRepositoryImpl: ClaimRepositoryImpl): ClaimRepository
}
