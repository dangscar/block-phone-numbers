package com.nlhd.numberblockingapp

import android.Manifest
import android.app.role.RoleManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.telecom.TelecomManager
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.nlhd.numberblockingapp.ui.theme.NumberBlockingAppTheme

class MainActivity : ComponentActivity() {

    private val permissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { permissions ->
            val granted = permissions.entries.all { it.value }
            if (granted) {
                Log.d("AAA", "Permissions granted")
            } else {
                Log.d("AAA", "Permissions denied")
            }
        }

    private val roleRequestLauncher =
        registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->
            if (result.resultCode == RESULT_OK) {
                Log.d("AAA", "Role granted")
            } else {
                Log.d("AAA", "Role denied")
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Xin quyền khi vừa mở app
        permissionLauncher.launch(
            arrayOf(
                Manifest.permission.READ_CONTACTS,
                Manifest.permission.READ_PHONE_STATE
            )
        )

        val prefs = getSharedPreferences("app_prefs", Context.MODE_PRIVATE)

        setContent {
            NumberBlockingAppTheme {
                var isBlockingEnabled by remember {
                    mutableStateOf(prefs.getBoolean("blocking_enabled", false))
                }

                HomeScreen(
                    isBlockingEnabled = isBlockingEnabled,
                    onToggleBlocking = { newValue ->
                        isBlockingEnabled = newValue
                        prefs.edit().putBoolean("blocking_enabled", newValue).apply()
                        Log.d("AAA", "Blocking status: $newValue")
                    },
                    onRequestRole = {
                        requestCallScreeningRole()
                    }
                )
            }
        }
    }

    private fun requestCallScreeningRole() {
        val roleManager = getSystemService(ROLE_SERVICE) as RoleManager
        if (!roleManager.isRoleHeld(RoleManager.ROLE_CALL_SCREENING)) {
            val intent = roleManager.createRequestRoleIntent(RoleManager.ROLE_CALL_SCREENING)
            roleRequestLauncher.launch(intent)
        } else {
            Log.d("AAA", "Role already held")
            // Nếu đã có role rồi thì có thể mở cài đặt spam nếu cần
            openCallScreeningSettings()
        }
    }

    private fun openCallScreeningSettings() {
        try {
            val intent = Intent(TelecomManager.ACTION_CHANGE_DEFAULT_DIALER).apply {
                putExtra(TelecomManager.EXTRA_CHANGE_DEFAULT_DIALER_PACKAGE_NAME, packageName)
            }
            if (intent.resolveActivity(packageManager) != null) {
                startActivity(intent)
            }
        } catch (e: Exception) {
            Log.e("AAA", "Error opening settings: ${e.message}")
        }
    }
}
