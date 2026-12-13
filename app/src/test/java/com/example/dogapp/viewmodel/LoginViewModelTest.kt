package com.example.dogapp.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.example.dogapp.data.repository.AuthRepository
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
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

class LoginViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var authRepository: AuthRepository
    private lateinit var viewModel: LoginViewModel

    @Before
    fun setUp() {
        authRepository = mock()
        viewModel = LoginViewModel(authRepository)
    }

    @Test
    fun `areCredentialsValid validates email length and numeric 6-digit password`() {
        assertTrue(viewModel.areCredentialsValid("admin@dogapp.com", "123456"))
        assertFalse(viewModel.areCredentialsValid("", "123456"))
        assertFalse(viewModel.areCredentialsValid("a".repeat(41), "123456"))
        assertFalse(viewModel.areCredentialsValid("admin@dogapp.com", "12ab56"))
        assertFalse(viewModel.areCredentialsValid("admin@dogapp.com", "1234567"))
    }

    @Test
    fun `login succeeds with valid credentials and sets authSuccess`() = runTest {
        whenever(authRepository.login("admin@dogapp.com", "123456")).thenReturn(Result.success(Unit))

        viewModel.login("admin@dogapp.com", "123456")

        verify(authRepository).login("admin@dogapp.com", "123456")
        assertEquals(true, viewModel.authSuccess.value)
        assertNull(viewModel.errorMessage.value)
        assertEquals(false, viewModel.isLoading.value)
    }

    @Test
    fun `login failure emits Login incorrecto message`() = runTest {
        whenever(authRepository.login(any(), any()))
            .thenReturn(Result.failure(RuntimeException("Invalid credentials")))

        viewModel.login("wrong@dogapp.com", "123456")

        assertEquals(false, viewModel.authSuccess.value)
        assertEquals("Login incorrecto", viewModel.errorMessage.value)
        assertEquals(false, viewModel.isLoading.value)
    }

    @Test
    fun `login with invalid format skips repository call and sets error`() = runTest {
        viewModel.login("admin@dogapp.com", "abc")

        verify(authRepository, never()).login(any(), any())
        assertEquals("Login incorrecto", viewModel.errorMessage.value)
    }

    @Test
    fun `register succeeds and sets authSuccess`() = runTest {
        whenever(authRepository.register("new@dogapp.com", "654321")).thenReturn(Result.success(Unit))

        viewModel.register("new@dogapp.com", "654321")

        verify(authRepository).register("new@dogapp.com", "654321")
        assertEquals(true, viewModel.authSuccess.value)
        assertNull(viewModel.errorMessage.value)
    }

    @Test
    fun `register failure emits Error en el registro message`() = runTest {
        whenever(authRepository.register(any(), any()))
            .thenReturn(Result.failure(RuntimeException("User exists")))

        viewModel.register("existing@dogapp.com", "123456")

        assertEquals(false, viewModel.authSuccess.value)
        assertEquals("Error en el registro", viewModel.errorMessage.value)
    }

    @Test
    fun `onNavigationHandled and onErrorHandled reset state flags`() = runTest {
        whenever(authRepository.login(any(), any())).thenReturn(Result.success(Unit))
        viewModel.login("admin@dogapp.com", "123456")
        viewModel.onNavigationHandled()
        assertEquals(false, viewModel.authSuccess.value)

        viewModel.login("", "")
        viewModel.onErrorHandled()
        assertNull(viewModel.errorMessage.value)
    }
}
