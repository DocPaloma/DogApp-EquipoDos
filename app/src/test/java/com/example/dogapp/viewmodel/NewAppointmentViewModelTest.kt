package com.example.dogapp.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.example.dogapp.data.model.Appointment
import com.example.dogapp.data.repository.AppointmentRepository
import com.example.dogapp.util.MainDispatcherRule
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.argThat
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

class NewAppointmentViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var repository: AppointmentRepository
    private lateinit var viewModel: NewAppointmentViewModel

    @Before
    fun setUp() = runTest {
        repository = mock()
        whenever(repository.getBreeds()).thenReturn(listOf("akita", "pitbull", "pug"))
        viewModel = NewAppointmentViewModel(repository)
    }

    @Test
    fun `loadBreeds populates breeds LiveData on success`() = runTest {
        verify(repository).getBreeds()
        assertEquals(listOf("akita", "pitbull", "pug"), viewModel.breeds.value)
        assertEquals(false, viewModel.isLoadingBreeds.value)
    }

    @Test
    fun `loadBreeds sets errorMessage when repository fails`() = runTest {
        whenever(repository.getBreeds()).thenThrow(RuntimeException("Network error"))

        viewModel.loadBreeds()

        assertEquals("No se pudo cargar la lista de razas", viewModel.errorMessage.value)
        assertEquals(false, viewModel.isLoadingBreeds.value)
    }

    @Test
    fun `isFormValid rejects missing fields, invalid phone and default symptom`() {
        assertFalse(viewModel.isFormValid("", "pitbull", "Walter", "3001234567", "No come"))
        assertEquals("Completa todos los campos obligatorios", viewModel.errorMessage.value)

        assertFalse(viewModel.isFormValid("Cory", "pitbull", "Walter", "300abc", "No come"))
        assertEquals("Ingresa un teléfono válido", viewModel.errorMessage.value)

        assertFalse(viewModel.isFormValid("Cory", "pitbull", "Walter", "3001234567", "Síntomas"))
        assertEquals("Selecciona un síntoma", viewModel.errorMessage.value)

        assertTrue(viewModel.isFormValid("Cory", "pitbull", "Walter", "3001234567", "No come"))
    }

    @Test
    fun `saveAppointment fetches breed image, inserts into repository and sets appointmentSaved`() = runTest {
        val imageUrl = "https://images.dog.ceo/breeds/akita/dog.jpg"
        whenever(repository.getBreedImageUrl("akita")).thenReturn(imageUrl)
        whenever(repository.insertAppointment(any())).thenReturn(
            Appointment(
                id = "doc-1",
                turnNumber = 1,
                petName = "Toby",
                breed = "akita",
                ownerName = "Laura",
                phone = "3001234567",
                symptom = "Solo duerme",
                imageUrl = imageUrl
            )
        )

        viewModel.saveAppointment(" Toby ", "akita", " Laura ", "3001234567", "Solo duerme")

        verify(repository).getBreedImageUrl("akita")
        verify(repository).insertAppointment(
            argThat {
                petName == "Toby" &&
                    breed == "akita" &&
                    ownerName == "Laura" &&
                    phone == "3001234567" &&
                    symptom == "Solo duerme" &&
                    this.imageUrl == imageUrl
            }
        )
        assertEquals(true, viewModel.appointmentSaved.value)
        assertEquals(false, viewModel.isLoading.value)
    }

    @Test
    fun `saveAppointment does not call repository when symptom is missing`() = runTest {
        viewModel.saveAppointment("Toby", "akita", "Laura", "3001234567", "Síntomas")

        verify(repository, never()).insertAppointment(any())
        assertEquals("Selecciona un síntoma", viewModel.errorMessage.value)
        assertEquals(false, viewModel.appointmentSaved.value)
    }

    @Test
    fun `onNavigationHandled and onErrorHandled reset flags`() = runTest {
        whenever(repository.getBreedImageUrl(any())).thenThrow(RuntimeException("Save error"))
        viewModel.saveAppointment("Toby", "akita", "Laura", "3001234567", "No come")
        viewModel.onErrorHandled()
        assertNull(viewModel.errorMessage.value)

        org.mockito.kotlin.doReturn("https://img.jpg").whenever(repository).getBreedImageUrl("akita")
        org.mockito.kotlin.doReturn(Appointment(id = "1")).whenever(repository).insertAppointment(any())
        viewModel.saveAppointment("Toby", "akita", "Laura", "3001234567", "No come")
        viewModel.onNavigationHandled()
        assertEquals(false, viewModel.appointmentSaved.value)
    }
}
