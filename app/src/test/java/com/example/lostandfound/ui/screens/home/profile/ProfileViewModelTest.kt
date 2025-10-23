package com.example.lostandfound.ui.screens.home.profile

import com.example.lostandfound.data.repository.AuthRepository
import com.example.lostandfound.data.repository.ItemRepository
import com.example.lostandfound.data.repository.Resource
import com.example.lostandfound.model.Item
import com.google.firebase.auth.FirebaseUser
import io.mockk.coEvery
import io.mockk.every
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
import org.junit.Before
import org.junit.Test

@ExperimentalCoroutinesApi
class ProfileViewModelTest {

    private lateinit var authRepository: AuthRepository
    private lateinit var itemRepository: ItemRepository
    private lateinit var viewModel: ProfileViewModel

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        authRepository = mockk<AuthRepository>()
        itemRepository = mockk<ItemRepository>()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `init loads user and their items successfully`() = runTest {
        // Arrange: Mock the user and their items
        val mockUser = mockk<FirebaseUser>()
        every { mockUser.uid } returns "test_uid"
        coEvery { authRepository.currentUser } returns flowOf(mockUser)

        val userItems = listOf(Item(id = "item1", ownerId = "test_uid"), Item(id = "item2", ownerId = "test_uid"))
        coEvery { itemRepository.getItemsForUser("test_uid") } returns flowOf(Resource.Success(userItems))

        // Act: Initialize the ViewModel
        viewModel = ProfileViewModel(authRepository, itemRepository)
        testDispatcher.scheduler.advanceUntilIdle() // Let coroutines finish

        // Assert: Check if the UI state is correct
        val uiState = viewModel.uiState.value
        assertNotNull(uiState.currentUser)
        assertEquals("test_uid", uiState.currentUser?.uid)
        assertEquals(2, uiState.postedItems.size)
        assertEquals(false, uiState.isLoading)
    }

    @Test
    fun `init handles case where there is no logged-in user`() = runTest {
        // Arrange: No user is logged in
        coEvery { authRepository.currentUser } returns flowOf(null)

        // Act: Initialize the ViewModel
        viewModel = ProfileViewModel(authRepository, itemRepository)
        testDispatcher.scheduler.advanceUntilIdle()

        // Assert: Check that user and items are null/empty
        val uiState = viewModel.uiState.value
        assertEquals(null, uiState.currentUser)
        assertEquals(0, uiState.postedItems.size)
        assertEquals(false, uiState.isLoading)
    }
}
