package com.devid_cda.feedarticlecomposeversion.features.login

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.devid_cda.feedarticlecomposeversion.R
import com.devid_cda.feedarticlecomposeversion.screens.Screen

@Composable
fun LoginScreen(navController: NavController, loginViewModel: LoginViewModel) {
    val uiLoginState by loginViewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) {
        loginViewModel.goToOtherScreen.collect {
            navController.navigate(it) {
                popUpTo(Screen.Login.route) {
                    inclusive = true
                }
            }
        }
    }

    LoginContent(
        uiLoginState,
        loginViewModel::eventHandler,
    )


}

@Composable
fun LoginContent(
    uiState: LoginUiState,
    onEvent: (LoginUiEvent) -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    LaunchedEffect(uiState.usernameError, uiState.passwordError, uiState.loginError) {
        val error = uiState.usernameError
            ?: uiState.passwordError
            ?: uiState.loginError

        if (error != null) {
            snackbarHostState.showSnackbar(context.getString(error))
            onEvent(LoginUiEvent.ClearErrorMessages)
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }, modifier = Modifier.fillMaxSize()
    ) { padding ->
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxSize()
                .padding(13.dp)
                .fillMaxSize(),

            ) {

            Text(
                text = stringResource(id = R.string.login_screen_title),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceEvenly,
                modifier = Modifier.fillMaxSize()
            ) {

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceEvenly,
                    modifier = Modifier.height(200.dp)
                ) {

                    TextField(
                        value = uiState.username,
                        onValueChange = { onEvent(LoginUiEvent.OnUsernameChange(it)) },
                        colors = TextFieldDefaults.colors(
                            focusedTextColor = Color(0xFF0099CC),
                            cursorColor = Color(0xFF0099CC),
                            unfocusedTextColor = Color(0xFF0099CC),
                            focusedPlaceholderColor = Color(0xFF0099CC),
                            unfocusedPlaceholderColor = Color(0xFF0099CC),
                            focusedLabelColor = Color(0xFF0099CC),
                            unfocusedLabelColor = Color(0xFF0099CC),
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color(0xFF0099CC),
                            unfocusedIndicatorColor = Color(0xFF0099CC)
                        ),
                        label = { Text(text = stringResource(id = R.string.login_hint)) },
                        singleLine = true
                    )

                    TextField(
                        value = uiState.password,
                        onValueChange = { onEvent(LoginUiEvent.OnPasswordChange(it)) },
                        colors = TextFieldDefaults.colors(
                            focusedTextColor = Color(0xFF0099CC),
                            cursorColor = Color(0xFF0099CC),
                            unfocusedTextColor = Color(0xFF0099CC),
                            focusedPlaceholderColor = Color(0xFF0099CC),
                            unfocusedPlaceholderColor = Color(0xFF0099CC),
                            focusedLabelColor = Color(0xFF0099CC),
                            unfocusedLabelColor = Color(0xFF0099CC),
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color(0xFF0099CC),
                            unfocusedIndicatorColor = Color(0xFF0099CC)

                        ),
                        label = { Text(text = stringResource(id = R.string.password_hint)) },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true
                    )
                }
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {

                    Button(
                        onClick = { onEvent(LoginUiEvent.OnLogin) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF0099CC), contentColor = Color.White
                        ),
                        modifier = Modifier
                    ) {

                        Text(text = stringResource(R.string.login_button))

                    }
                    TextButton(onClick = { onEvent(LoginUiEvent.OnRegisterClick) }) {
                        Text(
                            stringResource(id = R.string.no_account_register),
                            color = Color(0xFF0099CC)
                        )
                    }
                }
            }
        }
    }

}

@Preview(showBackground = true, apiLevel = 33)
@Composable
fun LoginPreview() {
//    LoginScreen()
}