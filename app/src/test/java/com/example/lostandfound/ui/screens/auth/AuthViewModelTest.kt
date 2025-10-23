package com.example.lostandfound.ui.screens.auth

import com.example.lostandfound.data.repository.AuthRepository
import com.example.lostandfound.data.repository.AuthResult
import com.google.firebase.auth.FirebaseUser
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

@ExperimentalCoroutinesApi
class AuthViewModelTest {

    // 1. Mock dependencies
    private lateinit var authRepository: AuthRepository
    private lateinit var viewModel: AuthViewModel

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        // This swaps the main dispatcher with our test dispatcher
        Dispatchers.setMain(testDispatcher)

        // Create a mock instance of the repository
        authRepository = mockk<AuthRepository>()

        // Mock the currentUser behavior before initializing the ViewModel
        val mockUser = mockk<FirebaseUser>()
        coEvery { authRepository.currentUser } returns flowOf(null) // Start with no user logged in

        // 2. Initialize the ViewModel with the mock repository
        viewModel = AuthViewModel(authRepository)
    }

    @After
    fun tearDown() {
        // This cleans up the dispatcher after the test
        Dispatchers.resetMain()
    }

    @Test
    fun `login success updates uiState correctly`() = runTest {
        // 3. Define the behavior of the mock
        val mockUser = mockk<FirebaseUser>()
        coEvery { authRepository.loginWithEmailAndPassword(any(), any()) } returns AuthResult.Success(mockUser)

        // 4. Call the function to be tested
        viewModel.onEvent(AuthUiEvent.EmailChanged("test@example.com"))
        viewModel.onEvent(AuthUiEvent.PasswordChanged("password123"))
        viewModel.onEvent(AuthUiEvent.Login)

        // Advance the dispatcher to allow coroutines to complete
        testDispatcher.scheduler.advanceUntilIdle()

        // 5. Assert the result
        val uiState = viewModel.authUiState.value
        assertEquals(true, uiState.isAuthenticated)
        assertNull(uiState.error)
        assertEquals(false, uiState.isLoading)
    }

    @Test
    fun `login failure updates uiState with error`() = runTest {
        // Define mock behavior for a failed login
        val exception = Exception("Login failed")
        coEvery { authRepository.loginWithEmailAndPassword(any(), any()) } returns AuthResult.Error(exception)

        // Call the function
        viewModel.onEvent(AuthUiEvent.EmailChanged("test@example.com"))
        viewModel.onEvent(AuthUiEvent.PasswordChanged("wrongpassword"))
        viewModel.onEvent(AuthUiEvent.Login)

        testDispatcher.scheduler.advanceUntilIdle()

        // Assert the result
        val uiState = viewModel.authUiState.value
        assertEquals(false, uiState.isAuthenticated)
        assertNotNull(uiState.error)
        assertEquals("Login failed", uiState.error)
        assertEquals(false, uiState.isLoading)
    }
}
