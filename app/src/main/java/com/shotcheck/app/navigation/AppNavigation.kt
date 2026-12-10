package com.shotcheck.app.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.shotcheck.app.core.ui.components.SeccionEvento
import com.shotcheck.app.core.ui.theme.FondoGeneral
import com.shotcheck.app.core.ui.theme.TextoSecundario
import com.shotcheck.app.core.ui.theme.VerdeOscuro
import com.shotcheck.app.features.auth.presentation.login.LoginScreen
import com.shotcheck.app.features.auth.presentation.login.LoginViewModel
import com.shotcheck.app.features.auth.presentation.otp.OtpScreen
import com.shotcheck.app.features.auth.presentation.otp.OtpViewModel
import com.shotcheck.app.features.auth.presentation.recuperar.RecuperarScreen
import com.shotcheck.app.features.auth.presentation.recuperar.RecuperarViewModel
import com.shotcheck.app.features.auth.presentation.register.RegisterScreen
import com.shotcheck.app.features.auth.presentation.register.RegisterViewModel
import com.shotcheck.app.features.auth.presentation.terms.TermsScreen
import com.shotcheck.app.features.auth.presentation.session.AppUiState
import com.shotcheck.app.features.auth.presentation.session.AppViewModel
import com.shotcheck.app.features.events.presentation.equipo.EquipoScreen
import com.shotcheck.app.features.events.presentation.equipo.EquipoViewModel
import com.shotcheck.app.features.events.presentation.eventoform.EventoFormScreen
import com.shotcheck.app.features.events.presentation.eventoform.EventoFormViewModel
import com.shotcheck.app.features.events.presentation.eventos.EventosScreen
import com.shotcheck.app.features.events.presentation.eventos.EventosViewModel
import com.shotcheck.app.features.events.presentation.logistica.LogisticaScreen
import com.shotcheck.app.features.events.presentation.logistica.LogisticaViewModel
import com.shotcheck.app.features.events.presentation.tomas.TomasScreen
import com.shotcheck.app.features.events.presentation.tomas.TomasViewModel
import com.shotcheck.app.features.products.presentation.productoform.ProductoFormScreen
import com.shotcheck.app.features.products.presentation.productoform.ProductoFormViewModel
import com.shotcheck.app.features.products.presentation.productos.ProductoItemDetailScreen
import com.shotcheck.app.features.products.presentation.productos.ProductosScreen
import com.shotcheck.app.features.products.presentation.productos.ProductosViewModel
import kotlinx.coroutines.launch

@Composable
fun AppNavigation() {
    val appViewModel: AppViewModel = hiltViewModel()
    val app by appViewModel.uiState.collectAsStateWithLifecycle()

    if (app.cargando) {
        Box(Modifier.fillMaxSize().background(FondoGeneral), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = VerdeOscuro)
        }
    } else {
        AppNavContent(appViewModel = appViewModel, app = app)
    }
}

