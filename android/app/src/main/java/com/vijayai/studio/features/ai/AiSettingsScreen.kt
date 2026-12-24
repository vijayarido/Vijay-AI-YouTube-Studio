package com.vijayai.studio.features.ai

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.vijayai.studio.R
import com.vijayai.studio.core.ai.ConnectionTest
import com.vijayai.studio.core.ai.ProviderCatalog
import com.vijayai.studio.core.designsystem.Bg
import com.vijayai.studio.core.designsystem.ErrorRed
import com.vijayai.studio.core.designsystem.Gold
import com.vijayai.studio.core.designsystem.GoldContainer
import com.vijayai.studio.core.designsystem.SuccessGreen
import com.vijayai.studio.core.designsystem.SurfaceDark
import com.vijayai.studio.core.designsystem.TextMuted
import com.vijayai.studio.core.designsystem.TextPrimary

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AiSettingsScreen(
    onBack: () -> Unit,
    onContinue: () -> Unit
) {
    val viewModel: AiSettingsViewModel = viewModel()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    val message = state.message
    LaunchedEffect(message) {
        val text = when (message) {
            is UiMessage.Error -> context.getString(message.resId)
            is UiMessage.Info -> context.getString(message.resId)
            is UiMessage.RawError -> message.text
            null -> null
        }
        if (text != null) {
            snackbarHostState.showSnackbar(text)
            viewModel.consumeMessage()
        }
    }

    Scaffold(
        containerColor = Bg,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.ai_title),
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Bg,
                    titleContentColor = Gold,
                    navigationIconContentColor = Gold
                )
            )
        }
    ) { padding ->
        val preset = ProviderCatalog.presetFor(state.provider)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Bg)
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = GoldContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = stringResource(R.string.ai_phase_note),
                    color = Gold,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(14.dp)
                )
            }

            Spacer(Modifier.height(12.dp))
            Text(
                text = stringResource(R.string.ai_intro),
                color = TextMuted,
                fontSize = 13.sp,
                lineHeight = 18.sp
            )

            Spacer(Modifier.height(20.dp))
            Text(
                text = stringResource(R.string.provider_label),
                color = Gold,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(8.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ProviderCatalog.presets.forEach { item ->
                    FilterChip(
                        selected = item.id == state.provider,
                        onClick = { viewModel.selectProvider(item) },
                        label = { Text(item.displayName) },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = SurfaceDark,
                            labelColor = TextPrimary,
                            selectedContainerColor = Gold,
                            selectedLabelColor = Bg
                        )
                    )
                }
            }

            if (preset.needsBaseUrl) {
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = state.baseUrlInput,
                    onValueChange = viewModel::setBaseUrl,
                    label = { Text(stringResource(R.string.base_url_label)) },
                    placeholder = { Text("https://your-endpoint/v1") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = state.keyInput,
                onValueChange = viewModel::setKey,
                label = { Text(stringResource(R.string.api_key_label)) },
                supportingText = {
                    Column {
                        Text(stringResource(preset.hintRes))
                        if (state.hasSavedKey && state.savedKeyMask.isNotEmpty()) {
                            Text(stringResource(R.string.saved_key_hint, state.savedKeyMask))
                        }
                    }
                },
                singleLine = true,
                visualTransformation = if (state.showKey) {
                    VisualTransformation.None
                } else {
                    PasswordVisualTransformation()
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                trailingIcon = {
                    TextButton(onClick = viewModel::toggleShowKey) {
                        Text(
                            text = stringResource(
                                if (state.showKey) R.string.hide_key else R.string.show_key
                            ),
                            color = Gold
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(8.dp))
            OutlinedButton(
                onClick = viewModel::testConnection,
                enabled = !state.testing,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                if (state.testing) {
                    CircularProgressIndicator(
                        color = Gold,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(stringResource(R.string.testing), color = Gold)
                } else {
                    Text(stringResource(R.string.test_connection), color = Gold)
                }
            }

            val result = state.testResult
            if (result != null) {
                Spacer(Modifier.height(10.dp))
                when (result) {
                    is ConnectionTest.Success -> {
                        val text = if (result.models.isEmpty()) {
                            stringResource(R.string.error_no_models)
                        } else {
                            stringResource(
                                R.string.test_success,
                                result.latencyMs.toInt(),
                                result.models.size
                            )
                        }
                        Text(
                            text = text,
                            color = if (result.models.isEmpty()) ErrorRed else SuccessGreen,
                            fontSize = 13.sp
                        )
                    }
                    is ConnectionTest.Failure -> {
                        Text(
                            text = stringResource(R.string.test_failed, result.message),
                            color = ErrorRed,
                            fontSize = 13.sp
                        )
                    }
                }
            }

            Spacer(Modifier.height(18.dp))
            Text(
                text = stringResource(R.string.default_model_label),
                color = Gold,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(8.dp))
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = SurfaceDark,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = state.models.isNotEmpty()) { viewModel.openModelPicker() }
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = state.selectedModel.ifEmpty { stringResource(R.string.model_not_selected) },
                        color = if (state.selectedModel.isEmpty()) TextMuted else TextPrimary,
                        fontSize = 14.sp,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = if (state.models.isEmpty()) "" else "▾",
                        color = Gold,
                        fontSize = 16.sp
                    )
                }
            }

            Spacer(Modifier.height(22.dp))
            Button(
                onClick = viewModel::save,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Bg)
            ) {
                Text(
                    text = stringResource(R.string.save),
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }

            if (state.hasSavedKey) {
                Spacer(Modifier.height(10.dp))
                OutlinedButton(
                    onClick = viewModel::deleteKey,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(stringResource(R.string.delete_key), color = ErrorRed)
                }
            }

            Spacer(Modifier.height(18.dp))
            TextButton(
                onClick = onContinue,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.continue_dashboard), color = Gold)
            }
        }
    }

    if (state.showModelPicker) {
        AlertDialog(
            onDismissRequest = viewModel::closeModelPicker,
            containerColor = SurfaceDark,
            title = {
                Text(
                    text = stringResource(R.string.models_title),
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(
                    modifier = Modifier
                        .heightIn(max = 380.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    state.models.forEach { model ->
                        val selected = model == state.selectedModel
                        Text(
                            text = (if (selected) "● " else "○ ") + model,
                            color = if (selected) Gold else TextPrimary,
                            fontSize = 14.sp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { viewModel.setSelectedModel(model) }
                                .padding(vertical = 10.dp)
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = viewModel::closeModelPicker) {
                    Text(stringResource(R.string.done), color = Gold)
                }
            }
        )
    }
}
