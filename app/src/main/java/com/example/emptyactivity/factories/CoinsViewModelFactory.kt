package com.example.emptyactivity.factories
// Main Code: Greg
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.emptyactivity.MyApp
import com.example.emptyactivity.viewModels.CoinsViewModel

class CoinsViewModelFactory : ViewModelProvider.Factory {
    /**
     * Creates an instance of the requested ViewModel.
     *
     * @param modelClass The ViewModel class that is being requested.
     * @return A new instance of CoinsViewModel with the injected authRepository dependency.
     */
    override fun<T : ViewModel> create(modelClass: Class<T>): T{
        return CoinsViewModel(MyApp.appModule.authRepository) as T
    }
}