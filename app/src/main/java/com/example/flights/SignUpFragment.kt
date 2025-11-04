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

class SignUpFragment : Fragment() {

    private lateinit var editTextUsernameNew: EditText
    private lateinit var editTextTextEmailAddress: EditText
    private lateinit var editTextPasswordNew: EditText
    private lateinit var editTextPasswordNewConfirm: EditText

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.activity_sign_up, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupBackPressedHandler()
        setupViews()
    }

    private fun setupBackPressedHandler() {
        // Обработка кнопки "Назад" - возвращаемся на авторизацию
        requireActivity().onBackPressedDispatcher.addCallback(
            viewLifecycleOwner,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    val intent = Intent(requireActivity(), MainActivity::class.java).apply {
                        putExtra("fragment", "sign_in")
                    }
                    startActivity(intent)
                }
            })
    }

    private fun setupViews() {
        editTextUsernameNew = requireView().findViewById(R.id.editTextUsernameNew)
        editTextTextEmailAddress = requireView().findViewById(R.id.editTextTextEmailAddress)
        editTextPasswordNew = requireView().findViewById(R.id.editTextPasswordNew)
        editTextPasswordNewConfirm = requireView().findViewById(R.id.editTextPasswordNewConfirm)

        val buttonSigningUp = requireView().findViewById<Button>(R.id.buttonSigningUp)
        val buttonHaveAccount = requireView().findViewById<Button>(R.id.buttonHaveAccount)

        buttonSigningUp.setOnClickListener {
            if (validateSignUpData()) {
                val user = User(
                    email = editTextTextEmailAddress.text.toString().trim(),
                    password = editTextPasswordNew.text.toString().trim(),
                    username = editTextUsernameNew.text.toString().trim()
                )
                if (registerNewUser(user)) {
                    val intent = Intent(requireActivity(), MainActivity::class.java).apply {
                        putExtra("fragment", "sign_in")
                        putExtra("user", user)
                        flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                    }
                    startActivity(intent)
                }
            }
        }

        buttonHaveAccount.setOnClickListener {
            // Используем тот же обработчик, что и для кнопки "Назад"
            requireActivity().onBackPressedDispatcher.onBackPressed()
        }
    }

    private fun validateSignUpData(): Boolean {
        val username = editTextUsernameNew.text.toString().trim()
        val email = editTextTextEmailAddress.text.toString().trim()
        val password = editTextPasswordNew.text.toString().trim()
        val passwordConfirm = editTextPasswordNewConfirm.text.toString().trim()

        if (username.isEmpty()) {
            showToast("Введите имя пользователя")
            editTextUsernameNew.requestFocus()
            return false
        }

        if (email.isEmpty()) {
            showToast("Введите email")
            editTextTextEmailAddress.requestFocus()
            return false
        }

        if (password.isEmpty()) {
            showToast("Введите пароль")
            editTextPasswordNew.requestFocus()
            return false
        }

        if (passwordConfirm.isEmpty()) {
            showToast("Подтвердите пароль")
            editTextPasswordNewConfirm.requestFocus()
            return false
        }

        if (!isValidUsername(username)) {
            showToast("Имя пользователя должно содержать от 3 до 20 символов (буквы, цифры, _)")
            editTextUsernameNew.requestFocus()
            return false
        }

        if (!isValidEmail(email)) {
            showToast("Введите корректный email")
            editTextTextEmailAddress.requestFocus()
            return false
        }

        if (password.length < 5) {
            showToast("Пароль должен содержать минимум 5 символов")
            editTextPasswordNew.requestFocus()
            return false
        }

        if (!isValidPassword(password)) {
            showToast("Пароль должен содержать хотя бы одну букву и одну цифру")
            editTextPasswordNew.requestFocus()
            return false
        }

        if (password != passwordConfirm) {
            showToast("Пароли не совпадают")
            editTextPasswordNewConfirm.requestFocus()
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
        return hasLetter && hasDigit && password.length >= 5
    }

    private fun isValidEmail(email: String): Boolean {
        return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }

    private fun registerNewUser(user: User): Boolean {
        if (checkIfUserExists(user.username, user.email)) {
            showToast("Пользователь с таким именем или email уже существует")
            return false
        }

        if (saveUserToDatabase(user)) {
            addUserToRegisteredList(user)
            showToast("Регистрация прошла успешно")
            return true
        } else {
            showToast("Ошибка регистрации. Попробуйте позже")
            return false
        }
    }

    private fun addUserToRegisteredList(user: User) {
        UserManager.registeredUsers.add(user)
    }

    private fun checkIfUserExists(username: String, email: String): Boolean {
        return UserManager.registeredUsers.any {
            it.username.equals(username, ignoreCase = true) ||
                    it.email.equals(email, ignoreCase = true)
        }
    }

    private fun saveUserToDatabase(user: User): Boolean {
        return true
    }

    private fun showToast(message: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
    }
}