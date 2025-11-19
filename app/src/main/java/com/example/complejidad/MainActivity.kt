package com.example.complejidad

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import com.example.complejidad.navigation.AppNavigation
import com.example.complejidad.navigation.Screen
import com.example.complejidad.ui.theme.ComplejidadTheme
import com.example.complejidad.viewmodel.AuthViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Inicializar Retrofit con contexto de aplicación
        com.example.complejidad.data.api.RetrofitInstance.init(applicationContext)
        
        enableEdgeToEdge()
        setContent {
            ComplejidadTheme {
                SkyRouteApp()
            }
        }
    }
}

@Composable
fun SkyRouteApp() {
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = viewModel()
    
    // Determinar la pantalla inicial
    val startDestination = if (authViewModel.isUserLoggedIn()) {
        Screen.Home.route
    } else {
        Screen.Login.route
    }

    AppNavigation(
        navController = navController,
        startDestination = startDestination
    )
}
