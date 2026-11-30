package com.aethernet.aethercontrol.ui.navigation

// =============================================================================
// NavGraph.kt — Navegación Compose | 6º Semestre UTP | MOV-01 5.3, MOV-04 Plan B
// Analogía React: como `App.jsx` con `BrowserRouter` + `Routes` — aquí NavHost +
// composable(Dest.X.route) en Navigation Compose.
// Rutas: Dashboard (start), Pin, Joystick, Bluetooth, + Historial y Ajustes
// (mockups Stitch de la iteración de pestañas — bottom nav de 5 ya navegable).
// Pattern: sealed class Dest (type-safe routes).
// =============================================================================

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.aethernet.aethercontrol.ui.screens.BluetoothScreen
import com.aethernet.aethercontrol.ui.screens.DashboardScreen
import com.aethernet.aethercontrol.ui.screens.HistoryScreen
import com.aethernet.aethercontrol.ui.screens.JoystickScreen
import com.aethernet.aethercontrol.ui.screens.PinScreen
import com.aethernet.aethercontrol.ui.screens.SettingsScreen
import com.aethernet.aethercontrol.ui.viewmodel.BluetoothViewModel
import com.aethernet.aethercontrol.ui.viewmodel.DashboardViewModel
import com.aethernet.aethercontrol.ui.viewmodel.HistoryViewModel
import com.aethernet.aethercontrol.ui.viewmodel.JoystickViewModel
import com.aethernet.aethercontrol.ui.viewmodel.PinViewModel

/**
 * NavGraph — rutas y host de navegación. Start en Dashboard.
 */
sealed class Dest(val route: String) {
    object Dashboard : Dest("dashboard")
    object Pin : Dest("pin")
    object Joystick : Dest("joystick")
    object Bluetooth : Dest("bluetooth")
    object Historial : Dest("historial") // mockup "Historial / Gráficas"
    object Ajustes : Dest("ajustes") // mockup "Ajustes"
}

@Composable
fun NavGraph(
    viewModel: DashboardViewModel,
    pinViewModel: PinViewModel,
    joystickViewModel: JoystickViewModel,
    bluetoothViewModel: BluetoothViewModel,
    historyViewModel: HistoryViewModel, // mockup Historial — telemetría sensor real
    navController: NavHostController = rememberNavController()
) {
    val nav: (Dest) -> Unit = { dest -> navController.navigate(dest.route) } // helper — como `navigate(path)` en React Router

    NavHost(
        navController = navController,
        startDestination = Dest.Dashboard.route
    ) {
        composable(Dest.Dashboard.route) {
            DashboardScreen(
                vm = viewModel,
                onOpenPin = { nav(Dest.Pin) },
                onOpenJoystick = { nav(Dest.Joystick) },
                onOpenBluetooth = { nav(Dest.Bluetooth) },
                onOpenHistorial = { nav(Dest.Historial) },
                onOpenAjustes = { nav(Dest.Ajustes) }
            )
        }
        composable(Dest.Pin.route) {
            PinScreen(
                vm = pinViewModel,
                onBack = { navController.popBackStack() },
                onOpenRover = { nav(Dest.Joystick) },
                onOpenHistorial = { nav(Dest.Historial) },
                onOpenAjustes = { nav(Dest.Ajustes) }
            )
        }
        composable(Dest.Joystick.route) {
            JoystickScreen(
                vm = joystickViewModel,
                onBack = { navController.popBackStack() },
                onOpenPin = { nav(Dest.Pin) },
                onOpenHistorial = { nav(Dest.Historial) },
                onOpenAjustes = { nav(Dest.Ajustes) }
            )
        }
        composable(Dest.Bluetooth.route) {
            BluetoothScreen(vm = bluetoothViewModel, onBack = { navController.popBackStack() })
        }
        composable(Dest.Historial.route) {
            HistoryScreen(
                vm = historyViewModel,
                onBack = { navController.popBackStack() },
                onOpenAjustes = { nav(Dest.Ajustes) }
            )
        }
        composable(Dest.Ajustes.route) {
            SettingsScreen(
                onBack = { navController.popBackStack() },
                onOpenBluetooth = { nav(Dest.Bluetooth) }
            )
        }
    }
}
