package com.example.trenzo

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HomeScreen(
  state: TrenzoUiState,
  onSearchChange: (String) -> Unit,
  onCategoryJump: (String) -> Unit,
  onOpenProduct: (TrenzoProduct) -> Unit,
  onWatchVideo: (TrenzoProduct) -> Unit,
  onToggleWishlist: (String) -> Unit = {}
) {
  val filtered = remember(state.products, state.searchQuery) {
    val q = state.searchQuery.trim().lowercase()
    if (q.isEmpty()) state.products
    else state.products.filter {
      it.title.lowercase().contains(q) || it.code.lowercase().contains(q) || it.category.lowercase().contains(q)
    }
  }
  val chunked = remember(filtered) { filtered.chunked(2) }
  val banners = state.settings.banners.ifEmpty { TrenzoDefaults.banners }
  val pagerState = rememberPagerState(pageCount = { banners.size })

  LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 24.dp)) {
    item {
      OutlinedTextField(
        value = state.searchQuery,
        onValueChange = onSearchChange,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp).testTag("home_search_input"),
        placeholder = { Text("Search Kurtis, T-Shirts, Trousers or RRN-101", fontSize = 13.sp) },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
        trailingIcon = {
          if (state.searchQuery.isNotEmpty()) {
            IconButton(onClick = { onSearchChange("") }) { Icon(Icons.Default.Close, contentDescription = "Clear search") }
          }
        },
        singleLine = true,
        shape = RoundedCornerShape(50)
      )
    }

    item {
      HorizontalPager(state = pagerState, contentPadding = PaddingValues(horizontal = 16.dp), pageSpacing = 12.dp, modifier = Modifier.fillMaxWidth()) { page ->
        val b = banners[page]
        Box(
          modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f).clip(RoundedCornerShape(18.dp)).background(TrenzoColors.Maroon).clickable { onCategoryJump(b.targetCategory) }
        ) {
          TrenzoImage(source = b.image, contentDescription = b.title, modifier = Modifier.fillMaxSize())
          Box(
            modifier = Modifier.fillMaxSize().background(Brush.horizontalGradient(listOf(Color(0xDD1A080C), Color(0x881A080C), Color(0x111A080C)))).padding(18.dp)
          ) {
            Column(modifier = Modifier.align(Alignment.CenterStart).fillMaxWidth(0.7f)) {
              Surface(shape = RoundedCornerShape(50), color = TrenzoColors.Gold) {
                Text(b.kicker.uppercase(), color = Color(0xFF1A1205), fontSize = 9.5.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 0.8.sp, modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp))
              }
              Spacer(Modifier.height(8.dp))
              Text(b.title, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, fontFamily = FontFamily.Serif, lineHeight = 23.sp)
              Spacer(Modifier.height(4.dp))
              Text(b.subtitle, color = Color(0xFFF6ECE1), fontSize = 11.5.sp, lineHeight = 15.sp, maxLines = 2)
              Spacer(Modifier.height(10.dp))
              Surface(shape = RoundedCornerShape(50), color = Color.White) {
                Text(b.cta, color = TrenzoColors.Maroon, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp))
              }
            }
          }
        }
      }
      if (banners.size > 1) {
        Row(modifier = Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.Center) {
          repeat(banners.size) { i ->
            val active = pagerState.currentPage == i
            Box(modifier = Modifier.padding(horizontal = 3.dp).height(6.dp).width(if (active) 20.dp else 6.dp).clip(RoundedCornerShape(4.dp)).background(if (active) TrenzoColors.Maroon else TrenzoColors.BorderStrong))
          }
        }
      }
    }

    item {
      Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf("Quality Checked" to "Real Fabric Look", "Direct UPI Pay" to "Zero Extra Fees", "Live Tracking" to "In-App Updates").forEach { (title, sub) ->
          Surface(modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp), color = TrenzoColors.Surface, border = BorderStroke(1.dp, TrenzoColors.Border)) {
            Column(modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
              Text(title, fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = TrenzoColors.Maroon, maxLines = 1)
              Text(sub, fontSize = 9.5.sp, color = TrenzoColors.InkMuted, maxLines = 1)
            }
          }
        }
      }
    }

    item {
      Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text("Shop by Category", fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, color = TrenzoColors.Ink)
        TextButton(onClick = { onCategoryJump("All") }) {
          Text("View All ›", color = TrenzoColors.Maroon, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
        }
      }
      LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        items(state.categories + "Wholesale") { cat ->
          val thumb = TrenzoDefaults.categoryThumb(cat)
          Column(modifier = Modifier.width(70.dp).clickable { onCategoryJump(cat) }, horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
              modifier = Modifier
                .size(62.dp)
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(TrenzoColors.Maroon, TrenzoColors.Gold)))
                .padding(2.5.dp)
                .clip(CircleShape)
                .background(if (thumb.isEmpty()) TrenzoColors.Maroon else TrenzoColors.Bg),
              contentAlignment = Alignment.Center
            ) {
              if (thumb.isNotEmpty()) {
                TrenzoImage(source = thumb, contentDescription = cat, modifier = Modifier.fillMaxSize().clip(CircleShape).border(2.dp, TrenzoColors.Bg, CircleShape))
              } else {
                Text(if (cat == "Wholesale") "BULK" else cat.take(3).uppercase(), color = TrenzoColors.GoldLight, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
              }
            }
            Spacer(Modifier.height(5.dp))
            Text(cat, fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold, color = TrenzoColors.Ink, maxLines = 1)
          }
        }
      }
    }

    item {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 14.dp)
          .clip(RoundedCornerShape(16.dp))
          .background(Brush.linearGradient(listOf(TrenzoColors.Maroon, Color(0xFF420813))))
          .border(1.dp, TrenzoColors.GoldLight.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
          .padding(16.dp)
      ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
          Column(modifier = Modifier.weight(1f)) {
            Text("NEW ARRIVALS & BULK DEALS", color = TrenzoColors.GoldLight, fontSize = 9.5.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            Text("Up to 45% Off Festive Sets", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
            Text("Direct boutique & wholesale rates.", color = Color(0xFFEBDCCF), fontSize = 11.5.sp)
          }
          Spacer(Modifier.width(10.dp))
          Button(
            onClick = { onCategoryJump("Wholesale") },
            colors = ButtonDefaults.buttonColors(containerColor = TrenzoColors.Gold, contentColor = Color(0xFF1A1205)),
            shape = RoundedCornerShape(50),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
          ) { Text("Bulk Rates", fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold) }
        }
      }
    }

    item {
      Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(if (state.searchQuery.isNotBlank()) "Search Results" else "Trending Now", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
        Text("${filtered.size} items", fontSize = 12.sp, color = TrenzoColors.InkMuted, fontWeight = FontWeight.SemiBold)
      }
      Spacer(Modifier.height(6.dp))
    }

    if (chunked.isEmpty()) {
      item {
        Surface(modifier = Modifier.fillMaxWidth().padding(16.dp), shape = RoundedCornerShape(16.dp), color = TrenzoColors.Surface, border = BorderStroke(1.dp, TrenzoColors.BorderStrong)) {
          Column(modifier = Modifier.padding(28.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("No products found", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Text("Try Kurti, T-Shirt, Trousers, Suit or RRN-101.", fontSize = 12.5.sp, color = TrenzoColors.InkSecondary)
            Spacer(Modifier.height(10.dp))
            OutlinedButton(onClick = { onSearchChange("") }) { Text("Show All Styles") }
          }
        }
      }
    } else {
      items(chunked) { rowItems ->
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
          rowItems.forEach { prod ->
            ProductCard(
              product = prod,
              onClick = { onOpenProduct(prod) },
              onWatchVideo = { onWatchVideo(prod) },
              isWishlisted = state.wishlistIds.contains(prod.id),
              onToggleWishlist = { onToggleWishlist(prod.id) },
              modifier = Modifier.weight(1f)
            )
          }
          if (rowItems.size == 1) Spacer(Modifier.weight(1f))
        }
      }
    }

    item {
      Column(modifier = Modifier.fillMaxWidth().padding(top = 18.dp, bottom = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        BrandLogo(settings = state.settings, modifier = Modifier.size(42.dp).clip(RoundedCornerShape(10.dp)))
        Spacer(Modifier.height(6.dp))
        Text("${state.settings.storeName} · ${state.settings.tagline}", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = TrenzoColors.Maroon, letterSpacing = 1.sp)
        Text("100% In-App Prepaid Store · Live Tracking Inside", fontSize = 10.5.sp, color = TrenzoColors.InkMuted)
      }
    }
  }
}

