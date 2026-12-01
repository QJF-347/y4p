package org.whoismacy.mainconsumapp.data.repository

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import org.whoismacy.mainconsumapp.data.model.CartItem
import org.whoismacy.mainconsumapp.data.model.Product

class CartRepository {
    private val _cartItems = MutableStateFlow<List<CartItem>>(emptyList())
    val cartItems: StateFlow<List<CartItem>> = _cartItems.asStateFlow()

    fun addToCart(product: Product) {
        if (product.stockQuantity <= 0) return
        _cartItems.update { current ->
            val existing = current.find { it.product.id == product.id }
            if (existing != null) {
                current.map {
                    if (it.product.id == product.id) {
                        it.copy(
                            product = product,
                            quantity = if (it.quantity < product.stockQuantity) {
                                it.quantity + 1
                            } else {
                                it.quantity
                            }
                        )
                    } else {
                        it
                    }
                }
            } else {
                current + CartItem(product = product, quantity = 1)
            }
        }
    }

    fun increaseQuantity(item: CartItem) {
        _cartItems.update { current ->
            current.map {
                if (it.product.id == item.product.id) {
                    if (it.quantity < it.product.stockQuantity) {
                        it.copy(quantity = it.quantity + 1)
                    } else {
                        it
                    }
                } else {
                    it
                }
            }
        }
    }

    /**
     * Keeps the cart within the stock reported by the latest product snapshot:
     * quantities above the available stock are reduced, items with no stock left
     * are removed, and each item's cached product is refreshed.
     */
    fun reconcileStock(products: List<Product>) {
        if (products.isEmpty()) return
        val productsById = products.associateBy { it.id }
        _cartItems.update { current ->
            current.mapNotNull { item ->
                val latest = productsById[item.product.id] ?: return@mapNotNull item
                when {
                    latest.stockQuantity <= 0 -> null
                    item.quantity > latest.stockQuantity ->
                        item.copy(product = latest, quantity = latest.stockQuantity)
                    item.product.stockQuantity != latest.stockQuantity ->
                        item.copy(product = latest)
                    else -> item
                }
            }
        }
    }

    /**
     * Sets an item straight to the quantity the cashier typed, clamped to the
     * stock on hand. Used by the editable quantity field, where stepping one at
     * a time to a large number is too slow.
     */
    fun setQuantity(item: CartItem, quantity: Int) {
        _cartItems.update { current ->
            current.map {
                if (it.product.id == item.product.id) {
                    it.copy(quantity = quantity.coerceIn(1, it.product.stockQuantity.coerceAtLeast(1)))
                } else {
                    it
                }
            }
        }
    }

    fun decreaseQuantity(item: CartItem) {
        _cartItems.update { current ->
            current.mapNotNull {
                if (it.product.id == item.product.id) {
                    if (it.quantity > 1) it.copy(quantity = it.quantity - 1) else null
                } else {
                    it
                }
            }
        }
    }

    fun removeFromCart(item: CartItem) {
        _cartItems.update { current ->
            current.filterNot { it.product.id == item.product.id }
        }
    }

    fun clearCart() {
        _cartItems.value = emptyList()
    }
}