package com.hiretrack.app

import androidx.lifecycle.SavedStateHandle
import com.hiretrack.app.data.local.JobApplication
import com.hiretrack.app.data.repository.ApplicationRepository
import com.hiretrack.app.domain.ApplicationStatus
import com.hiretrack.app.ui.edit.EditViewModel
import com.hiretrack.app.ui.edit.Form
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

private class FakeRepository : ApplicationRepository {
    val items = MutableStateFlow<List<JobApplication>>(emptyList())
    override fun observeAll() = items
    override fun observe(id: Long) = items.map { list -> list.find { it.id == id } }
    override suspend fun getAll() = items.value
    override suspend fun get(id: Long) = items.value.find { it.id == id }
    override suspend fun add(item: JobApplication): Boolean {
        items.value = items.value + item
        return true
    }
    override suspend fun update(item: JobApplication) {
        items.value = items.value.map { if (it.id == item.id) item else it }
    }
    override suspend fun delete(item: JobApplication) {
        items.value = items.value - item
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class EditViewModelTest {
    private val repository = FakeRepository()
    private val form = Form(" Acme ", "Developer", "", "", "", "", ApplicationStatus.APPLIED)

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun invalidFormIsNotSaved() {
        val viewModel = EditViewModel(repository, SavedStateHandle())
        viewModel.save(form.copy(company = ""))
        assertTrue(repository.items.value.isEmpty())
        assertFalse(viewModel.state.value.done)
    }

    @Test
    fun validFormIsTrimmedAndSavedOnce() {
        val viewModel = EditViewModel(repository, SavedStateHandle())
        viewModel.save(form)
        viewModel.save(form)
        assertEquals("Acme", repository.items.value.single().company)
        assertTrue(viewModel.state.value.done)
    }
}
