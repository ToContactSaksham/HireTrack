package com.hiretrack.app.domain

data class Flashcard(val id: Int, val topic: String, val question: String, val answer: String)

/** The cards still to learn, and which of them to show at [position]. */
fun cardAt(cards: List<Flashcard>, known: Set<Int>, position: Int): Flashcard? {
    val remaining = cards.filter { it.id !in known }
    return if (remaining.isEmpty()) null else remaining[position.mod(remaining.size)]
}

val ANDROID_FLASHCARDS = listOf(
    Flashcard(1, "Kotlin", "What is the difference between val and var?", "val is a read-only reference that is assigned once. var can be reassigned. A val can still point to a mutable object."),
    Flashcard(2, "Kotlin", "How does Kotlin handle null safety?", "Types are non-null unless marked with ?. You use ?. to call safely, ?: for a fallback and !! to force, which can crash."),
    Flashcard(3, "Kotlin", "What is a data class?", "A class for holding data. The compiler generates equals, hashCode, toString, copy and component functions."),
    Flashcard(4, "Kotlin", "What is a suspend function?", "A function that can pause without blocking its thread. It can only be called from a coroutine or another suspend function."),
    Flashcard(5, "Kotlin", "Flow or StateFlow?", "A Flow is usually cold and runs per collector. StateFlow is hot, always holds a value and shares the latest one."),
    Flashcard(6, "Lifecycle", "List the main Activity callbacks in order.", "onCreate, onStart, onResume, onPause, onStop, onDestroy."),
    Flashcard(7, "Lifecycle", "Why is onDestroyView important in a Fragment?", "The view can be destroyed while the Fragment lives on. Release the view binding there to avoid leaks."),
    Flashcard(8, "Lifecycle", "What does a ViewModel survive?", "Configuration changes such as rotation. It does not survive process death; use saved state for that."),
    Flashcard(9, "Components", "Name the four app components.", "Activity, Service, BroadcastReceiver and ContentProvider."),
    Flashcard(10, "Components", "Explicit or implicit Intent?", "Explicit names the target class. Implicit describes an action and lets the system find an app."),
    Flashcard(11, "Components", "When would you use WorkManager?", "For deferrable work that should still run after the app closes or the device restarts."),
    Flashcard(12, "UI", "Why does RecyclerView perform well?", "It reuses item views as you scroll. DiffUtil updates only the rows that changed."),
    Flashcard(13, "UI", "dp or sp?", "dp scales with screen density. sp also follows the user's font size, so use it for text."),
    Flashcard(14, "Data", "What are Room's three main parts?", "Entity (table), DAO (queries) and Database (holds the DAOs)."),
    Flashcard(15, "Data", "Why write a Room migration?", "To change the schema without losing the user's data."),
    Flashcard(16, "Networking", "What does Retrofit do?", "It turns an interface with annotations into HTTP calls and uses a converter to parse the response."),
    Flashcard(17, "Networking", "What do 401, 404 and 500 mean?", "Not authenticated, not found and server error."),
    Flashcard(18, "Architecture", "What does a Repository do?", "It hides where data comes from, so the ViewModel does not care about database or network."),
    Flashcard(19, "Testing", "Unit or instrumented test?", "Unit tests run on your computer's JVM. Instrumented tests run on a device or emulator."),
    Flashcard(20, "Git", "Merge or rebase?", "Merge keeps both histories and adds a merge commit. Rebase replays your commits on a new base.")
)
