package com.nlhd.numberblockingapp

import android.Manifest
import android.app.role.RoleManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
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

    private val isRoleGrantedState = mutableStateOf(false)

    private val permissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { permissions ->
            val granted = permissions.entries.all { it.value }
            if (granted) {
                Log.d("MainActivity", "Permissions granted")
            } else {
                Log.d("MainActivity", "Permissions denied")
            }
        }

    private val roleRequestLauncher =
        registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { _ ->
            updateRoleState()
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

        updateRoleState()

        val prefs = getSharedPreferences("app_prefs", Context.MODE_PRIVATE)

        setContent {
            NumberBlockingAppTheme {
                var isBlockingEnabled by remember {
                    mutableStateOf(prefs.getBoolean("blocking_enabled", false))
                }
                var selectedPrefixes by remember {
                    mutableStateOf(prefs.getStringSet("blocked_prefixes", emptySet()) ?: emptySet())
                }

                HomeScreen(
                    isBlockingEnabled = isBlockingEnabled,
                    isRoleGranted = isRoleGrantedState.value,
                    selectedPrefixes = selectedPrefixes,
                    onToggleBlocking = { newValue ->
                        isBlockingEnabled = newValue
                        prefs.edit().putBoolean("blocking_enabled", newValue).commit()
                        if (newValue && !isRoleGrantedState.value) {
                            requestCallScreeningRole()
                        }
                    },
                    onPrefixToggle = { prefix ->
                        val newSet = if (selectedPrefixes.contains(prefix)) {
                            selectedPrefixes - prefix
                        } else {
                            selectedPrefixes + prefix
                        }
                        selectedPrefixes = newSet
                        prefs.edit().putStringSet("blocked_prefixes", newSet).commit()
                    },
                    onRequestRole = {
                        requestCallScreeningRole()
                    }
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        updateRoleState()
    }

    private fun checkRoleGranted(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val roleManager = getSystemService(Context.ROLE_SERVICE) as? RoleManager
            roleManager?.isRoleHeld(RoleManager.ROLE_CALL_SCREENING) == true
        } else {
            true
        }
    }

    private fun updateRoleState() {
        isRoleGrantedState.value = checkRoleGranted()
    }

    private fun requestCallScreeningRole() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val roleManager = getSystemService(Context.ROLE_SERVICE) as? RoleManager
            if (roleManager != null) {
                if (!roleManager.isRoleHeld(RoleManager.ROLE_CALL_SCREENING)) {
                    val intent = roleManager.createRequestRoleIntent(RoleManager.ROLE_CALL_SCREENING)
                    roleRequestLauncher.launch(intent)
                } else {
                    Log.d("MainActivity", "ROLE_CALL_SCREENING is already held")
                    updateRoleState()
                }
            }
        } else {
            try {
                val intent = Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS)
                startActivity(intent)
            } catch (e: Exception) {
                Log.e("MainActivity", "Error opening settings", e)
            }
        }
    }
}

