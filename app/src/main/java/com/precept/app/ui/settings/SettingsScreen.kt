package com.precept.app.ui.settings

import android.app.Activity
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SettingsBrightness
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.precept.app.MainActivity

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel = hiltViewModel(),
    onExportData: (String) -> Unit,
    onImportData: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    var passwordVisible by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val activity = context as? Activity

    LaunchedEffect(uiState.message) {
        uiState.message?.let { snackbarHostState.showSnackbar(it); viewModel.dismissMessage() }
    }

    Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(text = "设置", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(24.dp))            // 主题
            SettingsSection(title = "主题") {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    ThemeButton(icon = Icons.Default.LightMode, label = "浅色", isSelected = uiState.themeMode == "LIGHT", onClick = { viewModel.setThemeMode("LIGHT") }, modifier = Modifier.weight(1f))
                    ThemeButton(icon = Icons.Default.DarkMode, label = "深色", isSelected = uiState.themeMode == "DARK", onClick = { viewModel.setThemeMode("DARK") }, modifier = Modifier.weight(1f))
                    ThemeButton(icon = Icons.Default.SettingsBrightness, label = "系统", isSelected = uiState.themeMode == "SYSTEM", onClick = { viewModel.setThemeMode("SYSTEM") }, modifier = Modifier.weight(1f))
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .combinedClickable(
                            onClick = {},
                            onLongClick = {
                                (activity as? MainActivity)?.restartApp()
                            }
                        )
                        .padding(top = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        Icons.Default.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(12.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "切换后需长按本行重启",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                    )
                }
            }

            // 图标风格
            SettingsSection(title = "图标风格") {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    IconStyleButton(label = "圆环", isSelected = uiState.iconStyle == "A", onClick = {
                        viewModel.setIconStyle("A")
                        viewModel.applyIconStyle(context, "A")
                    }, modifier = Modifier.weight(1f))
                    IconStyleButton(label = "叶片", isSelected = uiState.iconStyle == "B", onClick = {
                        viewModel.setIconStyle("B")
                        viewModel.applyIconStyle(context, "B")
                    }, modifier = Modifier.weight(1f))
                    IconStyleButton(label = "禅圆", isSelected = uiState.iconStyle == "C", onClick = {
                        viewModel.setIconStyle("C")
                        viewModel.applyIconStyle(context, "C")
                    }, modifier = Modifier.weight(1f))
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .combinedClickable(
                            onClick = {},
                            onLongClick = {
                                (activity as? MainActivity)?.restartApp()
                            }
                        )
                        .padding(top = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        Icons.Default.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(12.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "切换后需长按本行重启",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                    )
                }
            }

            // 数据管理
            SettingsSection(title = "数据管理") {
                SettingsItem(icon = Icons.Default.Refresh, title = "自动补签", subtitle = "自动补齐近期缺失的成功记录", onClick = { viewModel.autoBackfill() })
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))
                SettingsItem(icon = Icons.Default.Visibility, title = "导出数据", subtitle = "保存为 JSON 文件", onClick = { viewModel.exportData { json -> onExportData(json) } })
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))
                SettingsItem(icon = Icons.Default.VisibilityOff, title = "导入数据", subtitle = "从 JSON 文件恢复", onClick = { onImportData() })
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))
                SettingsItem(icon = Icons.Default.Delete, title = "清空所有数据", subtitle = "此操作不可恢复", onClick = { viewModel.showClearDialog() }, titleColor = MaterialTheme.colorScheme.error)
            }            // WebDAV 云备份
            SettingsSection(title = "WebDAV 云备份") {
                OutlinedTextField(
                    value = uiState.webdavUrl,
                    onValueChange = { viewModel.updateWebdavUrl(it) },
                    label = { Text("服务器地址") },
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium
                )
                OutlinedTextField(
                    value = uiState.webdavUsername,
                    onValueChange = { viewModel.updateWebdavUsername(it) },
                    label = { Text("用户名") },
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium
                )
                OutlinedTextField(
                    value = uiState.webdavPassword,
                    onValueChange = { viewModel.updateWebdavPassword(it) },
                    label = { Text("密码") },
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(
                                if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                contentDescription = "切换密码可见性"
                            )
                        }
                    }
                )
                Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp)) {
                    OutlinedButton(
                        onClick = { viewModel.saveWebdavConfig() },
                        modifier = Modifier.weight(1f)
                    ) { Text("保存配置") }
                    Spacer(modifier = Modifier.width(8.dp))
                    OutlinedButton(
                        onClick = { viewModel.testWebdavConnection() },
                        enabled = !uiState.webdavTesting,
                        modifier = Modifier.weight(1f)
                    ) {
                        if (uiState.webdavTesting) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                        } else {
                            Text("测试连接")
                        }
                    }
                }
                Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp)) {
                    OutlinedButton(
                        onClick = { viewModel.webdavBackup() },
                        enabled = !uiState.webdavBacking,
                        modifier = Modifier.weight(1f)
                    ) {
                        if (uiState.webdavBacking) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                        } else {
                            Text("备份到 WebDAV")
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    OutlinedButton(
                        onClick = { viewModel.webdavRestore() },
                        enabled = !uiState.webdavRestoring,
                        modifier = Modifier.weight(1f)
                    ) {
                        if (uiState.webdavRestoring) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                        } else {
                            Text("从 WebDAV 恢复")
                        }
                    }
                }
                uiState.webdavTestResult?.let { result ->
                    Text(
                        text = result,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                    )
                }
            }

            // 隐私安全
            SettingsSection(title = "隐私安全") {
                SettingsItem(
                    icon = Icons.Default.Lock,
                    title = "隐私安全锁",
                    subtitle = if (uiState.privacyLockEnabled) "已开启" else "未开启",
                    onClick = { viewModel.setPrivacyLockEnabled(!uiState.privacyLockEnabled) },
                    trailing = {
                        Switch(
                            checked = uiState.privacyLockEnabled,
                            onCheckedChange = { viewModel.setPrivacyLockEnabled(it) },
                            colors = SwitchDefaults.colors(checkedTrackColor = MaterialTheme.colorScheme.primary)
                        )
                    }
                )
            }

            // 关于
            SettingsSection(title = "关于") {
                SettingsItem(icon = Icons.Default.Info, title = "版本", subtitle = "戒律 (Precept) v1.0", onClick = {})
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))
                SettingsItem(icon = Icons.Default.Info, title = "协议与政策", subtitle = "隐私政策和使用条款", onClick = { viewModel.showPrivacyPolicy() })
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))
                SettingsItem(icon = Icons.Default.Person, title = "关于作者", subtitle = "github.com/Zatops/Precept", onClick = { viewModel.showAboutAuthor() })
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))
                Text(
                    text = "戒律 — 本地优先的自律记录工具",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    // 清空数据确认
    ClearDataDialog(
        show = uiState.showClearDialog,
        onConfirm = { viewModel.clearAllData() },
        onDismiss = { viewModel.hideClearDialog() }
    )

    // 隐私政策
    PrivacyPolicyDialog(
        show = uiState.showPrivacyPolicy,
        onDismiss = { viewModel.hidePrivacyPolicy() }
    )

    // 关于作者
    AboutAuthorDialog(
        show = uiState.showAboutAuthor,
        onDismiss = { viewModel.hideAboutAuthor() },
        context = context
    )
}@Composable
fun SettingsSection(title: String, content: @Composable () -> Unit) {
    Column(modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            shape = MaterialTheme.shapes.medium
        ) {
            content()
        }
    }
}

