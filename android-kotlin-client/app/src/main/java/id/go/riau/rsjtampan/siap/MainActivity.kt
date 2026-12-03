package id.go.riau.rsjtampan.siap

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import id.go.riau.rsjtampan.siap.data.local.TokenManager
import id.go.riau.rsjtampan.siap.data.remote.RetrofitClient
import id.go.riau.rsjtampan.siap.data.repository.SiapRepository
import id.go.riau.rsjtampan.siap.ui.login.LoginScreen
import id.go.riau.rsjtampan.siap.ui.login.LoginViewModel
import id.go.riau.rsjtampan.siap.ui.presensi.PresensiScreen
import id.go.riau.rsjtampan.siap.ui.presensi.PresensiViewModel
import id.go.riau.rsjtampan.siap.ui.theme.SiapTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val tokenManager = TokenManager(applicationContext)
        val apiService = RetrofitClient.createApiService(tokenManager)
        val repository = SiapRepository(apiService, tokenManager)

        setContent {
            SiapTheme {
                var isLoggedIn by remember { mutableStateOf(tokenManager.isLoggedIn()) }

                if (!isLoggedIn) {
                    val loginViewModel: LoginViewModel = viewModel(
                        factory = LoginViewModel.Factory(repository)
                    )
                    LoginScreen(
                        viewModel = loginViewModel,
                        onLoginSuccess = { isLoggedIn = true }
                    )
                } else {
                    val presensiViewModel: PresensiViewModel = viewModel(
                        factory = PresensiViewModel.Factory(repository)
                    )
                    PresensiScreen(
                        viewModel = presensiViewModel,
                        onNavigateToPdt = {
                            // Navigasi ke layar PDT sesuai router Anda
                        }
                    )
                }
            }
        }
    }
}