@Composable
fun CategoriesScreen(
  state: TrenzoUiState,
  onSelectCategory: (String) -> Unit,
  onOpenProduct: (TrenzoProduct) -> Unit,
  onWatchVideo: (TrenzoProduct) -> Unit,
  onToggleWishlist: (String) -> Unit = {},
  onSubmitEnquiry: (String, String, Int, String, String) -> Unit
) {
  val allTabs = remember(state.categories) { listOf("All") + state.categories + "Wholesale" }
  val filtered = remember(state.products, state.selectedCategory) {
    if (state.selectedCategory == "All") state.products else state.products.filter { it.category == state.selectedCategory }
  }
  val chunked = remember(filtered) { filtered.chunked(2) }

  LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 24.dp)) {
    item {
      Text("Explore Collections", fontSize = 19.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp))
      LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(allTabs) { cat ->
          val selected = state.selectedCategory == cat
          FilterChip(
            selected = selected,
            onClick = { onSelectCategory(cat) },
            label = { Text(if (cat == "Wholesale") "Wholesale / Bulk" else cat, fontWeight = FontWeight.Bold, fontSize = 12.5.sp) },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = TrenzoColors.Maroon,
              selectedLabelColor = Color.White,
              containerColor = TrenzoColors.Surface,
              labelColor = TrenzoColors.InkSecondary
            ),
            border = FilterChipDefaults.filterChipBorder(enabled = true, selected = selected, borderColor = TrenzoColors.Border, selectedBorderColor = TrenzoColors.Maroon)
          )
        }
      }
      Spacer(Modifier.height(10.dp))
    }

    if (state.selectedCategory == "Wholesale") {
      item { WholesaleEnquiryCard(categories = state.categories, user = state.userProfile, onSubmit = onSubmitEnquiry) }
    } else if (chunked.isEmpty()) {
      item {
        Surface(modifier = Modifier.fillMaxWidth().padding(16.dp), shape = RoundedCornerShape(16.dp), color = TrenzoColors.Surface, border = BorderStroke(1.dp, TrenzoColors.BorderStrong)) {
          Column(modifier = Modifier.padding(28.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("No items in ${state.selectedCategory} yet", fontWeight = FontWeight.Bold)
            Text("Admin can add unlimited products to this category anytime.", fontSize = 12.5.sp, color = TrenzoColors.InkSecondary, textAlign = TextAlign.Center)
          }
        }
      }
    } else {
      items(chunked) { rowItems ->
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
          rowItems.forEach { prod ->
            ProductCard(
              product = prod,
              onClick = { onOpenProduct(prod) },
              onWatchVideo = { onWatchVideo(prod) },
              isWishlisted = state.wishlistIds.contains(prod.id),
              onToggleWishlist = { onToggleWishlist(prod.id) },
              modifier = Modifier.weight(1f)
            )
          }
          if (rowItems.size == 1) Spacer(Modifier.weight(1f))
        }
      }
    }
  }
}

