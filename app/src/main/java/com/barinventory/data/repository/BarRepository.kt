package com.barinventory.data.repository

import android.content.Context
import com.barinventory.data.api.ApiClient
import com.barinventory.data.api.BarApi
import com.barinventory.data.models.*
import com.barinventory.utils.SessionManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

sealed class Result<out T> {
    data class Success<T>(val data: T) : Result<T>()
    data class Error(val message: String, val code: Int = 0) : Result<Nothing>()
}

class BarRepository(private val context: Context) {

    private val session = SessionManager.getInstance(context)

    private fun api(): BarApi = ApiClient.getApi(context, session.serverUrl, session.sessionCookie)

    suspend fun checkHealth(): Result<HealthResponse> = safeCall {
        val resp = api().health()
        if (resp.isSuccessful) Result.Success(resp.body()!!)
        else Result.Error("Server error: ${resp.code()}", resp.code())
    }

    suspend fun login(username: String, password: String): Result<LoginResponse> = safeCall {
        val resp = api().login(LoginRequest(username, password))
        if (resp.isSuccessful) {
            val body = resp.body()!!
            if (body.ok) {
                // Extract session cookie
                val cookie = resp.headers().values("Set-Cookie")
                    .firstOrNull { it.startsWith("PHPSESSID") }
                    ?.split(";")?.firstOrNull() ?: ""
                session.sessionCookie = cookie
                session.username      = body.user?.username ?: username
                session.userRole      = body.user?.role ?: "viewer"
                session.userId        = body.user?.id ?: 0
                ApiClient.reset()
            }
            Result.Success(body)
        } else Result.Error("Login failed", resp.code())
    }

    suspend fun getBottles(): Result<List<Bottle>> = safeCall {
        val resp = api().getBottles()
        if (resp.isSuccessful) Result.Success(resp.body() ?: emptyList())
        else Result.Error("Failed to load bottles", resp.code())
    }

    suspend fun createBottle(bottle: Bottle): Result<ApiResponse> = safeCall {
        val resp = api().createBottle(bottle)
        if (resp.isSuccessful) Result.Success(resp.body()!!)
        else Result.Error(parseError(resp.errorBody()?.string()), resp.code())
    }

    suspend fun updateBottle(bottle: Bottle): Result<ApiResponse> = safeCall {
        val resp = api().updateBottle(bottle.id, bottle)
        if (resp.isSuccessful) Result.Success(resp.body()!!)
        else Result.Error(parseError(resp.errorBody()?.string()), resp.code())
    }

    suspend fun deleteBottle(id: Int): Result<ApiResponse> = safeCall {
        val resp = api().deleteBottle(id)
        if (resp.isSuccessful) Result.Success(resp.body()!!)
        else Result.Error("Failed to delete", resp.code())
    }

    suspend fun lookupBarcode(code: String): Result<BarcodeResult> = safeCall {
        val resp = api().lookupBarcode(code)
        if (resp.isSuccessful) Result.Success(resp.body()!!)
        else Result.Error("Barcode lookup failed", resp.code())
    }

    suspend fun getRecipes(): Result<List<Recipe>> = safeCall {
        val resp = api().getRecipes()
        if (resp.isSuccessful) Result.Success(resp.body() ?: emptyList())
        else Result.Error("Failed to load recipes", resp.code())
    }

    suspend fun createRecipe(recipe: Recipe): Result<ApiResponse> = safeCall {
        val resp = api().createRecipe(recipe)
        if (resp.isSuccessful) Result.Success(resp.body()!!)
        else Result.Error(parseError(resp.errorBody()?.string()), resp.code())
    }

    suspend fun updateRecipe(recipe: Recipe): Result<ApiResponse> = safeCall {
        val resp = api().updateRecipe(recipe.id, recipe)
        if (resp.isSuccessful) Result.Success(resp.body()!!)
        else Result.Error(parseError(resp.errorBody()?.string()), resp.code())
    }

    suspend fun deleteRecipe(id: Int): Result<ApiResponse> = safeCall {
        val resp = api().deleteRecipe(id)
        if (resp.isSuccessful) Result.Success(resp.body()!!)
        else Result.Error("Failed to delete", resp.code())
    }

    suspend fun getUsers(): Result<List<User>> = safeCall {
        val resp = api().getUsers()
        if (resp.isSuccessful) Result.Success(resp.body() ?: emptyList())
        else Result.Error("Failed to load users", resp.code())
    }

    suspend fun createUser(username: String, password: String, role: String): Result<ApiResponse> = safeCall {
        val resp = api().createUser(mapOf("username" to username, "password" to password, "role" to role))
        if (resp.isSuccessful) Result.Success(resp.body()!!)
        else Result.Error(parseError(resp.errorBody()?.string()), resp.code())
    }

    suspend fun updateUser(id: Int, username: String, role: String, password: String = ""): Result<ApiResponse> = safeCall {
        val body = mutableMapOf("username" to username, "role" to role)
        if (password.isNotEmpty()) body["password"] = password
        val resp = api().updateUser(id, body)
        if (resp.isSuccessful) Result.Success(resp.body()!!)
        else Result.Error(parseError(resp.errorBody()?.string()), resp.code())
    }

    suspend fun deleteUser(id: Int): Result<ApiResponse> = safeCall {
        val resp = api().deleteUser(id)
        if (resp.isSuccessful) Result.Success(resp.body()!!)
        else Result.Error("Failed to delete user", resp.code())
    }

    suspend fun resetUserPassword(id: Int, password: String): Result<ApiResponse> = safeCall {
        val resp = api().resetPassword(id, mapOf("password" to password))
        if (resp.isSuccessful) Result.Success(resp.body()!!)
        else Result.Error(parseError(resp.errorBody()?.string()), resp.code())
    }

    suspend fun saveSettings(settings: Map<String, String>): Result<ApiResponse> = safeCall {
        val resp = api().saveSettings(settings)
        if (resp.isSuccessful) Result.Success(resp.body()!!)
        else Result.Error(parseError(resp.errorBody()?.string()), resp.code())
    }

    private suspend fun <T> safeCall(block: suspend () -> Result<T>): Result<T> {
        return withContext(Dispatchers.IO) {
            try {
                block()
            } catch (e: Exception) {
                Result.Error(e.message ?: "Unknown error")
            }
        }
    }

    private fun parseError(body: String?): String {
        if (body == null) return "Request failed"
        return try {
            val json = com.google.gson.JsonParser.parseString(body).asJsonObject
            json.get("error")?.asString ?: "Request failed"
        } catch (e: Exception) {
            "Request failed"
        }
    }
}
