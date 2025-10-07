package com.example.testapi

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object ApiClient {
    // CHANGE THIS TO YOUR ACTUAL BACKEND URL:
    private const val BASE_URL = "https://testing-api-1-jv4a.onrender.com/api/"
    //Deliver to  base URl address then transalte json to kotlin objects
    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    //create the delivery service
    val authApi: AuthApi = retrofit.create(AuthApi::class.java)
}