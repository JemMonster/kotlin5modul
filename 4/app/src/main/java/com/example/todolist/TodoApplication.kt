package com.example.todolist

import android.app.Application
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore

val android.content.Context.dataStore: DataStore<Preferences>
    by preferencesDataStore(name = "todolist_settings")

class TodoApplication : Application() {

    val database: TodoDatabase by lazy { TodoDatabase.getInstance(this) }

    val todoPreferences: TodoPreferences by lazy { TodoPreferences(dataStore) }

    val todoRepository: TodoRepository by lazy {
        TodoRepositoryImpl(database.todoDao())
    }
}
