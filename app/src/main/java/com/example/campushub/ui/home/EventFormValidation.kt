package com.example.campushub.ui.home

enum class EventCategory(val label: String) {
    TECHNOLOGY("Technology"),
    SPORTS("Sports"),
    CULTURAL("Cultural"),
    CAREER("Career"),
    SEMINAR("Seminar"),
    GENERAL("General")
}

object EventFormValidation {
    const val TITLE_LIMIT = 80
    const val LOCATION_LIMIT = 100
    const val DESCRIPTION_LIMIT = 1000

    fun isValid(title: String, location: String, description: String): Boolean =
        title.isNotBlank() && title.length <= TITLE_LIMIT &&
            location.isNotBlank() && location.length <= LOCATION_LIMIT &&
            description.length <= DESCRIPTION_LIMIT
}
