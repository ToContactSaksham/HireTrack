package com.hiretrack.app.ui.prep

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.hiretrack.app.data.Prefs
import com.hiretrack.app.domain.ANDROID_FLASHCARDS
import com.hiretrack.app.domain.Flashcard
import com.hiretrack.app.domain.cardAt
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

data class PrepState(val card: Flashcard?, val showingAnswer: Boolean, val known: Int, val total: Int)

class PrepViewModel(
    private val prefs: Prefs,
    private val handle: SavedStateHandle
) : ViewModel() {
    private var position: Int = handle["position"] ?: 0
    private var showingAnswer: Boolean = handle["answer"] ?: false

    private val _state = MutableStateFlow(snapshot())
    val state = _state.asStateFlow()

    fun flip() {
        showingAnswer = !showingAnswer
        publish()
    }

    fun gotIt() {
        val card = _state.value.card ?: return
        prefs.knownCards = prefs.knownCards + card.id
        showingAnswer = false
        publish()
    }

    fun again() {
        position++
        showingAnswer = false
        publish()
    }

    fun reset() {
        prefs.knownCards = emptySet()
        position = 0
        showingAnswer = false
        publish()
    }

    private fun publish() {
        handle["position"] = position
        handle["answer"] = showingAnswer
        _state.value = snapshot()
    }

    private fun snapshot(): PrepState {
        val known = prefs.knownCards
        return PrepState(
            card = cardAt(ANDROID_FLASHCARDS, known, position),
            showingAnswer = showingAnswer,
            known = known.size,
            total = ANDROID_FLASHCARDS.size
        )
    }
}
