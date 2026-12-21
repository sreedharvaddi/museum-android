package com.sree.museum.detail.di

import com.sree.museum.detail.data.MuseumDetailApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object MuseumDetailModule {

    @Provides
    @Singleton
    fun provideMuseumDetailApi(retrofit: Retrofit): MuseumDetailApi =
        retrofit.create(MuseumDetailApi::class.java)
}
