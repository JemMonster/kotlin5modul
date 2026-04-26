package com.example.todolist

sealed class TodoEvent {
    object SavedSuccessfully : TodoEvent()
}
