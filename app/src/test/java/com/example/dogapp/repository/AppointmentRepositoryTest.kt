package com.example.dogapp.repository

import com.example.dogapp.data.remote.DogApiService
import com.example.dogapp.data.remote.model.BreedsResponse
import com.example.dogapp.data.remote.model.DogImageResponse
import com.example.dogapp.repository.FirestoreAppointmentRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

class AppointmentRepositoryTest {

    private lateinit var dogApiService: DogApiService

    @Before
    fun setUp() {
        dogApiService = mock()
    }

    @Test
    fun `getBreeds flattens and sorts breeds and subBreeds`() = runTest {
        whenever(dogApiService.getAllBreeds()).thenReturn(
            BreedsResponse(
                message = mapOf(
                    "pitbull" to emptyList(),
                    "hound" to listOf("afghan", "basset")
                ),
                status = "success"
            )
        )

        val breeds = FirestoreAppointmentRepository.fetchBreeds(dogApiService)

        assertEquals(listOf("hound", "hound afghan", "hound basset", "pitbull"), breeds)
    }

    @Test
    fun `getBreedImageUrl resolves breed, subBreed and fallback`() = runTest {
        whenever(dogApiService.getRandomImageByBreed("pitbull"))
            .thenReturn(DogImageResponse("https://images.dog.ceo/breeds/pitbull/1.jpg", "success"))
        whenever(dogApiService.getRandomImageBySubBreed("hound", "afghan"))
            .thenReturn(DogImageResponse("https://images.dog.ceo/breeds/hound-afghan/1.jpg", "success"))
        whenever(dogApiService.getRandomImageByBreed("unknown"))
            .thenThrow(RuntimeException("Not found"))
        whenever(dogApiService.getRandomDogImage())
            .thenReturn(DogImageResponse("https://images.dog.ceo/breeds/fallback/1.jpg", "success"))

        assertEquals(
            "https://images.dog.ceo/breeds/pitbull/1.jpg",
            FirestoreAppointmentRepository.fetchBreedImageUrl(dogApiService, "Pitbull")
        )
        assertEquals(
            "https://images.dog.ceo/breeds/hound-afghan/1.jpg",
            FirestoreAppointmentRepository.fetchBreedImageUrl(dogApiService, "hound afghan")
        )
        assertEquals(
            "https://images.dog.ceo/breeds/fallback/1.jpg",
            FirestoreAppointmentRepository.fetchBreedImageUrl(dogApiService, "unknown")
        )
    }
}
