package com.barinventory.data.api

import com.barinventory.data.models.*
import retrofit2.Response
import retrofit2.http.*

interface BarApi {

    // Auth
    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @GET("api/auth/logout")
    suspend fun logout(): Response<ApiResponse>

    @GET("api/health")
    suspend fun health(): Response<HealthResponse>

    // Bottles
    @GET("api/bottles")
    suspend fun getBottles(): Response<List<Bottle>>

    @POST("api/bottles")
    suspend fun createBottle(@Body bottle: Bottle): Response<ApiResponse>

    @PUT("api/bottles/{id}")
    suspend fun updateBottle(@Path("id") id: Int, @Body bottle: Bottle): Response<ApiResponse>

    @DELETE("api/bottles/{id}")
    suspend fun deleteBottle(@Path("id") id: Int): Response<ApiResponse>

    @GET("api/barcode/{code}")
    suspend fun lookupBarcode(@Path("code") code: String): Response<BarcodeResult>

    // Recipes
    @GET("api/recipes")
    suspend fun getRecipes(): Response<List<Recipe>>

    @POST("api/recipes")
    suspend fun createRecipe(@Body recipe: Recipe): Response<ApiResponse>

    @PUT("api/recipes/{id}")
    suspend fun updateRecipe(@Path("id") id: Int, @Body recipe: Recipe): Response<ApiResponse>

    @DELETE("api/recipes/{id}")
    suspend fun deleteRecipe(@Path("id") id: Int): Response<ApiResponse>

    // Admin - Settings
    @POST("api/admin/settings")
    suspend fun saveSettings(@Body settings: Map<String, String>): Response<ApiResponse>

    // Admin - Users
    @GET("api/admin/users")
    suspend fun getUsers(): Response<List<User>>

    @POST("api/admin/users")
    suspend fun createUser(@Body user: Map<String, String>): Response<ApiResponse>

    @PUT("api/admin/users/{id}")
    suspend fun updateUser(@Path("id") id: Int, @Body user: Map<String, String>): Response<ApiResponse>

    @DELETE("api/admin/users/{id}")
    suspend fun deleteUser(@Path("id") id: Int): Response<ApiResponse>

    @POST("api/admin/users/{id}/reset-password")
    suspend fun resetPassword(@Path("id") id: Int, @Body body: Map<String, String>): Response<ApiResponse>
}
