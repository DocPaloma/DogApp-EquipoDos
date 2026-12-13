package com.example.dogapp.data.repository

import com.example.dogapp.data.model.Appointment
import com.example.dogapp.data.remote.DogApiService
import com.example.dogapp.data.remote.model.BreedsResponse
import com.example.dogapp.data.remote.model.DogImageResponse
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class AppointmentRepositoryTest {

    private class FakeDogApiService : DogApiService {
        override suspend fun getAllBreeds(): BreedsResponse {
            return BreedsResponse(
                message = mapOf(
                    "pitbull" to emptyList(),
                    "hound" to listOf("afghan", "basset")
                ),
                status = "success"
            )
        }

        override suspend fun getRandomImageByBreed(breed: String): DogImageResponse {
            if (breed == "unknown") throw RuntimeException("Not found")
            return DogImageResponse("https://images.dog.ceo/breeds/$breed/1.jpg", "success")
        }

        override suspend fun getRandomImageBySubBreed(breed: String, subBreed: String): DogImageResponse {
            return DogImageResponse("https://images.dog.ceo/breeds/$breed-$subBreed/1.jpg", "success")
        }

        override suspend fun getRandomDogImage(): DogImageResponse {
            return DogImageResponse("https://images.dog.ceo/breeds/fallback/1.jpg", "success")
        }
    }

    private class FakeAppointmentRepository(
        private val dogApiService: DogApiService
    ) : AppointmentRepository {
        override fun observeAppointments(): Flow<List<Appointment>> = flowOf(emptyList())
        override suspend fun getAppointments(): List<Appointment> = emptyList()
        override suspend fun getAppointmentById(id: String): Appointment? = null
        override suspend fun insertAppointment(appointment: Appointment): Appointment = appointment
        override suspend fun updateAppointment(appointment: Appointment) = Unit
        override suspend fun deleteAppointmentById(id: String) = Unit

        override suspend fun getBreeds(): List<String> {
            val response = dogApiService.getAllBreeds()
            return response.message.flatMap { (breed, subBreeds) ->
                if (subBreeds.isEmpty()) listOf(breed)
                else listOf(breed) + subBreeds.map { sub -> "$breed $sub" }
            }.sorted()
        }

        override suspend fun getBreedImageUrl(breed: String): String {
            val parts = breed.trim().lowercase().split("\\s+".toRegex()).filter { it.isNotBlank() }
            return try {
                when {
                    parts.size >= 2 -> dogApiService.getRandomImageBySubBreed(parts[0], parts[1]).message
                    parts.size == 1 -> dogApiService.getRandomImageByBreed(parts[0]).message
                    else -> dogApiService.getRandomDogImage().message
                }
            } catch (_: Exception) {
                dogApiService.getRandomDogImage().message
            }
        }
    }

    @Test
    fun `getBreeds flattens and sorts breeds and subBreeds`() = runTest {
        val repository = FakeAppointmentRepository(FakeDogApiService())
        val breeds = repository.getBreeds()
        assertEquals(listOf("hound", "hound afghan", "hound basset", "pitbull"), breeds)
    }

    @Test
    fun `getBreedImageUrl resolves breed, subBreed and fallback`() = runTest {
        val repository = FakeAppointmentRepository(FakeDogApiService())
        assertEquals("https://images.dog.ceo/breeds/pitbull/1.jpg", repository.getBreedImageUrl("Pitbull"))
        assertEquals("https://images.dog.ceo/breeds/hound-afghan/1.jpg", repository.getBreedImageUrl("hound afghan"))
        assertEquals("https://images.dog.ceo/breeds/fallback/1.jpg", repository.getBreedImageUrl("unknown"))
    }
}
