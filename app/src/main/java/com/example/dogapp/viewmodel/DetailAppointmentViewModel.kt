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
class DetailAppointmentViewModel @Inject constructor(
    private val repository: AppointmentFirestoreRepository
) : ViewModel() {

    private val _appointment = MutableLiveData<Appointment?>()
    val appointment: LiveData<Appointment?> = _appointment

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _appointmentDeleted = MutableLiveData(false)
    val appointmentDeleted: LiveData<Boolean> = _appointmentDeleted

    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> = _errorMessage

    fun loadAppointment(appointmentId: String) {
        if (appointmentId.isBlank()) return

        _isLoading.value = true
        viewModelScope.launch {
            try {
                _appointment.value = repository.getAppointmentById(appointmentId)
            } catch (_: Exception) {
                _errorMessage.value = "No se pudo cargar el detalle de la cita"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun deleteAppointment(appointmentId: String) {
        if (_isLoading.value == true || appointmentId.isBlank()) return

        _isLoading.value = true
        viewModelScope.launch {
            try {
                repository.deleteAppointmentById(appointmentId)
                _appointmentDeleted.value = true
            } catch (_: Exception) {
                _errorMessage.value = "No se pudo eliminar la cita"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun onDeletionHandled() {
        _appointmentDeleted.value = false
    }

    fun onErrorHandled() {
        _errorMessage.value = null
    }
}
