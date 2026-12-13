package com.example.dogapp.di

import com.example.dogapp.data.repository.AppointmentFirestoreRepository
import com.example.dogapp.data.repository.AuthRepository
import com.example.dogapp.data.repository.FirebaseAuthRepository
import com.example.dogapp.data.repository.FirestoreAppointmentRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindAuthRepository(
        impl: FirebaseAuthRepository
    ): AuthRepository

    @Binds
    @Singleton
    abstract fun bindAppointmentFirestoreRepository(
        impl: FirestoreAppointmentRepository
    ): AppointmentFirestoreRepository
}