@Composable
private fun WholesaleEnquiryCard(categories: List<String>, user: UserProfile?, onSubmit: (String, String, Int, String, String) -> Unit) {
  var name by remember { mutableStateOf(user?.fullName ?: "") }
  var phone by remember { mutableStateOf(user?.mobile ?: "") }
  var qty by remember { mutableStateOf("20") }
  var category by remember { mutableStateOf("Mixed Catalog") }
  var notes by remember { mutableStateOf("") }
  var expanded by remember { mutableStateOf(false) }

  Card(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp), shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = TrenzoColors.Surface), border = BorderStroke(1.dp, TrenzoColors.Border)) {
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      TrenzoImage(
        source = "./assets/product-wholesale-rack.jpg",
        contentDescription = "Curated Wholesale Fashion Rack",
        modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f).clip(RoundedCornerShape(12.dp)),
        alignment = Alignment.Center
      )
      Surface(shape = RoundedCornerShape(12.dp), color = TrenzoColors.GoldSoft, border = BorderStroke(1.dp, TrenzoColors.GoldLight)) {
        Column(modifier = Modifier.padding(12.dp)) {
          Text("Wholesale & Boutique Bulk Enquiry", fontSize = 15.5.sp, fontWeight = FontWeight.ExtraBold, color = TrenzoColors.Maroon)
          Spacer(Modifier.height(3.dp))
          Text("Direct pricing for shops & resellers (min 10 sets). Submit inside the app.", fontSize = 12.sp, color = TrenzoColors.InkSecondary)
        }
      }
      OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Business / Your Name *") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
      Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(value = phone, onValueChange = { phone = it.filter(Char::isDigit).take(10) }, label = { Text("Mobile *") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), modifier = Modifier.weight(1.3f), singleLine = true)
        OutlinedTextField(value = qty, onValueChange = { qty = it.filter(Char::isDigit) }, label = { Text("Qty (Pcs)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f), singleLine = true)
      }
      Box {
        OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth()) { Text("Category: $category", color = TrenzoColors.Ink) }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
          (listOf("Mixed Catalog") + categories).forEach { c ->
            DropdownMenuItem(text = { Text(c) }, onClick = { category = c; expanded = false })
          }
        }
      }
      OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("City & Notes") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
      Button(
        onClick = { onSubmit(name, phone, qty.toIntOrNull() ?: 10, category, notes); notes = "" },
        enabled = name.trim().length >= 2 && phone.length == 10,
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(containerColor = TrenzoColors.Maroon)
      ) { Text("Submit Bulk Enquiry", fontWeight = FontWeight.Bold) }
    }
  }
}

