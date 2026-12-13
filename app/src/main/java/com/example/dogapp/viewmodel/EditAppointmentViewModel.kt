package com.example.dogapp.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dogapp.data.model.Appointment
import com.example.dogapp.data.repository.AppointmentFirestoreRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class EditAppointmentViewModel @Inject constructor(
    private val repository: AppointmentFirestoreRepository
) : ViewModel() {

    private val _appointment = MutableLiveData<Appointment?>()
    val appointment: LiveData<Appointment?> = _appointment

    private val _breeds = MutableLiveData<List<String>>()
    val breeds: LiveData<List<String>> = _breeds

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _appointmentUpdated = MutableLiveData(false)
    val appointmentUpdated: LiveData<Boolean> = _appointmentUpdated

    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> = _errorMessage

    init {
        loadBreeds()
    }

    fun loadAppointment(appointmentId: String) {
        if (appointmentId.isBlank()) return

        _isLoading.value = true
        viewModelScope.launch {
            try {
                _appointment.value = repository.getAppointmentById(appointmentId)
            } catch (_: Exception) {
                _errorMessage.value = "No se pudo cargar la cita"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun loadBreeds() {
        viewModelScope.launch {
            try {
                _breeds.value = repository.getBreeds()
            } catch (_: Exception) {
                _errorMessage.value = "No se pudo cargar la lista de razas"
            }
        }
    }

    fun updateAppointment(
        original: Appointment,
        petName: String,
        breed: String,
        ownerName: String,
        phone: String
    ) {
        // Implementación en #58
    }

    fun onUpdateHandled() {
        _appointmentUpdated.value = false
    }

    fun onErrorHandled() {
        _errorMessage.value = null
    }
}
