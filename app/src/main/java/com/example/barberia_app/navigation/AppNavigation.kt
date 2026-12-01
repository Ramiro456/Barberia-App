package com.example.barberia_app.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.example.barberia_app.components.Nav
import com.example.barberia_app.database.BarberiaDatabase
import com.example.barberia_app.database.SesionManager
import com.example.barberia_app.remote.model.PromocionDto
import com.example.barberia_app.screen.Home_Catalogo
import com.example.barberia_app.screen.LoginScreen
import com.example.barberia_app.screen.MisTurnosScreen
import com.example.barberia_app.screen.NewPasswordScreen
import com.example.barberia_app.screen.ProfileScreen
import com.example.barberia_app.screen.RegisterScreen
import com.example.barberia_app.screen.ServicioModel
import com.example.barberia_app.screen.TurnosScreen
import com.example.barberia_app.screen.UbicacionScreen
import com.example.barberia_app.viewmodels.HomeViewModel
import com.example.barberia_app.viewmodels.TurnosViewModel
import kotlinx.coroutines.launch

@Composable
fun AppNavigation() {
    val backStack = rememberNavBackStack(BarberRoute.Login)
    val currentRoute = backStack.lastOrNull()
    val homeViewModel: HomeViewModel = viewModel()
    val turnosViewModel: TurnosViewModel = viewModel()

    var serviciosSeleccionadosParaTurno by remember { mutableStateOf<List<ServicioModel>>(emptyList()) }
    var totalMontoParaTurno by rememberSaveable { mutableStateOf(0) }
    var promoActivaParaTurno by remember { mutableStateOf<PromocionDto?>(null) }

    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        val usuarioGuardado = BarberiaDatabase.getInstance(context)
            .usuarioDao()
            .getSesionActiva()

        if (usuarioGuardado != null) {
            SesionManager.usuarioActual = usuarioGuardado
            turnosViewModel.verificarTurnosLiberadosEnEspera()
            if (backStack.lastOrNull() is BarberRoute.Login) {
                backStack.clear()
                backStack.add(BarberRoute.Home)
            }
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
                is BarberRoute.Login -> NavEntry(key = route) {
                    LoginScreen(
                        onLoginSucess = {
                            turnosViewModel.verificarTurnosLiberadosEnEspera()
                            backStack.clear()
                            backStack.add(BarberRoute.Home)
                        },
                        onRegisterClick = {
                            backStack.add(BarberRoute.Register)
                        },
                        onForgotPasswordClick = {
                            backStack.add(BarberRoute.NewPassword)
                        }
                    )
                }

                is BarberRoute.Register -> NavEntry(key = route) {
                    RegisterScreen(
                        onRegisterSuccess = {
                            turnosViewModel.verificarTurnosLiberadosEnEspera()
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
                        onNavigateToTurnos = { servicios, subtotal, promoActiva ->
                            serviciosSeleccionadosParaTurno = servicios
                            totalMontoParaTurno = subtotal
                            promoActivaParaTurno = promoActiva
                            backStack.add(BarberRoute.Turnos)
                        },
                        onIrAMisTurnos = {
                            backStack.removeAll { it !is BarberRoute.Home }
                            backStack.add(BarberRoute.MisTurnos)
                        }
                    )
                }

                is BarberRoute.Turnos -> NavEntry(key = route) {
                    TurnosScreen(
                        servicioSeleccionados = serviciosSeleccionadosParaTurno,
                        totalMonto = totalMontoParaTurno,
                        promoActiva = promoActivaParaTurno,
                        onBackClick = {
                            if (backStack.size > 1) {
                                backStack.removeAt(backStack.lastIndex)
                            }
                        },
                        onConfirmarClick = {
                            serviciosSeleccionadosParaTurno = emptyList()
                            totalMontoParaTurno = 0
                            promoActivaParaTurno = null
                            homeViewModel.limpiarSeleccion()
                            backStack.removeAll { it !is BarberRoute.Home }
                            backStack.add(BarberRoute.MisTurnos)
                        }
                    )
                }

                is BarberRoute.MisTurnos -> NavEntry(key = route) {
                    MisTurnosScreen(
                        onNuevoTurnoClick = {
                            backStack.removeAll { it !is BarberRoute.Home }
                        }
                    )
                }

                is BarberRoute.Ubicacion -> NavEntry(key = route) {
                    UbicacionScreen()
                }

                is BarberRoute.Perfil -> NavEntry(key = route) {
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

                is BarberRoute.NewPassword -> NavEntry(key = route) {
                    NewPasswordScreen(
                        onBackClick = {
                            if (backStack.size > 1) {
                                backStack.removeAt(backStack.lastIndex)
                            }
                        }
                    )
                }

                else -> NavEntry(key = route) {}
            }
        }

        if (currentRoute !is BarberRoute.Login && currentRoute !is BarberRoute.Register && currentRoute !is BarberRoute.NewPassword && currentRoute !is BarberRoute.Turnos) {
            Nav(
                rutaActual = when (currentRoute) {
                    is BarberRoute.MisTurnos -> "turnos"
                    is BarberRoute.Ubicacion -> "ubicacion"
                    is BarberRoute.Perfil -> "perfil"
                    else -> "home"
                },
                onNavigateToHome = {
                    if (currentRoute !is BarberRoute.Home) {
                        backStack.removeAll { it !is BarberRoute.Home }
                    }
                },
                onNavigateToTurnos = {
                    if (currentRoute !is BarberRoute.MisTurnos) {
                        backStack.removeAll { it !is BarberRoute.Home }
                        backStack.add(BarberRoute.MisTurnos)
                    }
                },
                onNavigateToUbicacion = {
                    if (currentRoute !is BarberRoute.Ubicacion) {
                        backStack.removeAll { it !is BarberRoute.Home }
                        backStack.add(BarberRoute.Ubicacion)
                    }
                },
                onNavigateToPerfil = {
                    if (currentRoute !is BarberRoute.Perfil) {
                        backStack.removeAll { it !is BarberRoute.Home }
                        backStack.add(BarberRoute.Perfil)
                    }
                },
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }
}