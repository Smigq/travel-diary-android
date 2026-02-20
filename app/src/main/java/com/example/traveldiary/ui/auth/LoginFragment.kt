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
import com.example.traveldiary.databinding.FragmentLoginBinding
import com.example.traveldiary.utils.SessionManager
import kotlinx.coroutines.launch

class LoginFragment : Fragment() {

    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!

    private val viewModel: AuthViewModel by viewModels {
        AuthViewModelFactory(requireActivity().application)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val session = SessionManager.getInstance(requireContext())

        if (session.isRememberMeEnabled()) {
            binding.editTextUsername.setText(session.getSavedUsername())
            binding.editTextPassword.setText(session.getSavedPassword())
            binding.checkboxRememberMe.isChecked = true
        }

        binding.buttonLogin.setOnClickListener {
            val username = binding.editTextUsername.text.toString().trim()
            val password = binding.editTextPassword.text.toString()
            val rememberMe = binding.checkboxRememberMe.isChecked

            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(requireContext(), "Please fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            binding.buttonLogin.isEnabled = false
            binding.progressBar.visibility = View.VISIBLE

            viewLifecycleOwner.lifecycleScope.launch {
                val user = viewModel.login(username, password)
                binding.buttonLogin.isEnabled = true
                binding.progressBar.visibility = View.GONE

                if (user != null) {
                    session.saveSession(user.id, user.username, user.email)

                    if (rememberMe) {
                        session.saveCredentials(username, password)
                    } else {
                        session.clearCredentials()
                    }

                    Toast.makeText(requireContext(), "Welcome, ${user.username}!", Toast.LENGTH_SHORT).show()
                    findNavController().navigate(R.id.action_login_to_locations)
                } else {
                    Toast.makeText(requireContext(), "Wrong username or password", Toast.LENGTH_SHORT).show()
                }
            }
        }

        binding.textGoToRegister.setOnClickListener {
            findNavController().navigate(R.id.action_login_to_register)
        }

        binding.textContinueGuest.setOnClickListener {
            findNavController().navigate(R.id.action_login_to_locations)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}