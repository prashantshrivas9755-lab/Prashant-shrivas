package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.BoutiqueRepository
import com.example.data.CartItemEntity
import com.example.data.FavoriteItemEntity
import com.example.data.Product
import com.example.data.ProductCatalog
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface CheckoutState {
    object Idle : CheckoutState
    object Form : CheckoutState
    object Processing : CheckoutState
    data class Success(val orderId: String, val customerName: String) : CheckoutState
}

class BoutiqueViewModel(private val repository: BoutiqueRepository) : ViewModel() {

    // Selected tab: "ALL", "KURTIS", "SAREES", "STORY", "FAVORITES"
    private val _selectedTab = MutableStateFlow("ALL")
    val selectedTab: StateFlow<String> = _selectedTab.asStateFlow()

    // Selected Product for detail view
    private val _selectedProductId = MutableStateFlow<String?>(null)
    val selectedProductId: StateFlow<String?> = _selectedProductId.asStateFlow()

    // Search query
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // Checkout state
    private val _checkoutState = MutableStateFlow<CheckoutState>(CheckoutState.Idle)
    val checkoutState: StateFlow<CheckoutState> = _checkoutState.asStateFlow()

    // Cart items from Room
    val cartItems: StateFlow<List<CartItemEntity>> = repository.cartItems
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Favorite items from Room
    val favoriteItems: StateFlow<List<FavoriteItemEntity>> = repository.favoriteItems
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Filtered products list
    val filteredProducts: StateFlow<List<Product>> = combine(
        _selectedTab,
        _searchQuery
    ) { tab, query ->
        var list = ProductCatalog.items
        if (tab == "KURTIS") {
            list = list.filter { it.category == "Kurtis" }
        } else if (tab == "SAREES") {
            list = list.filter { it.category == "Sarees" }
        }
        
        if (query.isNotBlank()) {
            list = list.filter {
                it.name.contains(query, ignoreCase = true) ||
                it.description.contains(query, ignoreCase = true) ||
                it.fabric.contains(query, ignoreCase = true) ||
                it.craftsmanship.contains(query, ignoreCase = true)
            }
        }
        list
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ProductCatalog.items
    )

    fun selectTab(tab: String) {
        _selectedTab.value = tab
        _selectedProductId.value = null // Reset product detail when switching main views
        _searchQuery.value = "" // Reset search
    }

    fun selectProduct(productId: String?) {
        _selectedProductId.value = productId
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun addToCart(productId: String, size: String, quantity: Int = 1) {
        viewModelScope.launch {
            // Check if item with same product ID and size already exists
            val existing = cartItems.value.find { it.productId == productId && it.size == size }
            if (existing != null) {
                repository.updateCartItemQuantity(existing.id, existing.quantity + quantity)
            } else {
                repository.insertCartItem(
                    CartItemEntity(productId = productId, quantity = quantity, size = size)
                )
            }
        }
    }

    fun updateCartQuantity(cartItemId: Int, delta: Int) {
        viewModelScope.launch {
            val item = cartItems.value.find { it.id == cartItemId } ?: return@launch
            val newQty = item.quantity + delta
            repository.updateCartItemQuantity(cartItemId, newQty)
        }
    }

    fun removeFromCart(cartItemId: Int) {
        viewModelScope.launch {
            repository.removeFromCart(cartItemId)
        }
    }

    fun toggleFavorite(productId: String) {
        viewModelScope.launch {
            val isFav = favoriteItems.value.any { it.productId == productId }
            if (isFav) {
                repository.removeFavorite(productId)
            } else {
                repository.addFavorite(productId)
            }
        }
    }

    fun startCheckout() {
        _checkoutState.value = CheckoutState.Form
    }

    fun cancelCheckout() {
        _checkoutState.value = CheckoutState.Idle
    }

    fun placeOrder(name: String, email: String, address: String, phone: String) {
        viewModelScope.launch {
            _checkoutState.value = CheckoutState.Processing
            
            // Simulate short network delay for boutique look & feel
            kotlinx.coroutines.delay(1800)
            
            val generatedOrderId = "SHR-${(100000..999999).random()}"
            _checkoutState.value = CheckoutState.Success(generatedOrderId, name)
            
            // Clear cart upon successful order
            repository.clearCart()
        }
    }

    fun resetCheckout() {
        _checkoutState.value = CheckoutState.Idle
        _selectedTab.value = "ALL"
    }
}

class BoutiqueViewModelFactory(private val repository: BoutiqueRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(BoutiqueViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return BoutiqueViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
