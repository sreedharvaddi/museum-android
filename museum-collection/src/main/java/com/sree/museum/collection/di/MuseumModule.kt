package com.sree.museum.collection.di

import com.sree.museum.collection.data.MuseumRepoImpl
import com.sree.museum.collection.data.api.MuseumApi
import com.sree.museum.collection.data.api.MuseumItemSearchApi
import com.sree.museum.collection.domain.MuseumRepo
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class MuseumModule {

    @Binds
    @Singleton
    abstract fun bindMuseumRepo(museumRepoImpl: MuseumRepoImpl): MuseumRepo

    companion object {
        @Provides
        @Singleton
        fun provideMuseumApi(retrofit: Retrofit): MuseumApi = retrofit.create(MuseumApi::class.java)

        @Provides
        @Singleton
        fun provideMuseumSearchApi(retrofit: Retrofit): MuseumItemSearchApi =
            retrofit.create(MuseumItemSearchApi::class.java)
    }
}