@Composable
private fun AppNavContent(appViewModel: AppViewModel, app: AppUiState) {
    val nav = rememberNavController()
    val start = remember { if (app.sesion != null) Routes.HOME else Routes.LOGIN }
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val backStackEntry by nav.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val openMenu: () -> Unit = { scope.launch { drawerState.open() } }

    LaunchedEffect(app.sesion) {
        val route = nav.currentDestination?.route
        val isAuth = route == Routes.LOGIN || route == Routes.REGISTER || route == Routes.RECOVER || (route?.startsWith("otp") == true)
        if (app.sesion == null && route != null && !isAuth) {
            nav.navigate(Routes.LOGIN) { popUpTo(0) { inclusive = true } }
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = currentRoute == Routes.HOME || currentRoute == Routes.PRODUCTS,
        drawerContent = {
            ModalDrawerSheet {
                Column(Modifier.fillMaxWidth().background(VerdeOscuro).padding(20.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("ShotCheck", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text(app.sesion?.let { "${it.usuario} · ${it.rol}" } ?: "", color = Color.White, fontSize = 14.sp)
                }
                NavigationDrawerItem(
                    label = { Text("Lista de tomas") },
                    icon = { Icon(Icons.Filled.Checklist, contentDescription = null) },
                    selected = currentRoute == Routes.HOME,
                    onClick = { scope.launch { drawerState.close() }; nav.navigate(Routes.HOME) { popUpTo(Routes.HOME); launchSingleTop = true } },
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                )
                if (app.puedeEditar) {
                    NavigationDrawerItem(
                        label = { Text("Productos y catálogo") },
                        icon = { Icon(Icons.Filled.Inventory2, contentDescription = null) },
                        selected = currentRoute == Routes.PRODUCTS,
                        onClick = { scope.launch { drawerState.close() }; nav.navigate(Routes.PRODUCTS) { popUpTo(Routes.HOME); launchSingleTop = true } },
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
                NavigationDrawerItem(
                    label = { Text("Cerrar sesión", color = TextoSecundario) },
                    icon = { Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null) },
                    selected = false,
                    onClick = { scope.launch { drawerState.close() }; appViewModel.cerrarSesion() },
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                )
            }
        }
    ) {
        NavHost(navController = nav, startDestination = start) {
            composable(Routes.LOGIN) {
                val vm: LoginViewModel = hiltViewModel()
                LoginScreen(
                    viewModel = vm,
                    onOlvideContrasena = { nav.navigate(Routes.RECOVER) },
                    onCrearCuenta = { nav.navigate(Routes.REGISTER) },
                    onLoginExitoso = { nav.navigate(Routes.HOME) { popUpTo(Routes.LOGIN) { inclusive = true } } }
                )
            }

            composable(Routes.REGISTER) {
                val vm: RegisterViewModel = hiltViewModel()
                RegisterScreen(viewModel = vm, onIrLogin = { nav.popBackStack() }, onVerTerminos = { nav.navigate(Routes.TERMS) }, onRegistroExitoso = { email -> nav.navigate(Routes.otp(email)) })
            }

            composable(Routes.OTP, arguments = listOf(navArgument("email") { type = NavType.StringType; defaultValue = "" })) {
                val vm: OtpViewModel = hiltViewModel()
                OtpScreen(viewModel = vm, onVerificado = { nav.navigate(Routes.HOME) { popUpTo(Routes.LOGIN) { inclusive = true } } })
            }

            composable(Routes.TERMS) {
                TermsScreen(onAtras = { nav.popBackStack() })
            }

            composable(Routes.RECOVER) {
                val vm: RecuperarViewModel = hiltViewModel()
                RecuperarScreen(viewModel = vm, onVolverLogin = { nav.popBackStack(Routes.LOGIN, inclusive = false) })
            }

            composable(Routes.HOME) {
                val vm: EventosViewModel = hiltViewModel()
                EventosScreen(
                    viewModel = vm,
                    onMenu = openMenu,
                    onAgregar = { nav.navigate(Routes.eventForm(null)) },
                    onEditar = { nav.navigate(Routes.eventForm(it)) },
                    onIniciarEvento = { nav.navigate(Routes.tomas(it)) },
                    onConteo = { nav.navigate(Routes.equipo(it)) },
                    onUbicacion = { nav.navigate(Routes.logistica(it)) }
                )
            }

            composable(Routes.EVENT_FORM, arguments = listOf(navArgument("eventoId") { type = NavType.LongType; defaultValue = -1L })) {
                val vm: EventoFormViewModel = hiltViewModel()
                EventoFormScreen(vm, onAtras = { nav.popBackStack() })
            }

            composable(Routes.PRODUCTS) {
                val vm: ProductosViewModel = hiltViewModel()
                ProductosScreen(
                    viewModel = vm,
                    onMenu = openMenu,
                    onAgregar = { nav.navigate(Routes.PRODUCT_NEW) },
                    onEditar = { id -> nav.navigate(Routes.productEdit(id)) },
                    onVerImagen = { url, nombre -> nav.navigate(Routes.productImageView(url.orEmpty(), nombre)) },
                    onSinPermiso = { nav.navigate(Routes.HOME) { popUpTo(Routes.HOME) { inclusive = true } } }
                )
            }

            composable(
                Routes.PRODUCT_IMAGE_VIEW,
                arguments = listOf(
                    navArgument("url") { type = NavType.StringType; defaultValue = "" },
                    navArgument("name") { type = NavType.StringType; defaultValue = "" }
                )
            ) { entry ->
                val url = entry.arguments?.getString("url").orEmpty().ifBlank { null }
                val nombre = entry.arguments?.getString("name").orEmpty()
                ProductoItemDetailScreen(nombreInicial = nombre, imageUrl = url, onAtras = { nav.popBackStack() })
            }

            composable(Routes.PRODUCT_NEW) {
                val vm: ProductoFormViewModel = hiltViewModel()
                ProductoFormScreen(vm, onAtras = { nav.popBackStack() })
            }

            composable(
                Routes.PRODUCT_EDIT,
                arguments = listOf(navArgument("productoId") { type = NavType.LongType; defaultValue = -1L })
            ) {
                val vm: ProductoFormViewModel = hiltViewModel()
                ProductoFormScreen(vm, onAtras = { nav.popBackStack() })
            }

            composable(Routes.TOMAS, arguments = listOf(navArgument("eventoId") { type = NavType.LongType })) { entry ->
                val id = entry.arguments?.getLong("eventoId") ?: 0L
                val vm: TomasViewModel = hiltViewModel()
                TomasScreen(vm, onAtras = { nav.popBackStack() }, onIr = { nav.irASeccion(it, id) })
            }

            composable(Routes.EQUIPO, arguments = listOf(navArgument("eventoId") { type = NavType.LongType })) { entry ->
                val id = entry.arguments?.getLong("eventoId") ?: 0L
                val vm: EquipoViewModel = hiltViewModel()
                EquipoScreen(vm, onAtras = { nav.popBackStack() }, onIr = { nav.irASeccion(it, id) })
            }

            composable(Routes.LOGISTICA, arguments = listOf(navArgument("eventoId") { type = NavType.LongType })) { entry ->
                val id = entry.arguments?.getLong("eventoId") ?: 0L
                val vm: LogisticaViewModel = hiltViewModel()
                LogisticaScreen(vm, onAtras = { nav.popBackStack() }, onIr = { nav.irASeccion(it, id) })
            }
        }
    }
}

private fun NavHostController.irASeccion(seccion: SeccionEvento, eventoId: Long) {
    val destino = when (seccion) {
        SeccionEvento.TOMAS -> Routes.tomas(eventoId)
        SeccionEvento.LOGISTICA -> Routes.logistica(eventoId)
        SeccionEvento.EQUIPO -> Routes.equipo(eventoId)
    }
    navigate(destino) { popUpTo(Routes.HOME); launchSingleTop = true }
}


