package com.teamkinnect.i230850_i230692

import android.content.res.ColorStateList
import android.os.Bundle
import android.util.Patterns
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.ImageView
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.annotation.ColorRes
import androidx.annotation.StringRes
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import androidx.core.widget.doAfterTextChanged
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.database.ServerValue
import java.util.Calendar

/**
 * 03 · Sign up (step 2 of 3)
 *  - Back arrow / "Already have an account? Log in" -> back to Log in
 */
class SignUpActivity : AppCompatActivity() {

    private enum class Strength(val bars: Int, @param:StringRes val label: Int, @param:ColorRes val color: Int) {
        WEAK(1, R.string.strength_weak, R.color.react_love),
        MEDIUM(2, R.string.strength_medium, R.color.accent_rust),
        STRONG(3, R.string.strength_strong, R.color.primary_teal)
    }

    private lateinit var etFirstName: EditText
    private lateinit var etLastName: EditText
    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText
    private lateinit var btnCreateAccount: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_sign_up)

        etFirstName = findViewById(R.id.etFirstName)
        etLastName = findViewById(R.id.etLastName)
        etEmail = findViewById(R.id.etSignUpEmail)
        etPassword = findViewById(R.id.etSignUpPassword)
        btnCreateAccount = findViewById(R.id.btnCreateAccountSubmit)

        setUpBirthdayPickers()
        setUpGenderOptions()

        bindPasswordToggle(etPassword, findViewById<ImageView>(R.id.ivToggleSignUpPassword))
        showStrength(etPassword.text.toString())
        etPassword.doAfterTextChanged { showStrength(it.toString()) }

        // Sign up was opened from Log in, so finishing returns there
        findViewById<View>(R.id.btnBack).setOnClickListener { finish() }
        findViewById<View>(R.id.llAlreadyHaveAccount).setOnClickListener { finish() }

        // "Create account" is only usable once the terms are accepted
        val cbTerms = findViewById<CheckBox>(R.id.cbTerms)
        cbTerms.setOnCheckedChangeListener { _, checked ->
            btnCreateAccount.isEnabled = checked
            btnCreateAccount.alpha = if (checked) 1f else 0.5f
        }

        btnCreateAccount.setOnClickListener { createAccount() }
    }

    private fun showStrength(password: String) {
        val strength = strengthOf(password)
        val bars = listOf(R.id.strength1, R.id.strength2, R.id.strength3).map { findViewById<View>(it) }
        val tvStrength = findViewById<TextView>(R.id.tvStrength)
        val color = strength?.let { ColorStateList.valueOf(ContextCompat.getColor(this, it.color)) }
        bars.forEachIndexed { index, bar ->
            bar.backgroundTintList = if (strength != null && index < strength.bars) color else null
        }
        tvStrength.text = strength?.let { getString(it.label) }.orEmpty()
        color?.let { tvStrength.setTextColor(it) }
    }

    private fun strengthOf(password: String): Strength? {
        if (password.isEmpty()) return null
        val kinds = listOf(
            password.any { it.isLowerCase() },
            password.any { it.isUpperCase() },
            password.any { it.isDigit() },
            password.any { !it.isLetterOrDigit() }
        ).count { it }
        return when {
            password.length >= STRONG_LENGTH && kinds >= 3 -> Strength.STRONG
            password.length >= MEDIUM_LENGTH && kinds >= 2 -> Strength.MEDIUM
            else -> Strength.WEAK
        }
    }

    private fun createAccount() {
        val firstName = etFirstName.text.toString().trim()
        val lastName = etLastName.text.toString().trim()
        val email = etEmail.text.toString().trim()
        val password = etPassword.text.toString()

        when {
            firstName.isEmpty() -> return showError(etFirstName, R.string.error_first_name_required)
            lastName.isEmpty() -> return showError(etLastName, R.string.error_last_name_required)
            !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> return showError(etEmail, R.string.error_email_invalid)
            password.length < MIN_PASSWORD_LENGTH -> return showError(etPassword, R.string.error_password_short)
        }

        setBusy(true)
        Db.auth.createUserWithEmailAndPassword(email, password)
            .addOnSuccessListener { result ->
                val uid = result.user?.uid ?: return@addOnSuccessListener
                val name = "$firstName $lastName"
                val profile = mapOf(
                    "uid" to uid,
                    "firstName" to firstName,
                    "lastName" to lastName,
                    "name" to name,
                    "email" to email,
                    "birthday" to birthday(),
                    "gender" to gender(),
                    "profileComplete" to false,
                    "createdAt" to ServerValue.TIMESTAMP
                )
                Db.user(uid).setValue(profile).addOnCompleteListener { task ->
                    if (!task.isSuccessful) {
                        Toast.makeText(this, R.string.error_profile_not_saved, Toast.LENGTH_LONG).show()
                    }
                    RecentLogin.save(this, email, name)
                    openSignedIn(User(uid = uid, name = name, profileComplete = false))
                }
            }
            .addOnFailureListener { error ->
                setBusy(false)
                when (error) {
                    is FirebaseAuthUserCollisionException -> showError(etEmail, R.string.error_email_taken)
                    is FirebaseAuthWeakPasswordException -> showError(etPassword, R.string.error_password_short)
                    else -> Toast.makeText(this, R.string.error_sign_up_failed, Toast.LENGTH_LONG).show()
                }
            }
    }

    private fun showError(field: EditText, @StringRes message: Int) {
        field.error = getString(message)
        field.requestFocus()
    }

    private fun setBusy(busy: Boolean) {
        btnCreateAccount.isEnabled = !busy
        btnCreateAccount.setText(if (busy) R.string.creating_account else R.string.create_account)
    }

    private fun birthday(): String = listOf(R.id.spDay, R.id.spMonth, R.id.spYear)
        .joinToString(" ") { findViewById<Spinner>(it).selectedItem.toString() }

    private fun gender(): String {
        val group = findViewById<RadioGroup>(R.id.rgGender)
        return group.findViewById<RadioButton>(group.checkedRadioButtonId)?.text?.toString().orEmpty()
    }

    /** Day and month lists come from string arrays; years are generated here. */
    private fun setUpBirthdayPickers() {
        val spDay = findViewById<Spinner>(R.id.spDay)
        val spMonth = findViewById<Spinner>(R.id.spMonth)
        val spYear = findViewById<Spinner>(R.id.spYear)

        val currentYear = Calendar.getInstance().get(Calendar.YEAR)
        val years = (currentYear downTo FIRST_YEAR).map { it.toString() }
        spYear.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, years).also {
            it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }

        // Pre-filled values from the design: 14 Mar 2004
        spDay.setSelection(13)
        spMonth.setSelection(2)
        spYear.setSelection(years.indexOf("2004").coerceAtLeast(0))

        // Tapping anywhere on a box (label or chevron) opens its dropdown
        findViewById<View>(R.id.boxDay).setOnClickListener { spDay.performClick() }
        findViewById<View>(R.id.boxMonth).setOnClickListener { spMonth.performClick() }
        findViewById<View>(R.id.boxYear).setOnClickListener { spYear.performClick() }
    }

    /** The selected gender option is shown in bold, the others in regular weight. */
    private fun setUpGenderOptions() {
        val group = findViewById<RadioGroup>(R.id.rgGender)
        val regular = ResourcesCompat.getFont(this, R.font.figtree_regular)
        val bold = ResourcesCompat.getFont(this, R.font.figtree_bold)

        fun refresh(checkedId: Int) {
            for (i in 0 until group.childCount) {
                val option = group.getChildAt(i) as RadioButton
                option.typeface = if (option.id == checkedId) bold else regular
            }
        }

        refresh(group.checkedRadioButtonId)
        group.setOnCheckedChangeListener { _, checkedId -> refresh(checkedId) }
    }

    private companion object {
        const val FIRST_YEAR = 1905
        const val MIN_PASSWORD_LENGTH = 6
        const val MEDIUM_LENGTH = 8
        const val STRONG_LENGTH = 10
    }
}
