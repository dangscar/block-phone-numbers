package com.nlhd.numberblockingapp

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun HomeScreen(
    isBlockingEnabled: Boolean,
    onToggleBlocking: (Boolean) -> Unit,
    onRequestRole: () -> Unit
) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
    ) { innerPadding ->
        Box(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentAlignment = Alignment.Center
        ) {

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(16.dp)
            ) {

                Text(
                    text = "Chặn cuộc gọi từ số lạ",
                    style = MaterialTheme.typography.headlineSmall
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isBlockingEnabled) "Đang BẬT" else "Đang TẮT",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Switch(
                        checked = isBlockingEnabled,
                        onCheckedChange = onToggleBlocking
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Khi bật, các số không có trong danh bạ sẽ bị từ chối tự động."
                )

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = onRequestRole
                ) {
                    Text("Cài đặt quyền hệ thống")
                }

            }

        }
    }
}
