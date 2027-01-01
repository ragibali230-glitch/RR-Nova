package com.example.trenzo

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class TrenzoTab { HOME, CATEGORIES, ORDERS, ADMIN }
enum class AdminSubTab { ORDERS, PRODUCTS, CATEGORIES, SETTINGS }

data class TrenzoUiState(
  val products: List<TrenzoProduct> = emptyList(),
  val categories: List<String> = emptyList(),
  val orders: List<TrenzoOrder> = emptyList(),
  val enquiries: List<BulkEnquiry> = emptyList(),
  val settings: StoreSettings = StoreSettings(),
  val userProfile: UserProfile? = null,
  val activeTab: TrenzoTab = TrenzoTab.HOME,
  val adminSubTab: AdminSubTab = AdminSubTab.ORDERS,
  val selectedCategory: String = "All",
  val searchQuery: String = "",
  val demoAdminEnabled: Boolean = false,
  val wishlistIds: Set<String> = emptySet(),
  val cartItems: List<CartItem> = emptyList(),
  val toastMessage: String? = null
) {
  val isAdminAuthorized: Boolean
    get() {
      if (demoAdminEnabled) return true
      val u = userProfile ?: return false
      if (u.role.equals("admin", ignoreCase = true)) return true
      return settings.adminEmail.isNotBlank() &&
        u.email.isNotBlank() &&
        u.email.equals(settings.adminEmail, ignoreCase = true)
    }

  val pendingOrdersCount: Int
    get() = orders.count { it.status == "Awaiting Bank Match" || it.status == "Pending Verification" }
  val verifiedRevenue: Int
    get() = orders
      .filter { it.status != "Rejected" && it.status != "Awaiting Bank Match" && it.status != "Pending Verification" }
      .sumOf { it.price }
  val outOfStockCount: Int get() = products.count { !it.inStock }
  val wishlistCount: Int get() = wishlistIds.count { id -> products.any { it.id == id } }
  val cartCount: Int get() = cartItems.sumOf { it.qty }
}

class TrenzoViewModel(application: Application) : AndroidViewModel(application) {
  private val repo = TrenzoRepository(application.applicationContext)

  private val _uiState = MutableStateFlow(
    TrenzoUiState(
      products = repo.loadProducts(),
      categories = repo.loadCategories(),
      orders = repo.loadOrders(),
      enquiries = repo.loadEnquiries(),
      settings = repo.loadSettings(),
      userProfile = repo.loadUserProfile(),
      demoAdminEnabled = repo.isDemoAdmin(),
      wishlistIds = repo.loadWishlistIds(),
      cartItems = repo.loadCartItems()
    )
  )
  val uiState: StateFlow<TrenzoUiState> = _uiState.asStateFlow()

  fun setTab(tab: TrenzoTab) {
    if (tab == TrenzoTab.ADMIN && !_uiState.value.isAdminAuthorized) return
    _uiState.update { it.copy(activeTab = tab) }
  }

  fun setAdminSubTab(tab: AdminSubTab) { _uiState.update { it.copy(adminSubTab = tab) } }
  fun setCategory(category: String) { _uiState.update { it.copy(selectedCategory = category) } }
  fun setSearchQuery(query: String) { _uiState.update { it.copy(searchQuery = query) } }
  fun clearToast() { _uiState.update { it.copy(toastMessage = null) } }
  fun showToast(message: String) { _uiState.update { it.copy(toastMessage = message) } }

  fun saveUserProfile(profile: UserProfile) {
    repo.saveUserProfile(profile)
    _uiState.update {
      it.copy(
        userProfile = profile,
        toastMessage = "Profile saved! Shown in My Orders."
      )
    }
  }

  fun setDemoAdmin(enabled: Boolean) {
    repo.setDemoAdmin(enabled)
    _uiState.update { current ->
      val nextAllowed = enabled || current.copy(demoAdminEnabled = false).isAdminAuthorized
      val nextTab = if (!nextAllowed && current.activeTab == TrenzoTab.ADMIN) TrenzoTab.HOME else current.activeTab
      current.copy(
        demoAdminEnabled = enabled,
        activeTab = nextTab,
        toastMessage = if (enabled) "Admin dashboard unlocked." else "Admin tab hidden."
      )
    }
  }

