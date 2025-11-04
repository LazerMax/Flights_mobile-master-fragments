package com.example.flights
import LoggingActivity
import User
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment

class MainActivity : LoggingActivity() {

    private lateinit var textViewTitle: TextView
    private lateinit var imageButtonAddFlight: ImageButton
    private lateinit var imageButtonAccount: ImageButton
    private lateinit var textViewUsername: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        initViews()
        setupUI()

        // Загружаем начальный фрагмент на основе Intent
        handleIntent(intent)
    }

    override fun onBackPressed() {
        val currentFragment = supportFragmentManager.findFragmentById(R.id.fragment_container)
        if (currentFragment is OnboardFragment) {
            moveTaskToBack(true)
        } else {
            super.onBackPressed()
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        intent?.let { handleIntent(it) }
    }

    private fun initViews() {
        textViewTitle = findViewById(R.id.textViewTitle)
        imageButtonAddFlight = findViewById(R.id.imageButtonAddFlight)
        imageButtonAccount = findViewById(R.id.imageButtonAccount)
        textViewUsername = findViewById(R.id.textViewUsername)
    }

    private fun setupUI() {
        hideFlightUI()

        imageButtonAccount.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java).apply {
                putExtra("fragment", "sign_in")
            }
            startActivity(intent)
        }

        imageButtonAddFlight.setOnClickListener {
            showAddFlightDialog()
        }
    }

    private fun handleIntent(intent: Intent) {
        when (intent.getStringExtra("fragment")) {
            "onboard" -> showOnboardFragment()
            "sign_in" -> showSignInFragment(intent.getSerializableExtra("user") as? User)
            "sign_up" -> showSignUpFragment()
            "flights" -> showFlightsFragment(intent.getStringExtra("username"))
            else -> showOnboardFragment()
        }
    }

    private fun showOnboardFragment() {
        hideFlightUI()
        replaceFragment(OnboardFragment(), "onboard")
    }

    private fun showSignInFragment(user: User? = null) {
        hideFlightUI()
        val fragment = SignInFragment().apply {
            arguments = Bundle().apply {
                user?.let { putSerializable("user", it) }
            }
        }
        replaceFragment(fragment, "sign_in")
    }

    private fun showSignUpFragment() {
        hideFlightUI()
        replaceFragment(SignUpFragment(), "sign_up")
    }

    private fun showFlightsFragment(username: String? = null) {
        showFlightUI(username)
        val fragment = FlightsFragment().apply {
            arguments = Bundle().apply {
                username?.let { putString("username", it) }
            }
        }
        replaceFragment(fragment, "flights")
    }

    private fun replaceFragment(fragment: Fragment, tag: String) {
        val transaction = supportFragmentManager.beginTransaction()

        // Добавляем анимации перехода
        transaction.setCustomAnimations(
            R.anim.slide_in_right,    // вход нового фрагмента
            R.anim.slide_out_left,    // выход текущего фрагмента
            R.anim.slide_in_left,     // вход при возврате назад
            R.anim.slide_out_right    // выход при возврате назад
        )

        transaction.replace(R.id.fragment_container, fragment, tag)
        transaction.addToBackStack(tag)
        transaction.commit()
    }

    fun showFlightUI(username: String? = null) {
        textViewTitle.visibility = View.VISIBLE
        imageButtonAddFlight.visibility = View.VISIBLE
        imageButtonAccount.visibility = View.VISIBLE
        textViewUsername.visibility = View.VISIBLE

        username?.let {
            textViewUsername.text = it
        }
    }

    fun hideFlightUI() {
        textViewTitle.visibility = View.GONE
        imageButtonAddFlight.visibility = View.GONE
        imageButtonAccount.visibility = View.GONE
        textViewUsername.visibility = View.GONE
    }

    private fun showAddFlightDialog() {
        Toast.makeText(this, "Добавление нового рейса", Toast.LENGTH_SHORT).show()
    }
}