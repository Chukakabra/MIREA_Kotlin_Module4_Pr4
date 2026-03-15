package com.example.module4_4

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

class SocialViewModelFactory(
    private val repository: SocialRepository
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SocialViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return SocialViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}