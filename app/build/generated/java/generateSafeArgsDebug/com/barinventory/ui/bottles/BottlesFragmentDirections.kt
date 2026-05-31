package com.barinventory.ui.bottles

import android.os.Bundle
import android.os.Parcelable
import androidx.`annotation`.CheckResult
import androidx.navigation.NavDirections
import com.barinventory.R
import com.barinventory.`data`.models.Bottle
import java.io.Serializable
import java.lang.UnsupportedOperationException
import kotlin.Int
import kotlin.Suppress

public class BottlesFragmentDirections private constructor() {
  private data class ActionBottlesToDetail(
    public val bottle: Bottle,
  ) : NavDirections {
    public override val actionId: Int = R.id.action_bottles_to_detail

    public override val arguments: Bundle
      @Suppress("CAST_NEVER_SUCCEEDS")
      get() {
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
  }

  public companion object {
    @CheckResult
    public fun actionBottlesToDetail(bottle: Bottle): NavDirections = ActionBottlesToDetail(bottle)
  }
}
