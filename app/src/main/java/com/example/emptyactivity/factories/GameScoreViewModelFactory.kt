package com.example.emptyactivity.factories

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.emptyactivity.MyApp
import com.example.emptyactivity.gameplay.viewmodels.GameScoreViewModel
// Main Coder: Tristan

class GameScoreViewModelFactory : ViewModelProvider.Factory {
    /**
     * Creates an instance of the requested ViewModel.
     *
     * @param modelClass The ViewModel class that is being requested.
     * @return A new instance of GameScoreViewModel with the injected authRepository dependency.
     */
    override fun<T : ViewModel> create(modelClass: Class<T>): T{
        return GameScoreViewModel(MyApp.appModule.authRepository) as T
    }
}