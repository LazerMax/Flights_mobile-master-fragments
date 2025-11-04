package com.example.flights

import User
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.fragment.app.Fragment
import java.util.regex.Pattern

class SignInFragment : Fragment() {

    private lateinit var editTextUsername: EditText
    private lateinit var editTextPassword: EditText

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.activity_login, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupBackPressedHandler()
        setupViews()
    }

    private fun setupBackPressedHandler() {
        // Обработка кнопки "Назад" - переходим на стартовое окно
        requireActivity().onBackPressedDispatcher.addCallback(
            viewLifecycleOwner,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    val intent = Intent(requireActivity(), MainActivity::class.java).apply {
                        putExtra("fragment", "onboard")
                        flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                    }
                    startActivity(intent)
                }
            })
    }

    private fun setupViews() {
        editTextUsername = requireView().findViewById(R.id.editTextUsername)
        editTextPassword = requireView().findViewById(R.id.editTextPassword)

        val user = arguments?.getSerializable("user") as? User
        user?.let {
            editTextUsername.setText(it.username)
            editTextPassword.setText(it.password)
        }

        val buttonSignIn = requireView().findViewById<Button>(R.id.buttonSignedIn)
        buttonSignIn.setOnClickListener {
            if (validateLoginData()) {
                val username = editTextUsername.text.toString().trim()
                val intent = Intent(requireActivity(), MainActivity::class.java).apply {
                    putExtra("fragment", "flights")
                    putExtra("username", username)
                    flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                }
                startActivity(intent)
            }
        }

        val buttonSignUp = requireView().findViewById<Button>(R.id.buttonSignUp)
        buttonSignUp.setOnClickListener {
            val intent = Intent(requireActivity(), MainActivity::class.java).apply {
                putExtra("fragment", "sign_up")
                // НЕ очищаем back stack для возврата к sign_in
            }
            startActivity(intent)
        }
    }

    private fun validateLoginData(): Boolean {
        val username = editTextUsername.text.toString().trim()
        val password = editTextPassword.text.toString().trim()

        if (username.isEmpty()) {
            showToast("Введите username")
            editTextUsername.requestFocus()
            return false
        }

        if (password.isEmpty()) {
            showToast("Введите пароль")
            editTextPassword.requestFocus()
            return false
        }

        if (!isValidUsername(username)) {
            showToast("Имя пользователя должно содержать от 3 до 20 символов (буквы, цифры, _)")
            editTextUsername.requestFocus()
            return false
        }

        if (password.length < 5) {
            showToast("Пароль должен содержать минимум 5 символов")
            editTextPassword.requestFocus()
            return false
        }

        if (!isValidPassword(password)) {
            showToast("Пароль должен содержать хотя бы одну букву и одну цифру")
            editTextPassword.requestFocus()
            return false
        }

        if (!UserManager.validateUser(username, password)) {
            showToast("Неверный username или пароль")
            return false
        }

        return true
    }

    private fun isValidUsername(username: String): Boolean {
        val usernameRegex = "^[a-zA-Z0-9_]{3,20}$"
        return Pattern.matches(usernameRegex, username)
    }

    private fun isValidPassword(password: String): Boolean {
        val hasLetter = password.any { it.isLetter() }
        val hasDigit = password.any { it.isDigit() }
        return hasLetter && hasDigit
    }

    private fun showToast(message: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show()
    }
}