package com.example.citasmedicas

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

class MainActivity : ComponentActivity() {

    lateinit var dbHelper: DatabaseOpenHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        dbHelper = DatabaseOpenHelper(this)

        setContent {
            MaterialTheme {
                Surface {
                    val navController = rememberNavController()

                    NavHost(
                        navController = navController,
                        startDestination = "pantalla_datos"
                    ) {

                        composable("pantalla_datos") {
                            PantallaDatos(navController = navController)
                        }

                        composable(
                            route = "pantalla_fecha/{nombre}/{telefono}",
                            arguments = listOf(
                                navArgument("nombre")   { type = NavType.StringType },
                                navArgument("telefono") { type = NavType.StringType }
                            )
                        ) { backStackEntry ->
                            PantallaFecha(
                                navController = navController,
                                dbHelper      = dbHelper,
                                nombre        = backStackEntry.arguments?.getString("nombre") ?: "",
                                telefono      = backStackEntry.arguments?.getString("telefono") ?: ""
                            )
                        }

                        composable("pantalla_lista") {
                            PantallaLista(
                                navController = navController,
                                dbHelper      = dbHelper
                            )
                        }

                        composable(
                            route = "pantalla_resumen/{nombre}/{telefono}/{fecha}/{hora}",
                            arguments = listOf(
                                navArgument("nombre")   { type = NavType.StringType },
                                navArgument("telefono") { type = NavType.StringType },
                                navArgument("fecha")    { type = NavType.StringType },
                                navArgument("hora")     { type = NavType.StringType }
                            )
                        ) { backStackEntry ->
                            PantallaResumen(
                                navController = navController,
                                nombre   = backStackEntry.arguments?.getString("nombre")   ?: "",
                                telefono = backStackEntry.arguments?.getString("telefono") ?: "",
                                fecha    = backStackEntry.arguments?.getString("fecha")    ?: "",
                                hora     = backStackEntry.arguments?.getString("hora")     ?: ""
                            )
                        }
                    }
                }
            }
        }
    }
}