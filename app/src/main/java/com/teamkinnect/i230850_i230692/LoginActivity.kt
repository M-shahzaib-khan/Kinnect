package com.teamkinnect.i230850_i230692

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.PopupMenu
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

/**
 * 02 · Log in
 *  - "Create new account"          -> Sign up
 */
class LoginActivity : AppCompatActivity() {

    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText
    private lateinit var btnLogin: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        etEmail = findViewById(R.id.etEmail)
        etPassword = findViewById(R.id.etPassword)
        btnLogin = findViewById(R.id.btnLogin)

        bindPasswordToggle(etPassword, findViewById<ImageView>(R.id.ivTogglePassword))
        showRecentLogin()

        btnLogin.setOnClickListener { logIn() }
        findViewById<View>(R.id.tvForgotPassword).setOnClickListener { sendPasswordReset() }

        findViewById<Button>(R.id.btnCreateAccount).setOnClickListener {
            // Log in stays on the stack so Back from Sign up comes back here
            startActivity(Intent(this, SignUpActivity::class.java))
        }
    }

    private fun showRecentLogin() {
        val card = findViewById<View>(R.id.cardRecentLogin)
        val label = findViewById<View>(R.id.tvRecentLabel)
        val account = RecentLogin.get(this)
        if (account == null) {
            card.visibility = View.GONE
            label.visibility = View.GONE
            return
        }
        card.visibility = View.VISIBLE
        label.visibility = View.VISIBLE
        findViewById<TextView>(R.id.tvAvatar).text = User(name = account.name).initials
        findViewById<TextView>(R.id.tvRecentName).text = account.name

        card.setOnClickListener {
            etEmail.setText(account.email)
            etPassword.requestFocus()
            getSystemService(InputMethodManager::class.java)?.showSoftInput(etPassword, InputMethodManager.SHOW_IMPLICIT)
        }
        findViewById<View>(R.id.ivMore).setOnClickListener { anchor ->
            val menu = PopupMenu(this, anchor)
            menu.menu.add(R.string.remove_from_device)
            menu.setOnMenuItemClickListener {
                RecentLogin.clear(this)
                showRecentLogin()
                true
            }
            menu.show()
        }
    }

    private fun logIn() {
        val email = etEmail.text.toString().trim()
        val password = etPassword.text.toString()
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.error = getString(R.string.error_email_invalid)
            etEmail.requestFocus()
            return
        }
        if (password.isEmpty()) {
            etPassword.error = getString(R.string.error_password_required)
            etPassword.requestFocus()
            return
        }

        setBusy(true)
        Db.auth.signInWithEmailAndPassword(email, password)
            .addOnSuccessListener {
                loadCurrentUser { user ->
                    RecentLogin.save(this, email, user?.name.orEmpty())
                    openSignedIn(user)
                }
            }
            .addOnFailureListener {
                setBusy(false)
                Toast.makeText(this, R.string.error_login_failed, Toast.LENGTH_LONG).show()
            }
    }

    private fun sendPasswordReset() {
        val email = etEmail.text.toString().trim()
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.error = getString(R.string.error_email_for_reset)
            etEmail.requestFocus()
            return
        }
        Db.auth.sendPasswordResetEmail(email)
            .addOnSuccessListener { Toast.makeText(this, R.string.reset_email_sent, Toast.LENGTH_LONG).show() }
            .addOnFailureListener { Toast.makeText(this, R.string.error_reset_failed, Toast.LENGTH_LONG).show() }
    }

    private fun setBusy(busy: Boolean) {
        btnLogin.isEnabled = !busy
        btnLogin.setText(if (busy) R.string.logging_in else R.string.log_in)
    }
}
