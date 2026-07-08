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

class LoginActivity : AppCompatActivity() {

    private lateinit var ivBack: ImageView
    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText
    private lateinit var tilPassword: TextInputLayout
    private lateinit var tvForgotPassword: TextView
    private lateinit var btnSignIn: Button
    private lateinit var btnGoogle: Button
    private lateinit var progressBar: ProgressBar
    private lateinit var tvRegisterLink: TextView
    private lateinit var auth: FirebaseAuth

    private var isPasswordVisible = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        auth = FirebaseAuth.getInstance()

        // Inisialisasi komponen
        ivBack = findViewById(R.id.iv_back)
        etEmail = findViewById(R.id.et_email)
        etPassword = findViewById(R.id.et_password)
        tilPassword = findViewById(R.id.til_password)
        tvForgotPassword = findViewById(R.id.tv_forgot_password)
        btnSignIn = findViewById(R.id.btn_sign_in)
        btnGoogle = findViewById(R.id.btn_google)
        progressBar = findViewById(R.id.progress_bar)
        tvRegisterLink = findViewById(R.id.tv_register_link)

        // Back arrow -> finish activity
        ivBack.setOnClickListener { finish() }

        // Toggle password visibility
        tilPassword.setEndIconOnClickListener {
            togglePasswordVisibility()
        }

        // Lupa password
        tvForgotPassword.setOnClickListener {
            Toast.makeText(this, "Fitur reset password", Toast.LENGTH_SHORT).show()
        }

        // Tombol Sign In dengan Firebase
        btnSignIn.setOnClickListener {
            loginUser()
        }

        // Tombol Google (masih placeholder)
        btnGoogle.setOnClickListener {
            Toast.makeText(this, "Fitur Google Sign-In belum diimplementasikan", Toast.LENGTH_SHORT).show()
        }

        // Link ke Register
        tvRegisterLink.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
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

    private fun loginUser() {
        val email = etEmail.text.toString().trim()
        val password = etPassword.text.toString().trim()

        if (TextUtils.isEmpty(email)) {
            etEmail.error = "Email wajib diisi"
            return
        }
        if (TextUtils.isEmpty(password)) {
            etPassword.error = "Password wajib diisi"
            return
        }

        progressBar.visibility = View.VISIBLE
        btnSignIn.isEnabled = false

        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener(this) { task ->
                progressBar.visibility = View.GONE
                btnSignIn.isEnabled = true

                if (task.isSuccessful) {
                    Toast.makeText(this, "Login berhasil!", Toast.LENGTH_SHORT).show()
                    // Pindah ke MainActivity (Home)
                    startActivity(Intent(this, MainActivity::class.java))
                    finish()
                } else {
                    Toast.makeText(
                        this,
                        "Login gagal: ${task.exception?.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
    }
}