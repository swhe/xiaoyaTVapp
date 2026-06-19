package com.xiaoya.alisttv.ui.login

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextFieldColors
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.SoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.tv.material3.Button
import androidx.tv.material3.Icon
import androidx.tv.material3.Text

/**
 * TV 深色主题下 OutlinedTextField 的配色：黑底白字、亮色 label/placeholder/icon，
 * 聚焦时统一紫色强调色。
 */
@Composable
private fun tvFieldColors(): TextFieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = Color.White,
        unfocusedTextColor = Color.White,
        disabledTextColor = Color(0x66FFFFFF),
        cursorColor = TVAccentPurple,
        focusedLabelColor = Color.White,
        unfocusedLabelColor = Color.White,
        disabledLabelColor = Color(0x99FFFFFF),
        focusedPlaceholderColor = Color(0xCCFFFFFF),
        unfocusedPlaceholderColor = Color(0xCCFFFFFF),
        focusedBorderColor = TVAccentPurple,
        unfocusedBorderColor = Color(0xCCFFFFFF),
        disabledBorderColor = Color(0x66FFFFFF),
        errorBorderColor = Color(0xFFCF6679),
        focusedLeadingIconColor = Color.White,
        unfocusedLeadingIconColor = Color.White,
        disabledLeadingIconColor = Color(0x99FFFFFF),
        errorLeadingIconColor = Color(0xFFCF6679),
        focusedTrailingIconColor = Color.White,
        unfocusedTrailingIconColor = Color.White,
        disabledTrailingIconColor = Color(0x99FFFFFF),
        errorTrailingIconColor = Color(0xFFCF6679),
        focusedContainerColor = Color(0xFF25252C),
        unfocusedContainerColor = Color(0xFF1A1A20),
        disabledContainerColor = Color(0xFF1A1A20),
        errorContainerColor = Color(0xFF1A1A20),
        selectionColors = androidx.compose.foundation.text.selection.TextSelectionColors(
            handleColor = TVAccentPurple,
            backgroundColor = TVAccentPurple.copy(alpha = 0.4f)
        )
    )

private val TVAccentPurple = Color(0xFF6B5BFF)

/**
 * 拦截 D-pad Down / Up，手动把焦点切到下一个 / 上一个 FocusRequester。
 *
 * 之所以用 key event 拦截而不是 focusProperties：
 * - OutlinedTextField 在 TV 模拟器上对 D-pad 不响应 focusProperties 焦点导航，
 *   焦点按 Down 不会自动跳到下一个可聚焦组件（这是 Compose Material3 在 TV 上的已知限制）。
 * - 在 PreviewKeyEvent 阶段拦截 D-pad 键，直接 requestFocus() 目标 FocusRequester，
 *   绕过默认焦点搜索逻辑，保证 TV 遥控器 / 键盘的方向键一定能切换输入框。
 */
private fun Modifier.tvDpadFocus(
    keyboardController: SoftwareKeyboardController?,
    down: FocusRequester? = null,
    up: FocusRequester? = null
): Modifier = onPreviewKeyEvent { event ->
    if (event.type != KeyEventType.KeyDown) {
        false
    } else when (event.key) {
        Key.DirectionDown, Key.PageDown -> {
            keyboardController?.hide()
            down?.requestFocus()
            true
        }
        Key.DirectionUp, Key.PageUp -> {
            keyboardController?.hide()
            up?.requestFocus()
            true
        }
        else -> false
    }
}

