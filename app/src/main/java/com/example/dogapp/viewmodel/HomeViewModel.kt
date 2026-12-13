package com.example.dogapp.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dogapp.data.model.Appointment
import com.example.dogapp.data.repository.AppointmentFirestoreRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: AppointmentFirestoreRepository
) : ViewModel() {

    private val _appointments = MutableLiveData<List<Appointment>>(emptyList())
    val appointments: LiveData<List<Appointment>> = _appointments

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> = _errorMessage

    private var appointmentsJob: Job? = null

    init {
        loadAppointments()
    }

    fun loadAppointments() {
        appointmentsJob?.cancel()
        appointmentsJob = viewModelScope.launch {
            repository.observeAppointments()
                .onStart { _isLoading.value = true }
                .catch {
                    _isLoading.value = false
                    _errorMessage.value = "No se pudieron cargar las citas"
                }
                .collect { items ->
                    _appointments.value = items
                    _isLoading.value = false
                }
        }
    }

    fun onErrorHandled() {
        _errorMessage.value = null
    }
}
