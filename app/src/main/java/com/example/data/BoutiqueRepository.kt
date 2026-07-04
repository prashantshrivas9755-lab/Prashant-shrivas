package com.example.data

import kotlinx.coroutines.flow.Flow

class BoutiqueRepository(private val boutiqueDao: BoutiqueDao) {
    val cartItems: Flow<List<CartItemEntity>> = boutiqueDao.getCartItemsFlow()
    val favoriteItems: Flow<List<FavoriteItemEntity>> = boutiqueDao.getFavoriteItemsFlow()

    suspend fun insertCartItem(cartItem: CartItemEntity) {
        boutiqueDao.insertCartItem(cartItem)
    }

    suspend fun updateCartItemQuantity(id: Int, quantity: Int) {
        if (quantity <= 0) {
            boutiqueDao.deleteCartItem(id)
        } else {
            boutiqueDao.updateCartItemQuantity(id, quantity)
        }
    }

    suspend fun removeFromCart(id: Int) {
        boutiqueDao.deleteCartItem(id)
    }

    suspend fun removeFromCartByProductAndSize(productId: String, size: String) {
        boutiqueDao.deleteCartItemByProductAndSize(productId, size)
    }

    suspend fun clearCart() {
        boutiqueDao.clearCart()
    }

    suspend fun addFavorite(productId: String) {
        boutiqueDao.insertFavorite(FavoriteItemEntity(productId = productId))
    }

    suspend fun removeFavorite(productId: String) {
        boutiqueDao.deleteFavorite(productId)
    }

    suspend fun isFavorite(productId: String): Boolean {
        return boutiqueDao.isFavorite(productId)
    }
}
