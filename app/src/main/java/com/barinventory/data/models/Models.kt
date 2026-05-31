package com.barinventory.data.models

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Parcelize
data class Bottle(
    val id: Int = 0,
    val name: String = "",
    val brand: String = "",
    val category: String = "",
    val vintage: String = "",
    val abv: Double? = null,
    val country: String = "",
    val fill: Int = 100,
    val barcode: String = "",
    val notes: String = "",
    @SerializedName("custom_data") val customData: Map<String, String> = emptyMap(),
    @SerializedName("created_at") val createdAt: String = "",
    @SerializedName("updated_at") val updatedAt: String = ""
) : Parcelable

@Parcelize
data class Recipe(
    val id: Int = 0,
    val name: String = "",
    val category: String = "",
    val glass: String = "",
    val garnish: String = "",
    val description: String = "",
    val instructions: String = "",
    val ingredients: List<RecipeIngredient> = emptyList(),
    @SerializedName("created_at") val createdAt: String = ""
) : Parcelable

@Parcelize
data class RecipeIngredient(
    val id: Int = 0,
    val name: String = "",
    val amount: String = "",
    val unit: String = "",
    @SerializedName("sort_order") val sortOrder: Int = 0,
    @SerializedName("in_stock") val inStock: Boolean = true
) : Parcelable

data class User(
    val id: Int = 0,
    val username: String = "",
    val role: String = "viewer",
    @SerializedName("last_login") val lastLogin: String = "",
    @SerializedName("created_at") val createdAt: String = ""
)

data class LoginRequest(val username: String, val password: String)

data class LoginResponse(
    val ok: Boolean = false,
    val token: String = "",
    val user: User? = null,
    val error: String = ""
)

data class ApiResponse(
    val ok: Boolean = false,
    val error: String = "",
    val id: Int = 0
)

data class HealthResponse(
    val ok: Boolean = false,
    val time: String = "",
    @SerializedName("app_name") val appName: String = "Bar Inventory",
    @SerializedName("require_login") val requireLogin: Boolean = true,
    @SerializedName("guest_role") val guestRole: String = "viewer"
)

data class BarcodeResult(
    val name: String = "",
    val brand: String = "",
    val category: String = "",
    val abv: Double? = null,
    val country: String = "",
    val found: Boolean = false
)
