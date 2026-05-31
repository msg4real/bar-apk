package com.barinventory.ui.admin

import android.view.*
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.barinventory.data.models.User
import com.barinventory.databinding.ItemUserBinding

class UsersAdapter(
    private val currentUserId: Int,
    private val onEdit:    (User) -> Unit,
    private val onDelete:  (User) -> Unit,
    private val onResetPw: (User) -> Unit,
) : ListAdapter<User, UsersAdapter.ViewHolder>(DIFF) {

    inner class ViewHolder(private val b: ItemUserBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(user: User) {
            b.tvUsername.text = user.username
            b.tvRole.text     = user.role.replaceFirstChar { it.uppercase() }
            b.tvLastLogin.text = if (user.lastLogin.isNotEmpty()) "Last: ${user.lastLogin.take(10)}" else "Never logged in"

            val isMe = user.id == currentUserId
            b.btnDelete.visibility = if (isMe) View.GONE else View.VISIBLE

            b.btnEdit.setOnClickListener    { onEdit(user) }
            b.btnDelete.setOnClickListener  { onDelete(user) }
            b.btnResetPw.setOnClickListener { onResetPw(user) }

            // Role badge colour
            val color = when (user.role) {
                "admin"  -> 0xFFc8862a.toInt()
                "editor" -> 0xFF4caf82.toInt()
                else     -> 0xFF5b9bd5.toInt()
            }
            b.tvRole.setTextColor(color)
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        ViewHolder(ItemUserBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: ViewHolder, position: Int) = holder.bind(getItem(position))

    companion object {
        val DIFF = object : DiffUtil.ItemCallback<User>() {
            override fun areItemsTheSame(a: User, b: User) = a.id == b.id
            override fun areContentsTheSame(a: User, b: User) = a == b
        }
    }
}
