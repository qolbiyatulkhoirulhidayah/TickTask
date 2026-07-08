package com.ticktask.app.activities

import android.content.Intent
import android.os.Bundle
import android.text.InputType
import android.text.TextUtils
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.textfield.TextInputLayout
import com.google.firebase.auth.FirebaseAuth
import com.ticktask.app.R

class RegisterActivity : AppCompatActivity() {

    private lateinit var ivBack: ImageView
    private lateinit var etFullName: EditText
    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText
    private lateinit var etConfirmPassword: EditText
    private lateinit var tilPassword: TextInputLayout
    private lateinit var tilConfirmPassword: TextInputLayout
    private lateinit var btnSignUp: Button
    private lateinit var progressBar: ProgressBar
    private lateinit var tvLoginLink: TextView
    private lateinit var auth: FirebaseAuth

    private var isPasswordVisible = false
    private var isConfirmPasswordVisible = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        auth = FirebaseAuth.getInstance()

        // Inisialisasi komponen
        ivBack = findViewById(R.id.iv_back)
        etFullName = findViewById(R.id.et_fullname)
        etEmail = findViewById(R.id.et_email)
        etPassword = findViewById(R.id.et_password)
        etConfirmPassword = findViewById(R.id.et_confirm_password)
        tilPassword = findViewById(R.id.til_password)
        tilConfirmPassword = findViewById(R.id.til_confirm_password)
        btnSignUp = findViewById(R.id.btn_sign_up)
        progressBar = findViewById(R.id.progress_bar)
        tvLoginLink = findViewById(R.id.tv_login_link)

        // Back arrow -> finish activity
        ivBack.setOnClickListener { finish() }

        // Toggle password visibility
        tilPassword.setEndIconOnClickListener {
            togglePasswordVisibility()
        }

        // Toggle confirm password visibility
        tilConfirmPassword.setEndIconOnClickListener {
            toggleConfirmPasswordVisibility()
        }

        // Tombol Sign Up dengan Firebase
        btnSignUp.setOnClickListener {
            registerUser()
        }

        // Link ke Login
        tvLoginLink.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }

    private fun togglePasswordVisibility() {
        isPasswordVisible = !isPasswordVisible
        val inputType = if (isPasswordVisible) {
            InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
        } else {
            InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
        }
        etPassword.inputType = inputType
        etPassword.setSelection(etPassword.text.length)

        val iconRes = if (isPasswordVisible) {
            R.drawable.eye_show
        } else {
            R.drawable.eye_hide
        }
        tilPassword.setEndIconDrawable(iconRes)
    }

    private fun toggleConfirmPasswordVisibility() {
        isConfirmPasswordVisible = !isConfirmPasswordVisible
        val inputType = if (isConfirmPasswordVisible) {
            InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
        } else {
            InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
        }
        etConfirmPassword.inputType = inputType
        etConfirmPassword.setSelection(etConfirmPassword.text.length)

        val iconRes = if (isConfirmPasswordVisible) {
            R.drawable.eye_show
        } else {
            R.drawable.eye_hide
        }
        tilConfirmPassword.setEndIconDrawable(iconRes)
    }

    private fun registerUser() {
        val fullName = etFullName.text.toString().trim()
        val email = etEmail.text.toString().trim()
        val password = etPassword.text.toString().trim()
        val confirmPassword = etConfirmPassword.text.toString().trim()

        if (TextUtils.isEmpty(fullName)) {
            etFullName.error = "Nama lengkap wajib diisi"
            return
        }
        if (TextUtils.isEmpty(email)) {
            etEmail.error = "Email wajib diisi"
            return
        }
        if (TextUtils.isEmpty(password)) {
            etPassword.error = "Password wajib diisi"
            return
        }
        if (TextUtils.isEmpty(confirmPassword)) {
            etConfirmPassword.error = "Konfirmasi password wajib diisi"
            return
        }
        if (password != confirmPassword) {
            etConfirmPassword.error = "Password tidak cocok"
            return
        }
        if (password.length < 6) {
            etPassword.error = "Password minimal 6 karakter"
            return
        }

        progressBar.visibility = View.VISIBLE
        btnSignUp.isEnabled = false

        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener(this) { task ->
                progressBar.visibility = View.GONE
                btnSignUp.isEnabled = true

                if (task.isSuccessful) {
                    // Simpan nama pengguna (opsional)
                    // Update display name
                    val user = auth.currentUser
                    user?.let {
                        val profileUpdates = com.google.firebase.auth.UserProfileChangeRequest.Builder()
                            .setDisplayName(fullName)
                            .build()
                        it.updateProfile(profileUpdates)
                    }

                    Toast.makeText(this, "Registrasi berhasil!", Toast.LENGTH_SHORT).show()
                    startActivity(Intent(this, MainActivity::class.java))
                    finish()
                } else {
                    Toast.makeText(
                        this,
                        "Registrasi gagal: ${task.exception?.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
    }
}