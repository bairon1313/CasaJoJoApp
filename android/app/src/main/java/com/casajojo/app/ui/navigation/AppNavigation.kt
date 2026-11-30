package com.casajojo.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.casajojo.app.ui.screens.admin.AdminScreen
import com.casajojo.app.ui.screens.admin.RecipesScreen
import com.casajojo.app.ui.screens.auth.LoginScreen
import com.casajojo.app.ui.screens.caja.CajaScreen
import com.casajojo.app.ui.screens.cliente.CarritoScreen
import com.casajojo.app.ui.screens.cliente.HomeScreen
import com.casajojo.app.viewmodel.ClienteMenuViewModel
import com.casajojo.app.viewmodel.ClienteViewModel

@Composable
fun AppNavigation() {

    val navController = rememberNavController()

    // ViewModels compartidos entre las pantallas del cliente.
    val clienteViewModel: ClienteViewModel = viewModel()
    val clienteMenuViewModel: ClienteMenuViewModel = viewModel()

    val clienteIdentificado by
    clienteViewModel.clienteIdentificado.collectAsState()

    NavHost(
        navController = navController,
        startDestination = "login"
    ) {

        // RUTA 1: INGRESO
        composable("login") {

            LoginScreen(
                clienteViewModel = clienteViewModel,

                onNavigateToCliente = { _, _, _ ->

                    // Limpia la comanda anterior.
                    clienteMenuViewModel.vaciarCarrito()

                    // Recupera el menú publicado.
                    clienteMenuViewModel.cargarMenu()

                    navController.navigate("home_cliente") {
                        launchSingleTop = true
                    }
                },

                onNavigateToCaja = {
                    navController.navigate("caja")
                },

                onNavigateToAdmin = {
                    navController.navigate("admin")
                }
            )
        }

        // RUTA 2: MENÚ DEL CLIENTE
        composable("home_cliente") {

            val cliente = clienteIdentificado

            if (cliente != null) {

                HomeScreen(
                    nombreCliente = cliente.nombre,
                    telefonoCliente = cliente.telefono,

                    onVerCarritoClick = {
                        navController.navigate("carrito")
                    },

                    menuViewModel = clienteMenuViewModel
                )

            } else {

                // Regresa al ingreso si no existe un cliente identificado.
                LaunchedEffect(Unit) {
                    navController.navigate("login") {
                        popUpTo("login") {
                            inclusive = false
                        }
                        launchSingleTop = true
                    }
                }
            }
        }

        // RUTA 3: CARRITO DE COMPRA
        composable("carrito") {

            if (clienteIdentificado != null) {

                CarritoScreen(
                    clienteViewModel = clienteViewModel,
                    menuViewModel = clienteMenuViewModel,

                    onVolverClick = {
                        navController.popBackStack()
                    }
                )

            } else {

                LaunchedEffect(Unit) {
                    navController.navigate("login") {
                        popUpTo("login") {
                            inclusive = false
                        }
                        launchSingleTop = true
                    }
                }
            }
        }

        // RUTA 4: OPERADOR DE CAJA
        composable("caja") {

            CajaScreen(
                onVolverClick = {
                    navController.popBackStack()
                }
            )
        }

        // RUTA 5: ADMINISTRADOR
        composable("admin") {

            AdminScreen(
                viewModel = viewModel(),

                onExplorarRecetasClick = {
                    navController.navigate("recetas") {
                        launchSingleTop = true
                    }
                }
            )
        }

        // RUTA 6: API EXTERNA DE RECETAS
        composable("recetas") {

            RecipesScreen(
                onVolverClick = {
                    navController.popBackStack()
                }
            )
        }
    }
}