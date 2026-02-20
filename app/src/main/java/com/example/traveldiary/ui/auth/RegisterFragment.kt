package com.example.traveldiary.ui.auth

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.traveldiary.R
import com.example.traveldiary.databinding.FragmentRegisterBinding
import kotlinx.coroutines.launch
import com.example.traveldiary.utils.SessionManager

class RegisterFragment : Fragment() {

    private var _binding: FragmentRegisterBinding? = null
    private val binding get() = _binding!!

    private val viewModel: AuthViewModel by viewModels {
        AuthViewModelFactory(requireActivity().application)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentRegisterBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.buttonRegister.setOnClickListener {
            val username = binding.editTextUsername.text.toString().trim()
            val email = binding.editTextEmail.text.toString().trim()
            val password = binding.editTextPassword.text.toString()
            val confirmPassword = binding.editTextConfirmPassword.text.toString()

            if (username.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
                Toast.makeText(requireContext(), "Please fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (password != confirmPassword) {
                Toast.makeText(requireContext(), "Passwords do not match", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (password.length < 6) {
                Toast.makeText(requireContext(), "Password must be at least 6 characters", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                Toast.makeText(requireContext(), "Invalid email address", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            binding.buttonRegister.isEnabled = false
            binding.progressBar.visibility = View.VISIBLE

            viewLifecycleOwner.lifecycleScope.launch {
                val result = viewModel.register(username, email, password)
                binding.buttonRegister.isEnabled = true
                binding.progressBar.visibility = View.GONE

                result.fold(
                    onSuccess = { user ->
                        SessionManager.getInstance(requireContext())
                            .saveSession(user.id, user.username, user.email)
                        Toast.makeText(requireContext(), "Account created! Welcome, ${user.username}!", Toast.LENGTH_SHORT).show()
                        findNavController().navigate(R.id.action_register_to_locations)
                    },
                    onFailure = { error ->
                        Toast.makeText(requireContext(), error.message ?: "Registration failed", Toast.LENGTH_SHORT).show()
                    }
                )
            }
        }

        binding.textGoToLogin.setOnClickListener {
            findNavController().navigateUp()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
