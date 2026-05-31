package com.barinventory.ui.bottles

import android.os.Bundle
import android.os.Parcelable
import androidx.lifecycle.SavedStateHandle
import androidx.navigation.NavArgs
import com.barinventory.`data`.models.Bottle
import java.io.Serializable
import java.lang.IllegalArgumentException
import java.lang.UnsupportedOperationException
import kotlin.Suppress
import kotlin.jvm.JvmStatic

public data class BottleDetailFragmentArgs(
  public val bottle: Bottle,
) : NavArgs {
  @Suppress("CAST_NEVER_SUCCEEDS")
  public fun toBundle(): Bundle {
    val result = Bundle()
    if (Parcelable::class.java.isAssignableFrom(Bottle::class.java)) {
      result.putParcelable("bottle", this.bottle as Parcelable)
    } else if (Serializable::class.java.isAssignableFrom(Bottle::class.java)) {
      result.putSerializable("bottle", this.bottle as Serializable)
    } else {
      throw UnsupportedOperationException(Bottle::class.java.name + " must implement Parcelable or Serializable or must be an Enum.")
    }
    return result
  }

  @Suppress("CAST_NEVER_SUCCEEDS")
  public fun toSavedStateHandle(): SavedStateHandle {
    val result = SavedStateHandle()
    if (Parcelable::class.java.isAssignableFrom(Bottle::class.java)) {
      result.set("bottle", this.bottle as Parcelable)
    } else if (Serializable::class.java.isAssignableFrom(Bottle::class.java)) {
      result.set("bottle", this.bottle as Serializable)
    } else {
      throw UnsupportedOperationException(Bottle::class.java.name + " must implement Parcelable or Serializable or must be an Enum.")
    }
    return result
  }

  public companion object {
    @JvmStatic
    @Suppress("DEPRECATION")
    public fun fromBundle(bundle: Bundle): BottleDetailFragmentArgs {
      bundle.setClassLoader(BottleDetailFragmentArgs::class.java.classLoader)
      val __bottle : Bottle?
      if (bundle.containsKey("bottle")) {
        if (Parcelable::class.java.isAssignableFrom(Bottle::class.java) || Serializable::class.java.isAssignableFrom(Bottle::class.java)) {
          __bottle = bundle.get("bottle") as Bottle?
        } else {
          throw UnsupportedOperationException(Bottle::class.java.name + " must implement Parcelable or Serializable or must be an Enum.")
        }
        if (__bottle == null) {
          throw IllegalArgumentException("Argument \"bottle\" is marked as non-null but was passed a null value.")
        }
      } else {
        throw IllegalArgumentException("Required argument \"bottle\" is missing and does not have an android:defaultValue")
      }
      return BottleDetailFragmentArgs(__bottle)
    }

    @JvmStatic
    public fun fromSavedStateHandle(savedStateHandle: SavedStateHandle): BottleDetailFragmentArgs {
      val __bottle : Bottle?
      if (savedStateHandle.contains("bottle")) {
        if (Parcelable::class.java.isAssignableFrom(Bottle::class.java) || Serializable::class.java.isAssignableFrom(Bottle::class.java)) {
          __bottle = savedStateHandle.get<Bottle?>("bottle")
        } else {
          throw UnsupportedOperationException(Bottle::class.java.name + " must implement Parcelable or Serializable or must be an Enum.")
        }
        if (__bottle == null) {
          throw IllegalArgumentException("Argument \"bottle\" is marked as non-null but was passed a null value")
        }
      } else {
        throw IllegalArgumentException("Required argument \"bottle\" is missing and does not have an android:defaultValue")
      }
      return BottleDetailFragmentArgs(__bottle)
    }
  }
}
