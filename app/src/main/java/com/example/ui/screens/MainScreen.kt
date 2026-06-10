package com.example.ui.screens

import android.content.res.Configuration
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppConfig
import com.example.data.model.ScriptHistory
import com.example.ui.theme.ScriptAccent
import com.example.ui.theme.ScriptAccentDarkGroup
import com.example.ui.theme.ScriptAccentHi
import com.example.ui.theme.ScriptBg
import com.example.ui.theme.ScriptBorder
import com.example.ui.theme.ScriptBorderLight
import com.example.ui.theme.ScriptGreen
import com.example.ui.theme.ScriptGreenHi
import com.example.ui.theme.ScriptMono
import com.example.ui.theme.ScriptRed
import com.example.ui.theme.ScriptRedHi
import com.example.ui.theme.ScriptSerif
import com.example.ui.theme.ScriptSurface
import com.example.ui.theme.ScriptText
import com.example.ui.theme.ScriptTextDead
import com.example.ui.theme.ScriptTextDim
import com.example.ui.theme.Typography
import com.example.ui.viewmodel.ScriptViewModel

@Composable
fun MainScreen(viewModel: ScriptViewModel) {
    val configuration = LocalConfiguration.current
    val isTablet = configuration.screenWidthDp >= 720 && configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    val configState by viewModel.appConfig.collectAsState()
    val historyState by viewModel.scriptHistory.collectAsState()
    val briefInput by viewModel.briefInput.collectAsState()
    val expandedScript by viewModel.expandedScript.collectAsState()
    val isGenerating by viewModel.isGenerating.collectAsState()
    val generationStatus by viewModel.generationStatus.collectAsState()
    val error by viewModel.error.collectAsState()
    val activeHistoryItem by viewModel.activeHistoryItem.collectAsState()

    val config = configState ?: AppConfig()

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = ScriptBg
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // ── Header Bar ──────────────────────────────────────────────────
            HeaderBar(
                characterCount = expandedScript.length,
                isGenerating = isGenerating,
                activeHistoryItem = activeHistoryItem
            )

            HorizontalDivider(color = ScriptBorder, thickness = 1.dp)

            // ── Providers & System Configuration Bar ────────────────────────
            ProviderConfigBar(
                config = config,
                onProviderSelected = { viewModel.updateProvider(it) },
                onConfigChanged = { viewModel.updateConfigValue(it) }
            )

            HorizontalDivider(color = ScriptBorder, thickness = 1.dp)

            // ── Content Shell ───────────────────────────────────────────────
            if (isTablet) {
                TabletLayout(
                    briefInput = briefInput,
                    onBriefChange = { viewModel.updateBriefInput(it) },
                    expandedScript = expandedScript,
                    isGenerating = isGenerating,
                    generationStatus = generationStatus,
                    error = error,
                    history = historyState,
                    activeHistoryItem = activeHistoryItem,
                    onHistorySelected = { viewModel.selectHistoryItem(it) },
                    onDeleteHistory = { viewModel.deleteHistory(it) },
                    onClearAllHistory = { viewModel.clearAllHistory() },
                    onExpandClick = { viewModel.expandScript() }
                )
            } else {
                MobileLayout(
                    briefInput = briefInput,
                    onBriefChange = { viewModel.updateBriefInput(it) },
                    expandedScript = expandedScript,
                    isGenerating = isGenerating,
                    generationStatus = generationStatus,
                    error = error,
                    history = historyState,
                    activeHistoryItem = activeHistoryItem,
                    onHistorySelected = { viewModel.selectHistoryItem(it) },
                    onDeleteHistory = { viewModel.deleteHistory(it) },
                    onClearAllHistory = { viewModel.clearAllHistory() },
                    onExpandClick = { viewModel.expandScript() }
                )
            }
        }
    }
}

// ── Shared UI Sub-Components ──────────────────────────────────────────────────