  fun addCategory(name: String) {
    val clean = name.trim()
    if (clean.isEmpty()) return
    val current = _uiState.value.categories
    if (current.any { it.equals(clean, ignoreCase = true) }) {
      showToast("Category already exists.")
      return
    }
    val updated = current + clean
    repo.saveCategories(updated)
    _uiState.update { it.copy(categories = updated, toastMessage = "Category \"$clean\" added!") }
  }

  fun removeCategory(name: String) {
    val updated = _uiState.value.categories.filterNot { it == name }
    repo.saveCategories(updated)
    _uiState.update { it.copy(categories = updated, toastMessage = "Removed \"$name\".") }
  }

  fun placeOrder(
    product: TrenzoProduct,
    size: String,
    customerName: String,
    mobile: String,
    address: String,
    payerBank: String,
    paymentMode: String = "UPI Intent",
    utr: String = "",
    screenshotBase64: String = ""
  ): TrenzoOrder {
    val updatedProfile = (_uiState.value.userProfile ?: UserProfile()).copy(
      fullName = customerName.trim(),
      mobile = mobile.trim(),
      address = address.trim()
    )
    repo.saveUserProfile(updatedProfile)

    val currentOrders = _uiState.value.orders
    val order = TrenzoOrder(
      orderId = repo.nextOrderId(currentOrders),
      productId = product.id,
      productCode = product.code,
      productTitle = product.title,
      productImage = product.image,
      size = size,
      price = product.price,
      customerName = customerName.trim(),
      mobile = mobile.trim(),
      address = address.trim(),
      payerBank = payerBank.trim(),
      paymentMode = paymentMode,
      utr = utr.trim(),
      screenshotBase64 = screenshotBase64,
      status = "Awaiting Bank Match"
    )
    val updated = listOf(order) + currentOrders
    repo.saveOrders(updated)
    _uiState.update { it.copy(orders = updated, userProfile = updatedProfile) }
    return order
  }

  fun buildUpiIntentUrl(amount: Int, note: String = ""): String {
    val s = _uiState.value.settings
    val pa = android.net.Uri.encode(s.upiId.trim())
    val pn = android.net.Uri.encode(s.storeName.trim().ifBlank { "RR Nova" })
    val tn = if (note.isNotBlank()) "&tn=${android.net.Uri.encode(note)}" else ""
    return "upi://pay?pa=$pa&pn=$pn&am=$amount&cu=INR$tn"
  }

  fun buildWhatsappUrl(order: TrenzoOrder): String? {
    val s = _uiState.value.settings
    if (!s.whatsappEnabled) return null
    val num = s.activeWhatsappNumber()
    if (num.length < 10) return null
    val fullPhone = if (num.length == 10) "91$num" else num
    val msg = buildString {
      append("Hi ${s.storeName}, I just placed an order!\n")
      append("Order ID: ${order.orderId}\n")
      append("Name: ${order.customerName}\n")
      append("Item: ${order.productTitle} (Size ${order.size})\n")
      append("Amount: ₹${order.price}\n")
      if (order.payerBank.isNotBlank()) append("Payer/Bank: ${order.payerBank}\n")
      append("Sending payment screenshot for quick verification.")
    }
    return "https://wa.me/$fullPhone?text=${android.net.Uri.encode(msg)}"
  }

  fun submitEnquiry(name: String, phone: String, qty: Int, category: String, notes: String) {
    val enquiry = BulkEnquiry(
      id = "ENQ-${System.currentTimeMillis().toString().takeLast(5)}",
      name = name.trim(),
      phone = phone.trim(),
      qty = qty.coerceAtLeast(10),
      category = category,
      notes = notes.trim()
    )
    val updated = listOf(enquiry) + _uiState.value.enquiries
    repo.saveEnquiries(updated)
    _uiState.update { it.copy(enquiries = updated, toastMessage = "Enquiry ${enquiry.id} received!") }
  }

  fun setOrderStatus(orderId: String, status: String, reason: String = "") {
    updateOrder(orderId) { it.copy(status = status, rejectionNote = if (status == "Rejected") reason else "") }
    showToast("$orderId marked $status!")
  }

