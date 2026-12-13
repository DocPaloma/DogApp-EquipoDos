package com.example.dogapp.view.login

import android.graphics.Typeface
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.OnBackPressedCallback
import androidx.core.widget.doOnTextChanged
import androidx.fragment.app.Fragment
import com.example.dogapp.databinding.FragmentLoginBinding

class LoginFragment : Fragment() {

    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupBackNavigation()
        setupValidations()
        updateButtonsState()
    }

    private fun setupBackNavigation() {
        requireActivity().onBackPressedDispatcher.addCallback(
            viewLifecycleOwner,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    requireActivity().finish()
                }
            }
        )
    }

    private fun setupValidations() {
        binding.etEmail.doOnTextChanged { _, _, _, _ -> updateButtonsState() }
        binding.etPassword.doOnTextChanged { _, _, _, _ -> updateButtonsState() }
    }

    private fun areFieldsFilled(): Boolean {
        val email = binding.etEmail.text?.toString().orEmpty().trim()
        val password = binding.etPassword.text?.toString().orEmpty().trim()
        return email.isNotEmpty() && password.isNotEmpty()
    }

    private fun updateButtonsState() {
        val enabled = areFieldsFilled()
        binding.btnLogin.isEnabled = enabled
        binding.btnLogin.setTypeface(
            binding.btnLogin.typeface,
            if (enabled) Typeface.BOLD else Typeface.NORMAL
        )
        binding.tvRegister.isEnabled = enabled
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
