package com.example.campushub.data.network

import retrofit2.http.GET
import retrofit2.http.Path

interface CampusHubAPIService {
    @GET("events")
    suspend fun getEvents() : List<EventDto>

    @GET("events/{id}")
    suspend fun getEventByID(@Path("id") id: String) : EventDto

}