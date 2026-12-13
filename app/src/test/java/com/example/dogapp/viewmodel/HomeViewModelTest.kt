package com.example.dogapp.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.example.dogapp.data.model.Appointment
import com.example.dogapp.data.repository.AppointmentRepository
import com.example.dogapp.util.MainDispatcherRule
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.times
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

class HomeViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val sampleAppointments = listOf(
        Appointment(
            id = "doc-1",
            turnNumber = 1,
            petName = "Cory",
            breed = "pitbull",
            ownerName = "Walter",
            phone = "3045675518",
            symptom = "Fractura extremidad",
            imageUrl = "https://images.dog.ceo/breeds/pitbull/1.jpg"
        ),
        Appointment(
            id = "doc-2",
            turnNumber = 2,
            petName = "Zeus",
            breed = "pug",
            ownerName = "Ana",
            phone = "3112223344",
            symptom = "Solo duerme",
            imageUrl = "https://images.dog.ceo/breeds/pug/2.jpg"
        )
    )

    @Test
    fun `loadAppointments collects Firestore flow and updates appointments`() {
        val repository: AppointmentRepository = mock()
        whenever(repository.observeAppointments()).thenReturn(flowOf(sampleAppointments))

        val viewModel = HomeViewModel(repository)

        verify(repository, times(1)).observeAppointments()
        assertEquals(sampleAppointments, viewModel.appointments.value)
        assertEquals(false, viewModel.isLoading.value)
        assertNull(viewModel.errorMessage.value)
    }

    @Test
    fun `loadAppointments sets errorMessage when flow throws`() {
        val repository: AppointmentRepository = mock()
        whenever(repository.observeAppointments()).thenReturn(
            flow { throw RuntimeException("Firestore error") }
        )

        val viewModel = HomeViewModel(repository)

        assertEquals("No se pudieron cargar las citas", viewModel.errorMessage.value)
        assertEquals(false, viewModel.isLoading.value)
    }

    @Test
    fun `onErrorHandled clears errorMessage`() {
        val repository: AppointmentRepository = mock()
        whenever(repository.observeAppointments()).thenReturn(
            flow { throw RuntimeException("Firestore error") }
        )

        val viewModel = HomeViewModel(repository)
        viewModel.onErrorHandled()

        assertNull(viewModel.errorMessage.value)
    }
}