@Composable
fun HeaderBar(
    characterCount: Int,
    isGenerating: Boolean,
    activeHistoryItem: ScriptHistory?
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .background(ScriptBg)
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Elegant glowing active status indicator from the CastFormat theme
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(RoundedCornerShape(100.dp))
                    .background(if (isGenerating) ScriptAccentHi else ScriptBorder)
            )
            Text(
                text = "Script Engine",
                fontFamily = androidx.compose.ui.text.font.FontFamily.SansSerif,
                fontSize = 22.sp,
                fontWeight = FontWeight.Normal,
                letterSpacing = (-0.5).sp,
                color = ScriptText
            )
        }

        // Live Character Tracker capsule indicator
        if (characterCount > 0 && !isGenerating) {
            val trackerColor = when {
                characterCount < 19000 -> ScriptAccentHi
                characterCount <= 20000 -> ScriptGreenHi
                else -> ScriptRedHi
            }
            val trackerText = when {
                characterCount < 19000 -> "${formatNumber(characterCount)} / 19K"
                characterCount <= 20000 -> "${formatNumber(characterCount)} CH"
                else -> "${formatNumber(characterCount)} OVER"
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(100.dp))
                    .background(trackerColor.copy(alpha = 0.15f))
                    .border(1.dp, trackerColor.copy(alpha = 0.4f), RoundedCornerShape(100.dp))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = trackerText,
                    fontFamily = ScriptMono,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = trackerColor,
                    modifier = Modifier.testTag("char_tracker")
                )
            }
        } else if (isGenerating) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(100.dp))
                    .background(ScriptAccent.copy(alpha = 0.2f))
                    .border(1.dp, ScriptAccentHi.copy(alpha = 0.5f), RoundedCornerShape(100.dp))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "EXPANDING...",
                    fontFamily = ScriptMono,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = ScriptAccentHi
                )
            }
        }
    }
}

