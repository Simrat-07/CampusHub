package com.example.campushub.di

import com.example.campushub.data.repository.AuthRepository
import com.example.campushub.data.repository.AuthRepositoryImpl
import com.example.campushub.data.repository.EventsRepository
import com.example.campushub.data.repository.EventsRepositoryImpl
import com.example.campushub.data.repository.FeedRepository
import com.example.campushub.data.repository.FeedRepositoryImpl
import com.example.campushub.data.repository.NotificationRepository
import com.example.campushub.data.repository.NotificationRepositoryImpl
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
    abstract fun bindEventsRepository(eventsRepositoryImpl: EventsRepositoryImpl) : EventsRepository
    @Binds
    @Singleton
    abstract fun bindAuthRepository(authRepositoryImpl: AuthRepositoryImpl) : AuthRepository
    @Binds
    @Singleton
    abstract fun bindFeedRepository(feedRepositoryImpl: FeedRepositoryImpl) : FeedRepository
    @Binds
    @Singleton
    abstract fun bindNotificationRepository(notificationRepositoryImpl: NotificationRepositoryImpl) : NotificationRepository
}