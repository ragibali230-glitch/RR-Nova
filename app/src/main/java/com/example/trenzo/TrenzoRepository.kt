package com.example.trenzo

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

class TrenzoRepository(context: Context) {
  private val prefs = context.getSharedPreferences("rrnova_store_prefs_v4", Context.MODE_PRIVATE)
  private val legacyV3 = context.getSharedPreferences("rrnova_store_prefs_v3", Context.MODE_PRIVATE)

  fun loadProducts(): List<TrenzoProduct> {
    val raw = prefs.getString(KEY_PRODUCTS, null) ?: return TrenzoDefaults.products
    return runCatching {
      val arr = JSONArray(raw)
      List(arr.length()) { arr.getJSONObject(it).toTrenzoProduct() }
    }.getOrElse { TrenzoDefaults.products }
  }

  fun saveProducts(items: List<TrenzoProduct>) {
    val arr = JSONArray()
    items.forEach { arr.put(it.toJson()) }
    prefs.edit().putString(KEY_PRODUCTS, arr.toString()).apply()
  }

  fun loadCategories(): List<String> {
    val raw = prefs.getString(KEY_CATEGORIES, null) ?: return TrenzoDefaults.DEFAULT_CATEGORIES
    return runCatching {
      val arr = JSONArray(raw)
      List(arr.length()) { arr.getString(it) }
    }.getOrElse { TrenzoDefaults.DEFAULT_CATEGORIES }
  }

  fun saveCategories(items: List<String>) {
    prefs.edit().putString(KEY_CATEGORIES, JSONArray(items).toString()).apply()
  }

  fun loadOrders(): List<TrenzoOrder> {
    val raw = prefs.getString(KEY_ORDERS, null) ?: legacyV3.getString(KEY_ORDERS, null) ?: return emptyList()
    return runCatching {
      val arr = JSONArray(raw)
      List(arr.length()) { arr.getJSONObject(it).toTrenzoOrder() }
    }.getOrElse { emptyList() }
  }

  fun saveOrders(items: List<TrenzoOrder>) {
    val arr = JSONArray()
    items.forEach { arr.put(it.toJson()) }
    prefs.edit().putString(KEY_ORDERS, arr.toString()).apply()
  }

  fun loadEnquiries(): List<BulkEnquiry> {
    val raw = prefs.getString(KEY_ENQUIRIES, null) ?: legacyV3.getString(KEY_ENQUIRIES, null) ?: return emptyList()
    return runCatching {
      val arr = JSONArray(raw)
      List(arr.length()) { arr.getJSONObject(it).toBulkEnquiry() }
    }.getOrElse { emptyList() }
  }

  fun saveEnquiries(items: List<BulkEnquiry>) {
    val arr = JSONArray()
    items.forEach { arr.put(it.toJson()) }
    prefs.edit().putString(KEY_ENQUIRIES, arr.toString()).apply()
  }

  fun loadUserProfile(): UserProfile? {
    val raw = prefs.getString(KEY_USER, null) ?: legacyV3.getString(KEY_USER, null) ?: return null
    return runCatching {
      val obj = JSONObject(raw)
      UserProfile(
        fullName = obj.optString("fullName"),
        mobile = obj.optString("mobile"),
        email = obj.optString("email"),
        address = obj.optString("address"),
        role = obj.optString("role", "customer")
      )
    }.getOrNull()
  }

  fun saveUserProfile(profile: UserProfile?) {
    if (profile == null) {
      prefs.edit().remove(KEY_USER).apply()
      return
    }
    val obj = JSONObject().apply {
      put("fullName", profile.fullName)
      put("mobile", profile.mobile)
      put("email", profile.email)
      put("address", profile.address)
      put("role", profile.role)
    }
    prefs.edit().putString(KEY_USER, obj.toString()).apply()
  }