@Composable
fun ProviderConfigBar(
    config: AppConfig,
    onProviderSelected: (String) -> Unit,
    onConfigChanged: ((AppConfig) -> AppConfig) -> Unit
) {
    var isExpanded by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val providers = listOf(
                "GEMINI" to "Gemini API",
                "OLLAMA" to "Ollama",
                "OPENROUTER" to "OpenRouter",
                "NOUS" to "Nous",
                "REMOTE" to "Remote"
            )

            IconButton(
                onClick = { isExpanded = !isExpanded },
                modifier = Modifier.size(32.dp).testTag("settings_toggle")
            ) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = "Expand configs",
                    tint = if (isExpanded) ScriptAccentHi else ScriptTextDim,
                    modifier = Modifier.size(18.dp)
                )
            }

            providers.forEach { (type, label) ->
                val selected = config.selectedProvider.uppercase() == type
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(if (selected) ScriptAccent else Color.Transparent)
                        .border(
                            width = 1.dp,
                            color = if (selected) ScriptAccentHi.copy(alpha = 0.3f) else ScriptBorder,
                            shape = RoundedCornerShape(20.dp)
                        )
                        .clickable { onProviderSelected(type) }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = label,
                        fontFamily = ScriptMono,
                        fontSize = 9.sp,
                        color = if (selected) ScriptAccentHi else ScriptTextDim,
                        letterSpacing = 0.5.sp
                    )
                }
            }
        }

        // Expanded Configuration Fields
        AnimatedVisibility(visible = isExpanded) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ScriptSurface)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when (config.selectedProvider.uppercase()) {
                    "GEMINI" -> {
                        ConfigField(
                            label = "Gemini API Key override (Optional)",
                            value = config.geminiApiKey,
                            placeholder = "Built-in API Studio Key",
                            isPassword = true,
                            onValueChange = { val value = it; onConfigChanged { it.copy(geminiApiKey = value) } },
                            testTag = "gemini_key_input"
                        )
                        ConfigField(
                            label = "Gemini Model",
                            value = config.geminiModel,
                            placeholder = "gemini-3.5-flash",
                            onValueChange = { val value = it; onConfigChanged { it.copy(geminiModel = value) } },
                            testTag = "gemini_model_input"
                        )
                    }
                    "OLLAMA" -> {
                        ConfigField(
                            label = "Base URL",
                            value = config.ollamaBaseUrl,
                            placeholder = "http://10.0.2.2:11434",
                            onValueChange = { val value = it; onConfigChanged { it.copy(ollamaBaseUrl = value) } },
                            testTag = "ollama_url_input"
                        )
                        ConfigField(
                            label = "Ollama Model",
                            value = config.ollamaModel,
                            placeholder = "llama3.1",
                            onValueChange = { val value = it; onConfigChanged { it.copy(ollamaModel = value) } },
                            testTag = "ollama_model_input"
                        )
                    }
                    "OPENROUTER" -> {
                        ConfigField(
                            label = "API Key",
                            value = config.openRouterApiKey,
                            placeholder = "sk-...",
                            isPassword = true,
                            onValueChange = { val value = it; onConfigChanged { it.copy(openRouterApiKey = value) } },
                            testTag = "openrouter_key_input"
                        )
                        ConfigField(
                            label = "Model",
                            value = config.openRouterModel,
                            placeholder = "meta-llama/llama-3.3-70b-instruct",
                            onValueChange = { val value = it; onConfigChanged { it.copy(openRouterModel = value) } },
                            testTag = "openrouter_model_input"
                        )
                    }
                    "NOUS" -> {
                        ConfigField(
                            label = "API Key",
                            value = config.nousApiKey,
                            placeholder = "Key",
                            isPassword = true,
                            onValueChange = { val value = it; onConfigChanged { it.copy(nousApiKey = value) } },
                            testTag = "nous_key_input"
                        )
                        ConfigField(
                            label = "Model Identifier",
                            value = config.nousModel,
                            placeholder = "Hermes-3-Llama-3.1-70B",
                            onValueChange = { val value = it; onConfigChanged { it.copy(nousModel = value) } },
                            testTag = "nous_model_input"
                        )
                    }
                    "REMOTE" -> {
                        ConfigField(
                            label = "Custom Server Base URL",
                            value = config.remoteBaseUrl,
                            placeholder = "https://your-server/v1",
                            onValueChange = { val value = it; onConfigChanged { it.copy(remoteBaseUrl = value) } },
                            testTag = "remote_url_input"
                        )
                        ConfigField(
                            label = "API Key (if required)",
                            value = config.remoteApiKey,
                            placeholder = "Bearer Key",
                            isPassword = true,
                            onValueChange = { val value = it; onConfigChanged { it.copy(remoteApiKey = value) } },
                            testTag = "remote_key_input"
                        )
                        ConfigField(
                            label = "Custom Model",
                            value = config.remoteModel,
                            placeholder = "custom-model",
                            onValueChange = { val value = it; onConfigChanged { it.copy(remoteModel = value) } },
                            testTag = "remote_model_input"
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ConfigField(
    label: String,
    value: String,
    placeholder: String,
    isPassword: Boolean = false,
    onValueChange: (String) -> Unit,
    testTag: String = ""
) {
    Column {
        Text(
            text = label.uppercase(),
            fontFamily = ScriptMono,
            fontSize = 8.sp,
            color = ScriptTextDead,
            letterSpacing = 0.5.sp
        )
        Spacer(modifier = Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(ScriptBg)
                .border(1.dp, ScriptBorder, RoundedCornerShape(12.dp))
                .padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = TextStyle(
                    color = ScriptText,
                    fontFamily = ScriptMono,
                    fontSize = 11.sp
                ),
                cursorBrush = SolidColor(ScriptAccentHi),
                visualTransformation = if (isPassword) PasswordVisualTransformation() else VisualTransformation.None,
                keyboardOptions = KeyboardOptions(
                    keyboardType = if (isPassword) KeyboardType.Password else KeyboardType.Text,
                    imeAction = ImeAction.Done
                ),
                decorationBox = { innerTextField ->
                    if (value.isEmpty()) {
                        Text(
                            text = placeholder,
                            color = ScriptTextDead,
                            fontFamily = ScriptMono,
                            fontSize = 11.sp
                        )
                    }
                    innerTextField()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag(testTag)
            )
        }
    }
}

@Composable
fun EpisodeBriefInput(
    value: String,
    onValueChange: (String) -> Unit,
    isGenerating: Boolean,
    onExpandClick: () -> Unit
) {
    val keyboardController = LocalSoftwareKeyboardController.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "EPISODE BRIEF",
            fontFamily = ScriptMono,
            fontSize = 9.sp,
            color = ScriptTextDead,
            letterSpacing = 1.sp
        )
        Spacer(modifier = Modifier.height(8.dp))

        // Large Custom Draft TextArea
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .border(1.dp, ScriptBorder, RoundedCornerShape(16.dp))
                .background(ScriptSurface)
                .padding(14.dp)
        ) {
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                textStyle = TextStyle(
                    color = ScriptText,
                    fontFamily = ScriptSerif,
                    fontSize = 14.sp,
                    lineHeight = 22.sp
                ),
                cursorBrush = SolidColor(ScriptAccentHi),
                decorationBox = { innerTextField ->
                    if (value.isEmpty()) {
                        Text(
                            text = "Paste your episode outline, facts list, or draft script here to unleash Attenborough's patience on it...",
                            color = ScriptTextDead,
                            fontFamily = ScriptSerif,
                            fontSize = 14.sp,
                            lineHeight = 22.sp
                        )
                    }
                    innerTextField()
                },
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .testTag("brief_input_field")
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Dynamic Narrative Button
        val buttonEnabled = value.trim().isNotEmpty() && !isGenerating
        Button(
            onClick = {
                keyboardController?.hide()
                onExpandClick()
            },
            enabled = buttonEnabled,
            colors = ButtonDefaults.buttonColors(
                containerColor = if (buttonEnabled) ScriptAccentHi else ScriptSurface,
                disabledContainerColor = ScriptSurface
            ),
            shape = RoundedCornerShape(28.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .border(
                    width = 1.dp,
                    color = if (isGenerating) ScriptAccentHi else if (buttonEnabled) Color.Transparent else ScriptBorder,
                    shape = RoundedCornerShape(28.dp)
                )
                .testTag("expand_button")
        ) {
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isGenerating) "WRITING SCRIPT" else "EXPAND SCRIPT",
                    fontFamily = ScriptMono,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp,
                    color = if (isGenerating) ScriptAccentHi else if (buttonEnabled) ScriptAccentDarkGroup else ScriptTextDead
                )
                if (isGenerating) {
                    Spacer(modifier = Modifier.width(8.dp))
                    BlinkingDot()
                }
            }
        }
    }
}

