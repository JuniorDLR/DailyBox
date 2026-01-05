package com.dailybox.management.presentation.route.screentab.configurationScreen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.dailybox.management.presentation.route.screentab.configurationScreen.viewmodel.ConfigurationViewModel
import com.dailybox.management.presentation.route.shared.ConfirmationDialog
import com.dailybox.management.presentation.route.shared.SharedCardDesign
import com.dailybox.management.presentation.theme.DesignTokens
import com.dailybox.management.presentation.theme.loginButtonBackground
import kotlinx.coroutines.delay

@Composable
fun ConfigurationScreen(
    configurationViewModel: ConfigurationViewModel,
    modifier: Modifier = Modifier,
    designTokens: DesignTokens
) {
    val isLoading by configurationViewModel.isLoading.collectAsState()
    val backupSuccess by configurationViewModel.backupSuccess.collectAsState()
    val backups by configurationViewModel.backups.collectAsState()
    val restoreSuccess by configurationViewModel.restoreSuccess.collectAsState()

    var showRestoreDialogForFile by remember { mutableStateOf<String?>(null) }
    

    LaunchedEffect(restoreSuccess) {
        if (restoreSuccess == true) {
            delay(2000)
            configurationViewModel.restartApp()
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(designTokens.spacing.horizontalSpacing),
            verticalArrangement = Arrangement.spacedBy(designTokens.spacing.verticalCardContentSpacing),
            horizontalAlignment = Alignment.CenterHorizontally,
            contentPadding = PaddingValues(bottom = 100.dp)
        ) {
            item {
                BackupSection(
                    designTokens = designTokens,
                    isLoading = isLoading,
                    backupSuccess = backupSuccess,
                    onBackupClick = { configurationViewModel.backupDatabase() },
                    modifier = Modifier.widthIn(max = 800.dp)
                )
            }

            item {
                RestoreSection(
                    designTokens = designTokens,
                    backups = backups,
                    onRestoreClick = { fileName -> showRestoreDialogForFile = fileName },
                    restoreSuccess = restoreSuccess,
                    modifier = Modifier.widthIn(max = 800.dp)
                )
            }
        }
    }

    if (showRestoreDialogForFile != null) {
        ConfirmationDialog(
            title = "Restaurar Base de Datos",
            text = "¿Estás seguro que deseas restaurar el archivo '$showRestoreDialogForFile'?\n\nADVERTENCIA: Se perderán todos los datos actuales que no hayan sido respaldados.",
            onConfirm = {
                configurationViewModel.restoreBackup(showRestoreDialogForFile!!)
                showRestoreDialogForFile = null
            },
            onDismiss = { showRestoreDialogForFile = null }
        )
    }
}

@Composable
fun BackupSection(
    designTokens: DesignTokens,
    isLoading: Boolean,
    backupSuccess: Boolean?,
    onBackupClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    SharedCardDesign(
        modifier = modifier.fillMaxWidth(),
        designTokens = designTokens
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(designTokens.spacing.cardPadding),
            verticalArrangement = Arrangement.spacedBy(designTokens.spacing.verticalCardContentSpacing)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(designTokens.spacing.horizontalSpacing)
            ) {
                Icon(
                    imageVector = Icons.Default.CloudUpload,
                    contentDescription = null,
                    tint = loginButtonBackground,
                    modifier = Modifier.size(designTokens.components.dashboardIconSize)
                )
                Text(
                    text = "Copia de Seguridad",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            Text(
                text = "Genera un respaldo local de tu base de datos para asegurar tu información. El archivo se guardará en la carpeta de Descargas.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            HorizontalDivider()

            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = loginButtonBackground
                    )
                } else {
                    Button(
                        onClick = onBackupClick,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(designTokens.components.generalRoundedCornerShape),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = loginButtonBackground
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Save,
                            contentDescription = "Backup",
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Crear Respaldo Ahora")
                    }
                }
            }

            AnimatedVisibility(visible = backupSuccess != null) {
                val color = if (backupSuccess == true) loginButtonBackground else MaterialTheme.colorScheme.error
                val icon = if (backupSuccess == true) Icons.Default.CheckCircle else Icons.Default.Error
                val message = if (backupSuccess == true) "Copia de seguridad creada correctamente" else "Error al crear la copia de seguridad"

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(color.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(imageVector = icon, contentDescription = null, tint = color)
                    Text(text = message, color = color, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@Composable
fun RestoreSection(
    designTokens: DesignTokens,
    backups: List<String>,
    onRestoreClick: (String) -> Unit,
    restoreSuccess: Boolean?,
    modifier: Modifier = Modifier
) {
    SharedCardDesign(
        modifier = modifier.fillMaxWidth(),
        designTokens = designTokens
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(designTokens.spacing.cardPadding),
            verticalArrangement = Arrangement.spacedBy(designTokens.spacing.verticalCardContentSpacing)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(designTokens.spacing.horizontalSpacing)
            ) {
                Icon(
                    imageVector = Icons.Default.CloudDownload,
                    contentDescription = null,
                    tint = loginButtonBackground,
                    modifier = Modifier.size(designTokens.components.dashboardIconSize)
                )
                Text(
                    text = "Restaurar Copia",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            Text(
                text = "Selecciona una copia de seguridad para restaurar tus datos. Esta acción sobrescribirá la información actual.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            HorizontalDivider()

            if (backups.isEmpty()) {
                Text(
                    text = "No se encontraron copias de seguridad en Descargas.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 16.dp).align(Alignment.CenterHorizontally)
                )
            } else {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    backups.forEach { fileName ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Description,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = fileName,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = { onRestoreClick(fileName) },
                                shape = RoundedCornerShape(4.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = loginButtonBackground),
                                modifier = Modifier.height(32.dp)
                            ) {
                                Text("Restaurar", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }

            AnimatedVisibility(visible = restoreSuccess != null) {
                val color = if (restoreSuccess == true) loginButtonBackground else MaterialTheme.colorScheme.error
                val icon = if (restoreSuccess == true) Icons.Default.CheckCircle else Icons.Default.Error
                val message = if (restoreSuccess == true) "Restauración completada. Reiniciando aplicación..." else "Error al restaurar la copia de seguridad."

                if (restoreSuccess == true) {
                     // Auto restart effect handled in parent
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(color.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(imageVector = icon, contentDescription = null, tint = color)
                    Text(text = message, color = color, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}
