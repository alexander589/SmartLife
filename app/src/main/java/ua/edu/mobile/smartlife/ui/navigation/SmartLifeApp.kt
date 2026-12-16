
package ua.edu.mobile.smartlife.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import ua.edu.mobile.smartlife.data.local.RecordEntity
import ua.edu.mobile.smartlife.data.export.CsvExporter
import ua.edu.mobile.smartlife.ui.components.AddRecordDialog
import ua.edu.mobile.smartlife.ui.auth.LoginScreen
import ua.edu.mobile.smartlife.ui.auth.RegisterScreen
import ua.edu.mobile.smartlife.ui.home.HomeScreen
import ua.edu.mobile.smartlife.ui.home.WeatherViewModel
import ua.edu.mobile.smartlife.ui.profile.ProfileScreen
import ua.edu.mobile.smartlife.ui.records.RecordDetailsScreen
import ua.edu.mobile.smartlife.ui.records.RecordsScreen
import ua.edu.mobile.smartlife.ui.statistics.StatisticsScreen
import ua.edu.mobile.smartlife.ui.viewmodel.RecordsViewModel

private object Routes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val HOME = "home"
    const val RECORDS = "records"
    const val STATISTICS = "statistics"
    const val PROFILE = "profile"
    const val DETAILS = "details/{recordId}"

    fun details(id: Int) = "details/$id"
}

@Composable
fun SmartLifeApp(viewModel: RecordsViewModel, weatherViewModel: WeatherViewModel) {

    val navController = rememberNavController()

    // Повний список записів.
    val allRecords by viewModel.allRecords.collectAsStateWithLifecycle()

    // Список з фільтром для журналу.
    val records by viewModel.records.collectAsStateWithLifecycle()

    val selectedType by viewModel.currentFilter.collectAsStateWithLifecycle()
    val searchQuery by viewModel.currentSearch.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var dialogRecord by remember {
        mutableStateOf<RecordEntity?>(null)
    }

    var showAddDialog by remember {
        mutableStateOf(false)
    }

    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route

    val showBottomBar = currentRoute in setOf(
        Routes.HOME,
        Routes.RECORDS,
        Routes.STATISTICS,
        Routes.PROFILE
    )

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {

                    val items = listOf(
                        Triple(Routes.HOME, "Головна", Icons.Default.Home),
                        Triple(Routes.RECORDS, "Журнал", Icons.Default.List),
                        Triple(Routes.STATISTICS, "Статистика", Icons.Default.BarChart),
                        Triple(Routes.PROFILE, "Профіль", Icons.Default.Person)
                    )

                    items.forEach { (route, label, icon) ->

                        NavigationBarItem(
                            selected = currentRoute == route,
                            onClick = {
                                navController.navigate(route) {
                                    popUpTo(Routes.HOME) {
                                        saveState = true
                                    }

                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(
                                    icon,
                                    contentDescription = label
                                )
                            },
                            label = {
                                Text(label)
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->

        NavHost(
            navController = navController,
            startDestination = Routes.LOGIN,
            modifier = Modifier.padding(innerPadding)
        ) {

            composable(Routes.LOGIN) {
                LoginScreen(
                    onLogin = {
                        navController.navigate(Routes.HOME) {
                            popUpTo(Routes.LOGIN) {
                                inclusive = true
                            }
                        }
                    },
                    onRegister = {
                        navController.navigate(Routes.REGISTER)
                    }
                )
            }

            composable(Routes.REGISTER) {
                RegisterScreen(
                    onBack = {
                        navController.popBackStack()
                    },
                    onRegistered = {
                        navController.navigate(Routes.HOME) {
                            popUpTo(Routes.LOGIN) {
                                inclusive = true
                            }
                        }
                    }
                )
            }

            // Головний екран отримує всі записи.
            composable(Routes.HOME) {
                HomeScreen(
                    records = allRecords,
                    onRecordClick = {
                        navController.navigate(Routes.details(it))
                    },
                    onAddRecord = {
                        dialogRecord = null
                        showAddDialog = true
                    },
                    onAddWaterGlass = {
                        viewModel.addRecord(
                            RecordEntity(type = "Вода", title = "0.25", description = "Склянка води", date = System.currentTimeMillis())
                        )
                    },
                    onOpenRecords = {
                        navController.navigate(Routes.RECORDS)
                    },
                    weatherViewModel = weatherViewModel
                )
            }

            // Журнал отримує відфільтрований список.
            composable(Routes.RECORDS) {
                RecordsScreen(
                    records = records,
                    selectedType = selectedType,
                    searchQuery = searchQuery,
                    onSearchChange = viewModel::searchRecords,
                    onExportCsv = { CsvExporter.share(context, allRecords) },
                    onFilterChange = viewModel::filterByType,
                    onAddRecord = {
                        dialogRecord = null
                        showAddDialog = true
                    },
                    onEditRecord = {
                        dialogRecord = it
                        showAddDialog = true
                    },
                    onRecordClick = {
                        navController.navigate(Routes.details(it))
                    },
                    onDeleteRecord = viewModel::deleteRecord,
                    onUndoDelete = viewModel::undoDelete
                )
            }

            // Статистика завжди отримує всі записи.
            composable(Routes.STATISTICS) {
                StatisticsScreen(
                    records = allRecords
                )
            }

            // Профіль також отримує повний список.
            composable(Routes.PROFILE) {
                ProfileScreen(allRecords) {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.HOME) {
                            inclusive = true
                        }

                        launchSingleTop = true
                    }
                }
            }

            // Деталі шукаються у повному списку.
            composable(
                route = Routes.DETAILS,
                arguments = listOf(
                    navArgument("recordId") {
                        type = NavType.IntType
                    }
                )
            ) { entry ->

                val id = entry.arguments?.getInt("recordId")

                val record = allRecords.firstOrNull {
                    it.id == id
                }

                if (record != null) {
                    RecordDetailsScreen(
                        record = record,
                        records = allRecords,
                        onBack = {
                            navController.popBackStack()
                        }
                    )
                } else {
                    Text("Запис не знайдено")
                }
            }
        }
    }

    if (showAddDialog) {
        AddRecordDialog(
            record = dialogRecord,
            onDismiss = {
                showAddDialog = false
                dialogRecord = null
            },
            onSave = { entity ->

                if (dialogRecord == null) {
                    viewModel.addRecord(entity)
                } else {
                    viewModel.updateRecord(entity)
                }

                showAddDialog = false
                dialogRecord = null
            }
        )
    }
}
