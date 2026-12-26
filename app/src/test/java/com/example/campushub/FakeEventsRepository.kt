package com.example.campushub

import com.example.campushub.data.repository.EventsRepository
import com.example.campushub.model.CampusEvent
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class FakeEventsRepository : EventsRepository{
    private val eventsFlow = MutableStateFlow<List<CampusEvent>>(emptyList())
    var shouldThrowError: Boolean=false
    fun setEvents(events: List<CampusEvent>){
        eventsFlow.value = events
    }

    override fun getEvents(): Flow<List<CampusEvent>> {
        return eventsFlow
    }

    override suspend fun refreshEvents() {
        if (shouldThrowError){
            throw Exception("Failed to fetch events from network")
        }
    }

    override fun searchEvents(query: String): Flow<List<CampusEvent>> {
        return eventsFlow.map { list->
            list.filter {
                it.title.contains(query, ignoreCase = true)
            }
        }
    }

    override fun getEventById(id: String): Flow<CampusEvent?> {
        return eventsFlow.map { list->
            list.find { it.id==id }
        }
    }
}