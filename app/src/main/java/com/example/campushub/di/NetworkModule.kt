package com.example.campushub.di

import com.example.campushub.data.network.CampusHubAPIService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient{
        return OkHttpClient.Builder().connectTimeout(30, TimeUnit.SECONDS ).readTimeout(30,
            TimeUnit.SECONDS).writeTimeout(60, TimeUnit.SECONDS).build()
    }
    @Provides
    @Singleton
    fun provideCampusHubAPIService(): CampusHubAPIService {
        val json = Json {
            ignoreUnknownKeys = true
            coerceInputValues = true
        }
        return Retrofit.Builder().baseUrl("https://campushub.free.beeceptor.com/")
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType())).build()
            .create(CampusHubAPIService::class.java)
    }
}