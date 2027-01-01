package com.example

import android.content.Intent
import android.graphics.Color as AndroidColor
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.trenzo.AdminScreen
import com.example.trenzo.BrandLogo
import com.example.trenzo.CartDialog
import com.example.trenzo.CategoriesScreen
import com.example.trenzo.CheckoutDialog
import com.example.trenzo.FullscreenProofDialog
import com.example.trenzo.HomeScreen
import com.example.trenzo.OrderSuccessDialog
import com.example.trenzo.OrdersScreen
import com.example.trenzo.ProductDetailDialog
import com.example.trenzo.ProductEditorDialog
import com.example.trenzo.SettingsDialog
import com.example.trenzo.SizeChartDialog
import com.example.trenzo.SplashScreenOverlay
import com.example.trenzo.TrenzoColors
import com.example.trenzo.TrenzoOrder
import com.example.trenzo.TrenzoProduct
import com.example.trenzo.TrenzoTab
import com.example.trenzo.TrenzoTheme
import com.example.trenzo.TrenzoViewModel
import com.example.trenzo.WishlistDialog
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.dark(AndroidColor.parseColor("#3B0A1A")),
      navigationBarStyle = SystemBarStyle.light(AndroidColor.parseColor("#FFFFFF"), AndroidColor.parseColor("#FFFFFF"))
    )
    setContent {
      TrenzoTheme {
        RRNovaAppRoot()
      }
    }
  }
}

