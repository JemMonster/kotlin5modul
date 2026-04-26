package com.example.todolist

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

class ImportTodosFromJsonUseCase(
    private val context: Context,
    private val repository: TodoRepository,
    private val preferences: TodoPreferences
) {
    suspend operator fun invoke() = withContext(Dispatchers.IO) {
        // Проверка, был ли уже выполнен импорт
        if (preferences.isJsonImported.first()) return@withContext

        try {
            // Пытаемся прочитать JSON из assets (если есть)
            val jsonString = context.assets.open("sample_todos.json").use {
                it.bufferedReader().readText()
            }
            
            // Парсим JSON и добавляем задачи
            // Упрощенная реализация - можно расширить под реальный JSON формат
            val todos = parseTodosFromJson(jsonString)
            if (todos.isNotEmpty()) {
                repository.insertAll(todos)
                preferences.markJsonImported()
            }
        } catch (e: Exception) {
            // Файл не найден или ошибка парсинга - ничего не делаем
        }
    }

    private fun parseTodosFromJson(json: String): List<Todo> {
        // Упрощенная реализация парсинга
        // В реальном приложении используйте Gson/Moshi/Kotlinx.serialization
        return emptyList()
    }
}
