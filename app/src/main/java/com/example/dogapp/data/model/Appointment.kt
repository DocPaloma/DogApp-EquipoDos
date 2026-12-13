package com.example.dogapp.data.model

import java.io.Serializable

data class Appointment(
    val id: String = "",
    val turnNumber: Int = 0,
    val petName: String = "",
    val breed: String = "",
    val ownerName: String = "",
    val phone: String = "",
    val symptom: String = "",
    val imageUrl: String = "",
    val createdAt: Long = 0L
) : Serializable
