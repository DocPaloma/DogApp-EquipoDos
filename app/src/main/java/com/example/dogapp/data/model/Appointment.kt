package com.example.dogapp.data.model

import com.example.dogapp.data.local.AppointmentEntity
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
) : Serializable {

    fun toLegacyEntity(): AppointmentEntity {
        return AppointmentEntity(
            id = turnNumber,
            petName = petName,
            breed = breed,
            ownerName = ownerName,
            phone = phone,
            symptom = symptom,
            imageUrl = imageUrl
        )
    }
}
