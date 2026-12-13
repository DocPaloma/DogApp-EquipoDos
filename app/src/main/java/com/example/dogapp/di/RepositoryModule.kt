package com.example.dogapp.di

import com.example.dogapp.repository.AppointmentRepository
import com.example.dogapp.repository.AuthRepository
import com.example.dogapp.repository.FirebaseAuthRepository
import com.example.dogapp.repository.FirestoreAppointmentRepository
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
    abstract fun bindAppointmentRepository(
        impl: FirestoreAppointmentRepository
    ): AppointmentRepository
}