@Composable
fun OrdersScreen(
  userProfile: UserProfile?,
  orders: List<TrenzoOrder>,
  buildWhatsappUrl: (TrenzoOrder) -> String?,
  onEditProfile: () -> Unit,
  onExploreHome: () -> Unit,
  onCopy: (String, String) -> Unit
) {
  val context = LocalContext.current
  val fmt = remember { SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.ENGLISH) }

  LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
    item {
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text("My Orders", fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
        Text("${orders.size} order${if (orders.size == 1) "" else "s"}", fontSize = 12.sp, color = TrenzoColors.InkMuted)
      }
    }

    // Logged-in User's REAL Name, Mobile & Full Delivery Address Card
    item {
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (userProfile?.fullName?.isNotBlank() == true) TrenzoColors.Surface else TrenzoColors.SurfaceWarm,
        border = BorderStroke(1.5.dp, TrenzoColors.GoldLight),
        modifier = Modifier.fillMaxWidth()
      ) {
        if (userProfile != null && (userProfile.fullName.isNotBlank() || userProfile.mobile.isNotBlank() || userProfile.address.isNotBlank())) {
          Column(modifier = Modifier.padding(14.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
              Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Box(modifier = Modifier.size(42.dp).clip(CircleShape).background(TrenzoColors.Maroon), contentAlignment = Alignment.Center) {
                  val initials = userProfile.fullName.trim().split(" ").filter { it.isNotBlank() }.take(2).joinToString("") { it.take(1).uppercase() }.ifBlank { "R" }
                  Text(initials, color = TrenzoColors.GoldLight, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                }
                Spacer(Modifier.width(10.dp))
                Column {
                  Text(userProfile.fullName.ifBlank { "Customer" }, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, color = TrenzoColors.Ink)
                  Text(userProfile.mobile.ifBlank { "Add mobile number" }, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = TrenzoColors.Maroon)
                }
              }
              OutlinedButton(onClick = onEditProfile, contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)) {
                Text("Edit", fontSize = 12.sp, color = TrenzoColors.Maroon, fontWeight = FontWeight.Bold)
              }
            }
            Spacer(Modifier.height(8.dp))
            Text("Delivery Address: ${userProfile.address.ifBlank { "Not added yet" }}", fontSize = 12.5.sp, color = TrenzoColors.InkSecondary)
            if (userProfile.email.isNotBlank()) {
              Text(userProfile.email, fontSize = 11.sp, color = TrenzoColors.InkMuted)
            }
          }
        } else {
          Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Save Your Real Name & Address", fontWeight = FontWeight.ExtraBold, color = TrenzoColors.Maroon, fontSize = 14.5.sp)
            Text("Sign in or create your profile for faster prepaid checkout and personalized tracking.", fontSize = 12.sp, color = TrenzoColors.InkSecondary, textAlign = TextAlign.Center)
            Spacer(Modifier.height(10.dp))
            Button(onClick = onEditProfile, colors = ButtonDefaults.buttonColors(containerColor = TrenzoColors.Maroon), shape = RoundedCornerShape(10.dp)) {
              Text("Sign In / Create Account", fontWeight = FontWeight.Bold)
            }
          }
        }
      }
    }

    if (orders.isEmpty()) {
      item {
        Surface(shape = RoundedCornerShape(18.dp), color = TrenzoColors.Surface, border = BorderStroke(1.dp, TrenzoColors.BorderStrong), modifier = Modifier.fillMaxWidth()) {
          Column(modifier = Modifier.padding(28.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(modifier = Modifier.size(54.dp).clip(CircleShape).background(TrenzoColors.MaroonSoft), contentAlignment = Alignment.Center) {
              Icon(Icons.Outlined.ShoppingBag, contentDescription = null, tint = TrenzoColors.Maroon, modifier = Modifier.size(26.dp))
            }
            Spacer(Modifier.height(10.dp))
            Text("No orders placed yet", fontSize = 15.5.sp, fontWeight = FontWeight.ExtraBold)
            Text("Placed orders and live tracking appear right here.", fontSize = 12.5.sp, color = TrenzoColors.InkSecondary, textAlign = TextAlign.Center)
            Spacer(Modifier.height(14.dp))
            Button(onClick = onExploreHome, colors = ButtonDefaults.buttonColors(containerColor = TrenzoColors.Maroon), shape = RoundedCornerShape(12.dp)) {
              Text("Start Shopping", fontWeight = FontWeight.Bold)
            }
          }
        }
      }
    } else {
      items(orders, key = { it.orderId }) { order ->
        Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = TrenzoColors.Surface), border = BorderStroke(1.dp, TrenzoColors.Border)) {
          Column(modifier = Modifier.padding(14.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
              Column {
                Text(order.orderId, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                Text(fmt.format(Date(order.createdAtMillis)), fontSize = 11.sp, color = TrenzoColors.InkMuted)
              }
              StatusBadge(order.status)
            }
            HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = TrenzoColors.Border)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
              TrenzoImage(source = order.productImage, contentDescription = order.productTitle, modifier = Modifier.size(width = 60.dp, height = 80.dp).clip(RoundedCornerShape(8.dp)))
              Column(modifier = Modifier.weight(1f)) {
                Text(order.productTitle, fontSize = 13.5.sp, fontWeight = FontWeight.Bold)
                Text("${order.productCode} · Size ${order.size} · ${TrenzoDefaults.formatInr(order.price)}", fontSize = 12.sp, color = TrenzoColors.InkSecondary)
                Text("${order.customerName} · ${order.mobile}", fontSize = 11.sp, color = TrenzoColors.InkMuted)
                Spacer(Modifier.height(5.dp))
                val bankLabel = when {
                  order.payerBank.isNotBlank() -> "Bank / Payer: ${order.payerBank}"
                  order.utr.isNotBlank() -> "UTR: ${order.utr}"
                  else -> "Mode: ${order.paymentMode}"
                }
                Surface(shape = RoundedCornerShape(6.dp), color = Color(0xFFE6F4EA)) {
                  Text(bankLabel, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF137333), modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                }
              }
            }
            Spacer(Modifier.height(8.dp))
            OrderStepper(order.status)
            if (order.status == "Awaiting Bank Match") {
              Text("Final confirmation usually updates within 15–30 minutes after bank verification.", color = Color(0xFF1B5E20), fontSize = 11.sp, fontWeight = FontWeight.Medium)
            }
            val waUrl = buildWhatsappUrl(order)
            if (!waUrl.isNullOrBlank()) {
              Spacer(Modifier.height(8.dp))
              OutlinedButton(
                onClick = { runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(waUrl))) } },
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, Color(0xFF1E8E3E))
              ) {
                Text("Send Screenshot / Support on WhatsApp", color = Color(0xFF1E8E3E), fontWeight = FontWeight.Bold, fontSize = 12.sp)
              }
            }
            if (order.rejectionNote.isNotBlank()) {
              Text("Reason: ${order.rejectionNote}", color = TrenzoColors.Danger, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
            }
            if (order.courier.isNotBlank() || order.trackingId.isNotBlank()) {
              Spacer(Modifier.height(8.dp))
              Surface(shape = RoundedCornerShape(12.dp), color = TrenzoColors.SurfaceWarm, border = BorderStroke(1.dp, TrenzoColors.Border), modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(10.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                  Column(modifier = Modifier.weight(1f)) {
                    Text(order.courier.ifBlank { "Courier Assigned" }, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp, color = TrenzoColors.Maroon)
                    Text("Tracking ID: ${order.trackingId.ifBlank { "Updating soon" }}", fontSize = 11.5.sp, color = TrenzoColors.InkSecondary)
                  }
                  if (order.trackingUrl.startsWith("https://") || order.trackingUrl.startsWith("http://")) {
                    Button(
                      onClick = { runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(order.trackingUrl))) } },
                      colors = ButtonDefaults.buttonColors(containerColor = TrenzoColors.Maroon),
                      shape = RoundedCornerShape(50),
                      contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                    ) { Text("Track", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                  } else if (order.trackingId.isNotBlank()) {
                    TextButton(onClick = { onCopy(order.trackingId, "Tracking ID copied") }) {
                      Text("Copy ID", color = TrenzoColors.Maroon, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                    }
                  }
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
fun AdminScreen(
  state: TrenzoUiState,
  onSubTab: (AdminSubTab) -> Unit,
  onLockAdmin: () -> Unit,
  onSetOrderStatus: (String, String, String) -> Unit,
  onSaveTracking: (String, String, String, String) -> Unit,
  onViewProof: (TrenzoOrder) -> Unit,
  onAddProduct: () -> Unit,
  onEditProduct: (TrenzoProduct) -> Unit,
  onToggleStock: (String) -> Unit,
  onDeleteProduct: (String) -> Unit,
  onAddCategory: (String) -> Unit,
  onRemoveCategory: (String) -> Unit,
  onSaveSettings: (StoreSettings) -> Unit
) {
  val clipboard = LocalClipboardManager.current

  LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
    item {
      Box(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Brush.linearGradient(listOf(Color(0xFF211013), TrenzoColors.Maroon))).padding(16.dp)
      ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
          Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            BrandLogo(settings = state.settings, modifier = Modifier.size(40.dp).clip(RoundedCornerShape(9.dp)).background(Color.White).padding(2.dp))
            Spacer(Modifier.width(10.dp))
            Column {
              Text("${state.settings.storeName} Admin", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
              Text(state.userProfile?.email?.ifBlank { "Demo Admin Mode" } ?: "Demo Admin Mode", color = Color(0xFFF0DFC3), fontSize = 11.sp)
            }
          }
          Button(
            onClick = onLockAdmin,
            colors = ButtonDefaults.buttonColors(containerColor = TrenzoColors.Gold, contentColor = Color(0xFF1A1205)),
            shape = RoundedCornerShape(10.dp),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
          ) {
            Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(14.dp))
            Spacer(Modifier.width(4.dp))
            Text("Lock", fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
          }
        }
      }
    }

    // 5 Live KPI Cards
    item {
      Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        KpiTile("${state.orders.size}", "Total Orders", Modifier.weight(1f))
        KpiTile("${state.pendingOrdersCount}", "Awaiting Bank Match", Modifier.weight(1f))
      }
      Spacer(Modifier.height(10.dp))
      Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        KpiTile(TrenzoDefaults.formatInr(state.verifiedRevenue), "Total Revenue (INR)", Modifier.weight(1f))
        KpiTile("${state.products.size}", "Total Products", Modifier.weight(1f))
      }
      Spacer(Modifier.height(10.dp))
      KpiTile("${state.outOfStockCount}", "Out of Stock", Modifier.fillMaxWidth())
    }

    item {
      Surface(shape = RoundedCornerShape(12.dp), color = TrenzoColors.SurfaceAlt, modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.padding(4.dp), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
          listOf(
            AdminSubTab.ORDERS to "Orders",
            AdminSubTab.PRODUCTS to "Products",
            AdminSubTab.CATEGORIES to "Categories",
            AdminSubTab.SETTINGS to "Branding"
          ).forEach { (tab, label) ->
            val active = state.adminSubTab == tab
            Surface(
              modifier = Modifier.weight(1f).heightIn(min = 38.dp).clickable { onSubTab(tab) },
              shape = RoundedCornerShape(9.dp),
              color = if (active) Color.White else Color.Transparent,
              shadowElevation = if (active) 1.dp else 0.dp
            ) {
              Box(contentAlignment = Alignment.Center) {
                Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (active) TrenzoColors.Maroon else TrenzoColors.InkSecondary, maxLines = 1)
              }
            }
          }
        }
      }
    }

    when (state.adminSubTab) {
      AdminSubTab.ORDERS -> {
        if (state.orders.isEmpty()) {
          item {
            Surface(shape = RoundedCornerShape(14.dp), color = TrenzoColors.Surface, border = BorderStroke(1.dp, TrenzoColors.BorderStrong), modifier = Modifier.fillMaxWidth()) {
              Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("No incoming orders yet", fontWeight = FontWeight.Bold)
                Text("Place an order from Home to match bank entry & update status here.", fontSize = 12.sp, color = TrenzoColors.InkSecondary, textAlign = TextAlign.Center)
              }
            }
          }
        } else {
          items(state.orders, key = { it.orderId }) { order ->
            AdminOrderCard(
              order = order,
              onSetStatus = { st, reason -> onSetOrderStatus(order.orderId, st, reason) },
              onSaveTracking = { cr, tid, turl -> onSaveTracking(order.orderId, cr, tid, turl) },
              onViewProof = { onViewProof(order) },
              onCopyUtr = {
                val copyVal = order.payerBank.ifBlank { order.utr }
                if (copyVal.isNotBlank()) clipboard.setText(AnnotatedString(copyVal))
              }
            )
          }
        }
      }

      AdminSubTab.PRODUCTS -> {
        item {
          Button(onClick = onAddProduct, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp), shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = TrenzoColors.Maroon)) {
            Icon(Icons.Default.Add, contentDescription = null)
            Spacer(Modifier.width(6.dp))
            Text("Add New Product (Unlimited)", fontWeight = FontWeight.Bold)
          }
        }
        items(state.products, key = { it.id }) { prod ->
          Card(shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = TrenzoColors.Surface), border = BorderStroke(1.dp, TrenzoColors.Border)) {
            Column(modifier = Modifier.padding(12.dp)) {
              Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                TrenzoImage(source = prod.image, contentDescription = prod.title, modifier = Modifier.size(width = 56.dp, height = 74.dp).clip(RoundedCornerShape(8.dp)))
                Column(modifier = Modifier.weight(1f)) {
                  Text("${prod.code} · ${prod.category}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TrenzoColors.GoldDeep)
                  Text(prod.title, fontSize = 13.5.sp, fontWeight = FontWeight.ExtraBold, maxLines = 2)
                  Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.Bottom) {
                    Text(TrenzoDefaults.formatInr(prod.price), fontWeight = FontWeight.ExtraBold, color = TrenzoColors.Maroon, fontSize = 13.sp)
                    Text(TrenzoDefaults.formatInr(prod.mrp), fontSize = 11.sp, color = TrenzoColors.InkMuted, textDecoration = TextDecoration.LineThrough)
                  }
                  Text("Sizes: ${prod.sizes.joinToString(", ")}", fontSize = 11.sp, color = TrenzoColors.InkSecondary)
                }
              }
              Spacer(Modifier.height(8.dp))
              Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(onClick = { onToggleStock(prod.id) }, modifier = Modifier.weight(1.3f), contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)) {
                  Text(if (prod.inStock) "Mark Out of Stock" else "Mark In Stock", fontSize = 11.sp, color = TrenzoColors.Maroon)
                }
                OutlinedButton(onClick = { onEditProduct(prod) }, modifier = Modifier.weight(0.75f), contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)) {
                  Text("Edit", fontSize = 11.sp, color = TrenzoColors.Maroon)
                }
                OutlinedButton(onClick = { onDeleteProduct(prod.id) }, modifier = Modifier.weight(0.75f), border = BorderStroke(1.dp, TrenzoColors.Danger.copy(alpha = 0.4f)), contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)) {
                  Text("Delete", fontSize = 11.sp, color = TrenzoColors.Danger)
                }
              }
            }
          }
        }
      }

      AdminSubTab.CATEGORIES -> {
        item { AdminCategoriesManager(categories = state.categories, products = state.products, onAdd = onAddCategory, onRemove = onRemoveCategory) }
      }

      AdminSubTab.SETTINGS -> {
        item { AdminSettingsForm(settings = state.settings, onSave = onSaveSettings) }
      }
    }
  }
}

