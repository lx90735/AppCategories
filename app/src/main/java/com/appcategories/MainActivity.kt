package com.appcategories

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.appcategories.ui.MainViewModel
import com.appcategories.ui.screens.ConfirmScreen
import com.appcategories.ui.screens.GuideScreen
import com.appcategories.ui.screens.HomeScreen
import com.appcategories.ui.screens.SettingsScreen
import com.appcategories.ui.theme.AppCategoriesTheme

class MainActivity : ComponentActivity() {

    private val vm: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AppCategoriesTheme {
                AppRoot(vm = vm)
            }
        }
    }
}

private enum class Route { HOME, CONFIRM, GUIDE, SETTINGS }

@Composable
private fun AppRoot(vm: MainViewModel) {
    var route by rememberSaveable { mutableStateOf(Route.HOME) }
    val state by vm.home.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.snackbar) {
        val msg = state.snackbar
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            vm.clearSnackbar()
        }
    }

    BackHandler(enabled = route != Route.HOME) { route = Route.HOME }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            when (route) {
                Route.HOME -> HomeScreen(
                    vm = vm,
                    onOpenConfirm = {
                        vm.openConfirm()
                        route = Route.CONFIRM
                    },
                    onOpenGuide = { route = Route.GUIDE },
                    onOpenSettings = { route = Route.SETTINGS },
                )
                Route.CONFIRM -> ConfirmScreen(vm = vm, onBack = { route = Route.HOME })
                Route.GUIDE -> GuideScreen(vm = vm, onBack = { route = Route.HOME })
                Route.SETTINGS -> SettingsScreen(
                    vm = vm,
                    onBack = { route = Route.HOME },
                    onOpenGuide = { route = Route.GUIDE },
                )
            }
        }
    }
}
