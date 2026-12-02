
package com.exceedog.kingkebab

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.exceedog.kingkebab.data.AuthViewModel
import com.exceedog.kingkebab.data.CartViewModel
import com.exceedog.kingkebab.data.MenuViewModel
import com.exceedog.kingkebab.data.OrderViewModel
import com.exceedog.kingkebab.ui.admin.AdminScreen
import com.exceedog.kingkebab.ui.checkout.CheckoutScreen
import com.exceedog.kingkebab.ui.home.HomeScreen
import com.exceedog.kingkebab.ui.location.LocationScreen
import com.exceedog.kingkebab.ui.login.ForgotPasswordScreen
import com.exceedog.kingkebab.ui.login.LoginScreen
import com.exceedog.kingkebab.ui.login.ResetPasswordScreen
import com.exceedog.kingkebab.ui.login.SignUpScreen
import com.exceedog.kingkebab.ui.login.VerificationScreen
import com.exceedog.kingkebab.ui.onboarding.OnboardingScreen
import com.exceedog.kingkebab.ui.payment.PaymentScreen
import com.exceedog.kingkebab.ui.splash.SplashScreen
import com.exceedog.kingkebab.ui.theme.KingKebabTheme
import kotlinx.coroutines.delay

object Routes {
    const val SPLASH = "splash"
    const val ONBOARDING = "onboarding"
    const val LOGIN = "login"
    const val SIGNUP = "signup"
    const val FORGOT = "forgot"
    const val RESET = "reset"
    const val LOCATION = "location"
    const val HOME = "home"
    const val CHECKOUT = "checkout"
    const val ADMIN = "admin"
    const val PAYMENT = "payment"

    const val VERIFICATION = "verification?email={email}&from={from}"

    fun verification(email: String, from: String) =
        "verification?email=${Uri.encode(email)}&from=$from"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            KingKebabTheme {
                AppNavigation()
            }
        }
    }
}