@Composable
private fun KpiTile(value: String, label: String, modifier: Modifier = Modifier) {
  Surface(modifier = modifier, shape = RoundedCornerShape(12.dp), color = TrenzoColors.Surface, border = BorderStroke(1.dp, TrenzoColors.Border)) {
    Column(modifier = Modifier.padding(12.dp)) {
      Text(value, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = TrenzoColors.Maroon, maxLines = 1)
      Text(label, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = TrenzoColors.InkMuted)
    }
  }
}

@Composable
private fun AdminCategoriesManager(
  categories: List<String>,
  products: List<TrenzoProduct>,
  onAdd: (String) -> Unit,
  onRemove: (String) -> Unit
) {
  var newCat by remember { mutableStateOf("") }
  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = TrenzoColors.Surface), border = BorderStroke(1.dp, TrenzoColors.Border)) {
      Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Add Unlimited Categories", fontWeight = FontWeight.ExtraBold, color = TrenzoColors.Maroon, fontSize = 14.5.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
          OutlinedTextField(value = newCat, onValueChange = { newCat = it }, label = { Text("Category Name") }, placeholder = { Text("e.g. Sarees, Kids Wear") }, modifier = Modifier.weight(1f), singleLine = true)
          Button(onClick = { onAdd(newCat); newCat = "" }, enabled = newCat.isNotBlank(), colors = ButtonDefaults.buttonColors(containerColor = TrenzoColors.Maroon), modifier = Modifier.heightIn(min = 52.dp)) {
            Text("Add", fontWeight = FontWeight.Bold)
          }
        }
      }
    }
    categories.forEach { cat ->
      Surface(shape = RoundedCornerShape(10.dp), color = Color.White, border = BorderStroke(1.dp, TrenzoColors.Border), modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
          Column {
            Text(cat, fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
            Text("${products.count { it.category == cat }} products", fontSize = 11.sp, color = TrenzoColors.InkMuted)
          }
          TextButton(onClick = { onRemove(cat) }) { Text("Remove", color = TrenzoColors.Danger, fontWeight = FontWeight.Bold, fontSize = 12.sp) }
        }
      }
    }
  }
}

