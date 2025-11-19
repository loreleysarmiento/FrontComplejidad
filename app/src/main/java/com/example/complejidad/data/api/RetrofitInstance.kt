package com.example.complejidad.data.api

import android.content.Context
import android.content.SharedPreferences
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitInstance {
    private const val BASE_URL = "https://backend-complejidad.onrender.com/"
    
    private var sharedPreferences: SharedPreferences? = null
    
    fun init(context: Context) {
        sharedPreferences = context.getSharedPreferences("auth_prefs", Context.MODE_PRIVATE)
    }
    
    fun saveToken(token: String) {
        sharedPreferences?.edit()?.putString("access_token", token)?.apply()
    }
    
    fun getToken(): String? {
        return sharedPreferences?.getString("access_token", null)
    }
    
    fun clearToken() {
        sharedPreferences?.edit()?.remove("access_token")?.apply()
    }
    
    // Interceptor para agregar JWT token
    private val authInterceptor = Interceptor { chain ->
        val request = chain.request()
        val requestBuilder = request.newBuilder()
        
        // Solo agregar token si NO es login o register
        val isAuthEndpoint = request.url.encodedPath.contains("/auth/login") || 
                            request.url.encodedPath.contains("/auth/register")
        
        if (!isAuthEndpoint) {
            getToken()?.let { token ->
                requestBuilder.addHeader("Authorization", "Bearer $token")
            }
        }
        
        // Siempre agregar Content-Type para requests con body
        if (request.body != null) {
            requestBuilder.addHeader("Content-Type", "application/json")
        }
        
        val finalRequest = requestBuilder.build()
        println("[HTTP] ${finalRequest.method} ${finalRequest.url}")
        
        chain.proceed(finalRequest)
    }
    
    // Logging interceptor para debug
    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }
    
    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(authInterceptor)
        .addInterceptor(loggingInterceptor)
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()
    
    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    
    val api: ApiService by lazy {
        retrofit.create(ApiService::class.java)
    }
}
