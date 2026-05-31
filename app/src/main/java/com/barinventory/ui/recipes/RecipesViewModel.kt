package com.barinventory.ui.recipes

import android.content.Context
import androidx.lifecycle.*
import com.barinventory.data.models.Recipe
import com.barinventory.data.repository.BarRepository
import com.barinventory.data.repository.Result
import kotlinx.coroutines.launch

class RecipesViewModel(private val repo: BarRepository) : ViewModel() {
    private val _recipes = MutableLiveData<Result<List<Recipe>>>()
    val recipes: LiveData<Result<List<Recipe>>> = _recipes

    fun loadRecipes() { viewModelScope.launch { _recipes.value = repo.getRecipes() } }
    fun createRecipe(recipe: Recipe, onDone: (Boolean, String) -> Unit) {
        viewModelScope.launch { when (val r = repo.createRecipe(recipe)) { is Result.Success -> onDone(true,""); is Result.Error -> onDone(false, r.message) } }
    }
    fun updateRecipe(recipe: Recipe, onDone: (Boolean, String) -> Unit) {
        viewModelScope.launch { when (val r = repo.updateRecipe(recipe)) { is Result.Success -> onDone(true,""); is Result.Error -> onDone(false, r.message) } }
    }
    fun deleteRecipe(id: Int, onDone: (Boolean, String) -> Unit) {
        viewModelScope.launch { when (val r = repo.deleteRecipe(id)) { is Result.Success -> onDone(true,""); is Result.Error -> onDone(false, r.message) } }
    }
}

class RecipesViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        @Suppress("UNCHECKED_CAST")
        return RecipesViewModel(BarRepository(context)) as T
    }
}
