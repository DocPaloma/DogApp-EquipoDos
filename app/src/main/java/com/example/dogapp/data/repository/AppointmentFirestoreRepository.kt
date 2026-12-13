package com.example.dogapp.data.repository

import com.example.dogapp.data.model.Appointment
import kotlinx.coroutines.flow.Flow

interface AppointmentFirestoreRepository {
    fun observeAppointments(): Flow<List<Appointment>>
    suspend fun getAppointments(): List<Appointment>
    suspend fun getAppointmentById(id: String): Appointment?
    suspend fun insertAppointment(appointment: Appointment): Appointment
    suspend fun updateAppointment(appointment: Appointment)
    suspend fun deleteAppointmentById(id: String)
    suspend fun getBreeds(): List<String>
    suspend fun getBreedImageUrl(breed: String): String
}
