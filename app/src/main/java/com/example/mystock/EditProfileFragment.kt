package com.example.mystock

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class EditProfileFragment : Fragment() {

    private lateinit var db: AppDatabase
    private lateinit var sessionManager: SessionManager

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_edit_profile, container, false)
        db = AppDatabase.getDatabase(requireContext())
        sessionManager = SessionManager(requireContext())

        val etName = view.findViewById<EditText>(R.id.etEditName)
        val etEmail = view.findViewById<EditText>(R.id.etEditEmail)
        val btnUpdate = view.findViewById<Button>(R.id.btnUpdateProfile)
        val btnBack = view.findViewById<ImageView>(R.id.btnBack)

        // Pre-fill with current data
        etName.setText(sessionManager.getUserName())
        etEmail.setText(sessionManager.getUserEmail())

        btnBack.setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        btnUpdate.setOnClickListener {
            val newName = etName.text.toString().trim()
            val newEmail = etEmail.text.toString().trim()

            if (newName.isNotEmpty() && newEmail.isNotEmpty()) {
                val userId = sessionManager.getUserId()
                lifecycleScope.launch {
                    val user = db.userDao().getUserById(userId)
                    if (user != null) {
                        val updatedUser = user.copy(name = newName, email = newEmail)
                        db.userDao().updateUser(updatedUser)
                        
                        // Update session data so changes reflect everywhere
                        sessionManager.saveUser(updatedUser)
                        
                        Toast.makeText(context, "Profile Updated Successfully", Toast.LENGTH_SHORT).show()
                        parentFragmentManager.popBackStack()
                    }
                }
            } else {
                Toast.makeText(context, "Please fill all fields", Toast.LENGTH_SHORT).show()
            }
        }

        return view
    }
}