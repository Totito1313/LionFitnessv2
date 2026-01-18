package com.schwarckstudio.lionfitness.ui.screens.auth

import android.annotation.SuppressLint
import androidx.compose.animation.*
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.schwarckstudio.lionfitness.R

@SuppressLint("UnusedBoxWithConstraintsScope")
@Composable
fun LoginScreen(onNavigateToHome: () -> Unit, viewModel: AuthViewModel = hiltViewModel()) {
        val state = viewModel.state
        val snackbarHostState = androidx.compose.material3.SnackbarHostState()
        val scrollState = rememberScrollState()

        LaunchedEffect(viewModel.authEvent) {
                viewModel.authEvent.collect { event ->
                        when (event) {
                                is AuthEvent.AuthSuccess -> {
                                    android.util.Log.d("DEBUG_NAV", "LoginScreen: AuthSuccess received, navigating to Home")
                                    onNavigateToHome()
                                }
                                is AuthEvent.AuthError -> {
                                        snackbarHostState.showSnackbar(event.message)
                                }
                        }
                }
        }

        // Also observe the stream directly to catch case where user returns from Browser and event
        // was
        // missed
        val isAuthenticated by viewModel.isAuthenticated.collectAsState(initial = false)
        LaunchedEffect(isAuthenticated) {
                if (isAuthenticated) {
                        android.util.Log.d("DEBUG_NAV", "LoginScreen: isAuthenticated is true, navigating to Home")
                        onNavigateToHome()
                }
        }

        // Explicitly check auth status when App resumes (e.g. returning from Browser login)
        val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
        DisposableEffect(lifecycleOwner) {
                val observer =
                        androidx.lifecycle.LifecycleEventObserver { _, event ->
                                if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
                                        android.util.Log.d(
                                                "DEBUG_AUTH",
                                                "LoginScreen ON_RESUME, checking auth status"
                                        )
                                        viewModel.checkAuthStatus()
                                }
                        }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
        }

        Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }) { padding ->
                Box(
                        modifier =
                                Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface)
                ) {
                        // Background Image
                        Box(modifier = Modifier.fillMaxWidth().height(500.dp)) {
                                // TODO: Restore background image when file is available
                                // painter = painterResource(id = R.drawable.background_login),
                                // contentDescription = null,
                                // contentScale = ContentScale.Crop,
                                // modifier = Modifier.fillMaxSize()

                                // Overlay Gradient to blend into surface
                                Box(
                                        modifier =
                                                Modifier.fillMaxSize()
                                                        .background(
                                                                Brush.verticalGradient(
                                                                        0.4f to Color.Transparent,
                                                                        1.0f to
                                                                                MaterialTheme
                                                                                        .colorScheme
                                                                                        .surface
                                                                )
                                                        )
                                )
                        }

                        Column(
                                modifier =
                                        Modifier.fillMaxSize()
                                                .padding(padding)
                                                .padding(horizontal = 24.dp)
                                                .verticalScroll(scrollState),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                        ) {


                                // App Logo
                                // NOTE: If dynamic color support is needed in the future, use
                                // R.drawable.logo_lion_fitness_vector
                                // which is a flat vector version compatible with tinting.
                                // Current implementation uses the premium gradient PNG (Option A).
                            Icon(
                                painter = painterResource(id = R.drawable.ic_launcher_logo),
                                contentDescription = stringResource(R.string.app_logo_desc),
                                modifier = Modifier.size(250.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )


                                Spacer(modifier = Modifier.height(32.dp))

                                // Dynamic Header
                                val title =
                                        if (state.authMode == AuthMode.LOGIN) stringResource(R.string.auth_welcome_back)
                                        else stringResource(R.string.auth_join_movement)
                                val subtitle =
                                        if (state.authMode == AuthMode.LOGIN)
                                                stringResource(R.string.auth_subtitle_login)
                                        else stringResource(R.string.auth_subtitle_signup)

                                androidx.compose.animation.AnimatedContent(
                                        targetState = title,
                                        transitionSpec = {
                                                (fadeIn(
                                                                animationSpec =
                                                                        tween(220, delayMillis = 90)
                                                        ) +
                                                                scaleIn(
                                                                        initialScale = 0.92f,
                                                                        animationSpec =
                                                                                tween(
                                                                                        220,
                                                                                        delayMillis =
                                                                                                90
                                                                                )
                                                                ))
                                                        .togetherWith(
                                                                fadeOut(animationSpec = tween(90))
                                                        )
                                        },
                                        label = "Title Animation"
                                ) { targetTitle ->
                                        Text(
                                                text = targetTitle,
                                                style =
                                                        MaterialTheme.typography.headlineMedium,
                                                color = MaterialTheme.colorScheme.onSurface
                                        )
                                }

                                androidx.compose.animation.AnimatedContent(
                                        targetState = subtitle,
                                        transitionSpec = {
                                                (fadeIn(
                                                                animationSpec =
                                                                        tween(220, delayMillis = 90)
                                                        ) +
                                                                slideInVertically(
                                                                        animationSpec =
                                                                                tween(
                                                                                        220,
                                                                                        delayMillis =
                                                                                                90
                                                                                )
                                                                ) { it / 2 })
                                                        .togetherWith(
                                                                fadeOut(animationSpec = tween(90))
                                                        )
                                        },
                                        label = "Subtitle Animation"
                                ) { targetSubtitle ->
                                        Text(
                                                text = targetSubtitle,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                }

                                Spacer(modifier = Modifier.height(24.dp))

                                // Premium Sliding Toggle
                                val toggleHeight = 50.dp
                                val toggleShape = RoundedCornerShape(50)

                                BoxWithConstraints(
                                        modifier =
                                                Modifier.height(toggleHeight)
                                                        .fillMaxWidth()
                                                        .background(
                                                                MaterialTheme.colorScheme
                                                                        .surfaceVariant,
                                                                toggleShape
                                                        )
                                                        .padding(4.dp)
                                ) {
                                        val maxWidth = maxWidth
                                        val tabWidth = maxWidth / 2

                                        // Sliding Indicator
                                        val indicatorOffset by
                                                androidx.compose.animation.core.animateDpAsState(
                                                        targetValue =
                                                                if (state.authMode == AuthMode.LOGIN
                                                                )
                                                                        0.dp
                                                                else tabWidth,
                                                        animationSpec =
                                                                androidx.compose.animation.core
                                                                        .spring(
                                                                                dampingRatio = 0.8f,
                                                                                stiffness =
                                                                                        300f // Low
                                                                                // stiffness for
                                                                                // "Apple-like"
                                                                                // fluid feel
                                                                                ),
                                                        label = "indicator"
                                                )

                                        Box(
                                                modifier =
                                                        Modifier.offset(x = indicatorOffset)
                                                                .width(tabWidth)
                                                                .fillMaxHeight()
                                                                .shadow(
                                                                        4.dp,
                                                                        toggleShape,
                                                                        spotColor =
                                                                                MaterialTheme
                                                                                        .colorScheme
                                                                                        .primary
                                                                                        .copy(
                                                                                                alpha =
                                                                                                        0.4f
                                                                                        )
                                                                )
                                                                .background(
                                                                        MaterialTheme.colorScheme
                                                                                .surface,
                                                                        toggleShape
                                                                )
                                        )

                                        // Tab Text Overlay
                                        Row(
                                                modifier = Modifier.fillMaxSize(),
                                                verticalAlignment = Alignment.CenterVertically
                                        ) {
                                                // Login Tab
                                                Box(
                                                        modifier =
                                                                Modifier.weight(1f)
                                                                        .fillMaxHeight()
                                                                        .clip(toggleShape)
                                                                        .clickable(
                                                                                interactionSource =
                                                                                        remember {
                                                                                                androidx.compose
                                                                                                        .foundation
                                                                                                        .interaction
                                                                                                        .MutableInteractionSource()
                                                                                        },
                                                                                indication =
                                                                                        null // No
                                                                                // ripple for clean
                                                                                // switch
                                                                                ) {
                                                                                viewModel.onEvent(
                                                                                        AuthFormEvent
                                                                                                .ToggleAuthMode(
                                                                                                        AuthMode.LOGIN
                                                                                                )
                                                                                )
                                                                        },
                                                        contentAlignment = Alignment.Center
                                                ) {
                                                        val selected =
                                                                state.authMode == AuthMode.LOGIN
                                                        val color by
                                                                androidx.compose.animation
                                                                        .animateColorAsState(
                                                                                if (selected)
                                                                                        MaterialTheme
                                                                                                .colorScheme
                                                                                                .primary
                                                                                else
                                                                                        MaterialTheme
                                                                                                .colorScheme
                                                                                                .onSurfaceVariant,
                                                                                animationSpec =
                                                                                        tween(200)
                                                                        )
                                                        Text(
                                                                stringResource(R.string.auth_login_tab),
                                                                color = color,
                                                                fontWeight =
                                                                        if (selected)
                                                                                FontWeight.Bold
                                                                        else FontWeight.Medium
                                                        )
                                                }

                                                // Sign Up Tab
                                                Box(
                                                        modifier =
                                                                Modifier.weight(1f)
                                                                        .fillMaxHeight()
                                                                        .clip(toggleShape)
                                                                        .clickable(
                                                                                interactionSource =
                                                                                        remember {
                                                                                                androidx.compose
                                                                                                        .foundation
                                                                                                        .interaction
                                                                                                        .MutableInteractionSource()
                                                                                        },
                                                                                indication = null
                                                                        ) {
                                                                                viewModel.onEvent(
                                                                                        AuthFormEvent
                                                                                                .ToggleAuthMode(
                                                                                                        AuthMode.SIGN_UP
                                                                                                )
                                                                                )
                                                                        },
                                                        contentAlignment = Alignment.Center
                                                ) {
                                                        val selected =
                                                                state.authMode == AuthMode.SIGN_UP
                                                        val color by
                                                                androidx.compose.animation
                                                                        .animateColorAsState(
                                                                                if (selected)
                                                                                        MaterialTheme
                                                                                                .colorScheme
                                                                                                .primary
                                                                                else
                                                                                        MaterialTheme
                                                                                                .colorScheme
                                                                                                .onSurfaceVariant,
                                                                                animationSpec =
                                                                                        tween(200)
                                                                        )
                                                        Text(
                                                                stringResource(R.string.auth_signup_tab),
                                                                color = color,
                                                                fontWeight =
                                                                        if (selected)
                                                                                FontWeight.Bold
                                                                        else FontWeight.Medium
                                                        )
                                                }
                                        }
                                }

                                Spacer(modifier = Modifier.height(24.dp))

                                // Full Name Field (Only for Sign Up)
                                AnimatedVisibility(
                                        visible = state.authMode == AuthMode.SIGN_UP,
                                        enter =
                                                fadeIn(animationSpec = tween(300)) +
                                                        expandVertically(
                                                                animationSpec =
                                                                        androidx.compose.animation
                                                                                .core.spring(
                                                                                dampingRatio = 0.8f,
                                                                                stiffness = 300f
                                                                        )
                                                        ),
                                        exit =
                                                fadeOut(animationSpec = tween(200)) +
                                                        shrinkVertically(
                                                                animationSpec =
                                                                        androidx.compose.animation
                                                                                .core.spring(
                                                                                dampingRatio = 0.8f,
                                                                                stiffness = 300f
                                                                        )
                                                        )
                                ) {
                                        Column {
                                                OutlinedTextField(
                                                        value = state.fullName,
                                                        onValueChange = {
                                                                viewModel.onEvent(
                                                                        AuthFormEvent
                                                                                .FullNameChanged(it)
                                                                )
                                                        },
                                                        label = { Text(stringResource(R.string.auth_full_name)) },
                                                        placeholder = { Text(stringResource(R.string.auth_full_name_placeholder)) },
                                                        leadingIcon = {
                                                                Icon(
                                                                        Icons.Outlined.Person,
                                                                        contentDescription = null
                                                                )
                                                        },
                                                        modifier = Modifier.fillMaxWidth(),
                                                        shape = RoundedCornerShape(16.dp),
                                                        keyboardOptions =
                                                                KeyboardOptions(
                                                                        keyboardType =
                                                                                KeyboardType.Text,
                                                                        capitalization =
                                                                                KeyboardCapitalization
                                                                                        .Words
                                                                ),
                                                        singleLine = true,
                                                        colors =
                                                                OutlinedTextFieldDefaults.colors(
                                                                        focusedBorderColor =
                                                                                MaterialTheme
                                                                                        .colorScheme
                                                                                        .primary,
                                                                        unfocusedBorderColor =
                                                                                MaterialTheme
                                                                                        .colorScheme
                                                                                        .outline
                                                                                        .copy(
                                                                                                alpha =
                                                                                                        0.5f
                                                                                        )
                                                                )
                                                )
                                                Spacer(modifier = Modifier.height(16.dp))
                                        }
                                }

                                OutlinedTextField(
                                        value = state.email,
                                        onValueChange = {
                                                viewModel.onEvent(AuthFormEvent.EmailChanged(it))
                                        },
                                        label = { Text(stringResource(R.string.auth_email)) },
                                        placeholder = { Text(stringResource(R.string.auth_email_placeholder)) },
                                        leadingIcon = {
                                                Icon(
                                                        Icons.Outlined.Email,
                                                        contentDescription = null
                                                )
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(16.dp),
                                        keyboardOptions =
                                                KeyboardOptions(keyboardType = KeyboardType.Email),
                                        singleLine = true,
                                        colors =
                                                OutlinedTextFieldDefaults.colors(
                                                        focusedBorderColor =
                                                                MaterialTheme.colorScheme.primary,
                                                        unfocusedBorderColor =
                                                                MaterialTheme.colorScheme.outline
                                                                        .copy(alpha = 0.5f)
                                                )
                                )

                                Spacer(modifier = Modifier.height(16.dp))

                                OutlinedTextField(
                                        value = state.password,
                                        onValueChange = {
                                                viewModel.onEvent(AuthFormEvent.PasswordChanged(it))
                                        },
                                        label = { Text(stringResource(R.string.auth_password)) },
                                        placeholder = { Text(stringResource(R.string.auth_password_placeholder)) },
                                        leadingIcon = {
                                                Icon(Icons.Outlined.Lock, contentDescription = null)
                                        },
                                        trailingIcon = {
                                                IconButton(
                                                        onClick = {
                                                                viewModel.onEvent(
                                                                        AuthFormEvent
                                                                                .PasswordVisibilityChanged(
                                                                                        !state.isPasswordVisible
                                                                                )
                                                                )
                                                        }
                                                ) {
                                                        Icon(
                                                                if (state.isPasswordVisible)
                                                                        Icons.Filled.Visibility
                                                                else Icons.Filled.VisibilityOff,
                                                                contentDescription =
                                                                        stringResource(R.string.auth_toggle_password_desc)
                                                        )
                                                }
                                        },
                                        visualTransformation =
                                                if (state.isPasswordVisible)
                                                        VisualTransformation.None
                                                else PasswordVisualTransformation(),
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(16.dp),
                                        singleLine = true,
                                        colors =
                                                OutlinedTextFieldDefaults.colors(
                                                        focusedBorderColor =
                                                                MaterialTheme.colorScheme.primary,
                                                        unfocusedBorderColor =
                                                                MaterialTheme.colorScheme.outline
                                                                        .copy(alpha = 0.5f)
                                                )
                                )

                                // Confirm Password Field (Only for Sign Up)
                                AnimatedVisibility(
                                        visible = state.authMode == AuthMode.SIGN_UP,
                                        enter =
                                                fadeIn(animationSpec = tween(300)) +
                                                        expandVertically(
                                                                animationSpec =
                                                                        androidx.compose.animation
                                                                                .core.spring(
                                                                                dampingRatio = 0.8f,
                                                                                stiffness = 300f
                                                                        )
                                                        ),
                                        exit =
                                                fadeOut(animationSpec = tween(200)) +
                                                        shrinkVertically(
                                                                animationSpec =
                                                                        androidx.compose.animation
                                                                                .core.spring(
                                                                                dampingRatio = 0.8f,
                                                                                stiffness = 300f
                                                                        )
                                                        )
                                ) {
                                        Column {
                                                Spacer(modifier = Modifier.height(16.dp))
                                                OutlinedTextField(
                                                        value = state.confirmPassword,
                                                        onValueChange = {
                                                                viewModel.onEvent(
                                                                        AuthFormEvent
                                                                                .ConfirmPasswordChanged(
                                                                                        it
                                                                                )
                                                                )
                                                        },
                                                        label = { Text(stringResource(R.string.auth_confirm_password)) },
                                                        placeholder = { Text(stringResource(R.string.auth_password_placeholder)) },
                                                        leadingIcon = {
                                                                Icon(
                                                                        Icons.Outlined.Lock,
                                                                        contentDescription = null
                                                                )
                                                        },
                                                        visualTransformation =
                                                                PasswordVisualTransformation(),
                                                        modifier = Modifier.fillMaxWidth(),
                                                        shape = RoundedCornerShape(16.dp),
                                                        singleLine = true,
                                                        colors =
                                                                OutlinedTextFieldDefaults.colors(
                                                                        focusedBorderColor =
                                                                                MaterialTheme
                                                                                        .colorScheme
                                                                                        .primary,
                                                                        unfocusedBorderColor =
                                                                                MaterialTheme
                                                                                        .colorScheme
                                                                                        .outline
                                                                                        .copy(
                                                                                                alpha =
                                                                                                        0.5f
                                                                                        )
                                                                )
                                                )
                                        }
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                // Forgot Password (Only for Login)
                                AnimatedVisibility(
                                        visible = state.authMode == AuthMode.LOGIN,
                                        enter = fadeIn(animationSpec = tween(200)),
                                        exit = fadeOut(animationSpec = tween(200))
                                ) {
                                        Box(
                                                modifier = Modifier.fillMaxWidth(),
                                                contentAlignment = Alignment.CenterEnd
                                        ) {
                                                Text(
                                                        text = stringResource(R.string.auth_forgot_password),
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color =
                                                                MaterialTheme.colorScheme
                                                                        .onSurfaceVariant,
                                                        modifier =
                                                                Modifier
                                                                        .clickable { /* TODO: Forgot Password */
                                                                        }
                                                )
                                        }
                                }

                                Spacer(modifier = Modifier.height(24.dp))

                                // Action Button with scale press effect could be added, standard
                                // for now
                                val interactionSource = remember { MutableInteractionSource() }
                                val isPressed by interactionSource.collectIsPressedAsState()
                                val scale by androidx.compose.animation.core.animateFloatAsState(
                                    targetValue = if (isPressed) 0.95f else 1f,
                                    label = "buttonScale"
                                )

                                Button(
                                        onClick = {
                                                if (state.authMode == AuthMode.LOGIN) {
                                                        viewModel.onEvent(AuthFormEvent.Login)
                                                } else {
                                                        viewModel.onEvent(AuthFormEvent.SignUp)
                                                }
                                        },
                                        interactionSource = interactionSource,
                                        modifier =
                                                Modifier.scale(scale)
                                                        .fillMaxWidth()
                                                        .height(56.dp)
                                                        .shadow(
                                                                8.dp,
                                                                RoundedCornerShape(28.dp),
                                                                spotColor =
                                                                        MaterialTheme.colorScheme
                                                                                .primary.copy(
                                                                                alpha = 0.5f
                                                                        )
                                                        ),
                                        shape = RoundedCornerShape(28.dp),
                                        colors =
                                                ButtonDefaults.buttonColors(
                                                        containerColor =
                                                                MaterialTheme.colorScheme.primary,
                                                        contentColor =
                                                                MaterialTheme.colorScheme.onPrimary
                                                )
                                ) {
                                        androidx.compose.animation.AnimatedContent(
                                                targetState = state.isLoading,
                                                transitionSpec = {
                                                        fadeIn(tween(200)) togetherWith
                                                                fadeOut(tween(200))
                                                },
                                                label = "ButtonContent"
                                        ) { loading ->
                                                if (loading) {
                                                        CircularProgressIndicator(
                                                                color =
                                                                        MaterialTheme.colorScheme
                                                                                .onPrimary,
                                                                modifier = Modifier.size(24.dp),
                                                                strokeWidth = 3.dp
                                                        )
                                                } else {
                                                        Text(
                                                                text =
                                                                        if (state.authMode ==
                                                                                        AuthMode.LOGIN
                                                                        )
                                                                                stringResource(R.string.auth_enter_button)
                                                                        else stringResource(R.string.auth_create_account_button),
                                                                fontSize = 16.sp,
                                                                fontWeight = FontWeight.Bold
                                                        )
                                                }
                                        }
                                }

                                Spacer(modifier = Modifier.height(24.dp))

                                Text(
                                        stringResource(R.string.auth_or_continue_with),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                Spacer(modifier = Modifier.height(16.dp))

                                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                        // Social Buttons Placeholder
                                        val shadowColor = if (androidx.compose.foundation.isSystemInDarkTheme()) {
                                            com.schwarckstudio.lionfitness.ui.theme.DarkLionColors.ShadowColor
                                        } else {
                                            com.schwarckstudio.lionfitness.ui.theme.LightLionColors.ShadowColor
                                        }

                                        Surface(
                                                shape = CircleShape,
                                                modifier = Modifier.size(50.dp)
                                                    .shadow(
                                                        2.dp,
                                                        CircleShape,
                                                        spotColor = shadowColor,
                                                        ambientColor = shadowColor
                                                    ),
                                                onClick = {
                                                        viewModel.onEvent(AuthFormEvent.GoogleLogin)
                                                }
                                        ) {
                                                Box(
                                                        contentAlignment = Alignment.Center,
                                                        modifier = Modifier.fillMaxSize()
                                                ) {
                                                        Image(
                                                                painter =
                                                                        androidx.compose.ui.res
                                                                                .painterResource(
                                                                                        id =
                                                                                                com.schwarckstudio
                                                                                                        .lionfitness
                                                                                                        .R
                                                                                                        .drawable
                                                                                                        .ic_google_logo
                                                                                ),
                                                                contentDescription =
                                                                        stringResource(R.string.auth_google_sign_in_desc),
                                                                modifier = Modifier.size(24.dp)
                                                        )
                                                }
                                        }
                                }

                                Spacer(modifier = Modifier.height(48.dp)) // Bottom padding
                        }
                }
        }
}
