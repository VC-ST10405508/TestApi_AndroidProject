package com.example.testapi

import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST

interface AuthApi {
    //Go to the API endpoint - baseurl + auth/register
    //then Send this data, expect this back
    @POST("auth/register")
    fun register(@Body request: AuthRequest): Call<AuthResponse>
    //same thing here but for login
    @POST("auth/login")
    fun login(@Body request: AuthRequest): Call<AuthResponse>

    //Protected endpoint
    @GET("protected")
    fun getProtectedData(@Header("Authorization") token: String): Call<ProtectedResponse>
}