@Composable
private fun AdminOrderCard(
  order: TrenzoOrder,
  onSetStatus: (String, String) -> Unit,
  onSaveTracking: (String, String, String) -> Unit,
  onViewProof: () -> Unit,
  onCopyUtr: () -> Unit
) {
  var courier by remember(order.courier) { mutableStateOf(order.courier) }
  var trackingId by remember(order.trackingId) { mutableStateOf(order.trackingId) }
  var trackingUrl by remember(order.trackingUrl) { mutableStateOf(order.trackingUrl) }
  var courierMenu by remember { mutableStateOf(false) }
  var showRejectDialog by remember { mutableStateOf(false) }
  val proofBmp = remember(order.screenshotBase64) { decodeBase64Bitmap(order.screenshotBase64)?.asImageBitmap() }

  if (showRejectDialog) {
    RejectOrderDialog(
      orderId = order.orderId,
      onConfirm = { reason -> showRejectDialog = false; onSetStatus("Rejected", reason) },
      onDismiss = { showRejectDialog = false }
    )
  }

  Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = TrenzoColors.Surface), border = BorderStroke(1.dp, TrenzoColors.Border)) {
    Column(modifier = Modifier.padding(12.dp)) {
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Column {
          Text("${order.orderId} · ${TrenzoDefaults.formatInr(order.price)}", fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
          Text("${order.productCode} · Size ${order.size}", fontSize = 11.5.sp, color = TrenzoColors.InkMuted)
        }
        StatusBadge(order.status)
      }
      Spacer(Modifier.height(6.dp))
      Text("${order.customerName} (${order.mobile})", fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
      Text(order.address, fontSize = 12.sp, color = TrenzoColors.InkSecondary)

      Spacer(Modifier.height(8.dp))
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        val payLabel = when {
          order.payerBank.isNotBlank() -> "Bank/Payer: ${order.payerBank}"
          order.utr.isNotBlank() -> "UTR: ${order.utr}"
          else -> order.paymentMode
        }
        Surface(shape = RoundedCornerShape(6.dp), color = Color(0xFFE6F4EA), modifier = Modifier.clickable(onClick = onCopyUtr)) {
          Text(payLabel, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF137333), modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp))
        }
        if (proofBmp != null) {
          Surface(shape = RoundedCornerShape(8.dp), color = TrenzoColors.SurfaceWarm, border = BorderStroke(1.dp, TrenzoColors.BorderStrong), modifier = Modifier.clickable(onClick = onViewProof)) {
            Row(modifier = Modifier.padding(4.dp), verticalAlignment = Alignment.CenterVertically) {
              Image(bitmap = proofBmp, contentDescription = "Proof thumbnail", modifier = Modifier.size(34.dp).clip(RoundedCornerShape(6.dp)))
              Text(" View Proof ", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TrenzoColors.Maroon)
            }
          }
        }
      }

      // One-Click Status Actions
      Spacer(Modifier.height(10.dp))
      Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
        Button(onClick = { onSetStatus("Confirmed", "") }, modifier = Modifier.weight(1.4f), colors = ButtonDefaults.buttonColors(containerColor = TrenzoColors.Success), contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp), shape = RoundedCornerShape(8.dp)) {
          Text("Approve / Verify Paid ✓", fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1)
        }
        Button(onClick = { showRejectDialog = true }, modifier = Modifier.weight(0.8f), colors = ButtonDefaults.buttonColors(containerColor = TrenzoColors.Danger), contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp), shape = RoundedCornerShape(8.dp)) {
          Text("Reject", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, maxLines = 1)
        }
        Button(onClick = { onSetStatus("Packed", "") }, modifier = Modifier.weight(0.8f), colors = ButtonDefaults.buttonColors(containerColor = TrenzoColors.Gold, contentColor = Color(0xFF1A1205)), contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp), shape = RoundedCornerShape(8.dp)) {
          Text("Packed", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, maxLines = 1)
        }
      }
      Spacer(Modifier.height(6.dp))
      Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
        Button(onClick = { onSetStatus("Dispatched", "") }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = TrenzoColors.Info), contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp), shape = RoundedCornerShape(8.dp)) {
          Text("Mark Dispatched", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, maxLines = 1)
        }
        OutlinedButton(onClick = { onSetStatus("Delivered", "") }, modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp), shape = RoundedCornerShape(8.dp)) {
          Text("Mark Delivered", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = TrenzoColors.Maroon, maxLines = 1)
        }
      }

      HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = TrenzoColors.Border)
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(modifier = Modifier.weight(1f)) {
          OutlinedButton(onClick = { courierMenu = true }, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp), contentPadding = PaddingValues(horizontal = 8.dp)) {
            Text(courier.ifBlank { "Courier" }, fontSize = 11.5.sp, maxLines = 1, color = TrenzoColors.Ink)
          }
          DropdownMenu(expanded = courierMenu, onDismissRequest = { courierMenu = false }) {
            TrenzoDefaults.COURIERS.forEach { c ->
              DropdownMenuItem(text = { Text(c) }, onClick = { courier = c; courierMenu = false })
            }
          }
        }
        OutlinedTextField(value = trackingId, onValueChange = { trackingId = it }, label = { Text("Tracking ID", fontSize = 11.sp) }, modifier = Modifier.weight(1f), singleLine = true)
      }
      Spacer(Modifier.height(6.dp))
      OutlinedTextField(value = trackingUrl, onValueChange = { trackingUrl = it }, label = { Text("Tracking Link (optional)", fontSize = 11.sp) }, modifier = Modifier.fillMaxWidth(), singleLine = true)
      Spacer(Modifier.height(8.dp))
      OutlinedButton(onClick = { onSaveTracking(courier, trackingId, trackingUrl) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp)) {
        Text("Save Tracking Details", fontWeight = FontWeight.Bold, color = TrenzoColors.Maroon)
      }
    }
  }
}

