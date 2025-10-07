package com.example.testapi

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MainActivity : AppCompatActivity() {

    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText
    private lateinit var btnLogin: Button
    private lateinit var btnRegister: Button
    private lateinit var btnCheckLogin: Button // NEW
    private lateinit var tvResult: TextView
    private lateinit var tvToken: TextView // NEW

    // Store token when user logs in
    private var userToken: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Find views
        etEmail = findViewById(R.id.etEmail)
        etPassword = findViewById(R.id.etPassword)
        btnLogin = findViewById(R.id.btnLogin)
        btnRegister = findViewById(R.id.btnRegister)
        btnCheckLogin = findViewById(R.id.btnCheckLogin) // NEW
        tvResult = findViewById(R.id.tvResult)
        tvToken = findViewById(R.id.tvToken) // NEW

        // Set click listeners
        btnLogin.setOnClickListener {
            val email = etEmail.text.toString()
            val password = etPassword.text.toString()
            loginUser(email, password)
        }

        btnRegister.setOnClickListener {
            val email = etEmail.text.toString()
            val password = etPassword.text.toString()
            registerUser(email, password)
        }

        // NEW: Check login button
        btnCheckLogin.setOnClickListener {
            checkIfLoggedIn()
        }
    }

    private fun loginUser(email: String, password: String) {
        //getting to make request
        val request = AuthRequest(email, password)
        //sending request to the API
        ApiClient.authApi.login(request).enqueue(object : Callback<AuthResponse> {
            //If the API gives us a response
            override fun onResponse(call: Call<AuthResponse>, response: Response<AuthResponse>) {
                if (response.isSuccessful) {
                    val authResponse = response.body()
                    // STORE THE TOKEN when login successful
                    userToken = authResponse?.token
                    updateTokenDisplay()

                    tvResult.text = "Login Success!\nToken: ${authResponse?.token?.take(10)}..."
                    Toast.makeText(this@MainActivity, "Login successful!", Toast.LENGTH_SHORT).show()

                    // ENABLE the check login button
                    btnCheckLogin.isEnabled = true
                } else {
                    tvResult.text = "Login Failed\nError: ${response.message()}"
                    Toast.makeText(this@MainActivity, "Login failed", Toast.LENGTH_SHORT).show()
                }
            }
            //if it doesnt give us a response this triggers
            override fun onFailure(call: Call<AuthResponse>, t: Throwable) {
                tvResult.text = "Error: ${t.message}"
                Toast.makeText(this@MainActivity, "Network error", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun registerUser(email: String, password: String) {
        val request = AuthRequest(email, password)

        ApiClient.authApi.register(request).enqueue(object : Callback<AuthResponse> {
            override fun onResponse(call: Call<AuthResponse>, response: Response<AuthResponse>) {
                if (response.isSuccessful) {
                    val authResponse = response.body()
                    // STORE THE TOKEN when register successful
                    userToken = authResponse?.token
                    updateTokenDisplay()

                    tvResult.text = "Register Success!\nToken: ${authResponse?.token?.take(10)}..."
                    Toast.makeText(this@MainActivity, "Registration successful!", Toast.LENGTH_SHORT).show()

                    // ENABLE the check login button
                    btnCheckLogin.isEnabled = true
                } else {
                    tvResult.text = "Register Failed\nError: ${response.message()}"
                    Toast.makeText(this@MainActivity, "Registration failed", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<AuthResponse>, t: Throwable) {
                tvResult.text = "Error: ${t.message}"
                Toast.makeText(this@MainActivity, "Network error", Toast.LENGTH_SHORT).show()
            }
        })
    }

    // NEW FUNCTION: Check if user is logged in by calling protected endpoint
    private fun checkIfLoggedIn() {
        if (userToken == null) {
            tvResult.text = "Not logged in - no token available"
            return
        }

        // Add "Bearer " prefix that your backend expects
        val authHeader = "Bearer $userToken"

        ApiClient.authApi.getProtectedData(authHeader).enqueue(object : Callback<ProtectedResponse> {
            override fun onResponse(call: Call<ProtectedResponse>, response: Response<ProtectedResponse>) {
                if (response.isSuccessful) {
                    val protectedData = response.body()
                    tvResult.text = "LOGGED IN!\n${protectedData?.message}\nTime: ${protectedData?.timestamp}"
                    Toast.makeText(this@MainActivity, "User is logged in!", Toast.LENGTH_SHORT).show()
                } else {
                    tvResult.text = "NOT LOGGED IN\nError: ${response.message()}\nCode: ${response.code()}"
                    Toast.makeText(this@MainActivity, "Token invalid or expired", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<ProtectedResponse>, t: Throwable) {
                tvResult.text = "Network error: ${t.message}"
                Toast.makeText(this@MainActivity, "Network error", Toast.LENGTH_SHORT).show()
            }
        })
    }

    // NEW FUNCTION: Update the token display
    private fun updateTokenDisplay() {
        if (userToken != null) {
            val shortToken = userToken!!.take(15) + "..."
            tvToken.text = "Token: $shortToken"
        } else {
            tvToken.text = "No token yet"
        }
    }
}