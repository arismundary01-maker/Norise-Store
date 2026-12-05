package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.FashionData
import com.example.data.FashionRepository
import com.example.ui.FashionViewModel
import com.example.ui.Screen
import com.example.ui.components.BoutiqueBottomNavigation
import com.example.ui.components.BoutiqueTopBar
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.AdminLoginScreen
import com.example.ui.screens.CatalogScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ProductDetailScreen
import com.example.ui.theme.MyApplicationTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      MyApplicationTheme {
        NoriseStoreApp()
      }
    }
  }
}

@Composable
fun NoriseStoreApp() {
  val viewModel: FashionViewModel = viewModel(
    factory = viewModelFactory {
      initializer {
        val app = checkNotNull(this[APPLICATION_KEY]) {
          "APPLICATION_KEY missing from CreationExtras"
        }
        val databaseId = app.getString(R.string.firestore_database_id)
        val firestore = FirebaseFirestore.getInstance(databaseId)
        FashionViewModel(FashionRepository(firestore))
      }
    }
  )

  val currentScreen by viewModel.currentScreen.collectAsState()

  val canGoBack = currentScreen !is Screen.Home
  BackHandler(enabled = canGoBack) {
    viewModel.navigateBack()
  }

  val isBottomNavVisible = when (currentScreen) {
    is Screen.Home, is Screen.Catalog -> true
    else -> false
  }

  val isTopBarVisible = when (currentScreen) {
    is Screen.Home, is Screen.Catalog -> true
    else -> false
  }

  Scaffold(
    modifier = Modifier.fillMaxSize(),
    topBar = {
      if (isTopBarVisible) {
        val topTitle = when (currentScreen) {
          is Screen.Catalog -> "Katalog Busana"
          else -> FashionData.STORE_NAME
        }
        val topSubtitle = if (currentScreen is Screen.Home) FashionData.STORE_TAGLINE else null

        BoutiqueTopBar(
          title = topTitle,
          subtitle = topSubtitle,
          showSearchAction = currentScreen is Screen.Home,
          onSearchClick = { viewModel.navigateTo(Screen.Catalog) },
          onAdminTrigger = {
            if (viewModel.isAdminPinVerified.value && Firebase.auth.currentUser != null) {
              viewModel.navigateTo(Screen.AdminDashboard)
            } else {
              viewModel.navigateTo(Screen.AdminLogin)
            }
          },
          canNavigateBack = canGoBack,
          onBackClick = { viewModel.navigateBack() }
        )
      }
    },
    bottomBar = {
      if (isBottomNavVisible) {
        BoutiqueBottomNavigation(
          currentScreen = currentScreen,
          onNavigate = { screen -> viewModel.navigateTo(screen) }
        )
      }
    }
  ) { innerPadding ->
    Crossfade(
      targetState = currentScreen,
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding),
      label = "screen_crossfade"
    ) { screen ->
      when (screen) {
        is Screen.Home -> {
          HomeScreen(
            viewModel = viewModel,
            onExploreCatalog = {
              viewModel.setCategory("Semua")
              viewModel.navigateTo(Screen.Catalog)
            },
            onCategoryClick = { category ->
              viewModel.openCatalogWithCategory(category)
            }
          )
        }
        is Screen.Catalog -> {
          CatalogScreen(
            viewModel = viewModel,
            onProductClick = { product -> viewModel.selectProduct(product) }
          )
        }
        is Screen.ProductDetail -> {
          ProductDetailScreen(
            product = screen.product,
            viewModel = viewModel,
            onBack = { viewModel.navigateBack() }
          )
        }
        is Screen.AdminLogin -> {
          AdminLoginScreen(
            viewModel = viewModel,
            onBack = { viewModel.navigateBack() },
            onLoginSuccess = { viewModel.navigateTo(Screen.AdminDashboard) }
          )
        }
        is Screen.AdminDashboard -> {
          AdminDashboardScreen(
            viewModel = viewModel,
            onBack = { viewModel.navigateTo(Screen.Home) },
            onLogout = { viewModel.navigateTo(Screen.Home) }
          )
        }
      }
    }
  }
}
