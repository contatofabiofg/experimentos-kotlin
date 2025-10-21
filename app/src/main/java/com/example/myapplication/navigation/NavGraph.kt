package com.example.myapplication.navigation

import BottomNavigationBar
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.myapplication.screens.Tela1
import com.example.myapplication.screens.Tela2
import com.example.myapplication.screens.Tela3
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NavGraph() {
    val navController = rememberNavController()
    Scaffold(
        topBar = { TopAppBar(title = { Text("Top Bar") }, colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color(0xFFc7a1c3),
            titleContentColor = Color.White,
            navigationIconContentColor = Color.White
        )) },
        bottomBar = {
            BottomNavigationBar(navController = navController)
        }
    ) { innerPadding ->
    NavHost(navController = navController, startDestination = "tela1", modifier = Modifier.padding(innerPadding).fillMaxSize()) {
        composable("tela1") { Tela1(navController) }
        composable("tela2") { Tela2(navController) }
        composable("tela3") { Tela3(navController) }
    }
    }
    }