@Composable
fun ScriptOutputPane(
    expandedScript: String,
    isGenerating: Boolean,
    generationStatus: String,
    error: String?,
    activeHistoryItem: ScriptHistory?
) {
    val clipboardManager = LocalClipboardManager.current
    var copiedStatus by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "FULL SCRIPT",
                fontFamily = ScriptMono,
                fontSize = 9.sp,
                color = ScriptTextDead,
                letterSpacing = 1.sp
            )

            if (expandedScript.isNotEmpty() && !isGenerating) {
                Box(
                    modifier = Modifier
                        .border(1.dp, ScriptBorderLight, RoundedCornerShape(2.dp))
                        .clickable {
                            clipboardManager.setText(AnnotatedString(expandedScript))
                            copiedStatus = true
                        }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                        .testTag("copy_button")
                ) {
                    Text(
                        text = if (copiedStatus) "COPIED" else "COPY",
                        fontFamily = ScriptMono,
                        fontSize = 8.sp,
                        color = ScriptTextDim,
                        letterSpacing = 0.5.sp,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                }
                // Automatically reset clipboard tooltip status
                if (copiedStatus) {
                    androidx.compose.runtime.LaunchedEffect(key1 = copiedStatus) {
                        kotlinx.coroutines.delay(1800)
                        copiedStatus = false
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .border(1.dp, ScriptBorder, RoundedCornerShape(24.dp))
                .padding(1.dp)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Scrollable narrative area
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = 14.dp, horizontal = 16.dp)
                ) {
                    when {
                        isGenerating -> {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .align(Alignment.Center),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = generationStatus,
                                    fontFamily = ScriptMono,
                                    fontSize = 11.sp,
                                    color = ScriptAccent,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.alpha(0.8f)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Taking outlines and expanding them patiently into a slow, contemplative observational broadcast script...",
                                    fontFamily = ScriptSerif,
                                    fontSize = 12.sp,
                                    color = ScriptTextDead,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 24.dp)
                                )
                            }
                        }
                        error != null -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .align(Alignment.Center)
                                    .background(Color(0xFF140A0A))
                                    .border(1.dp, ScriptRed, RoundedCornerShape(3.dp))
                                    .padding(16.dp)
                            ) {
                                Text(
                                    text = error,
                                    fontFamily = ScriptMono,
                                    fontSize = 11.sp,
                                    color = ScriptRedHi,
                                    lineHeight = 16.sp,
                                    modifier = Modifier.testTag("error_view")
                                )
                            }
                        }
                        expandedScript.isEmpty() -> {
                            Text(
                                text = "Your slow-paced, expanded script will appear inside this narrative reader when you trigger the engine expansion...",
                                fontFamily = ScriptMono,
                                fontSize = 11.sp,
                                color = ScriptTextDead,
                                textAlign = TextAlign.Center,
                                letterSpacing = 0.5.sp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .align(Alignment.Center)
                                    .padding(24.dp)
                                    .testTag("output_placeholder")
                            )
                        }
                        else -> {
                            // Beautiful literary paragraph separations
                            val paragraphs = expandedScript.split("\n")
                                .filter { it.trim().isNotEmpty() }

                            Column(
                                modifier = Modifier.fillMaxWidth().testTag("generated_script_view"),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                paragraphs.forEach { para ->
                                    Text(
                                        text = para,
                                        style = Typography.bodyLarge,
                                        color = ScriptText,
                                        textAlign = TextAlign.Justify
                                    )
                                }
                            }
                        }
                    }
                }

                // Dynamic Progress Bar Block at the bottom
                if (expandedScript.isNotEmpty() && !isGenerating) {
                    val count = expandedScript.length
                    val pct = (count.toFloat() / 20000f).coerceAtMost(1f)
                    val progressColor = when {
                        count < 19000 -> ScriptAccentHi
                        count <= 20000 -> ScriptGreenHi
                        else -> ScriptRedHi
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(ScriptSurface)
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "SCRIPT BUDGET",
                                fontFamily = ScriptMono,
                                fontSize = 8.sp,
                                color = ScriptTextDead
                            )
                            Text(
                                text = "${formatNumber(count)} / 20,000 max",
                                fontFamily = ScriptMono,
                                fontSize = 8.sp,
                                color = progressColor
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(2.dp)
                                .background(ScriptBorderLight)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(pct)
                                    .background(progressColor)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HistoryPane(
    historyList: List<ScriptHistory>,
    activeHistoryItem: ScriptHistory?,
    onSelected: (ScriptHistory?) -> Unit,
    onDelete: (ScriptHistory) -> Unit,
    onClearAll: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "SAVED SCRIPTS (${historyList.size})",
                fontFamily = ScriptMono,
                fontSize = 9.sp,
                color = ScriptTextDead,
                letterSpacing = 1.sp
            )
            if (historyList.isNotEmpty()) {
                Text(
                    text = "CLEAR ALL",
                    fontFamily = ScriptMono,
                    fontSize = 8.sp,
                    color = ScriptRedHi,
                    modifier = Modifier
                        .clickable { onClearAll() }
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (historyList.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .border(1.dp, ScriptBorder, RoundedCornerShape(24.dp))
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.List,
                        contentDescription = "Empty",
                        tint = ScriptTextDead,
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "History is clear.\nNewly generated Attenborough scripts will automatically save here.",
                        fontFamily = ScriptMono,
                        fontSize = 10.sp,
                        color = ScriptTextDead,
                        textAlign = TextAlign.Center,
                        lineHeight = 15.sp
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                historyList.forEach { item ->
                    val isActive = activeHistoryItem?.id == item.id
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (isActive) ScriptSurface else Color.Transparent
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                width = 1.dp,
                                color = if (isActive) ScriptAccent else ScriptBorderListStyle(isActive),
                                shape = RoundedCornerShape(16.dp)
                            )
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onSelected(item) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.title,
                                    fontFamily = ScriptMono,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isActive) ScriptAccentHi else ScriptText
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${item.provider} (${item.model})",
                                        fontFamily = ScriptMono,
                                        fontSize = 8.sp,
                                        color = ScriptTextDead
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "•   ${formatNumber(item.charCount)} chars",
                                        fontFamily = ScriptMono,
                                        fontSize = 8.sp,
                                        color = if (item.charCount in 19000..20000) ScriptGreenHi else ScriptTextDead
                                    )
                                }
                            }
                            IconButton(
                                onClick = { onDelete(item) },
                                modifier = Modifier.size(28.dp).testTag("delete_${item.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Delete record",
                                    tint = ScriptRedHi.copy(alpha = 0.7f),
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ── Mobile Responsive Layout ──────────────────────────────────────────────────

@Composable
fun MobileLayout(
    briefInput: String,
    onBriefChange: (String) -> Unit,
    expandedScript: String,
    isGenerating: Boolean,
    generationStatus: String,
    error: String?,
    history: List<ScriptHistory>,
    activeHistoryItem: ScriptHistory?,
    onHistorySelected: (ScriptHistory?) -> Unit,
    onDeleteHistory: (ScriptHistory) -> Unit,
    onClearAllHistory: () -> Unit,
    onExpandClick: () -> Unit
) {
    var selectedMobileTab by remember { mutableStateOf(0) }

    Column(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.weight(1f)) {
            when (selectedMobileTab) {
                0 -> EpisodeBriefInput(
                    value = briefInput,
                    onValueChange = onBriefChange,
                    isGenerating = isGenerating,
                    onExpandClick = {
                        // Automatically bring user to Script Tab on start
                        selectedMobileTab = 1
                        onExpandClick()
                    }
                )
                1 -> ScriptOutputPane(
                    expandedScript = expandedScript,
                    isGenerating = isGenerating,
                    generationStatus = generationStatus,
                    error = error,
                    activeHistoryItem = activeHistoryItem
                )
                2 -> HistoryPane(
                    historyList = history,
                    activeHistoryItem = activeHistoryItem,
                    onSelected = {
                        onHistorySelected(it)
                        // Redirect to the Script output view when they select a historical script!
                        selectedMobileTab = 1
                    },
                    onDelete = onDeleteHistory,
                    onClearAll = onClearAllHistory
                )
            }
        }

        // Elegant Bottom Navigation Bar inspired by CastFormat guidelines
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(ScriptSurface)
                .border(width = 1.dp, color = ScriptBorder)
                .padding(vertical = 10.dp, horizontal = 12.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val tabs = listOf(
                Triple("Brief", Icons.Default.Edit, 0),
                Triple("Script", Icons.Default.List, 1),
                Triple("Archive", Icons.Default.Settings, 2)
            )
            tabs.forEach { (label, icon, index) ->
                val selected = selectedMobileTab == index
                Column(
                    modifier = Modifier
                        .clickable { selectedMobileTab = index }
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(100.dp))
                            .background(if (selected) ScriptAccent else Color.Transparent)
                            .padding(horizontal = 22.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = label,
                            tint = if (selected) ScriptAccentHi else ScriptTextDim,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = label.uppercase(),
                        fontFamily = ScriptMono,
                        fontSize = 9.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                        color = if (selected) ScriptAccentHi else ScriptTextDim,
                        letterSpacing = 0.5.sp
                    )
                }
            }
        }
    }
}

// ── Tablet Landscape Layout ──────────────────────────────────────────────────

@Composable
fun TabletLayout(
    briefInput: String,
    onBriefChange: (String) -> Unit,
    expandedScript: String,
    isGenerating: Boolean,
    generationStatus: String,
    error: String?,
    history: List<ScriptHistory>,
    activeHistoryItem: ScriptHistory?,
    onHistorySelected: (ScriptHistory?) -> Unit,
    onDeleteHistory: (ScriptHistory) -> Unit,
    onClearAllHistory: () -> Unit,
    onExpandClick: () -> Unit
) {
    Row(modifier = Modifier.fillMaxSize()) {
        // Left Column: Brief Input & History
        Column(
            modifier = Modifier
                .weight(0.40f)
                .fillMaxHeight()
        ) {
            Box(modifier = Modifier.weight(0.55f)) {
                EpisodeBriefInput(
                    value = briefInput,
                    onValueChange = onBriefChange,
                    isGenerating = isGenerating,
                    onExpandClick = onExpandClick
                )
            }
            HorizontalDivider(color = ScriptBorder, thickness = 1.dp)
            Box(modifier = Modifier.weight(0.45f)) {
                HistoryPane(
                    historyList = history,
                    activeHistoryItem = activeHistoryItem,
                    onSelected = onHistorySelected,
                    onDelete = onDeleteHistory,
                    onClearAll = onClearAllHistory
                )
            }
        }

        // Column Divider
        Box(
            modifier = Modifier
                .width(1.dp)
                .fillMaxHeight()
                .background(ScriptBorder)
        )

        // Right Column: Full Expanded Script
        Box(
            modifier = Modifier
                .weight(0.60f)
                .fillMaxHeight()
        ) {
            ScriptOutputPane(
                expandedScript = expandedScript,
                isGenerating = isGenerating,
                generationStatus = generationStatus,
                error = error,
                activeHistoryItem = activeHistoryItem
            )
        }
    }
}

// ── Helper Mini Composables & Functions ──────────────────────────────────────────

@Composable
fun BlinkingDot() {
    val transition = rememberInfiniteTransition(label = "Blink")
    val alpha by transition.animateFloat(
        initialValue = 1f,
        targetValue = 0.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 600),
            repeatMode = RepeatMode.Reverse
        ),
        label = "BlinkAlpha"
    )
    Box(
        modifier = Modifier
            .size(6.dp)
            .clip(RoundedCornerShape(50))
            .background(ScriptAccentHi.copy(alpha = alpha))
    )
}

private fun formatNumber(num: Int): String {
    return String.format("%,d", num)
}

private fun ScriptBorderListStyle(isActive: Boolean): Color {
    return if (isActive) ScriptAccent else ScriptBorderLight
}
