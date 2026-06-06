package com.nlhd.numberblockingapp

import android.Manifest
import android.app.role.RoleManager
import android.content.Intent
import android.os.Bundle
import android.telecom.TelecomManager
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.nlhd.numberblockingapp.ui.theme.NumberBlockingAppTheme

class MainActivity : ComponentActivity() {

    private val permissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NumberBlockingAppTheme {

                permissionLauncher.launch(
                    arrayOf(
                        Manifest.permission.READ_CONTACTS,
                        Manifest.permission.READ_PHONE_STATE
                    )
                )

                val roleManager = getSystemService(ROLE_SERVICE) as RoleManager
                if (!roleManager.isRoleHeld(RoleManager.ROLE_CALL_SCREENING)) {
                    val intent = roleManager.createRequestRoleIntent(RoleManager.ROLE_CALL_SCREENING)
                    startActivityForResult(intent, 123)
                }

                HomeScreen {
                    try {
                        openCallScreeningSettings()
                    } catch (e: Exception) {
                        Log.e("AAA", e.toString())
                    }
                }
            }
        }
    }

    private fun openCallScreeningSettings() {

        val intent = Intent(
            TelecomManager.ACTION_CHANGE_DEFAULT_DIALER
        ).apply {
            putExtra(
                TelecomManager.EXTRA_CHANGE_DEFAULT_DIALER_PACKAGE_NAME,
                packageName
            )
        }

        if (intent.resolveActivity(packageManager) != null) {
            Log.d("AAA", intent.resolveActivity(packageManager).toString())
            startActivity(intent)
        } else {
            Log.d("AAA", "Không có activity xử lý")
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    NumberBlockingAppTheme {
        Greeting("Android")
    }
}