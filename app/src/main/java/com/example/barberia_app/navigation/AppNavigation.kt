package com.example.barberia_app.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.ui.NavDisplay
import com.example.barberia_app.components.Nav
import com.example.barberia_app.database.BarberiaDatabase
import com.example.barberia_app.database.SesionManager
import com.example.barberia_app.screen.Home_Catalogo
import com.example.barberia_app.screen.LoginScreen
import com.example.barberia_app.screen.ProfileScreen
import com.example.barberia_app.screen.RegisterScreen
import com.example.barberia_app.screen.ServicioModel
import com.example.barberia_app.screen.TurnosScreen
import com.example.barberia_app.screen.UbicacionScreen
import com.example.barberia_app.screen.NewPasswordScreen
import com.example.barberia_app.viewmodels.HomeViewModel
import kotlinx.coroutines.launch

@Composable
fun AppNavigation() {
    val backStack = remember { mutableStateListOf<BarberRoute>(BarberRoute.Login) }
    val currentRoute = backStack.lastOrNull()
    val homeViewModel: HomeViewModel = viewModel()

    var serviciosSeleccionadosParaTurno by remember { mutableStateOf<List<ServicioModel>>(emptyList()) }
    var totalMontoParaTurno by remember { mutableStateOf(0) }

    val scope = androidx.compose.runtime.rememberCoroutineScope()
    val context = androidx.compose.ui.platform.LocalContext.current

    androidx.compose.runtime.LaunchedEffect(Unit) {
        val usuarioGuardado = BarberiaDatabase.getInstance(context)
            .usuarioDao()
            .getSesionActiva()

        if (usuarioGuardado != null) {
            SesionManager.usuarioActual = usuarioGuardado
            backStack.clear()
            backStack.add(BarberRoute.Home)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        NavDisplay(
            backStack = backStack,
            onBack = {
                if (backStack.size > 1) {
                    backStack.removeAt(backStack.lastIndex)
                }
            }
        ) { route ->
            when (route) {
                is BarberRoute.Login -> NavEntry<BarberRoute>(key = route) {
                    LoginScreen(
                        onLoginSucess = {
                            backStack.clear()
                            backStack.add(BarberRoute.Home)
                        },
                        onRegisterClick = {
                            backStack.add(BarberRoute.Register)
                        } ,
                        onForgotPasswordClick = {
                            backStack.add(BarberRoute.NewPassword)
                        }
                    )
                }

                is BarberRoute.Register -> NavEntry(key = route) {
                    RegisterScreen(
                        onRegisterSuccess = {
                            backStack.clear()
                            backStack.add(BarberRoute.Home)
                        },
                        onLoginClick = {
                            if (backStack.size > 1) {
                                backStack.removeAt(backStack.lastIndex)
                            }
                        },
                        onGoogleSignInClick = {
                            // para iniciar sesion con google
                        }
                    )
                }

                is BarberRoute.Home -> NavEntry(key = route) {
                    Home_Catalogo(
                        onNavigateToTurnos = { servicios, total ->
                            serviciosSeleccionadosParaTurno = servicios
                            totalMontoParaTurno = total
                            backStack.add(BarberRoute.Turnos)
                        }
                    )
                }

                is BarberRoute.Turnos -> NavEntry<BarberRoute>(key = route) {
                    TurnosScreen(
                        servicioSeleccionados = serviciosSeleccionadosParaTurno,
                        totalMonto = totalMontoParaTurno,
                        onBackClick = {
                            if (backStack.size > 1) {
                                backStack.removeAt(backStack.lastIndex)
                            }
                        },
                        onConfirmarClick = {
                            serviciosSeleccionadosParaTurno = emptyList()
                            totalMontoParaTurno = 0
                            homeViewModel.limpiarSeleccion()
                            backStack.clear()
                            backStack.add(BarberRoute.Home)
                        }
                    )
                }

                is BarberRoute.Ubicacion -> NavEntry<BarberRoute>(key = route) {
                    UbicacionScreen()
                }

                is BarberRoute.Perfil -> NavEntry<BarberRoute>(key = route) {
                    ProfileScreen(
                        onLogoutClick = {
                            scope.launch {
                                BarberiaDatabase.getInstance(context).usuarioDao().deleteAll()
                                SesionManager.cerrarSesion()
                                backStack.clear()
                                backStack.add(BarberRoute.Login)
                            }
                        }
                    )
                }

                is BarberRoute.NewPassword -> NavEntry<BarberRoute>(key = route) {
                    NewPasswordScreen(
                        onBackClick = {
                            if (backStack.size > 1) {
                                backStack.removeAt(backStack.lastIndex)
                            }
                        }
                    )
                }
            }
        }

        if (currentRoute !is BarberRoute.Login && currentRoute !is BarberRoute.Register && currentRoute !is BarberRoute.NewPassword && currentRoute !is BarberRoute.Turnos) {
            Nav(
                rutaActual = when (currentRoute) {
                    is BarberRoute.Turnos -> "turnos"
                    is BarberRoute.Ubicacion -> "ubicacion"
                    is BarberRoute.Perfil -> "perfil"
                    else -> "home"
                },
                onNavigateToHome = {
                    if (currentRoute !is BarberRoute.Home) {
                        backStack.add(BarberRoute.Home)
                    }
                },
                onNavigateToTurnos = {
                    if (currentRoute !is BarberRoute.Turnos) {
                        backStack.add(BarberRoute.Turnos)
                    }
                },
                onNavigateToUbicacion = {
                    if (currentRoute !is BarberRoute.Ubicacion) {
                        backStack.add(BarberRoute.Ubicacion)
                    }
                },
                onNavigateToPerfil = {
                    if (currentRoute !is BarberRoute.Perfil) {
                        backStack.add(BarberRoute.Perfil)
                    }
                },
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }
}