@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit,
    viewModel: LoginViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val keyboardController = LocalSoftwareKeyboardController.current

    val serverUrlFocus = remember { FocusRequester() }
    val usernameFocus = remember { FocusRequester() }
    val passwordFocus = remember { FocusRequester() }
    val loginButtonFocus = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(300)
        try {
            serverUrlFocus.requestFocus()
        } catch (_: Exception) {
        }

        viewModel.loginSuccess.collect {
            onLoginSuccess()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0F0F12)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.5f)
                .padding(48.dp),
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Text(text = "小雅影视", color = Color.White, fontSize = 40.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "登录小雅 AList 媒体库",
                color = Color(0xB3FFFFFF),
                fontSize = 16.sp
            )

            Spacer(modifier = Modifier.height(24.dp))

            // —— 服务器地址 ——
            OutlinedTextField(
                value = state.serverUrl,
                onValueChange = viewModel::onServerUrlChange,
                placeholder = {
                    Text(
                        text = "请输入小雅地址",
                        fontSize = 18.sp,
                        color = Color(0xCCFFFFFF)
                    )
                },
                leadingIcon = {
                    Icon(
                        Icons.Default.Public,
                        contentDescription = null,
                        modifier = Modifier.size(24.dp),
                        tint = Color.White
                    )
                },
                textStyle = androidx.compose.ui.text.TextStyle(
                    fontSize = 20.sp,
                    color = Color.White
                ),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Uri,
                    imeAction = ImeAction.Next
                ),
                keyboardActions = KeyboardActions(
                    onNext = {
                        keyboardController?.hide()
                        usernameFocus.requestFocus()
                    }
                ),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(serverUrlFocus)
                    .tvDpadFocus(keyboardController, down = usernameFocus),
                colors = tvFieldColors()
            )

            // —— 用户名 ——
            OutlinedTextField(
                value = state.username,
                onValueChange = viewModel::onUsernameChange,
                placeholder = {
                    Text(
                        text = "请输入用户名",
                        fontSize = 18.sp,
                        color = Color(0xCCFFFFFF)
                    )
                },
                leadingIcon = {
                    Icon(
                        Icons.Default.AccountCircle,
                        contentDescription = null,
                        modifier = Modifier.size(24.dp),
                        tint = Color.White
                    )
                },
                textStyle = androidx.compose.ui.text.TextStyle(
                    fontSize = 20.sp,
                    color = Color.White
                ),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Next
                ),
                keyboardActions = KeyboardActions(
                    onNext = {
                        keyboardController?.hide()
                        passwordFocus.requestFocus()
                    }
                ),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(usernameFocus)
                    .tvDpadFocus(keyboardController, down = passwordFocus, up = serverUrlFocus),
                colors = tvFieldColors()
            )

            // —— 密码 ——
            OutlinedTextField(
                value = state.password,
                onValueChange = viewModel::onPasswordChange,
                placeholder = {
                    Text(
                        text = "请输入密码",
                        fontSize = 18.sp,
                        color = Color(0xCCFFFFFF)
                    )
                },
                leadingIcon = {
                    Icon(
                        Icons.Default.Lock,
                        contentDescription = null,
                        modifier = Modifier.size(24.dp),
                        tint = Color.White
                    )
                },
                textStyle = androidx.compose.ui.text.TextStyle(
                    fontSize = 20.sp,
                    color = Color.White
                ),
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(
                    onDone = {
                        keyboardController?.hide()
                        viewModel.login()
                    }
                ),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(passwordFocus)
                    .tvDpadFocus(keyboardController, down = loginButtonFocus, up = usernameFocus),
                colors = tvFieldColors()
            )

            if (state.error != null) {
                Text(
                    text = state.error!!,
                    color = Color(0xFFCF6679),
                    fontSize = 14.sp
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    keyboardController?.hide()
                    viewModel.login()
                },
                enabled = !state.isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .focusRequester(loginButtonFocus)
                    .onPreviewKeyEvent { event ->
                        if (event.type == KeyEventType.KeyDown &&
                            (event.key == Key.DirectionUp || event.key == Key.PageUp)
                        ) {
                            keyboardController?.hide()
                            passwordFocus.requestFocus()
                            true
                        } else {
                            false
                        }
                    }
            ) {
                if (state.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.size(12.dp))
                    Text("登录中…", fontSize = 18.sp)
                } else {
                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.size(8.dp))
                    Text("登录", fontSize = 18.sp)
                }
            }
        }
    }
}