  fun loadSettings(): StoreSettings {
    val raw = prefs.getString(KEY_SETTINGS, null) ?: return StoreSettings()
    return runCatching {
      val obj = JSONObject(raw)
      val bannerArr = obj.optJSONArray("banners")
      val banners = if (bannerArr != null && bannerArr.length() > 0) {
        List(bannerArr.length()) { bannerArr.getJSONObject(it).toHeroBanner() }
      } else TrenzoDefaults.banners
      StoreSettings(
        storeName = obj.optString("storeName", "RR Nova"),
        tagline = obj.optString("tagline", "by Ragib Rehan"),
        logoUrl = obj.optString("logoUrl", ""),
        logoBase64 = obj.optString("logoBase64", ""),
        upiId = obj.optString("upiId", "rrnova.ragib@upi"),
        qrUrl = obj.optString("qrUrl", "./assets/upi-qr.svg"),
        qrBase64 = obj.optString("qrBase64", ""),
        adminEmail = obj.optString("adminEmail", "ragibali230@gmail.com"),
        whatsappEnabled = obj.optBoolean("whatsappEnabled", false),
        waNum1 = obj.optString("waNum1", ""),
        waNum2 = obj.optString("waNum2", ""),
        waNum3 = obj.optString("waNum3", ""),
        waActiveSlot = obj.optInt("waActiveSlot", 1).coerceIn(1, 3),
        razorpayEnabled = obj.optBoolean("razorpayEnabled", false),
        razorpayKeyId = obj.optString("razorpayKeyId", ""),
        banners = banners
      )
    }.getOrElse { StoreSettings() }
  }

  fun saveSettings(settings: StoreSettings) {
    val arr = JSONArray()
    settings.banners.forEach { arr.put(it.toJson()) }
    val obj = JSONObject().apply {
      put("storeName", settings.storeName)
      put("tagline", settings.tagline)
      put("logoUrl", settings.logoUrl)
      put("logoBase64", settings.logoBase64)
      put("upiId", settings.upiId)
      put("qrUrl", settings.qrUrl)
      put("qrBase64", settings.qrBase64)
      put("adminEmail", settings.adminEmail)
      put("whatsappEnabled", settings.whatsappEnabled)
      put("waNum1", settings.waNum1)
      put("waNum2", settings.waNum2)
      put("waNum3", settings.waNum3)
      put("waActiveSlot", settings.waActiveSlot.coerceIn(1, 3))
      put("razorpayEnabled", settings.razorpayEnabled)
      put("razorpayKeyId", settings.razorpayKeyId)
      put("banners", arr)
    }
    prefs.edit().putString(KEY_SETTINGS, obj.toString()).apply()
  }

  fun isDemoAdmin(): Boolean =
    if (prefs.contains(KEY_DEMO_ADMIN)) prefs.getBoolean(KEY_DEMO_ADMIN, false)
    else legacyV3.getBoolean(KEY_DEMO_ADMIN, false)

  fun setDemoAdmin(enabled: Boolean) {
    prefs.edit().putBoolean(KEY_DEMO_ADMIN, enabled).apply()
  }

  fun loadWishlistIds(): Set<String> {
    val raw = prefs.getString(KEY_WISHLIST, null) ?: return emptySet()
    return runCatching {
      val arr = JSONArray(raw)
      buildSet { for (i in 0 until arr.length()) add(arr.getString(i)) }
    }.getOrElse { emptySet() }
  }

  fun saveWishlistIds(ids: Set<String>) {
    prefs.edit().putString(KEY_WISHLIST, JSONArray(ids.toList()).toString()).apply()
  }

  fun loadCartItems(): List<CartItem> {
    val raw = prefs.getString(KEY_CART, null) ?: return emptyList()
    return runCatching {
      val arr = JSONArray(raw)
      List(arr.length()) { arr.getJSONObject(it).toCartItem() }
    }.getOrElse { emptyList() }
  }

  fun saveCartItems(items: List<CartItem>) {
    val arr = JSONArray()
    items.forEach { arr.put(it.toJson()) }
    prefs.edit().putString(KEY_CART, arr.toString()).apply()
  }

  fun nextOrderId(existingOrders: List<TrenzoOrder>): String {
    var seq = prefs.getInt(KEY_ORDER_SEQ, legacyV3.getInt(KEY_ORDER_SEQ, 1041)) + 1
    while (existingOrders.any { it.orderId == "RRN-$seq" }) seq += 1
    prefs.edit().putInt(KEY_ORDER_SEQ, seq).apply()
    return "RRN-$seq"
  }

  companion object {
    private const val KEY_PRODUCTS = "products"
    private const val KEY_CATEGORIES = "categories"
    private const val KEY_ORDERS = "orders"
    private const val KEY_ENQUIRIES = "enquiries"
    private const val KEY_USER = "user_profile"
    private const val KEY_SETTINGS = "settings"
    private const val KEY_DEMO_ADMIN = "demo_admin"
    private const val KEY_ORDER_SEQ = "order_seq"
    private const val KEY_WISHLIST = "wishlist_ids"
    private const val KEY_CART = "cart_items"
  }
}
