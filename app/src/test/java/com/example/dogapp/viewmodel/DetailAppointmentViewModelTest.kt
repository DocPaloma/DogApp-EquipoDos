package com.example.dogapp.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.example.dogapp.data.model.Appointment
import com.example.dogapp.data.repository.AppointmentRepository
import com.example.dogapp.util.MainDispatcherRule
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.doThrow
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

class DetailAppointmentViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var repository: AppointmentRepository
    private lateinit var viewModel: DetailAppointmentViewModel

    @Before
    fun setUp() {
        repository = mock()
        viewModel = DetailAppointmentViewModel(repository)
    }

    @Test
    fun `loadAppointment fetches appointment from Firestore repository`() = runTest {
        val expected = Appointment(id = "doc-1", turnNumber = 1, petName = "Cory", breed = "pitbull")
        whenever(repository.getAppointmentById("doc-1")).thenReturn(expected)

        viewModel.loadAppointment("doc-1")

        verify(repository).getAppointmentById("doc-1")
        assertEquals(expected, viewModel.appointment.value)
        assertEquals(false, viewModel.isLoading.value)
    }

    @Test
    fun `loadAppointment handles exception and blank id`() = runTest {
        viewModel.loadAppointment("")
        verify(repository, never()).getAppointmentById(any())

        whenever(repository.getAppointmentById("doc-1")).thenThrow(RuntimeException("Error"))
        viewModel.loadAppointment("doc-1")

        assertEquals("No se pudo cargar el detalle de la cita", viewModel.errorMessage.value)
        assertEquals(false, viewModel.isLoading.value)
    }

    @Test
    fun `deleteAppointment removes document and sets appointmentDeleted`() = runTest {
        viewModel.deleteAppointment("doc-1")

        verify(repository).deleteAppointmentById("doc-1")
        assertEquals(true, viewModel.appointmentDeleted.value)
        assertEquals(false, viewModel.isLoading.value)
    }

    @Test
    fun `deleteAppointment sets errorMessage on failure`() = runTest {
        doThrow(RuntimeException("Delete failed")).whenever(repository).deleteAppointmentById("doc-1")

        viewModel.deleteAppointment("doc-1")

        assertEquals(false, viewModel.appointmentDeleted.value)
        assertEquals("No se pudo eliminar la cita", viewModel.errorMessage.value)
    }

    @Test
    fun `onDeletionHandled and onErrorHandled reset flags`() = runTest {
        viewModel.deleteAppointment("doc-1")
        viewModel.onDeletionHandled()
        assertEquals(false, viewModel.appointmentDeleted.value)

        doThrow(RuntimeException("Delete failed")).whenever(repository).deleteAppointmentById("doc-2")
        viewModel.deleteAppointment("doc-2")
        viewModel.onErrorHandled()
        assertNull(viewModel.errorMessage.value)
    }
}
