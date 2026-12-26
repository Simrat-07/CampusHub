package com.example.campushub.di

import com.example.campushub.data.repository.EventsRepository
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@EntryPoint
@InstallIn(SingletonComponent::class)
interface WorkerEntryPoint {
    fun eventsRepository() : EventsRepository
}