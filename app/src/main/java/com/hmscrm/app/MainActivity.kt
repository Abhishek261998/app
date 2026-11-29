package com.hmscrm.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.hmscrm.app.ui.screens.*
import com.hmscrm.app.ui.theme.HMSCRMTheme
import com.hmscrm.app.viewmodel.HmsViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val vm: HmsViewModel by viewModels()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            HMSCRMTheme {
                Surface(color = MaterialTheme.colorScheme.background) {
                    HmsApp(vm)
                }
            }
        }
    }
}

data class NavItem(val route: String, val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HmsApp(vm: HmsViewModel) {
    val user by vm.currentUser.collectAsState()
    if (user == null) {
        LoginScreen(onLogin = { u, p, cb -> vm.login(u, p, cb) })
        return
    }

    val nav = rememberNavController()
    val items = listOf(
        NavItem("dashboard", "Dashboard", Icons.Default.Dashboard),
        NavItem("reservations", "Reservations", Icons.Default.Event),
        NavItem("customers", "Customers", Icons.Default.People),
        NavItem("rooms", "Rooms", Icons.Default.Hotel),
        NavItem("billing", "Billing", Icons.Default.ReceiptLong),
        NavItem("restaurant", "Restaurant", Icons.Default.Restaurant),
        NavItem("staff", "Staff", Icons.Default.Badge),
        NavItem("housekeeping", "Housekeeping", Icons.Default.CleaningServices),
        NavItem("marketing", "Marketing", Icons.Default.Campaign),
        NavItem("reports", "Reports", Icons.Default.BarChart),
    )
    val backStack by nav.currentBackStackEntryAsState()
    val current = backStack?.destination?.route ?: "dashboard"
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Spacer(Modifier.height(12.dp))
                Text("HMS CRM Advanced", modifier = Modifier.padding(16.dp), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(user?.fullName ?: "", modifier = Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.primary)
                Text(user?.role ?: "", modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp), style = MaterialTheme.typography.bodySmall)
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                items.forEach { item ->
                    NavigationDrawerItem(
                        label = { Text(item.label) },
                        selected = current == item.route,
                        onClick = {
                            nav.navigate(item.route) { launchSingleTop = true; popUpTo("dashboard") { saveState = true } }
                            scope.launch { drawerState.close() }
                        },
                        icon = { Icon(item.icon, null) },
                        modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                    )
                }
                Spacer(Modifier.weight(1f))
                NavigationDrawerItem(
                    label = { Text("Logout") },
                    selected = false,
                    onClick = { vm.logout() },
                    icon = { Icon(Icons.Default.Logout, null) },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )
                Spacer(Modifier.height(12.dp))
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(items.find { it.route == current }?.label ?: "HMS CRM") },
                    navigationIcon = {
                        IconButton(onClick = { kotlinx.coroutines.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, contentDescription = "Menu")
                        }
                    }
                )
            }
        ) { padding ->
            Box(Modifier.padding(padding)) {
                HmsNavHost(nav, vm)
            }
        }
    }
}

@Composable
fun HmsNavHost(nav: NavHostController, vm: HmsViewModel) {
    NavHost(navController = nav, startDestination = "dashboard") {
        composable("dashboard") { DashboardScreen(vm) }
        composable("reservations") { ReservationsScreen(vm) }
        composable("customers") { CustomersScreen(vm) }
        composable("rooms") { RoomsScreen(vm) }
        composable("billing") { BillingScreen(vm) }
        composable("restaurant") { RestaurantScreen(vm) }
        composable("staff") { StaffScreen(vm) }
        composable("housekeeping") { HousekeepingScreen(vm) }
        composable("marketing") { MarketingScreen(vm) }
        composable("reports") { ReportsScreen(vm) }
    }
}

@Composable
fun LoginScreen(onLogin: (String, String, (Boolean) -> Unit) -> Unit) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Card(Modifier.padding(24.dp).fillMaxWidth(), elevation = CardDefaults.cardElevation(4.dp)) {
            Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("HMS CRM Advanced", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Text("Hotel Management & Customer CRM", style = MaterialTheme.typography.bodyMedium)
                OutlinedTextField(username, { username = it }, label = { Text("Username") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(password, { password = it }, label = { Text("Password") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                if (error.isNotBlank()) Text(error, color = MaterialTheme.colorScheme.error)
                Button(onClick = {
                    onLogin(username, password) { ok -> if (!ok) error = "Invalid username or password" }
                }, modifier = Modifier.fillMaxWidth()) { Text("Login") }
                Text("Demo: admin/admin123 | reception/reception123 | manager/manager123", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