@Composable
fun AppNavigation(
    navController: NavHostController = rememberNavController(),
    vm: AuthViewModel = viewModel(),
    cartVm: CartViewModel = viewModel(),
    orderVm: OrderViewModel = viewModel(),
    menuVm: MenuViewModel = viewModel()
) {
    LaunchedEffect(Unit) {
        menuVm.muat()
    }

    // Memuat pesanan berdasarkan role pengguna
    LaunchedEffect(vm.token) {
        when {
            vm.token.isBlank() -> orderVm.reset()
            vm.userRole == "admin" -> orderVm.muatSemua()
            else -> orderVm.muat()
        }
    }

    LaunchedEffect(orderVm.urlBayar) {
        if (orderVm.urlBayar != null) navController.navigate(Routes.PAYMENT)
    }

    // Pesan error dihapus otomatis setiap pindah layar
    DisposableEffect(navController) {
        val listener =
            NavController.OnDestinationChangedListener { _, _, _ ->
                vm.clearError()
            }

        navController.addOnDestinationChangedListener(listener)

        onDispose {
            navController.removeOnDestinationChangedListener(listener)
        }
    }

    NavHost(
        navController = navController,
        startDestination = Routes.SPLASH
    ) {

        composable(Routes.SPLASH) {
            LaunchedEffect(Unit) {
                delay(2000)

                navController.navigate(Routes.ONBOARDING) {
                    popUpTo(Routes.SPLASH) {
                        inclusive = true
                    }
                }
            }

            SplashScreen()
        }

        composable(Routes.ONBOARDING) {
            OnboardingScreen(
                onFinish = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.ONBOARDING) {
                            inclusive = true
                        }
                    }
                }
            )
        }

        composable(Routes.LOGIN) {
            LoginScreen(
                isLoading = vm.isLoading,
                errorMessage = vm.error,

                onLogin = { email, password ->
                    android.util.Log.d("LOGIN", "role = ${vm.userRole}")

                    vm.login(email, password) {
                        val tujuan = when {
                            vm.userRole == "admin" -> Routes.ADMIN
                            vm.alamat.isBlank() -> Routes.LOCATION
                            else -> Routes.HOME
                        }

                        navController.navigate(tujuan) {
                            popUpTo(Routes.LOGIN) {
                                inclusive = true
                            }
                        }
                    }
                },

                onSignUp = {
                    navController.navigate(Routes.SIGNUP)
                },

                onForgotPassword = {
                    navController.navigate(Routes.FORGOT)
                }
            )
        }

        composable(Routes.SIGNUP) {
            SignUpScreen(
                isLoading = vm.isLoading,
                errorMessage = vm.error,

                onBack = {
                    navController.popBackStack()
                },

                onLogin = {
                    navController.popBackStack()
                },

                onSignUp = { nama, email, password ->
                    vm.register(nama, email, password) {
                        navController.navigate(
                            Routes.verification(email, "signup")
                        )
                    }
                }
            )
        }

        composable(Routes.FORGOT) {
            ForgotPasswordScreen(
                isLoading = vm.isLoading,
                errorMessage = vm.error,

                onBack = {
                    navController.popBackStack()
                },

                onSendCode = { email ->
                    vm.forgotPassword(email) {
                        navController.navigate(
                            Routes.verification(email, "forgot")
                        )
                    }
                }
            )
        }

        composable(
            route = Routes.VERIFICATION,
            arguments = listOf(
                navArgument("email") {
                    type = NavType.StringType
                    defaultValue = ""
                },
                navArgument("from") {
                    type = NavType.StringType
                    defaultValue = "forgot"
                }
            )
        ) { entry ->

            val email = entry.arguments?.getString("email").orEmpty()
            val from = entry.arguments?.getString("from").orEmpty()

            VerificationScreen(
                email = email,
                isLoading = vm.isLoading,
                errorMessage = vm.error,

                onBack = {
                    navController.popBackStack()
                },

                onVerify = { kode ->
                    vm.verifyOtp(kode, from) {
                        if (from == "signup") {
                            navController.popBackStack(
                                Routes.LOGIN,
                                inclusive = false
                            )
                        } else {
                            navController.navigate(Routes.RESET)
                        }
                    }
                },

                onResend = {
                    vm.resendOtp(from)
                }
            )
        }

        composable(Routes.RESET) {
            ResetPasswordScreen(
                isLoading = vm.isLoading,
                errorMessage = vm.error,

                onBack = {
                    navController.popBackStack()
                },

                onSave = { newPassword ->
                    vm.resetPassword(newPassword) {
                        navController.popBackStack(
                            Routes.LOGIN,
                            inclusive = false
                        )
                    }
                }
            )
        }

        composable(Routes.LOCATION) {
            LocationScreen(
                onConfirm = { alamat, _, _ ->
                    vm.simpanAlamat(alamat)

                    if (navController.previousBackStackEntry != null) {
                        navController.popBackStack()
                    } else {
                        navController.navigate(Routes.HOME) {
                            popUpTo(Routes.LOCATION) {
                                inclusive = true
                            }
                        }
                    }
                }
            )
        }

        composable(Routes.HOME) {
            HomeScreen(
                userName = vm.userName,
                tipe = cartVm.tipe,
                alamat = vm.alamat,
                cart = cartVm.items,

                onTipeChange = {
                    cartVm.pilihTipe(it)
                },

                onChangeAddress = {
                    navController.navigate(Routes.LOCATION)
                },

                onTambah = {
                    cartVm.tambah(it)
                },

                onKurang = {
                    cartVm.kurang(it)
                },

                onCartClick = {
                    navController.navigate(Routes.CHECKOUT)
                },

                onMenuClick = {
                    /* TODO: halaman Detail Menu */
                },

                pesanan = orderVm.daftarPesanan.filter {
                    it.emailPemesan.equals(
                        vm.userEmail,
                        ignoreCase = true
                    )
                },

                onBatal = {
                    orderVm.batalkan(it)
                },

                onLanjutStatus = {
                    orderVm.lanjutStatus(it)
                },

                onReview = { id, rating, komentar ->
                    orderVm.beriReview(id, rating, komentar)
                },

                onBayar = { orderVm.bukaBayar(it) },

                userEmail = vm.userEmail,
                userHp = vm.userHp,

                onUbahProfil = { nama, hp ->
                    vm.ubahProfil(nama, hp)
                },

                onKeluar = {
                    vm.keluar()
                    cartVm.kosongkan()

                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.HOME) {
                            inclusive = true
                        }
                    }
                },

                menuLoading = menuVm.isLoading,
                menuError = menuVm.error,

                onRetry = {
                    menuVm.muat()
                }
            )
        }

        // HALAMAN ADMIN
        composable(Routes.ADMIN) {
            AdminScreen(
                pesanan = orderVm.daftarPesanan,
                error = orderVm.error,

                onTutupError = {
                    orderVm.clearError()
                },

                onRefresh = {
                    orderVm.muatSemua()
                },

                onLanjutStatus = {
                    orderVm.lanjutStatus(it)
                },

                onBatal = {
                    orderVm.batalkanAdmin(it)
                },

                onLunas = {
                    orderVm.tandaiLunas(it)
                },

                onUbahMenu = { id, harga, stok, tersedia ->
                    menuVm.ubah(id, harga, stok, tersedia)
                },

                onKeluar = {
                    vm.keluar()

                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.ADMIN) {
                            inclusive = true
                        }
                    }
                }
            )
        }

        composable(Routes.CHECKOUT) {
            CheckoutScreen(
                cart = cartVm.items,
                tipe = cartVm.tipe,
                alamat = vm.alamat,
                catatan = cartVm.catatan,

                isLoading = orderVm.isLoading,
                errorMessage = orderVm.error,
                sukses = orderVm.sukses,

                onBack = {
                    orderVm.clearError()
                    navController.popBackStack()
                },

                onTipeChange = {
                    cartVm.pilihTipe(it)
                },

                onPilihAlamat = {
                    navController.navigate(Routes.LOCATION)
                },

                onBuat = { metode, _ ->
                    orderVm.buat(
                        cart = cartVm.items.toMap(),
                        tipe = cartVm.tipe,
                        alamat = vm.alamat,
                        catatan = cartVm.catatan,
                        metode = metode,
                        onBerhasil = {
                            menuVm.muat()
                            if (metode == "online") cartVm.kosongkan()
                        }
                    )
                },

                onSelesai = {
                    orderVm.tutupSukses()
                    cartVm.kosongkan()

                    navController.popBackStack(
                        Routes.HOME,
                        inclusive = false
                    )
                }
            )
        }

        composable(Routes.PAYMENT) {
            PaymentScreen(
                url = orderVm.urlBayar ?: "",
                onTutup = {
                    orderVm.tutupBayar()
                    orderVm.muat()
                    menuVm.muat()
                    navController.popBackStack(Routes.HOME, inclusive = false)
                }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SplashScreenPreview() {
    KingKebabTheme {
        SplashScreen()
    }
}
