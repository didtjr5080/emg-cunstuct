package com.example.emgrehabgame

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.emgrehabgame.ui.bluetooth.BluetoothScreen
import com.example.emgrehabgame.ui.feedback.FeedbackScreen
import com.example.emgrehabgame.ui.game.GameScreen
import com.example.emgrehabgame.ui.patient.PatientScreen
import com.example.emgrehabgame.ui.result.ResultScreen
import com.example.emgrehabgame.ui.splash.SplashScreen
//import com.example.emgrehabgame.ui.theme.EMGRehabGameTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    PermissionGate {
                        EmgRehabNavHost()
                    }
                }
            }
        }
    }
}

@Composable
private fun PermissionGate(
    content: @Composable () -> Unit
) {
    val permissionStates = remember {
        mutableStateMapOf<String, Boolean>()
    }

    val permissions = remember {
        buildList {
            add(Manifest.permission.CAMERA)
            add(Manifest.permission.RECORD_AUDIO)

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                add(Manifest.permission.BLUETOOTH_CONNECT)
                add(Manifest.permission.BLUETOOTH_SCAN)
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                add(Manifest.permission.POST_NOTIFICATIONS)
            }
        }.toTypedArray()
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        result.forEach { entry ->
            permissionStates[entry.key] = entry.value
        }
    }

    LaunchedEffect(Unit) {
        permissionLauncher.launch(permissions)
    }

    val allRequiredGranted = permissions
        .filterNot { permission ->
            permission == Manifest.permission.POST_NOTIFICATIONS
        }
        .all { permission ->
            permissionStates[permission] == true
        }

    if (allRequiredGranted) {
        content()
    } else {
        PermissionRequestScreen(
            onRequestPermission = {
                permissionLauncher.launch(permissions)
            }
        )
    }
}

@Composable
private fun PermissionRequestScreen(
    onRequestPermission: () -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Button(
            onClick = onRequestPermission
        ) {
            Text("카메라 / 마이크 / 블루투스 권한 허용")
        }
    }
}

@Composable
private fun EmgRehabNavHost() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "splash"
    ) {
        composable("splash") {
            SplashScreen(
                onDone = {
                    navController.navigate("patients") {
                        popUpTo("splash") {
                            inclusive = true
                        }
                    }
                }
            )
        }

        composable("patients") {
            PatientScreen(
                onPatientSelected = { patientId ->
                    // Bluetooth 하드웨어 미완성 상태이므로 임시로 Bluetooth 화면 우회
                    navController.navigate("game/$patientId")
                }
            )
        }

        composable(
            route = "bluetooth/{patientId}",
            arguments = listOf(
                navArgument("patientId") {
                    type = NavType.StringType
                }
            )
        ) { backStackEntry ->
            val patientId = backStackEntry.arguments?.getString("patientId").orEmpty()

            BluetoothScreen(
                patientId = patientId,
                onStartGame = {
                    navController.navigate("game/$patientId")
                }
            )
        }

        composable(
            route = "game/{patientId}",
            arguments = listOf(
                navArgument("patientId") {
                    type = NavType.StringType
                }
            )
        ) { backStackEntry ->
            val patientId = backStackEntry.arguments?.getString("patientId").orEmpty()

            GameScreen(
                patientId = patientId,
                onFinish = { recordId, score, hit, miss, avgEmg, maxEmg, durationSec ->
                    navController.navigate(
                        "result/$recordId" +
                                "?score=$score" +
                                "&hit=$hit" +
                                "&miss=$miss" +
                                "&avgEmg=$avgEmg" +
                                "&maxEmg=$maxEmg" +
                                "&durationSec=$durationSec"
                    ) {
                        popUpTo("patients") {
                            inclusive = false
                        }
                    }
                }
            )
        }

        composable(
            route = "result/{recordId}?score={score}&hit={hit}&miss={miss}&avgEmg={avgEmg}&maxEmg={maxEmg}&durationSec={durationSec}",
            arguments = listOf(
                navArgument("recordId") {
                    type = NavType.StringType
                },
                navArgument("score") {
                    type = NavType.IntType
                    defaultValue = 0
                },
                navArgument("hit") {
                    type = NavType.IntType
                    defaultValue = 0
                },
                navArgument("miss") {
                    type = NavType.IntType
                    defaultValue = 0
                },
                navArgument("avgEmg") {
                    type = NavType.IntType
                    defaultValue = 0
                },
                navArgument("maxEmg") {
                    type = NavType.IntType
                    defaultValue = 0
                },
                navArgument("durationSec") {
                    type = NavType.IntType
                    defaultValue = 30
                }
            )
        ) { backStackEntry ->
            val recordId = backStackEntry.arguments?.getString("recordId").orEmpty()
            val score = backStackEntry.arguments?.getInt("score") ?: 0
            val hit = backStackEntry.arguments?.getInt("hit") ?: 0
            val miss = backStackEntry.arguments?.getInt("miss") ?: 0
            val avgEmg = backStackEntry.arguments?.getInt("avgEmg") ?: 0
            val maxEmg = backStackEntry.arguments?.getInt("maxEmg") ?: 0
            val durationSec = backStackEntry.arguments?.getInt("durationSec") ?: 30

            ResultScreen(
                recordId = recordId,
                score = score,
                hit = hit,
                miss = miss,
                avgEmg = avgEmg,
                maxEmg = maxEmg,
                durationSec = durationSec,
                onFeedback = {
                    navController.navigate("feedback/$recordId")
                },
                onBackToPatients = {
                    navController.navigate("patients") {
                        popUpTo("patients") {
                            inclusive = true
                        }
                    }
                }
            )
        }

        composable(
            route = "feedback/{recordId}",
            arguments = listOf(
                navArgument("recordId") {
                    type = NavType.StringType
                }
            )
        ) { backStackEntry ->
            val recordId = backStackEntry.arguments?.getString("recordId").orEmpty()

            FeedbackScreen(
                recordId = recordId
            )
        }
    }
}