  fun updateOrderTracking(orderId: String, courier: String, trackingId: String, trackingUrl: String) {
    updateOrder(orderId) {
      it.copy(courier = courier.trim(), trackingId = trackingId.trim(), trackingUrl = trackingUrl.trim())
    }
    showToast("Tracking saved for $orderId!")
  }

  private fun updateOrder(orderId: String, transform: (TrenzoOrder) -> TrenzoOrder) {
    val updated = _uiState.value.orders.map { if (it.orderId == orderId) transform(it) else it }
    repo.saveOrders(updated)
    _uiState.update { it.copy(orders = updated) }
  }

  fun saveProduct(product: TrenzoProduct, isEdit: Boolean) {
    val current = _uiState.value.products
    val updated = if (isEdit) current.map { if (it.id == product.id) product else it } else listOf(product) + current
    repo.saveProducts(updated)
    _uiState.update { it.copy(products = updated, toastMessage = "${product.code} saved!") }
  }

  fun toggleProductStock(productId: String) {
    val updated = _uiState.value.products.map { if (it.id == productId) it.copy(inStock = !it.inStock) else it }
    repo.saveProducts(updated)
    val toggled = updated.find { it.id == productId }
    _uiState.update {
      it.copy(products = updated, toastMessage = "${toggled?.code ?: "Item"} marked ${if (toggled?.inStock == true) "In Stock" else "Out of Stock"}.")
    }
  }

  fun deleteProduct(productId: String) {
    val target = _uiState.value.products.find { it.id == productId }
    val updated = _uiState.value.products.filterNot { it.id == productId }
    repo.saveProducts(updated)
    _uiState.update { it.copy(products = updated, toastMessage = "${target?.code ?: "Item"} deleted.") }
  }

  fun saveSettings(settings: StoreSettings) {
    repo.saveSettings(settings)
    _uiState.update { it.copy(settings = settings, toastMessage = "Branding & settings updated!") }
  }

  fun toggleWishlist(productId: String) {
    val current = _uiState.value.wishlistIds
    val added = !current.contains(productId)
    val updated = if (added) current + productId else current - productId
    repo.saveWishlistIds(updated)
    _uiState.update {
      it.copy(
        wishlistIds = updated,
        toastMessage = if (added) "Saved to Wishlist." else "Removed from Wishlist."
      )
    }
  }

  fun addToCart(product: TrenzoProduct, size: String) {
    val current = _uiState.value.cartItems.toMutableList()
    val idx = current.indexOfFirst { it.productId == product.id && it.size == size }
    if (idx >= 0) {
      current[idx] = current[idx].copy(qty = (current[idx].qty + 1).coerceAtMost(20))
    } else {
      current.add(CartItem(productId = product.id, size = size, qty = 1))
    }
    repo.saveCartItems(current)
    _uiState.update { it.copy(cartItems = current, toastMessage = "Added ${product.code} ($size) to Bag.") }
  }

  fun updateCartQty(index: Int, delta: Int) {
    val current = _uiState.value.cartItems.toMutableList()
    if (index !in current.indices) return
    val nextQty = current[index].qty + delta
    if (nextQty <= 0) current.removeAt(index) else current[index] = current[index].copy(qty = nextQty.coerceAtMost(20))
    repo.saveCartItems(current)
    _uiState.update { it.copy(cartItems = current) }
  }

  fun removeCartItem(index: Int) {
    val current = _uiState.value.cartItems.toMutableList()
    if (index !in current.indices) return
    current.removeAt(index)
    repo.saveCartItems(current)
    _uiState.update { it.copy(cartItems = current, toastMessage = "Removed item from Bag.") }
  }

  fun clearCart() {
    repo.saveCartItems(emptyList())
    _uiState.update { it.copy(cartItems = emptyList()) }
  }

  fun resetCatalog() {
    val defaultSettings = StoreSettings()
    repo.saveProducts(TrenzoDefaults.products)
    repo.saveCategories(TrenzoDefaults.DEFAULT_CATEGORIES)
    repo.saveSettings(defaultSettings)
    _uiState.update {
      it.copy(
        products = TrenzoDefaults.products,
        categories = TrenzoDefaults.DEFAULT_CATEGORIES,
        settings = defaultSettings,
        toastMessage = "Default RR Nova catalog restored."
      )
    }
  }
}
