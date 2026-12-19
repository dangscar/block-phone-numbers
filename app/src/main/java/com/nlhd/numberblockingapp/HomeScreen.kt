package com.nlhd.numberblockingapp

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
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
    isRoleGranted: Boolean,
    selectedPrefixes: Set<String>,
    onToggleBlocking: (Boolean) -> Unit,
    onPrefixToggle: (String) -> Unit,
    onRequestRole: () -> Unit
) {
    val prefixes = listOf("01", "02", "03", "04", "05", "06", "07", "08", "09")

    Scaffold(
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Cấu hình chặn cuộc gọi",
                style = MaterialTheme.typography.headlineSmall
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Hiển thị trạng thái quyền hệ thống
            if (!isRoleGranted) {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "⚠️ Quyền hệ thống chưa được cấp",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Ứng dụng cần được đặt làm Trợ lý chặn cuộc gọi của hệ thống để hoạt động. Vui lòng bấm nút 'Cấp quyền chặn cuộc gọi' bên dưới.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            } else {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "✓ Trợ lý chặn cuộc gọi hệ thống đã kích hoạt",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Switch chặn tất cả số lạ
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Chặn tất cả số lạ",
                    style = MaterialTheme.typography.bodyLarge
                )
                Switch(
                    checked = isBlockingEnabled,
                    onCheckedChange = onToggleBlocking
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Khi bật, mọi số không có trong danh bạ sẽ bị chặn ngầm không làm phiền.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))

            Text(
                text = "Chặn số lạ theo đầu số",
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = "(Chỉ áp dụng khi không bật 'Chặn tất cả số lạ')",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Grid chọn đầu số
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(prefixes) { prefix ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = selectedPrefixes.contains(prefix),
                            onCheckedChange = { onPrefixToggle(prefix) },
                            enabled = !isBlockingEnabled
                        )
                        Text(text = prefix)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onRequestRole,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (!isRoleGranted) "Cấp quyền chặn cuộc gọi" else "Cài đặt quyền hệ thống")
            }
        }
    }
}

