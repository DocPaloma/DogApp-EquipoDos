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
import org.mockito.kotlin.argThat
import org.mockito.kotlin.doThrow
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

class EditAppointmentViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var repository: AppointmentRepository
    private lateinit var viewModel: EditAppointmentViewModel

    private val originalAppointment = Appointment(
        id = "doc-1",
        turnNumber = 1,
        petName = "Cory",
        breed = "pitbull",
        ownerName = "Walter",
        phone = "3045675518",
        symptom = "Tiene garrapatas",
        imageUrl = "https://images.dog.ceo/breeds/pitbull/1.jpg",
        createdAt = 1_000L
    )

    @Before
    fun setUp() = runTest {
        repository = mock()
        whenever(repository.getBreeds()).thenReturn(listOf("akita", "pitbull", "pug"))
        viewModel = EditAppointmentViewModel(repository)
    }

    @Test
    fun `loadAppointment loads existing appointment by id`() = runTest {
        whenever(repository.getAppointmentById("doc-1")).thenReturn(originalAppointment)

        viewModel.loadAppointment("doc-1")

        verify(repository).getAppointmentById("doc-1")
        assertEquals(originalAppointment, viewModel.appointment.value)
    }

    @Test
    fun `updateAppointment keeps imageUrl when breed is unchanged`() = runTest {
        viewModel.updateAppointment(
            original = originalAppointment,
            petName = " Cory Updated ",
            breed = "Pitbull",
            ownerName = " Walter Medina ",
            phone = "3001112233"
        )

        verify(repository, never()).getBreedImageUrl(any())
        verify(repository).updateAppointment(
            argThat {
                id == "doc-1" &&
                    turnNumber == 1 &&
                    petName == "Cory Updated" &&
                    breed == "Pitbull" &&
                    ownerName == "Walter Medina" &&
                    phone == "3001112233" &&
                    symptom == "Tiene garrapatas" &&
                    imageUrl == originalAppointment.imageUrl
            }
        )
        assertEquals(true, viewModel.appointmentUpdated.value)
    }

    @Test
    fun `updateAppointment fetches new imageUrl when breed changes`() = runTest {
        val newImageUrl = "https://images.dog.ceo/breeds/pug/9.jpg"
        whenever(repository.getBreedImageUrl("pug")).thenReturn(newImageUrl)

        viewModel.updateAppointment(
            original = originalAppointment,
            petName = "Cory",
            breed = "pug",
            ownerName = "Walter",
            phone = "3045675518"
        )

        verify(repository).getBreedImageUrl("pug")
        verify(repository).updateAppointment(argThat { breed == "pug" && imageUrl == newImageUrl })
        assertEquals(true, viewModel.appointmentUpdated.value)
    }

    @Test
    fun `updateAppointment rejects invalid phone and handles repository error`() = runTest {
        viewModel.updateAppointment(originalAppointment, "Cory", "pitbull", "Walter", "123abc")
        verify(repository, never()).updateAppointment(any())
        assertEquals("Ingresa un teléfono válido", viewModel.errorMessage.value)

        doThrow(RuntimeException("Update error")).whenever(repository).updateAppointment(any())
        viewModel.updateAppointment(originalAppointment, "Cory", "pitbull", "Walter", "3045675518")
        assertEquals("No se pudo actualizar la cita", viewModel.errorMessage.value)
        assertEquals(false, viewModel.appointmentUpdated.value)
    }

    @Test
    fun `onUpdateHandled and onErrorHandled reset flags`() = runTest {
        viewModel.updateAppointment(originalAppointment, "Cory", "pitbull", "Walter", "3045675518")
        viewModel.onUpdateHandled()
        assertEquals(false, viewModel.appointmentUpdated.value)

        viewModel.updateAppointment(originalAppointment, "", "pitbull", "Walter", "3045675518")
        viewModel.onErrorHandled()
        assertNull(viewModel.errorMessage.value)
    }
}
