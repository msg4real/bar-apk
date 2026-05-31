package com.barinventory.ui.admin

import android.content.Context
import androidx.lifecycle.*
import com.barinventory.data.models.User
import com.barinventory.data.repository.BarRepository
import com.barinventory.data.repository.Result
import kotlinx.coroutines.launch

class AdminViewModel(private val repo: BarRepository) : ViewModel() {

    private val _users = MutableLiveData<Result<List<User>>>()
    val users: LiveData<Result<List<User>>> = _users

    fun loadUsers() {
        viewModelScope.launch { _users.value = repo.getUsers() }
    }

    fun createUser(username: String, password: String, role: String, onDone: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            when (val r = repo.createUser(username, password, role)) {
                is Result.Success -> onDone(true, "")
                is Result.Error   -> onDone(false, r.message)
            }
        }
    }

    fun updateUser(id: Int, username: String, role: String, password: String, onDone: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            when (val r = repo.updateUser(id, username, role, password)) {
                is Result.Success -> onDone(true, "")
                is Result.Error   -> onDone(false, r.message)
            }
        }
    }

    fun deleteUser(id: Int, onDone: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            when (val r = repo.deleteUser(id)) {
                is Result.Success -> onDone(true, "")
                is Result.Error   -> onDone(false, r.message)
            }
        }
    }

    fun resetPassword(id: Int, password: String, onDone: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            when (val r = repo.resetUserPassword(id, password)) {
                is Result.Success -> onDone(true, "")
                is Result.Error   -> onDone(false, r.message)
            }
        }
    }

    fun saveSettings(settings: Map<String, String>, onDone: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            when (val r = repo.saveSettings(settings)) {
                is Result.Success -> onDone(true, "")
                is Result.Error   -> onDone(false, r.message)
            }
        }
    }
}

class AdminViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        @Suppress("UNCHECKED_CAST")
        return AdminViewModel(BarRepository(context)) as T
    }
}
