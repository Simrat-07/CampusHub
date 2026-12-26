package com.example.campushub.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.campushub.di.WorkerEntryPoint
import dagger.hilt.android.EntryPointAccessors

class SyncEventsWorker (
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context,params){
    override suspend fun doWork(): Result {
        return try {
            val entryPoint = EntryPointAccessors.fromApplication(applicationContext,
                WorkerEntryPoint::class.java)
            val repository = entryPoint.eventsRepository()
            repository.refreshEvents()
            Result.success()
        } catch (e : Exception){
            Result.retry()
        }
    }
}