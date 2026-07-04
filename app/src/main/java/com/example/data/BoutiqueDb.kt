package com.example.data

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "cart_items")
data class CartItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val productId: String,
    val quantity: Int,
    val size: String
)

@Entity(tableName = "favorite_items")
data class FavoriteItemEntity(
    @PrimaryKey val productId: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Dao
interface BoutiqueDao {
    // Cart operations
    @Query("SELECT * FROM cart_items")
    fun getCartItemsFlow(): Flow<List<CartItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCartItem(cartItem: CartItemEntity)

    @Query("UPDATE cart_items SET quantity = :quantity WHERE id = :id")
    suspend fun updateCartItemQuantity(id: Int, quantity: Int)

    @Query("DELETE FROM cart_items WHERE id = :id")
    suspend fun deleteCartItem(id: Int)

    @Query("DELETE FROM cart_items WHERE productId = :productId AND size = :size")
    suspend fun deleteCartItemByProductAndSize(productId: String, size: String)

    @Query("DELETE FROM cart_items")
    suspend fun clearCart()

    // Favorites operations
    @Query("SELECT * FROM favorite_items ORDER BY timestamp DESC")
    fun getFavoriteItemsFlow(): Flow<List<FavoriteItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(favoriteItem: FavoriteItemEntity)

    @Query("DELETE FROM favorite_items WHERE productId = :productId")
    suspend fun deleteFavorite(productId: String)

    @Query("SELECT EXISTS(SELECT 1 FROM favorite_items WHERE productId = :productId)")
    suspend fun isFavorite(productId: String): Boolean
}

@Database(entities = [CartItemEntity::class, FavoriteItemEntity::class], version = 1, exportSchema = false)
abstract class BoutiqueDatabase : RoomDatabase() {
    abstract fun boutiqueDao(): BoutiqueDao
}
