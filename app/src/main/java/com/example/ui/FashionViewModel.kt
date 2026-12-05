package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.FashionData
import com.example.data.FashionRepository
import com.example.data.model.CategorySummary
import com.example.data.model.ColorOption
import com.example.data.model.Product
import com.example.data.model.UiState
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed class Screen {
  data object Home : Screen()
  data object Catalog : Screen()
  data class ProductDetail(val product: Product) : Screen()
  data object AdminLogin : Screen()
  data object AdminDashboard : Screen()
}

enum class SortOption(val title: String) {
  NEWEST("Terbaru"),
  POPULAR("Paling Populer"),
  RATING("Rating Tertinggi"),
  PRICE_LOW("Harga Terendah"),
  PRICE_HIGH("Harga Tertinggi")
}

class FashionViewModel(
  private val repository: FashionRepository
) : ViewModel() {

  private companion object {
    const val TAG = "FashionViewModel"
    const val STOP_TIMEOUT_MILLIS = 5000L
  }

  private val _screenStack = MutableStateFlow<List<Screen>>(listOf(Screen.Home))
  val currentScreen: StateFlow<Screen> = _screenStack
    .map { it.lastOrNull() ?: Screen.Home }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), Screen.Home)

  private val _selectedCategory = MutableStateFlow("Semua")
  val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

  private val _searchQuery = MutableStateFlow("")
  val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

  private val _selectedSort = MutableStateFlow(SortOption.NEWEST)
  val selectedSort: StateFlow<SortOption> = _selectedSort.asStateFlow()

  private val _selectedProduct = MutableStateFlow<Product?>(null)
  val selectedProduct: StateFlow<Product?> = _selectedProduct.asStateFlow()

  private val _selectedColor = MutableStateFlow<ColorOption?>(null)
  val selectedColor: StateFlow<ColorOption?> = _selectedColor.asStateFlow()

  private val _selectedSize = MutableStateFlow("M")
  val selectedSize: StateFlow<String> = _selectedSize.asStateFlow()

  private val _showSizeGuideDialog = MutableStateFlow(false)
  val showSizeGuideDialog: StateFlow<Boolean> = _showSizeGuideDialog.asStateFlow()

  private val _isAdminPinVerified = MutableStateFlow(false)
  val isAdminPinVerified: StateFlow<Boolean> = _isAdminPinVerified.asStateFlow()

  // Two-tier Flow error handling for real-time Firestore collection observation
  val productsState: StateFlow<UiState<List<Product>>> = repository.observeProducts()
    .map<List<Product>, UiState<List<Product>>> { list ->
      UiState.Success(list.sortedByDescending { it.createdAt ?: Timestamp(0, 0) })
    }
    .catch { error ->
      val firestoreError = generateSequence(error) { it.cause }
        .filterIsInstance<FirebaseFirestoreException>()
        .firstOrNull()
      if (firestoreError == null && error is CancellationException) throw error
      val rootError = firestoreError ?: error
      Log.w(TAG, "Error observing products", rootError)
      emit(UiState.Error(rootError.localizedMessage ?: "Gagal memuat koleksi dari Firestore"))
    }
    .stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
      initialValue = UiState.Loading
    )

  val products: StateFlow<List<Product>> = productsState
    .map { state -> (state as? UiState.Success)?.data ?: emptyList() }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())

  val categorySummaries: StateFlow<List<CategorySummary>> = products
    .map { productList ->
      FashionData.productCategories.map { category ->
        CategorySummary(
          name = category,
          description = FashionData.categoryDescriptions[category]
            ?: "Koleksi busana wanita eksklusif Elegan Women by NORANISA",
          itemCount = productList.count { it.category.equals(category, ignoreCase = true) }
        )
      }
    }
    .stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
      initialValue = FashionData.productCategories.map { category ->
        CategorySummary(
          name = category,
          description = FashionData.categoryDescriptions[category] ?: "",
          itemCount = 0
        )
      }
    )

  val filteredProducts: StateFlow<List<Product>> = combine(
    products,
    _selectedCategory,
    _searchQuery,
    _selectedSort
  ) { list, category, query, sort ->
    var result = list

    if (category != "Semua") {
      result = result.filter { it.category.equals(category, ignoreCase = true) }
    }

    if (query.isNotBlank()) {
      val trimmed = query.trim().lowercase()
      result = result.filter {
        it.name.lowercase().contains(trimmed) ||
          it.brand.lowercase().contains(trimmed) ||
          it.material.lowercase().contains(trimmed) ||
          it.category.lowercase().contains(trimmed) ||
          it.description.lowercase().contains(trimmed)
      }
    }

    when (sort) {
      SortOption.NEWEST -> result.sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
      SortOption.POPULAR -> result.sortedByDescending { it.soldCount }
      SortOption.RATING -> result.sortedByDescending { it.rating }
      SortOption.PRICE_LOW -> result.sortedBy { it.price }
      SortOption.PRICE_HIGH -> result.sortedByDescending { it.price }
    }
  }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())

  fun navigateTo(screen: Screen) {
    val current = _screenStack.value.toMutableList()
    if (screen is Screen.Home) {
      _screenStack.value = listOf(Screen.Home)
      return
    }
    if (screen is Screen.Catalog) {
      _screenStack.value = listOf(Screen.Home, Screen.Catalog)
      return
    }
    if (current.lastOrNull() != screen) {
      current.add(screen)
      _screenStack.value = current
    }
  }

  fun openCatalogWithCategory(category: String) {
    _selectedCategory.value = category
    navigateTo(Screen.Catalog)
  }

  fun navigateBack(): Boolean {
    val current = _screenStack.value.toMutableList()
    if (current.size > 1) {
      current.removeAt(current.size - 1)
      _screenStack.value = current
      return true
    }
    return false
  }

  fun selectProduct(product: Product) {
    _selectedProduct.value = product
    _selectedColor.value = product.colors.firstOrNull() ?: ColorOption("Rose Blush", 0xFFE8B4B8L)
    _selectedSize.value = product.sizes.firstOrNull() ?: "M"
    navigateTo(Screen.ProductDetail(product))
  }

  fun setCategory(category: String) {
    _selectedCategory.value = category
  }

  fun setSearchQuery(query: String) {
    _searchQuery.value = query
  }

  fun setSortOption(sort: SortOption) {
    _selectedSort.value = sort
  }

  fun setColor(color: ColorOption) {
    _selectedColor.value = color
  }

  fun setSize(size: String) {
    _selectedSize.value = size
  }

  fun toggleSizeGuide(show: Boolean) {
    _showSizeGuideDialog.value = show
  }

  fun verifyAdminPin(pin: String): Boolean {
    val valid = repository.verifyAdminPin(pin)
    _isAdminPinVerified.value = valid
    return valid
  }

  fun syncAdminUserProfile(displayName: String, email: String) {
    viewModelScope.launch {
      repository.saveUserProfile(
        displayName = displayName,
        email = email,
        role = "admin"
      )
    }
  }

  fun clearAdminSession() {
    _isAdminPinVerified.value = false
    navigateTo(Screen.Home)
  }

  fun uploadProduct(
    product: Product,
    onSuccess: () -> Unit = {},
    onError: (String) -> Unit = {}
  ) {
    viewModelScope.launch {
      val result = repository.uploadProduct(product)
      result.fold(
        onSuccess = { onSuccess() },
        onFailure = { err -> onError(err.localizedMessage ?: "Gagal mengunggah busana ke Firestore") }
      )
    }
  }

  fun deleteProduct(
    productId: String,
    onSuccess: () -> Unit = {},
    onError: (String) -> Unit = {}
  ) {
    viewModelScope.launch {
      val result = repository.deleteProduct(productId)
      result.fold(
        onSuccess = { onSuccess() },
        onFailure = { err -> onError(err.localizedMessage ?: "Gagal menghapus busana") }
      )
    }
  }

  fun uploadPresetProduct(
    preset: Product,
    onSuccess: () -> Unit = {},
    onError: (String) -> Unit = {}
  ) {
    uploadProduct(preset, onSuccess, onError)
  }
}
