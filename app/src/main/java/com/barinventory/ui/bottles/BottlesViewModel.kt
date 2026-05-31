package com.barinventory.ui.bottles

import android.content.Context
import androidx.lifecycle.*
import com.barinventory.data.models.Bottle
import com.barinventory.data.repository.BarRepository
import com.barinventory.data.repository.Result
import kotlinx.coroutines.launch

class BottlesViewModel(private val repo: BarRepository) : ViewModel() {

    private val _bottles = MutableLiveData<Result<List<Bottle>>>()
    val bottles: LiveData<Result<List<Bottle>>> = _bottles

    fun loadBottles() {
        viewModelScope.launch {
            _bottles.value = repo.getBottles()
        }
    }

    fun createBottle(bottle: Bottle, onDone: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            when (val r = repo.createBottle(bottle)) {
                is Result.Success -> onDone(true, "")
                is Result.Error   -> onDone(false, r.message)
            }
        }
    }

    fun updateBottle(bottle: Bottle, onDone: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            when (val r = repo.updateBottle(bottle)) {
                is Result.Success -> onDone(true, "")
                is Result.Error   -> onDone(false, r.message)
            }
        }
    }

    fun deleteBottle(id: Int, onDone: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            when (val r = repo.deleteBottle(id)) {
                is Result.Success -> onDone(true, "")
                is Result.Error   -> onDone(false, r.message)
            }
        }
    }
}

class BottlesViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        @Suppress("UNCHECKED_CAST")
        return BottlesViewModel(BarRepository(context)) as T
    }
}