@Composable
private fun AdminSettingsForm(settings: StoreSettings, onSave: (StoreSettings) -> Unit) {
  val context = LocalContext.current
  val primary = settings.banners.firstOrNull() ?: TrenzoDefaults.banners.first()
  var storeName by remember(settings.storeName) { mutableStateOf(settings.storeName) }
  var tagline by remember(settings.tagline) { mutableStateOf(settings.tagline) }
  var logoUrl by remember(settings.logoUrl) { mutableStateOf(settings.logoUrl) }
  var logoBase64 by remember(settings.logoBase64) { mutableStateOf(settings.logoBase64) }
  var upiId by remember(settings.upiId) { mutableStateOf(settings.upiId) }
  var qrUrl by remember(settings.qrUrl) { mutableStateOf(settings.qrUrl) }
  var adminEmail by remember(settings.adminEmail) { mutableStateOf(settings.adminEmail) }
  var whatsappEnabled by remember(settings.whatsappEnabled) { mutableStateOf(settings.whatsappEnabled) }
  var waNum1 by remember(settings.waNum1) { mutableStateOf(settings.waNum1) }
  var waNum2 by remember(settings.waNum2) { mutableStateOf(settings.waNum2) }
  var waNum3 by remember(settings.waNum3) { mutableStateOf(settings.waNum3) }
  var waActiveSlot by remember(settings.waActiveSlot) { mutableStateOf(settings.waActiveSlot.coerceIn(1, 3)) }
  var razorpayEnabled by remember(settings.razorpayEnabled) { mutableStateOf(settings.razorpayEnabled) }
  var razorpayKeyId by remember(settings.razorpayKeyId) { mutableStateOf(settings.razorpayKeyId) }
  var bKicker by remember(primary.kicker) { mutableStateOf(primary.kicker) }
  var bTitle by remember(primary.title) { mutableStateOf(primary.title) }
  var bSubtitle by remember(primary.subtitle) { mutableStateOf(primary.subtitle) }

  val logoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
    if (uri != null) {
      val enc = encodeUriToBase64Jpeg(context, uri, 360)
      if (enc != null) logoBase64 = enc
    }
  }

  Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = TrenzoColors.Surface), border = BorderStroke(1.dp, TrenzoColors.Border)) {
    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      Text("Dynamic Branding & Logo", fontWeight = FontWeight.ExtraBold, color = TrenzoColors.Maroon, fontSize = 15.sp)
      Surface(shape = RoundedCornerShape(12.dp), color = TrenzoColors.SurfaceWarm, border = BorderStroke(1.dp, TrenzoColors.BorderStrong), modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
          BrandLogo(settings = settings.copy(logoUrl = logoUrl, logoBase64 = logoBase64), modifier = Modifier.size(60.dp).clip(RoundedCornerShape(10.dp)).background(Color.White).padding(4.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text("Live Logo Preview", fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Text("Updates Splash, Header, Account & Footer.", fontSize = 11.sp, color = TrenzoColors.InkMuted)
            Spacer(Modifier.height(6.dp))
            OutlinedButton(onClick = { logoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)) {
              Icon(Icons.Default.UploadFile, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(4.dp))
              Text("Upload Logo", fontSize = 11.5.sp, color = TrenzoColors.Maroon)
            }
          }
        }
      }
      OutlinedTextField(value = logoUrl, onValueChange = { logoUrl = it }, label = { Text("Logo URL (GDrive auto-converts)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(value = storeName, onValueChange = { storeName = it }, label = { Text("App Name") }, modifier = Modifier.weight(1f), singleLine = true)
        OutlinedTextField(value = tagline, onValueChange = { tagline = it }, label = { Text("Tagline") }, modifier = Modifier.weight(1f), singleLine = true)
      }

      HorizontalDivider(color = TrenzoColors.Border)
      Text("Mode A · Direct UPI Payment", fontWeight = FontWeight.ExtraBold, color = TrenzoColors.Maroon, fontSize = 14.5.sp)
      OutlinedTextField(value = upiId, onValueChange = { upiId = it }, label = { Text("Admin UPI ID") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
      OutlinedTextField(value = qrUrl, onValueChange = { qrUrl = it }, label = { Text("QR Code URL (GDrive auto-converts)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
      OutlinedTextField(value = adminEmail, onValueChange = { adminEmail = it }, label = { Text("Designated Admin Email") }, modifier = Modifier.fillMaxWidth(), singleLine = true)

      HorizontalDivider(color = TrenzoColors.Border)
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f)) {
          Text("Mode B · Optional WhatsApp", fontWeight = FontWeight.ExtraBold, color = Color(0xFF1E8E3E), fontSize = 14.sp)
          Text("Show screenshot / support button with 3 backup numbers.", fontSize = 11.sp, color = TrenzoColors.InkMuted)
        }
        Switch(checked = whatsappEnabled, onCheckedChange = { whatsappEnabled = it }, colors = SwitchDefaults.colors(checkedTrackColor = Color(0xFF1E8E3E)))
      }
      if (whatsappEnabled) {
        listOf(
          Triple(1, "Primary #1", waNum1 to { v: String -> waNum1 = v }),
          Triple(2, "Backup #2", waNum2 to { v: String -> waNum2 = v }),
          Triple(3, "Backup #3", waNum3 to { v: String -> waNum3 = v })
        ).forEach { (slot, label, statePair) ->
          Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            RadioButton(
              selected = waActiveSlot == slot,
              onClick = { waActiveSlot = slot },
              colors = RadioButtonDefaults.colors(selectedColor = Color(0xFF1E8E3E))
            )
            OutlinedTextField(
              value = statePair.first,
              onValueChange = { statePair.second(it.filter(Char::isDigit).take(12)) },
              label = { Text("$label ${if (waActiveSlot == slot) "(Active)" else ""}") },
              placeholder = { Text("91XXXXXXXXXX") },
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
              modifier = Modifier.weight(1f),
              singleLine = true
            )
          }
        }
      }

      HorizontalDivider(color = TrenzoColors.Border)
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f)) {
          Text("Mode C · Razorpay Gateway", fontWeight = FontWeight.ExtraBold, color = Color(0xFF1D4ED8), fontSize = 14.sp)
          Text("Toggle online payment gateway option at checkout.", fontSize = 11.sp, color = TrenzoColors.InkMuted)
        }
        Switch(checked = razorpayEnabled, onCheckedChange = { razorpayEnabled = it }, colors = SwitchDefaults.colors(checkedTrackColor = Color(0xFF1D4ED8)))
      }
      if (razorpayEnabled) {
        OutlinedTextField(
          value = razorpayKeyId,
          onValueChange = { razorpayKeyId = it },
          label = { Text("Razorpay Key ID") },
          placeholder = { Text("rzp_live_XXXXXXXXXX") },
          modifier = Modifier.fillMaxWidth(),
          singleLine = true
        )
      }

      HorizontalDivider(color = TrenzoColors.Border)
      Text("Primary Home Banner", fontWeight = FontWeight.ExtraBold, color = TrenzoColors.Maroon, fontSize = 14.5.sp)
      OutlinedTextField(value = bKicker, onValueChange = { bKicker = it }, label = { Text("Banner Badge") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
      OutlinedTextField(value = bTitle, onValueChange = { bTitle = it }, label = { Text("Banner Title") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
      OutlinedTextField(value = bSubtitle, onValueChange = { bSubtitle = it }, label = { Text("Banner Subtitle") }, modifier = Modifier.fillMaxWidth())

      Button(
        onClick = {
          val updatedBanners = settings.banners.toMutableList().apply {
            val nb = primary.copy(kicker = bKicker.trim(), title = bTitle.trim(), subtitle = bSubtitle.trim())
            if (isEmpty()) add(nb) else set(0, nb)
          }
          onSave(settings.copy(
            storeName = storeName.trim().ifBlank { "RR Nova" },
            tagline = tagline.trim(),
            logoUrl = formatImageUrl(logoUrl),
            logoBase64 = logoBase64,
            upiId = upiId.trim(),
            qrUrl = formatImageUrl(qrUrl).ifBlank { "./assets/upi-qr.svg" },
            adminEmail = adminEmail.trim(),
            whatsappEnabled = whatsappEnabled,
            waNum1 = waNum1.trim(),
            waNum2 = waNum2.trim(),
            waNum3 = waNum3.trim(),
            waActiveSlot = waActiveSlot.coerceIn(1, 3),
            razorpayEnabled = razorpayEnabled,
            razorpayKeyId = razorpayKeyId.trim(),
            banners = updatedBanners
          ))
        },
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(containerColor = TrenzoColors.Maroon)
      ) { Text("Save Branding & Settings", fontWeight = FontWeight.Bold) }
    }
  }
}