@Composable
fun ThemeButton(
    icon: ImageVector,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val borderColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
    val bgColor = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.1f) else MaterialTheme.colorScheme.surface

    Column(
        modifier = modifier
            .clip(MaterialTheme.shapes.medium)
            .border(1.dp, borderColor, MaterialTheme.shapes.medium)
            .background(bgColor)
            .clickable { onClick() }
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, contentDescription = label, tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun IconStyleButton(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val borderColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
    val bgColor = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.1f) else MaterialTheme.colorScheme.surface

    Column(
        modifier = modifier
            .clip(MaterialTheme.shapes.medium)
            .border(1.dp, borderColor, MaterialTheme.shapes.medium)
            .background(bgColor)
            .clickable { onClick() }
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        val iconText = when (label) {
            "圆环" -> "◯"
            "叶片" -> "🍃"
            else -> "◎"
        }
        Text(text = iconText, fontSize = 20.sp)
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun SettingsItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    titleColor: Color = Color.Unspecified,
    trailing: @Composable (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.bodyMedium, color = if (titleColor != Color.Unspecified) titleColor else MaterialTheme.colorScheme.onSurface)
            Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        trailing?.invoke()
    }
}@Composable
fun ClearDataDialog(
    show: Boolean,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    if (show) {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text("清空所有数据") },
            text = { Text("确定要清空所有数据吗？此操作不可恢复。") },
            confirmButton = {
                TextButton(onClick = onConfirm) {
                    Text("确定", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = { TextButton(onClick = onDismiss) { Text("取消") } }
        )
    }
}

@Composable
fun PrivacyPolicyDialog(
    show: Boolean,
    onDismiss: () -> Unit
) {
    if (show) {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text("协议与政策", fontWeight = FontWeight.SemiBold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("隐私政策", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Medium)
                    Text("戒律（Precept）是一款完全本地化的自律记录应用。所有数据仅存储在您的设备上，本应用不会收集、传输或共享任何个人数据。", style = MaterialTheme.typography.bodySmall, lineHeight = 20.sp)
                    Text("本应用不具备联网收集数据的能力，所有网络功能仅用于您主动配置的 WebDAV 备份服务。", style = MaterialTheme.typography.bodySmall, lineHeight = 20.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("数据安全", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Medium)
                    Text("本应用完全本地化运行，不具备联网收集数据的能力。您使用本应用产生的所有数据均存储在您自己的设备上，开发者无法访问任何用户数据。", style = MaterialTheme.typography.bodySmall, lineHeight = 20.sp)
                }
            },
            confirmButton = { TextButton(onClick = onDismiss) { Text("知道了") } }
        )
    }
}

@Composable
fun AboutAuthorDialog(
    show: Boolean,
    onDismiss: () -> Unit,
    context: android.content.Context
) {
    if (show) {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text("关于作者", fontWeight = FontWeight.SemiBold) },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Zatops", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/Zatops/Precept"))
                                context.startActivity(intent)
                            },
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                        ),
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "GitHub",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "github.com/Zatops/Precept",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = onDismiss) { Text("关闭") } }
        )
    }
}