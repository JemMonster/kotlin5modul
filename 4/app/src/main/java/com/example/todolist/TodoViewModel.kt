package com.example.todolist

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TodoViewModel(
    private val repository: TodoRepository,
    private val preferences: TodoPreferences,
    private val context: Context
) : ViewModel() {

    private val getTodos = GetTodosUseCase(repository)
    private val addTodo = AddTodoUseCase(repository)
    private val updateTodo = UpdateTodoUseCase(repository)
    private val deleteTodo = DeleteTodoUseCase(repository)
    private val importFromJson = ImportTodosFromJsonUseCase(context, repository, preferences)

    val todos: StateFlow<List<Todo>> = getTodos()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val useCompletedColor: StateFlow<Boolean> = preferences.useCompletedColor
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), true)

    val darkTheme: StateFlow<Boolean> = preferences.darkTheme
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    private val _events = MutableSharedFlow<TodoEvent>()
    val events: SharedFlow<TodoEvent> = _events.asSharedFlow()

    init {
        viewModelScope.launch {
            importFromJson()
        }
    }

    fun toggleCompleted(todo: Todo) {
        viewModelScope.launch {
            updateTodo(todo.copy(isCompleted = !todo.isCompleted))
        }
    }

    fun delete(todo: Todo) {
        viewModelScope.launch {
            deleteTodo(todo)
        }
    }

    fun save(id: Int, title: String, description: String, isCompleted: Boolean) {
        if (title.isBlank()) return
        viewModelScope.launch {
            if (id == -1) {
                addTodo(
                    Todo(
                        title = title.trim(),
                        description = description.trim(),
                        isCompleted = isCompleted
                    )
                )
            } else {
                val originalCreatedAt = todos.value.find { it.id == id }?.createdAt
                    ?: System.currentTimeMillis()
                updateTodo(
                    Todo(
                        id = id,
                        title = title.trim(),
                        description = description.trim(),
                        isCompleted = isCompleted,
                        createdAt = originalCreatedAt
                    )
                )
            }
            _events.emit(TodoEvent.SavedSuccessfully)
        }
    }

    fun toggleCompletedColor() {
        viewModelScope.launch {
            preferences.setUseCompletedColor(!useCompletedColor.value)
        }
    }

    fun toggleDarkTheme() {
        viewModelScope.launch {
            preferences.setDarkTheme(!darkTheme.value)
        }
    }

    suspend fun getTodoById(id: Int): Todo? {
        return todos.value.find { it.id == id }
    }
}

class TodoViewModelFactory(
    private val repository: TodoRepository,
    private val preferences: TodoPreferences,
    private val context: Context
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        @Suppress("UNCHECKED_CAST")
        return TodoViewModel(repository, preferences, context.applicationContext) as T
    }
}
