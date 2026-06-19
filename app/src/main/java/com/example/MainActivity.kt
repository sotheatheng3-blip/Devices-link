package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch
import com.example.ui.DeviceViewModel
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.ScannerScreen
import com.example.ui.screens.ControllerScreen
import com.example.ui.screens.FirmwareScreen
import com.example.ui.theme.*

class MainActivity : ComponentActivity() {
  @OptIn(ExperimentalMaterial3Api::class)
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      MyApplicationTheme {
        val viewModel: DeviceViewModel = viewModel()
        val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
        val scope = rememberCoroutineScope()
        var currentTab by remember { mutableStateOf("dashboard") } // "dashboard", "scanner", "control", "firmware"
        
        ModalNavigationDrawer(
          drawerState = drawerState,
          drawerContent = {
            val savedDevices by viewModel.savedDevices.collectAsState()
            
            ModalDrawerSheet(
                drawerContainerColor = BentoBg,
                modifier = Modifier.width(320.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    Text(
                        text = "Available Devices",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.ExtraBold,
                            color = BentoTextDeep
                        ),
                        modifier = Modifier.padding(bottom = 12.dp, top = 24.dp)
                    )
                    HorizontalDivider(color = BentoBorder)
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    if (savedDevices.isEmpty()) {
                        Text(
                            text = "No devices found.",
                            style = MaterialTheme.typography.bodyMedium.copy(color = BentoTextSecondary)
                        )
                    } else {
                        androidx.compose.foundation.lazy.LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(savedDevices.size) { index ->
                                val device = savedDevices[index]
                                val isConnected = device.status == "Connected"
                                Card(
                                    modifier = Modifier.fillMaxWidth().clickable {
                                        if (isConnected) {
                                            currentTab = "control"
                                            scope.launch { drawerState.close() }
                                        } else {
                                            viewModel.connectToDevice(device)
                                        }
                                    },
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isConnected) BentoPurpleBg else BentoWhiteSurface
                                    ),
                                    border = BorderStroke(1.dp, if (isConnected) BentoPurpleAccent else BentoBorder),
                                    shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (device.type == "Bluetooth") Icons.Default.Bluetooth else Icons.Default.Wifi,
                                            contentDescription = null,
                                            tint = if (isConnected) BentoTextDeep else BentoTextSecondary
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = device.name,
                                                style = MaterialTheme.typography.bodyLarge.copy(
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (isConnected) BentoTextDeep else BentoTextDark
                                                )
                                            )
                                            Text(
                                                text = device.status,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = if (isConnected) BentoTextDeep else BentoTextSecondary
                                                )
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.weight(1f))
                    OutlinedButton(
                        onClick = { 
                            currentTab = "scanner"
                            scope.launch { drawerState.close() }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Search, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Find New Devices")
                    }
                }
            }
          }
        ) {
          Scaffold(
            modifier = Modifier.fillMaxSize(),
            topBar = {
              TopAppBar(
                title = { Text("Device Manager", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)) },
                navigationIcon = {
                  IconButton(onClick = { scope.launch { drawerState.open() } }) {
                    Icon(Icons.Default.Menu, contentDescription = "Open Sidebar")
                  }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                  containerColor = BentoBg,
                  titleContentColor = BentoTextDeep,
                  navigationIconContentColor = BentoTextDark
                )
              )
            },
            bottomBar = {
            NavigationBar(
              containerColor = BentoGreySurface,
              tonalElevation = 8.dp,
              windowInsets = WindowInsets.navigationBars
            ) {
              // Dashboard Tab
              NavigationBarItem(
                selected = currentTab == "dashboard",
                onClick = { currentTab = "dashboard" },
                label = { Text("Hub", fontWeight = FontWeight.SemiBold) },
                icon = { Icon(Icons.Default.DeveloperBoard, contentDescription = "Dashboard") },
                colors = navigationBarColorsStyle()
              )

              // Connect Scanner Tab
              NavigationBarItem(
                selected = currentTab == "scanner",
                onClick = { currentTab = "scanner" },
                label = { Text("Scanner", fontWeight = FontWeight.SemiBold) },
                icon = { Icon(Icons.Default.BluetoothSearching, contentDescription = "Scan") },
                colors = navigationBarColorsStyle()
              )

              // Realtime Control Tab
              NavigationBarItem(
                selected = currentTab == "control",
                onClick = { currentTab = "control" },
                label = { Text("Control", fontWeight = FontWeight.SemiBold) },
                icon = { Icon(Icons.Default.Tune, contentDescription = "Controller") },
                colors = navigationBarColorsStyle()
              )

              // Automated Firmware OTA Tab
              NavigationBarItem(
                selected = currentTab == "firmware",
                onClick = { currentTab = "firmware" },
                label = { Text("Updater", fontWeight = FontWeight.SemiBold) },
                icon = { Icon(Icons.Default.SystemUpdate, contentDescription = "OTA Update") },
                colors = navigationBarColorsStyle()
              )
            }
          },
          contentWindowInsets = WindowInsets.safeDrawing
        ) { innerPadding ->
          Surface(
            modifier = Modifier
              .fillMaxSize()
              .padding(innerPadding)
              .background(BentoBg),
            color = BentoBg
          ) {
            when (currentTab) {
              "dashboard" -> DashboardScreen(
                viewModel = viewModel,
                onNavigateToScan = { currentTab = "scanner" },
                onNavigateToControl = { currentTab = "control" }
              )
              "scanner" -> ScannerScreen(
                viewModel = viewModel
              )
              "control" -> ControllerScreen(
                viewModel = viewModel,
                onNavigateToScan = { currentTab = "scanner" }
              )
              "firmware" -> FirmwareScreen(
                viewModel = viewModel,
                onNavigateToScan = { currentTab = "scanner" }
              )
            }
          }
        }
      }
    }
  }
}
}

@Composable
fun navigationBarColorsStyle() = NavigationBarItemDefaults.colors(
  selectedIconColor = BentoTextDeep,
  selectedTextColor = BentoPurpleAccent,
  indicatorColor = BentoPurpleBg,
  unselectedIconColor = BentoTextSecondary,
  unselectedTextColor = BentoTextSecondary
)

// Legacy Greeting helper for retro-compatibility unit and screenshot testing
@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
  Text(text = "Hello $name!", color = Color.White, modifier = modifier)
}
