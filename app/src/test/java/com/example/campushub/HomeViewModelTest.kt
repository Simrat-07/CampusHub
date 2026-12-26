package com.example.campushub

import app.cash.turbine.test
import com.example.campushub.model.CampusEvent
import com.example.campushub.ui.home.HomeViewModel
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class HomeViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()
    private lateinit var fakeRepository: FakeEventsRepository
    private lateinit var viewModel: HomeViewModel
    @Before
    fun setUp(){
        fakeRepository = FakeEventsRepository()
        viewModel = HomeViewModel(fakeRepository)
    }
    @Test
    fun initialState_hasDefaultCategoryAsAll(){
        val state = viewModel.uiState.value
        assertEquals("ALL",state.selectedCategory)
    }

    @Test
    fun onCategorySelected_updatesSelectedCategoryInUiState() {

        viewModel.onCategorySelected("Technology")

        val state = viewModel.uiState.value
        assertEquals("Technology", state.selectedCategory)
    }
    @Test
    fun loadEvents_whenNetworkFails_setsErrorMessageInUiState() {

        fakeRepository.shouldThrowError = true

        viewModel.loadEvents()

        val state = viewModel.uiState.value
        assertEquals(false, state.isLoading)
        assertNotNull(state.errorMessage)
    }

    @Test
    fun uiState_emitsUpdatedCategory_whenCategorySelected() = runTest {
        viewModel.uiState.test {
            val initialState = awaitItem()
            assertEquals("ALL",initialState.selectedCategory)
            viewModel.onCategorySelected("Sports")
            val updatedState = awaitItem()
            assertEquals("Sports",updatedState.selectedCategory)
        }
    }
}