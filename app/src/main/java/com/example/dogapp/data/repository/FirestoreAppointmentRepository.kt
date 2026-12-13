package com.example.dogapp.data.repository

import com.example.dogapp.data.model.Appointment
import com.example.dogapp.data.remote.DogApiService
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirestoreAppointmentRepository @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val dogApiService: DogApiService
) : AppointmentRepository {

    private val appointmentsCollection = firestore.collection(COLLECTION_APPOINTMENTS)
    private val counterDocRef = firestore.collection(COLLECTION_COUNTERS).document(DOC_APPOINTMENTS_COUNTER)

    override fun observeAppointments(): Flow<List<Appointment>> = callbackFlow {
        val registration = appointmentsCollection
            .orderBy(FIELD_TURN_NUMBER, Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val items = snapshot?.documents?.mapNotNull { it.toAppointment() }.orEmpty()
                trySend(items)
            }
        awaitClose { registration.remove() }
    }

    override suspend fun getAppointments(): List<Appointment> {
        val snapshot = appointmentsCollection
            .orderBy(FIELD_TURN_NUMBER, Query.Direction.ASCENDING)
            .get()
            .await()
        return snapshot.documents.mapNotNull { it.toAppointment() }
    }

    override suspend fun getAppointmentById(id: String): Appointment? {
        if (id.isBlank()) return null
        val snapshot = appointmentsCollection.document(id).get().await()
        return if (snapshot.exists()) snapshot.toAppointment() else null
    }

    override suspend fun insertAppointment(appointment: Appointment): Appointment {
        val newDocRef = appointmentsCollection.document()
        val now = if (appointment.createdAt > 0L) appointment.createdAt else System.currentTimeMillis()

        return firestore.runTransaction { transaction ->
            val counterSnapshot = transaction.get(counterDocRef)
            val currentTurn = counterSnapshot.getLong(FIELD_LAST_TURN)?.toInt() ?: 0
            val nextTurn = currentTurn + 1

            val newAppointment = appointment.copy(
                id = newDocRef.id,
                turnNumber = nextTurn,
                createdAt = now
            )

            transaction.set(
                counterDocRef,
                mapOf(FIELD_LAST_TURN to nextTurn),
                SetOptions.merge()
            )
            transaction.set(newDocRef, newAppointment.toMap())
            newAppointment
        }.await()
    }

    override suspend fun updateAppointment(appointment: Appointment) {
        if (appointment.id.isBlank()) return
        appointmentsCollection
            .document(appointment.id)
            .set(appointment.toMap(), SetOptions.merge())
            .await()
    }

    override suspend fun deleteAppointmentById(id: String) {
        if (id.isBlank()) return
        appointmentsCollection.document(id).delete().await()
    }

    override suspend fun getBreeds(): List<String> = fetchBreeds(dogApiService)

    override suspend fun getBreedImageUrl(breed: String): String =
        fetchBreedImageUrl(dogApiService, breed)

    private fun DocumentSnapshot.toAppointment(): Appointment? {
        if (!exists()) return null
        return Appointment(
            id = id,
            turnNumber = getLong(FIELD_TURN_NUMBER)?.toInt() ?: 0,
            petName = getString(FIELD_PET_NAME).orEmpty(),
            breed = getString(FIELD_BREED).orEmpty(),
            ownerName = getString(FIELD_OWNER_NAME).orEmpty(),
            phone = getString(FIELD_PHONE).orEmpty(),
            symptom = getString(FIELD_SYMPTOM).orEmpty(),
            imageUrl = getString(FIELD_IMAGE_URL).orEmpty(),
            createdAt = getLong(FIELD_CREATED_AT) ?: 0L
        )
    }

    private fun Appointment.toMap(): Map<String, Any> = mapOf(
        FIELD_TURN_NUMBER to turnNumber,
        FIELD_PET_NAME to petName,
        FIELD_BREED to breed,
        FIELD_OWNER_NAME to ownerName,
        FIELD_PHONE to phone,
        FIELD_SYMPTOM to symptom,
        FIELD_IMAGE_URL to imageUrl,
        FIELD_CREATED_AT to createdAt
    )

    companion object {
        private const val COLLECTION_APPOINTMENTS = "appointments"
        private const val COLLECTION_COUNTERS = "counters"
        private const val DOC_APPOINTMENTS_COUNTER = "appointments"
        private const val FIELD_LAST_TURN = "lastTurn"
        private const val FIELD_TURN_NUMBER = "turnNumber"
        private const val FIELD_PET_NAME = "petName"
        private const val FIELD_BREED = "breed"
        private const val FIELD_OWNER_NAME = "ownerName"
        private const val FIELD_PHONE = "phone"
        private const val FIELD_SYMPTOM = "symptom"
        private const val FIELD_IMAGE_URL = "imageUrl"
        private const val FIELD_CREATED_AT = "createdAt"

        internal suspend fun fetchBreeds(dogApiService: DogApiService): List<String> {
            val response = dogApiService.getAllBreeds()
            return response.message.flatMap { (breed, subBreeds) ->
                if (subBreeds.isEmpty()) {
                    listOf(breed)
                } else {
                    listOf(breed) + subBreeds.map { sub -> "$breed $sub" }
                }
            }.sorted()
        }

        internal suspend fun fetchBreedImageUrl(
            dogApiService: DogApiService,
            breed: String
        ): String {
            val parts = breed.trim().lowercase().split("\\s+".toRegex()).filter { it.isNotBlank() }
            return try {
                when {
                    parts.size >= 2 -> dogApiService.getRandomImageBySubBreed(parts[0], parts[1]).message
                    parts.size == 1 -> dogApiService.getRandomImageByBreed(parts[0]).message
                    else -> dogApiService.getRandomDogImage().message
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                dogApiService.getRandomDogImage().message
            }
        }
    }
}