@Composable
fun RRNovaAppRoot(vm: TrenzoViewModel = viewModel()) {
  val state by vm.uiState.collectAsStateWithLifecycle()
  val context = LocalContext.current
  val clipboard = LocalClipboardManager.current
  val snackbarHostState = remember { SnackbarHostState() }

  var selectedProduct by remember { mutableStateOf<TrenzoProduct?>(null) }
  var checkoutTarget by remember { mutableStateOf<Pair<TrenzoProduct, String>?>(null) }
  var placedOrder by remember { mutableStateOf<TrenzoOrder?>(null) }
  var showSettings by remember { mutableStateOf(false) }
  var showSizeChart by remember { mutableStateOf(false) }
  var showWishlist by remember { mutableStateOf(false) }
  var showCart by remember { mutableStateOf(false) }
  var proofOrder by remember { mutableStateOf<TrenzoOrder?>(null) }
  var editingProduct by remember { mutableStateOf<TrenzoProduct?>(null) }
  var showAddProduct by remember { mutableStateOf(false) }
  var showSplash by remember { mutableStateOf(true) }

  LaunchedEffect(Unit) {
    delay(1200)
    showSplash = false
  }

  LaunchedEffect(state.toastMessage) {
    val msg = state.toastMessage
    if (msg != null) {
      snackbarHostState.showSnackbar(msg)
      vm.clearToast()
    }
  }

  BackHandler(enabled = state.activeTab != TrenzoTab.HOME) { vm.setTab(TrenzoTab.HOME) }

  Box(modifier = Modifier.fillMaxSize()) {
  Scaffold(
    containerColor = TrenzoColors.Bg,
    snackbarHost = { SnackbarHost(snackbarHostState) },
    topBar = {
      Column(modifier = Modifier.fillMaxWidth().background(TrenzoColors.Maroon)) {
        Text(
          text = "${state.settings.storeName.uppercase()} FESTIVE EDIT  •  100% PREPAID IN-APP CHECKOUT",
          color = Color(0xFFFFF9EE),
          fontSize = 9.5.sp,
          fontWeight = FontWeight.Bold,
          letterSpacing = 0.7.sp,
          textAlign = TextAlign.Center,
          modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp, horizontal = 10.dp)
        )
        Surface(color = Color.White, shadowElevation = 1.dp) {
          Row(
            modifier = Modifier.fillMaxWidth().height(60.dp).padding(start = 16.dp, end = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Row(modifier = Modifier.clickable { vm.setTab(TrenzoTab.HOME) }, verticalAlignment = Alignment.CenterVertically) {
              BrandLogo(settings = state.settings, modifier = Modifier.size(38.dp).clip(RoundedCornerShape(9.dp)))
              Spacer(Modifier.width(10.dp))
              Column {
                Text(
                  text = state.settings.storeName,
                  fontSize = 19.sp,
                  fontWeight = FontWeight.ExtraBold,
                  letterSpacing = 1.8.sp,
                  color = TrenzoColors.Maroon,
                  lineHeight = 20.sp
                )
                Text(
                  text = state.settings.tagline.uppercase(),
                  fontSize = 9.sp,
                  fontWeight = FontWeight.Bold,
                  letterSpacing = 1.4.sp,
                  color = TrenzoColors.GoldDeep
                )
              }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
              IconButton(onClick = { showWishlist = true }, modifier = Modifier.testTag("open_wishlist_button")) {
                BadgedBox(badge = { if (state.wishlistCount > 0) Badge(containerColor = TrenzoColors.Maroon) { Text("${state.wishlistCount}", color = Color.White, fontSize = 9.sp) } }) {
                  Icon(Icons.Outlined.FavoriteBorder, contentDescription = "Wishlist", tint = TrenzoColors.Ink)
                }
              }
              IconButton(onClick = { showCart = true }, modifier = Modifier.testTag("open_cart_button")) {
                BadgedBox(badge = { if (state.cartCount > 0) Badge(containerColor = TrenzoColors.Gold) { Text("${state.cartCount}", color = Color(0xFF1A1205), fontSize = 9.sp, fontWeight = FontWeight.Bold) } }) {
                  Icon(Icons.Outlined.ShoppingBag, contentDescription = "Shopping Bag", tint = TrenzoColors.Ink)
                }
              }
              IconButton(onClick = { showSizeChart = true }, modifier = Modifier.testTag("size_chart_button")) {
                Icon(Icons.Default.Straighten, contentDescription = "Size Chart", tint = TrenzoColors.Ink)
              }
              IconButton(onClick = { showSettings = true }, modifier = Modifier.testTag("account_button")) {
                Box {
                  Icon(Icons.Default.AccountCircle, contentDescription = "Account and Settings", tint = TrenzoColors.Ink)
                  if (state.isAdminAuthorized) {
                    Box(modifier = Modifier.align(Alignment.TopEnd).size(8.dp).clip(CircleShape).background(TrenzoColors.Gold))
                  }
                }
              }
            }
          }
        }
        HorizontalDivider(color = TrenzoColors.Border)
      }
    },
    bottomBar = {
      NavigationBar(containerColor = Color.White, tonalElevation = 0.dp) {
        NavigationBarItem(
          selected = state.activeTab == TrenzoTab.HOME,
          onClick = { vm.setTab(TrenzoTab.HOME) },
          icon = { Icon(if (state.activeTab == TrenzoTab.HOME) Icons.Filled.Home else Icons.Outlined.Home, contentDescription = "Home") },
          label = { Text("Home", fontWeight = FontWeight.Bold, fontSize = 11.sp) },
          colors = NavigationBarItemDefaults.colors(selectedIconColor = TrenzoColors.Maroon, selectedTextColor = TrenzoColors.Maroon, indicatorColor = TrenzoColors.MaroonSoft, unselectedIconColor = TrenzoColors.InkMuted, unselectedTextColor = TrenzoColors.InkMuted),
          modifier = Modifier.testTag("nav_home")
        )
        NavigationBarItem(
          selected = state.activeTab == TrenzoTab.CATEGORIES,
          onClick = { vm.setTab(TrenzoTab.CATEGORIES) },
          icon = { Icon(if (state.activeTab == TrenzoTab.CATEGORIES) Icons.Filled.GridView else Icons.Outlined.GridView, contentDescription = "Categories") },
          label = { Text("Categories", fontWeight = FontWeight.Bold, fontSize = 11.sp) },
          colors = NavigationBarItemDefaults.colors(selectedIconColor = TrenzoColors.Maroon, selectedTextColor = TrenzoColors.Maroon, indicatorColor = TrenzoColors.MaroonSoft, unselectedIconColor = TrenzoColors.InkMuted, unselectedTextColor = TrenzoColors.InkMuted),
          modifier = Modifier.testTag("nav_categories")
        )
        NavigationBarItem(
          selected = state.activeTab == TrenzoTab.ORDERS,
          onClick = { vm.setTab(TrenzoTab.ORDERS) },
          icon = {
            BadgedBox(badge = { if (state.orders.isNotEmpty()) Badge(containerColor = TrenzoColors.Maroon) { Text("${state.orders.size}", color = Color.White) } }) {
              Icon(if (state.activeTab == TrenzoTab.ORDERS) Icons.Filled.ShoppingBag else Icons.Outlined.ShoppingBag, contentDescription = "Orders")
            }
          },
          label = { Text("Orders", fontWeight = FontWeight.Bold, fontSize = 11.sp) },
          colors = NavigationBarItemDefaults.colors(selectedIconColor = TrenzoColors.Maroon, selectedTextColor = TrenzoColors.Maroon, indicatorColor = TrenzoColors.MaroonSoft, unselectedIconColor = TrenzoColors.InkMuted, unselectedTextColor = TrenzoColors.InkMuted),
          modifier = Modifier.testTag("nav_orders")
        )
        // Admin Tab: STRICTLY HIDDEN from regular users
        if (state.isAdminAuthorized) {
          NavigationBarItem(
            selected = state.activeTab == TrenzoTab.ADMIN,
            onClick = { vm.setTab(TrenzoTab.ADMIN) },
            icon = {
              BadgedBox(badge = { if (state.pendingOrdersCount > 0) Badge(containerColor = TrenzoColors.Gold) { Text("${state.pendingOrdersCount}", color = Color(0xFF1A1205)) } }) {
                Icon(if (state.activeTab == TrenzoTab.ADMIN) Icons.Filled.AdminPanelSettings else Icons.Outlined.AdminPanelSettings, contentDescription = "Admin")
              }
            },
            label = { Text("Admin", fontWeight = FontWeight.Bold, fontSize = 11.sp) },
            colors = NavigationBarItemDefaults.colors(selectedIconColor = TrenzoColors.Maroon, selectedTextColor = TrenzoColors.Maroon, indicatorColor = TrenzoColors.MaroonSoft, unselectedIconColor = TrenzoColors.InkMuted, unselectedTextColor = TrenzoColors.InkMuted),
            modifier = Modifier.testTag("nav_admin")
          )
        }
      }
    }
  ) { innerPadding ->
    Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
      val openVideo: (TrenzoProduct) -> Unit = { p ->
        val url = p.videoUrl.trim()
        if (url.startsWith("https://") || url.startsWith("http://")) {
          runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
        } else {
          vm.showToast("No real video URL set for ${p.code}.")
        }
      }

      when (state.activeTab) {
        TrenzoTab.HOME -> HomeScreen(
          state = state,
          onSearchChange = vm::setSearchQuery,
          onCategoryJump = { cat -> vm.setCategory(cat); vm.setTab(TrenzoTab.CATEGORIES) },
          onOpenProduct = { selectedProduct = it },
          onWatchVideo = openVideo,
          onToggleWishlist = vm::toggleWishlist
        )
        TrenzoTab.CATEGORIES -> CategoriesScreen(
          state = state,
          onSelectCategory = vm::setCategory,
          onOpenProduct = { selectedProduct = it },
          onWatchVideo = openVideo,
          onToggleWishlist = vm::toggleWishlist,
          onSubmitEnquiry = vm::submitEnquiry
        )
        TrenzoTab.ORDERS -> OrdersScreen(
          userProfile = state.userProfile,
          orders = state.orders,
          buildWhatsappUrl = vm::buildWhatsappUrl,
          onEditProfile = { showSettings = true },
          onExploreHome = { vm.setTab(TrenzoTab.HOME) },
          onCopy = { value, label -> clipboard.setText(AnnotatedString(value)); vm.showToast("$label: $value") }
        )
        TrenzoTab.ADMIN -> if (state.isAdminAuthorized) {
          AdminScreen(
            state = state,
            onSubTab = vm::setAdminSubTab,
            onLockAdmin = { vm.setDemoAdmin(false) },
            onSetOrderStatus = vm::setOrderStatus,
            onSaveTracking = vm::updateOrderTracking,
            onViewProof = { proofOrder = it },
            onAddProduct = { showAddProduct = true },
            onEditProduct = { editingProduct = it },
            onToggleStock = vm::toggleProductStock,
            onDeleteProduct = vm::deleteProduct,
            onAddCategory = vm::addCategory,
            onRemoveCategory = vm::removeCategory,
            onSaveSettings = vm::saveSettings
          )
        }
      }
    }
  }

  selectedProduct?.let { prod ->
    ProductDetailDialog(
      product = prod,
      isWishlisted = state.wishlistIds.contains(prod.id),
      onToggleWishlist = { vm.toggleWishlist(prod.id) },
      onDismiss = { selectedProduct = null },
      onWatchVideo = {
        val url = prod.videoUrl.trim()
        if (url.startsWith("https://") || url.startsWith("http://")) runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
        else vm.showToast("No video URL set for ${prod.code}.")
      },
      onAddToBag = { sz -> vm.addToCart(prod, sz); selectedProduct = null },
      onOrderNow = { sz -> selectedProduct = null; checkoutTarget = prod to sz }
    )
  }

  checkoutTarget?.let { (prod, sz) ->
    CheckoutDialog(
      product = prod,
      size = sz,
      userProfile = state.userProfile,
      settings = state.settings,
      upiIntentUrl = vm.buildUpiIntentUrl(prod.price, "Order ${prod.code}"),
      onCopyUpi = { upi -> clipboard.setText(AnnotatedString(upi)); vm.showToast("Copied ✓") },
      onOpenUpiApp = { url ->
        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
          .onFailure { vm.showToast("No UPI app detected — scan QR or copy UPI ID.") }
      },
      onOpenRazorpay = {
        vm.showToast("Razorpay Key ready (${state.settings.razorpayKeyId.take(12)}...). Complete entry below.")
      },
      onDismiss = { checkoutTarget = null },
      onSubmitOrder = { name, mobile, address, payerBank, paymentMode ->
        val created = vm.placeOrder(prod, sz, name, mobile, address, payerBank, paymentMode)
        checkoutTarget = null
        placedOrder = created
      }
    )
  }

  placedOrder?.let { order ->
    OrderSuccessDialog(
      order = order,
      whatsappUrl = vm.buildWhatsappUrl(order),
      onOpenWhatsapp = { url ->
        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
          .onFailure { vm.showToast("Could not open WhatsApp.") }
      },
      onViewOrders = { placedOrder = null; vm.setTab(TrenzoTab.ORDERS) },
      onDismiss = { placedOrder = null }
    )
  }

  if (showSettings) {
    SettingsDialog(
      settings = state.settings,
      userProfile = state.userProfile,
      demoAdminEnabled = state.demoAdminEnabled,
      onSaveProfile = vm::saveUserProfile,
      onToggleDemoAdmin = vm::setDemoAdmin,
      onResetCatalog = vm::resetCatalog,
      onDismiss = { showSettings = false }
    )
  }

  if (showWishlist) {
    val wishedProducts = state.products.filter { state.wishlistIds.contains(it.id) }
    WishlistDialog(
      products = wishedProducts,
      onOpenProduct = { showWishlist = false; selectedProduct = it },
      onRemoveWishlist = vm::toggleWishlist,
      onAddToBag = { p -> vm.addToCart(p, p.sizes.firstOrNull() ?: "M") },
      onDismiss = { showWishlist = false }
    )
  }

  if (showCart) {
    CartDialog(
      cartItems = state.cartItems,
      products = state.products,
      onUpdateQty = vm::updateCartQty,
      onRemoveItem = vm::removeCartItem,
      onCheckoutFirst = { prod, sz -> showCart = false; checkoutTarget = prod to sz },
      onDismiss = { showCart = false }
    )
  }

  if (showSizeChart) SizeChartDialog(selectedSize = "M", onDismiss = { showSizeChart = false })

  proofOrder?.let { ord ->
    FullscreenProofDialog(title = "Payment Proof · ${ord.orderId}", base64 = ord.screenshotBase64, onDismiss = { proofOrder = null })
  }

  if (showAddProduct || editingProduct != null) {
    ProductEditorDialog(
      existing = editingProduct,
      categories = state.categories,
      nextCode = "RRN-${101 + state.products.size}",
      onSave = { item, isEdit -> vm.saveProduct(item, isEdit); showAddProduct = false; editingProduct = null },
      onDismiss = { showAddProduct = false; editingProduct = null }
    )
  }

  AnimatedVisibility(
    visible = showSplash,
    exit = fadeOut(animationSpec = tween(420))
  ) {
    SplashScreenOverlay(settings = state.settings)
  }
  }
}
