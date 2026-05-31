package com.barinventory.ui.admin

import android.os.Bundle
import android.view.*
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.barinventory.data.models.User
import com.barinventory.data.repository.Result
import com.barinventory.databinding.FragmentAdminBinding
import com.barinventory.utils.SessionManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

class AdminFragment : Fragment() {

    private var _binding: FragmentAdminBinding? = null
    private val binding get() = _binding!!
    private val viewModel: AdminViewModel by viewModels { AdminViewModelFactory(requireContext()) }
    private lateinit var session: SessionManager
    private lateinit var usersAdapter: UsersAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentAdminBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        session = SessionManager.getInstance(requireContext())

        // Users section
        usersAdapter = UsersAdapter(
            currentUserId = session.userId,
            onEdit        = { user -> showEditUserDialog(user) },
            onDelete      = { user -> confirmDeleteUser(user) },
            onResetPw     = { user -> showResetPasswordDialog(user) }
        )
        binding.rvUsers.adapter = usersAdapter

        binding.btnAddUser.setOnClickListener { showAddUserDialog() }

        // Guest role section
        binding.spinnerGuestRole.also { spinner ->
            val roles    = arrayOf("viewer", "editor", "admin")
            val labels   = arrayOf("Viewer (read only)", "Editor (add/edit)", "Admin (full access)")
            val current  = roles.indexOf(session.guestRole).coerceAtLeast(0)

            val roleAdapter = android.widget.ArrayAdapter(requireContext(),
                android.R.layout.simple_spinner_item, labels)
            roleAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            spinner.adapter = roleAdapter
            spinner.setSelection(current)

            spinner.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
                override fun onNothingSelected(p: android.widget.AdapterView<*>?) {}
                override fun onItemSelected(p: android.widget.AdapterView<*>?, v: View?, pos: Int, id: Long) {
                    val selected = roles[pos]
                    if (selected != session.guestRole) {
                        session.guestRole = selected
                        viewModel.saveSettings(mapOf("guest_role" to selected)) { _, _ -> }
                    }
                }
            }
        }

        // Require login toggle
        binding.switchRequireLogin.isChecked = session.requireLogin
        binding.switchRequireLogin.setOnCheckedChangeListener { _, checked ->
            session.requireLogin = checked
            viewModel.saveSettings(mapOf("require_login" to if (checked) "1" else "0")) { success, msg ->
                if (!success) Snackbar.make(binding.root, msg, Snackbar.LENGTH_LONG).show()
            }
        }

        viewModel.users.observe(viewLifecycleOwner) { result ->
            when (result) {
                is Result.Success -> usersAdapter.submitList(result.data)
                is Result.Error   -> Snackbar.make(binding.root, result.message, Snackbar.LENGTH_LONG).show()
            }
        }

        viewModel.loadUsers()
    }

    private fun showAddUserDialog() {
        val view     = layoutInflater.inflate(com.barinventory.R.layout.dialog_user_edit, null)
        val tilUser  = view.findViewById<TextInputLayout>(com.barinventory.R.id.tilUsername)
        val etUser   = view.findViewById<TextInputEditText>(com.barinventory.R.id.etUsername)
        val tilPw    = view.findViewById<TextInputLayout>(com.barinventory.R.id.tilPassword)
        val etPw     = view.findViewById<TextInputEditText>(com.barinventory.R.id.etPassword)
        val spinner  = view.findViewById<android.widget.Spinner>(com.barinventory.R.id.spinnerRole)
        setupRoleSpinner(spinner, "viewer")

        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Add User")
            .setView(view)
            .setPositiveButton("Add") { _, _ ->
                val username = etUser.text.toString().trim()
                val password = etPw.text.toString()
                val role     = listOf("viewer","editor","admin")[spinner.selectedItemPosition]
                if (username.isEmpty() || password.isEmpty()) return@setPositiveButton
                viewModel.createUser(username, password, role) { success, msg ->
                    if (success) viewModel.loadUsers()
                    else Snackbar.make(binding.root, msg, Snackbar.LENGTH_LONG).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showEditUserDialog(user: User) {
        val view    = layoutInflater.inflate(com.barinventory.R.layout.dialog_user_edit, null)
        val etUser  = view.findViewById<TextInputEditText>(com.barinventory.R.id.etUsername)
        val tilPw   = view.findViewById<TextInputLayout>(com.barinventory.R.id.tilPassword)
        val etPw    = view.findViewById<TextInputEditText>(com.barinventory.R.id.etPassword)
        val spinner = view.findViewById<android.widget.Spinner>(com.barinventory.R.id.spinnerRole)

        etUser.setText(user.username)
        tilPw.hint = "New password (leave blank to keep)"
        setupRoleSpinner(spinner, user.role)

        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Edit ${user.username}")
            .setView(view)
            .setPositiveButton("Save") { _, _ ->
                val username = etUser.text.toString().trim()
                val password = etPw.text.toString()
                val role     = listOf("viewer","editor","admin")[spinner.selectedItemPosition]
                viewModel.updateUser(user.id, username, role, password) { success, msg ->
                    if (success) viewModel.loadUsers()
                    else Snackbar.make(binding.root, msg, Snackbar.LENGTH_LONG).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showResetPasswordDialog(user: User) {
        val view = layoutInflater.inflate(com.barinventory.R.layout.dialog_reset_password, null)
        val etPw = view.findViewById<TextInputEditText>(com.barinventory.R.id.etNewPassword)

        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Reset ${user.username}'s password")
            .setView(view)
            .setPositiveButton("Reset") { _, _ ->
                val pw = etPw.text.toString()
                if (pw.length < 6) return@setPositiveButton
                viewModel.resetPassword(user.id, pw) { success, msg ->
                    if (success) Snackbar.make(binding.root, "Password updated", Snackbar.LENGTH_SHORT).show()
                    else Snackbar.make(binding.root, msg, Snackbar.LENGTH_LONG).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun confirmDeleteUser(user: User) {
        AlertDialog.Builder(requireContext())
            .setTitle("Delete ${user.username}?")
            .setMessage("This cannot be undone.")
            .setPositiveButton("Delete") { _, _ ->
                viewModel.deleteUser(user.id) { success, msg ->
                    if (success) viewModel.loadUsers()
                    else Snackbar.make(binding.root, msg, Snackbar.LENGTH_LONG).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun setupRoleSpinner(spinner: android.widget.Spinner, current: String) {
        val labels  = arrayOf("Viewer — read only", "Editor — add/edit/delete", "Admin — full access")
        val adapter = android.widget.ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, labels)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter  = adapter
        val idx = listOf("viewer","editor","admin").indexOf(current).coerceAtLeast(0)
        spinner.setSelection(idx)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
