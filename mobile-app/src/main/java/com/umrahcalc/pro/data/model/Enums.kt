package com.umrahcalc.pro.data.model

enum class QuoteStatus {
    DRAFT,
    SENT,
    ACCEPTED,
    EXPIRED,
    BOOKED
}

enum class MarginType {
    PERCENTAGE,
    FIXED
}

enum class TransportType {
    PRIVATE_FIXED,
    SHARED_PER_PERSON
}
