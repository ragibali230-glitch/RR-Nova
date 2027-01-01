package com.example.trenzo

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
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProductDetailDialog(
  product: TrenzoProduct,
  isWishlisted: Boolean = false,
  onToggleWishlist: () -> Unit = {},
  onDismiss: () -> Unit,
  onWatchVideo: () -> Unit,
  onAddToBag: (String) -> Unit,
  onOrderNow: (String) -> Unit
) {
  val sizes = product.sizes.ifEmpty { TrenzoDefaults.ALL_SIZES }
  var selectedSize by remember { mutableStateOf(sizes.first()) }
  var showChart by remember { mutableStateOf(false) }
  val pct = TrenzoDefaults.discountPercent(product.price, product.mrp)
  val chartInfo = TrenzoDefaults.SIZE_CHART.find { it.size == selectedSize }

  Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
    Surface(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 24.dp), shape = RoundedCornerShape(22.dp), color = TrenzoColors.Bg) {
      Column {
        Row(modifier = Modifier.fillMaxWidth().background(Color.White).padding(start = 16.dp, end = 6.dp, top = 8.dp, bottom = 8.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
          Text("${product.code} · ${product.category}", fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, modifier = Modifier.weight(1f))
          IconButton(onClick = onToggleWishlist, modifier = Modifier.testTag("detail_wishlist_button")) {
            Icon(
              imageVector = if (isWishlisted) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
              contentDescription = if (isWishlisted) "Remove from Wishlist" else "Save to Wishlist",
              tint = if (isWishlisted) TrenzoColors.Maroon else TrenzoColors.Ink
            )
          }
          IconButton(onClick = onDismiss) { Icon(Icons.Default.Close, contentDescription = "Close") }
        }
        HorizontalDivider(color = TrenzoColors.Border)
        Column(modifier = Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()).padding(16.dp)) {
          Box(modifier = Modifier.fillMaxWidth().aspectRatio(3f / 3.6f).clip(RoundedCornerShape(16.dp)).background(TrenzoColors.SurfaceAlt)) {
            TrenzoImage(source = product.image, contentDescription = product.title, modifier = Modifier.matchParentSize())
            if (pct > 0) {
              Surface(modifier = Modifier.align(Alignment.TopEnd).padding(10.dp), shape = RoundedCornerShape(6.dp), color = TrenzoColors.Gold) {
                Text("$pct% OFF", color = Color(0xFF1A1205), fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
              }
            }
            if (product.videoUrl.isNotBlank()) {
              Surface(modifier = Modifier.align(Alignment.BottomStart).padding(10.dp).clickable(onClick = onWatchVideo), shape = RoundedCornerShape(50), color = Color.White.copy(alpha = 0.94f), border = BorderStroke(1.dp, TrenzoColors.MaroonBorder)) {
                Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                  Icon(Icons.Default.PlayArrow, contentDescription = null, tint = TrenzoColors.Maroon, modifier = Modifier.size(16.dp))
                  Text(" Watch Real Video", color = TrenzoColors.Maroon, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                }
              }
            }
          }
          Spacer(Modifier.height(12.dp))
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(product.fabric.uppercase(), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TrenzoColors.GoldDeep)
            StatusBadge(if (product.inStock) "In Stock" else "Out of Stock")
          }
          Spacer(Modifier.height(4.dp))
          Text(product.title, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold, color = TrenzoColors.Ink)
          Spacer(Modifier.height(6.dp))
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Bottom) {
            Text(TrenzoDefaults.formatInr(product.price), fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = TrenzoColors.Maroon)
            if (product.mrp > product.price) {
              Text(TrenzoDefaults.formatInr(product.mrp), fontSize = 14.sp, color = TrenzoColors.InkMuted, textDecoration = TextDecoration.LineThrough)
              Text("Save ${TrenzoDefaults.formatInr(product.mrp - product.price)}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TrenzoColors.Success)
            }
          }
          Spacer(Modifier.height(8.dp))
          Text(product.description, fontSize = 13.sp, color = TrenzoColors.InkSecondary, lineHeight = 19.sp)
          Spacer(Modifier.height(14.dp))

          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Select Size", fontSize = 13.5.sp, fontWeight = FontWeight.ExtraBold)
            TextButton(onClick = { showChart = true }) {
              Text("Size Chart (in inches)", color = TrenzoColors.Maroon, fontWeight = FontWeight.Bold, fontSize = 12.sp, textDecoration = TextDecoration.Underline)
            }
          }

          FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            sizes.forEach { sz ->
              val active = sz == selectedSize
              Surface(
                modifier = Modifier.heightIn(min = 48.dp).clickable { selectedSize = sz },
                shape = RoundedCornerShape(10.dp),
                color = if (active) TrenzoColors.Maroon else Color.White,
                border = BorderStroke(1.5.dp, if (active) TrenzoColors.Maroon else TrenzoColors.BorderStrong)
              ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 16.dp)) {
                  Text(sz, color = if (active) Color.White else TrenzoColors.Ink, fontWeight = FontWeight.ExtraBold, fontSize = 13.5.sp)
                }
              }
            }
          }
          if (chartInfo != null) {
            Spacer(Modifier.height(6.dp))
            Text("Size ${chartInfo.size}: Chest ${chartInfo.chest} · Length ${chartInfo.kurtiLen}", fontSize = 11.5.sp, color = TrenzoColors.InkMuted)
          }
        }
        HorizontalDivider(color = TrenzoColors.Border)
        Row(
          modifier = Modifier.fillMaxWidth().background(Color.White).padding(14.dp),
          horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          OutlinedButton(
            onClick = { onAddToBag(selectedSize) },
            enabled = product.inStock,
            modifier = Modifier.weight(0.9f).heightIn(min = 48.dp).testTag("add_to_bag_button"),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.5.dp, if (product.inStock) TrenzoColors.Maroon else TrenzoColors.Border)
          ) {
            Text("Add to Bag", color = if (product.inStock) TrenzoColors.Maroon else TrenzoColors.InkMuted, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, maxLines = 1)
          }
          Button(
            onClick = { onOrderNow(selectedSize) },
            enabled = product.inStock,
            modifier = Modifier.weight(1.25f).heightIn(min = 48.dp).testTag("order_now_button"),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = TrenzoColors.Maroon)
          ) { Text(if (product.inStock) "Order · ${TrenzoDefaults.formatInr(product.price)}" else "Out of Stock", fontWeight = FontWeight.ExtraBold, fontSize = 13.5.sp, maxLines = 1) }
        }
      }
    }
  }

  if (showChart) {
    SizeChartDialog(selectedSize = selectedSize, onSelectSize = { picked -> if (sizes.contains(picked)) selectedSize = picked }, onDismiss = { showChart = false })
  }
}

@Composable
fun CheckoutDialog(
  product: TrenzoProduct,
  size: String,
  userProfile: UserProfile?,
  settings: StoreSettings,
  upiIntentUrl: String,
  onCopyUpi: (String) -> Unit,
  onOpenUpiApp: (String) -> Unit,
  onOpenRazorpay: () -> Unit,
  onDismiss: () -> Unit,
  onSubmitOrder: (customerName: String, mobile: String, address: String, payerBank: String, paymentMode: String) -> Unit
) {
  var customerName by remember { mutableStateOf(userProfile?.fullName ?: "") }
  var mobile by remember { mutableStateOf(userProfile?.mobile ?: "") }
  var address by remember { mutableStateOf(userProfile?.address ?: "") }
  var payerBank by remember { mutableStateOf("") }
  var paymentMode by remember { mutableStateOf("UPI Intent") }
  var policyChecked by remember { mutableStateOf(false) }
  var errorText by remember { mutableStateOf<String?>(null) }

  val customQrUrl = remember(settings.qrUrl) { formatImageUrl(settings.qrUrl) }
  val hasCustomQr = settings.qrBase64.isNotBlank() ||
    (customQrUrl.startsWith("https://") || customQrUrl.startsWith("http://"))

  Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
    Surface(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 20.dp), shape = RoundedCornerShape(22.dp), color = TrenzoColors.Bg) {
      Column {
        Row(modifier = Modifier.fillMaxWidth().background(Color.White).padding(start = 16.dp, end = 6.dp, top = 8.dp, bottom = 8.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
          Text("Fast Prepaid Checkout", fontWeight = FontWeight.ExtraBold, fontSize = 15.5.sp)
          IconButton(onClick = onDismiss) { Icon(Icons.Default.Close, contentDescription = "Close") }
        }
        HorizontalDivider(color = TrenzoColors.Border)
        Column(modifier = Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Surface(shape = RoundedCornerShape(12.dp), color = Color.White, border = BorderStroke(1.dp, TrenzoColors.Border)) {
            Row(modifier = Modifier.padding(10.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
              TrenzoImage(source = product.image, contentDescription = product.title, modifier = Modifier.size(width = 50.dp, height = 66.dp).clip(RoundedCornerShape(8.dp)))
              Column(modifier = Modifier.weight(1f)) {
                Text(product.title, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 2)
                Text("${product.code} · Size $size", fontSize = 11.5.sp, color = TrenzoColors.InkSecondary)
                Text("Payable: ${TrenzoDefaults.formatInr(product.price)}", fontWeight = FontWeight.ExtraBold, fontSize = 14.5.sp, color = TrenzoColors.Maroon)
              }
            }
          }

          Surface(shape = RoundedCornerShape(14.dp), color = TrenzoColors.SurfaceWarm, border = BorderStroke(1.5.dp, TrenzoColors.GoldLight)) {
            Column(modifier = Modifier.fillMaxWidth().padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
              Text("STEP 1 · PAY ${TrenzoDefaults.formatInr(product.price)} VIA UPI", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = TrenzoColors.Maroon, letterSpacing = 0.8.sp)
              Spacer(Modifier.height(10.dp))

              Button(
                onClick = {
                  paymentMode = "UPI Intent"
                  onOpenUpiApp(upiIntentUrl)
                },
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("pay_upi_intent_button"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF137333), contentColor = Color.White)
              ) {
                Text("Pay ${TrenzoDefaults.formatInr(product.price)} via UPI App →", fontWeight = FontWeight.ExtraBold, fontSize = 13.5.sp)
              }
              Spacer(Modifier.height(6.dp))
              Text("Opens GPay, PhonePe, Paytm or BHIM directly", fontSize = 10.5.sp, color = TrenzoColors.InkMuted)

              Spacer(Modifier.height(10.dp))
              if (hasCustomQr) {
                val qrSource = if (settings.qrBase64.isNotBlank()) "data:image/jpeg;base64,${settings.qrBase64}" else customQrUrl
                TrenzoImage(source = qrSource, contentDescription = "UPI QR code", modifier = Modifier.size(152.dp).clip(RoundedCornerShape(12.dp)).background(Color.White).border(1.dp, TrenzoColors.BorderStrong, RoundedCornerShape(12.dp)))
              } else {
                TrenzoQrPlaceholder(modifier = Modifier.size(152.dp))
              }
              Spacer(Modifier.height(10.dp))
              Surface(shape = RoundedCornerShape(50), color = Color.White, border = BorderStroke(1.dp, TrenzoColors.BorderStrong)) {
                Row(modifier = Modifier.padding(start = 14.dp, end = 6.dp, top = 4.dp, bottom = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                  Text(settings.upiId, fontWeight = FontWeight.ExtraBold, fontSize = 12.5.sp)
                  Spacer(Modifier.width(8.dp))
                  Button(onClick = { onCopyUpi(settings.upiId) }, shape = RoundedCornerShape(50), colors = ButtonDefaults.buttonColors(containerColor = TrenzoColors.Maroon), contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)) {
                    Text("Copy", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                  }
                }
              }

              if (settings.razorpayEnabled && settings.razorpayKeyId.isNotBlank()) {
                Spacer(Modifier.height(10.dp))
                OutlinedButton(
                  onClick = {
                    paymentMode = "Razorpay Gateway"
                    onOpenRazorpay()
                  },
                  modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                  shape = RoundedCornerShape(12.dp),
                  border = BorderStroke(1.5.dp, Color(0xFF1D4ED8))
                ) {
                  Text("Pay Online (Razorpay Ready)", color = Color(0xFF1D4ED8), fontWeight = FontWeight.ExtraBold, fontSize = 12.5.sp)
                }
              }
            }
          }

          if (errorText != null) {
            Surface(shape = RoundedCornerShape(8.dp), color = TrenzoColors.DangerBg, modifier = Modifier.fillMaxWidth()) {
              Text(errorText ?: "", color = TrenzoColors.Danger, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(10.dp))
            }
          }

          Text("STEP 2 · DELIVERY DETAILS", fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold, color = TrenzoColors.Maroon)
          OutlinedTextField(value = customerName, onValueChange = { customerName = it }, label = { Text("Real Full Name *") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
          OutlinedTextField(value = mobile, onValueChange = { mobile = it.filter(Char::isDigit).take(10) }, label = { Text("10-Digit Mobile Number *") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), modifier = Modifier.fillMaxWidth(), singleLine = true)
          OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Full Address (Pincode & Landmark) *") }, modifier = Modifier.fillMaxWidth(), minLines = 2)

          Text("STEP 3 · PAYMENT CONFIRMATION", fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold, color = TrenzoColors.Maroon)
          OutlinedTextField(
            value = payerBank,
            onValueChange = { payerBank = it },
            label = { Text("Payer / Bank Name *") },
            placeholder = { Text("e.g. Rahul Kumar / SBI") },
            supportingText = { Text("No heavy screenshot upload required — helps quick bank match.") },
            modifier = Modifier.fillMaxWidth().testTag("payer_bank_input"),
            singleLine = true
          )

          Surface(shape = RoundedCornerShape(12.dp), color = TrenzoColors.GoldSoft, border = BorderStroke(1.dp, TrenzoColors.GoldLight), modifier = Modifier.fillMaxWidth().clickable { policyChecked = !policyChecked }) {
            Row(modifier = Modifier.padding(8.dp), verticalAlignment = Alignment.Top) {
              Checkbox(checked = policyChecked, onCheckedChange = { policyChecked = it }, colors = CheckboxDefaults.colors(checkedColor = TrenzoColors.Maroon), modifier = Modifier.testTag("policy_checkbox"))
              Text(TrenzoDefaults.POLICY_TEXT, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF3B2D0F), lineHeight = 16.sp, modifier = Modifier.padding(top = 10.dp, end = 6.dp))
            }
          }
        }
        HorizontalDivider(color = TrenzoColors.Border)
        Box(modifier = Modifier.fillMaxWidth().background(Color.White).padding(14.dp)) {
          Button(
            onClick = {
              errorText = when {
                customerName.trim().length < 2 -> "Please enter your real full name."
                mobile.length != 10 -> "Please enter a valid 10-digit mobile number."
                address.trim().length < 10 -> "Please enter full delivery address with pincode & landmark."
                payerBank.trim().length < 2 -> "Please enter payer / bank name (e.g. Rahul Kumar / SBI)."
                else -> null
              }
              if (errorText == null) onSubmitOrder(customerName, mobile, address, payerBank, paymentMode)
            },
            enabled = policyChecked,
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("submit_order_button"),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = TrenzoColors.Maroon)
          ) { Text("Confirm Order · ${TrenzoDefaults.formatInr(product.price)}", fontWeight = FontWeight.ExtraBold) }
        }
      }
    }
  }
}

@Composable
fun OrderSuccessDialog(
  order: TrenzoOrder,
  whatsappUrl: String?,
  onOpenWhatsapp: (String) -> Unit,
  onViewOrders: () -> Unit,
  onDismiss: () -> Unit
) {
  val dateLabel = remember(order.createdAtMillis) {
    java.text.SimpleDateFormat("dd MMM yyyy, hh:mm a", java.util.Locale.ENGLISH).format(java.util.Date(order.createdAtMillis))
  }
  Dialog(onDismissRequest = onDismiss) {
    Surface(shape = RoundedCornerShape(22.dp), color = Color.White, border = BorderStroke(1.5.dp, Color(0xFFA7D7B5))) {
      Column(modifier = Modifier.padding(20.dp).verticalScroll(rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
          modifier = Modifier.size(56.dp).clip(CircleShape).background(Color(0xFFE6F4EA)),
          contentAlignment = Alignment.Center
        ) {
          Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF137333), modifier = Modifier.size(34.dp))
        }
        Spacer(Modifier.height(10.dp))
        Text("Order Placed & Payment Entry Received ✓", fontSize = 15.5.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF137333), textAlign = TextAlign.Center)
        Spacer(Modifier.height(8.dp))
        Text(order.orderId, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = TrenzoColors.Maroon)
        Spacer(Modifier.height(4.dp))
        StatusBadge(order.status)
        Spacer(Modifier.height(14.dp))

        Surface(shape = RoundedCornerShape(12.dp), color = Color(0xFFF3FBF5), border = BorderStroke(1.dp, Color(0xFFC8E6CE)), modifier = Modifier.fillMaxWidth()) {
          Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            ReceiptRow("Date", dateLabel)
            ReceiptRow("Customer", "${order.customerName} (${order.mobile})")
            ReceiptRow("Item", "${order.productCode} · Size ${order.size}")
            ReceiptRow("Amount", TrenzoDefaults.formatInr(order.price))
            ReceiptRow("Bank / Payer", order.payerBank.ifBlank { order.utr })
            ReceiptRow("Address", order.address)
          }
        }
        Spacer(Modifier.height(12.dp))
        Text(
          "Final confirmation usually updates within 15–30 minutes after bank verification.",
          fontSize = 12.sp,
          color = Color(0xFF1B5E20),
          fontWeight = FontWeight.Medium,
          textAlign = TextAlign.Center,
          lineHeight = 16.sp
        )
        if (!whatsappUrl.isNullOrBlank()) {
          Spacer(Modifier.height(12.dp))
          Button(
            onClick = { onOpenWhatsapp(whatsappUrl) },
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E8E3E), contentColor = Color.White)
          ) {
            Text("Send Screenshot on WhatsApp", fontWeight = FontWeight.Bold)
          }
        }
        Spacer(Modifier.height(10.dp))
        Button(onClick = onViewOrders, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp), shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = TrenzoColors.Maroon)) {
          Text("View My Orders", fontWeight = FontWeight.Bold)
        }
      }
    }
  }
}

@Composable
private fun ReceiptRow(label: String, value: String) {
  Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
    Text(label, fontSize = 11.5.sp, color = TrenzoColors.InkMuted, fontWeight = FontWeight.SemiBold, modifier = Modifier.width(86.dp))
    Text(value, fontSize = 11.5.sp, color = TrenzoColors.Ink, fontWeight = FontWeight.Bold, textAlign = TextAlign.End, modifier = Modifier.weight(1f))
  }
}

@Composable
fun SettingsDialog(
  settings: StoreSettings,
  userProfile: UserProfile?,
  demoAdminEnabled: Boolean,
  onSaveProfile: (UserProfile) -> Unit,
  onToggleDemoAdmin: (Boolean) -> Unit,
  onResetCatalog: () -> Unit,
  onDismiss: () -> Unit
) {
  var fullName by remember { mutableStateOf(userProfile?.fullName ?: "") }
  var mobile by remember { mutableStateOf(userProfile?.mobile ?: "") }
  var email by remember { mutableStateOf(userProfile?.email ?: "") }
  var address by remember { mutableStateOf(userProfile?.address ?: "") }

  Dialog(onDismissRequest = onDismiss) {
    Surface(shape = RoundedCornerShape(22.dp), color = TrenzoColors.Bg) {
      Column(modifier = Modifier.padding(16.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
          Text("Account & Settings", fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
          IconButton(onClick = onDismiss) { Icon(Icons.Default.Close, contentDescription = "Close") }
        }

        Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
          BrandLogo(settings = settings, modifier = Modifier.size(64.dp).clip(RoundedCornerShape(14.dp)))
          Spacer(Modifier.height(6.dp))
          Text(settings.storeName, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = TrenzoColors.Maroon, letterSpacing = 2.sp)
          Text(settings.tagline.uppercase(), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = TrenzoColors.GoldDeep, letterSpacing = 1.2.sp)
        }

        Surface(shape = RoundedCornerShape(12.dp), color = Color.White, border = BorderStroke(1.dp, TrenzoColors.Border)) {
          Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(if (userProfile?.fullName?.isNotBlank() == true) "Update Your Profile & Address" else "Create Account / Save Profile", fontWeight = FontWeight.ExtraBold, fontSize = 13.5.sp, color = TrenzoColors.Maroon)
            OutlinedTextField(value = fullName, onValueChange = { fullName = it }, label = { Text("Real Full Name *") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            OutlinedTextField(value = mobile, onValueChange = { mobile = it.filter(Char::isDigit).take(10) }, label = { Text("10-Digit Mobile *") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), modifier = Modifier.fillMaxWidth(), singleLine = true)
            OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email (optional)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Full Delivery Address *") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
            Button(
              onClick = {
                onSaveProfile(UserProfile(fullName = fullName.trim(), mobile = mobile.trim(), email = email.trim(), address = address.trim(), role = userProfile?.role ?: "customer"))
                onDismiss()
              },
              enabled = fullName.trim().length >= 2 && mobile.length == 10 && address.trim().length >= 8,
              modifier = Modifier.fillMaxWidth().heightIn(min = 46.dp),
              colors = ButtonDefaults.buttonColors(containerColor = TrenzoColors.Maroon),
              shape = RoundedCornerShape(10.dp)
            ) { Text("Save Profile", fontWeight = FontWeight.Bold) }
          }
        }

        Surface(shape = RoundedCornerShape(12.dp), color = Color.White, border = BorderStroke(1.dp, TrenzoColors.Border)) {
          Row(modifier = Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
              Text("Demo Admin Mode", fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
              Text("Unlocks hidden Admin dashboard (auto-enabled for ${settings.adminEmail})", fontSize = 11.sp, color = TrenzoColors.InkMuted)
            }
            Switch(checked = demoAdminEnabled, onCheckedChange = onToggleDemoAdmin, colors = SwitchDefaults.colors(checkedTrackColor = TrenzoColors.Maroon), modifier = Modifier.testTag("demo_admin_switch"))
          }
        }

        OutlinedButton(onClick = { onResetCatalog(); onDismiss() }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
          Text("Reset Store Catalog to Default", color = TrenzoColors.Maroon, fontWeight = FontWeight.Bold)
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProductEditorDialog(
  existing: TrenzoProduct?,
  categories: List<String>,
  nextCode: String,
  onSave: (TrenzoProduct, Boolean) -> Unit,
  onDismiss: () -> Unit
) {
  val context = LocalContext.current
  val isEdit = existing != null
  var code by remember { mutableStateOf(existing?.code ?: nextCode) }
  var title by remember { mutableStateOf(existing?.title ?: "") }
  var category by remember { mutableStateOf(existing?.category ?: (categories.firstOrNull() ?: "Kurti")) }
  var price by remember { mutableStateOf(existing?.price?.toString() ?: "799") }
  var mrp by remember { mutableStateOf(existing?.mrp?.toString() ?: "1499") }
  var fabric by remember { mutableStateOf(existing?.fabric ?: "Cotton-Silk Blend") }
  var image by remember { mutableStateOf(existing?.image ?: "./assets/product-kurti.jpg") }
  var videoUrl by remember { mutableStateOf(existing?.videoUrl ?: "") }
  var description by remember { mutableStateOf(existing?.description ?: "") }
  var inStock by remember { mutableStateOf(existing?.inStock ?: true) }
  var catMenu by remember { mutableStateOf(false) }
  val sizes = remember { mutableStateListOf<String>().apply { addAll(existing?.sizes ?: listOf("S", "M", "L", "XL", "XXL")) } }

  val imgPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
    if (uri != null) encodeUriToBase64Jpeg(context, uri, 720)?.let { image = "data:image/jpeg;base64,$it" }
  }

  Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
    Surface(modifier = Modifier.fillMaxWidth().padding(14.dp), shape = RoundedCornerShape(22.dp), color = TrenzoColors.Bg) {
      Column {
        Row(modifier = Modifier.fillMaxWidth().background(Color.White).padding(start = 16.dp, end = 6.dp, top = 8.dp, bottom = 8.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
          Text(if (isEdit) "Edit ${existing?.code}" else "Add New Product", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
          IconButton(onClick = onDismiss) { Icon(Icons.Default.Close, contentDescription = "Close") }
        }
        HorizontalDivider(color = TrenzoColors.Border)
        Column(modifier = Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(value = code, onValueChange = { code = it }, label = { Text("Code *") }, modifier = Modifier.weight(1f), singleLine = true)
            Box(modifier = Modifier.weight(1f)) {
              OutlinedButton(onClick = { catMenu = true }, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)) { Text(category, color = TrenzoColors.Ink, maxLines = 1) }
              DropdownMenu(expanded = catMenu, onDismissRequest = { catMenu = false }) {
                categories.forEach { c -> DropdownMenuItem(text = { Text(c) }, onClick = { category = c; catMenu = false }) }
              }
            }
          }
          OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Product Title *") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(value = price, onValueChange = { price = it.filter(Char::isDigit) }, label = { Text("Price (₹) *") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f), singleLine = true)
            OutlinedTextField(value = mrp, onValueChange = { mrp = it.filter(Char::isDigit) }, label = { Text("MRP (₹)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f), singleLine = true)
          }
          FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            TrenzoDefaults.ALL_SIZES.forEach { sz ->
              val checked = sizes.contains(sz)
              Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { if (checked) sizes.remove(sz) else sizes.add(sz) }) {
                Checkbox(checked = checked, onCheckedChange = { if (it && !sizes.contains(sz)) sizes.add(sz) else if (!it) sizes.remove(sz) }, colors = CheckboxDefaults.colors(checkedColor = TrenzoColors.Maroon))
                Text(sz, fontSize = 12.sp, fontWeight = FontWeight.Bold)
              }
            }
          }
          OutlinedTextField(value = fabric, onValueChange = { fabric = it }, label = { Text("Fabric") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
          OutlinedTextField(
            value = image,
            onValueChange = { image = it },
            label = { Text("Image URL (GDrive auto-converts)") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
          )
          OutlinedButton(onClick = { imgPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Default.UploadFile, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text("Upload Product Photo", color = TrenzoColors.Maroon, fontWeight = FontWeight.Bold)
          }
          OutlinedTextField(value = videoUrl, onValueChange = { videoUrl = it }, label = { Text("Video URL (optional)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
          OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Description") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("In Stock", fontWeight = FontWeight.Bold)
            Switch(checked = inStock, onCheckedChange = { inStock = it }, colors = SwitchDefaults.colors(checkedTrackColor = TrenzoColors.Maroon))
          }
        }
        HorizontalDivider(color = TrenzoColors.Border)
        Box(modifier = Modifier.fillMaxWidth().background(Color.White).padding(14.dp)) {
          Button(
            onClick = {
              val item = TrenzoProduct(
                id = existing?.id ?: "p-${System.currentTimeMillis()}",
                code = code.trim(), title = title.trim(), category = category,
                price = price.toIntOrNull() ?: 0, mrp = mrp.toIntOrNull() ?: 0,
                sizes = sizes.toList().ifEmpty { TrenzoDefaults.ALL_SIZES },
                inStock = inStock, fabric = fabric.trim(), description = description.trim(),
                image = formatImageUrl(image).ifBlank { "./assets/product-kurti.jpg" }, videoUrl = videoUrl.trim()
              )
              onSave(item, isEdit)
            },
            enabled = code.isNotBlank() && title.isNotBlank() && (price.toIntOrNull() ?: 0) > 0,
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = TrenzoColors.Maroon)
          ) { Text(if (isEdit) "Save Changes" else "Add to Store", fontWeight = FontWeight.Bold) }
        }
      }
    }
  }
}

@Composable
fun WishlistDialog(
  products: List<TrenzoProduct>,
  onOpenProduct: (TrenzoProduct) -> Unit,
  onRemoveWishlist: (String) -> Unit,
  onAddToBag: (TrenzoProduct) -> Unit,
  onDismiss: () -> Unit
) {
  Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
    Surface(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 28.dp), shape = RoundedCornerShape(22.dp), color = TrenzoColors.Bg) {
      Column {
        Row(modifier = Modifier.fillMaxWidth().background(Color.White).padding(start = 16.dp, end = 6.dp, top = 8.dp, bottom = 8.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
          Text("My Wishlist (${products.size})", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
          IconButton(onClick = onDismiss) { Icon(Icons.Default.Close, contentDescription = "Close") }
        }
        HorizontalDivider(color = TrenzoColors.Border)
        if (products.isEmpty()) {
          Column(modifier = Modifier.fillMaxWidth().padding(28.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Outlined.FavoriteBorder, contentDescription = null, tint = TrenzoColors.Maroon, modifier = Modifier.size(36.dp))
            Spacer(Modifier.height(8.dp))
            Text("Your Wishlist is empty", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Text("Tap the heart icon on any style to save it for later.", fontSize = 12.sp, color = TrenzoColors.InkSecondary, textAlign = TextAlign.Center)
          }
        } else {
          Column(modifier = Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()).padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            products.forEach { p ->
              Surface(shape = RoundedCornerShape(14.dp), color = Color.White, border = BorderStroke(1.dp, TrenzoColors.Border), modifier = Modifier.fillMaxWidth().clickable { onOpenProduct(p) }) {
                Row(modifier = Modifier.padding(10.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                  TrenzoImage(source = p.image, contentDescription = p.title, modifier = Modifier.size(width = 58.dp, height = 76.dp).clip(RoundedCornerShape(10.dp)))
                  Column(modifier = Modifier.weight(1f)) {
                    Text(p.code, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = TrenzoColors.GoldDeep)
                    Text(p.title, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 2)
                    Text(TrenzoDefaults.formatInr(p.price), fontSize = 13.5.sp, fontWeight = FontWeight.ExtraBold, color = TrenzoColors.Maroon)
                    Spacer(Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                      if (p.inStock) {
                        Button(
                          onClick = { onAddToBag(p) },
                          colors = ButtonDefaults.buttonColors(containerColor = TrenzoColors.Maroon),
                          shape = RoundedCornerShape(8.dp),
                          contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                          modifier = Modifier.heightIn(min = 36.dp)
                        ) { Text("Add to Bag", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                      }
                      TextButton(onClick = { onRemoveWishlist(p.id) }) {
                        Text("Remove", fontSize = 11.sp, color = TrenzoColors.Danger, fontWeight = FontWeight.Bold)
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
}

@Composable
fun CartDialog(
  cartItems: List<CartItem>,
  products: List<TrenzoProduct>,
  onUpdateQty: (Int, Int) -> Unit,
  onRemoveItem: (Int) -> Unit,
  onCheckoutFirst: (TrenzoProduct, String) -> Unit,
  onDismiss: () -> Unit
) {
  val enriched = remember(cartItems, products) {
    cartItems.mapIndexedNotNull { idx, item ->
      val p = products.find { it.id == item.productId } ?: return@mapIndexedNotNull null
      Triple(idx, item, p)
    }
  }
  val total = remember(enriched) { enriched.sumOf { (_, item, p) -> p.price * item.qty } }

  Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
    Surface(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 28.dp), shape = RoundedCornerShape(22.dp), color = TrenzoColors.Bg) {
      Column {
        Row(modifier = Modifier.fillMaxWidth().background(Color.White).padding(start = 16.dp, end = 6.dp, top = 8.dp, bottom = 8.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
          Text("Shopping Bag (${cartItems.sumOf { it.qty }})", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
          IconButton(onClick = onDismiss) { Icon(Icons.Default.Close, contentDescription = "Close") }
        }
        HorizontalDivider(color = TrenzoColors.Border)
        if (enriched.isEmpty()) {
          Column(modifier = Modifier.fillMaxWidth().padding(28.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Outlined.ShoppingBag, contentDescription = null, tint = TrenzoColors.Maroon, modifier = Modifier.size(36.dp))
            Spacer(Modifier.height(8.dp))
            Text("Your Bag is empty", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Text("Add styles with your preferred size to checkout anytime.", fontSize = 12.sp, color = TrenzoColors.InkSecondary, textAlign = TextAlign.Center)
          }
        } else {
          Column(modifier = Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()).padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            enriched.forEach { (idx, item, p) ->
              Surface(shape = RoundedCornerShape(14.dp), color = Color.White, border = BorderStroke(1.dp, TrenzoColors.Border), modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(10.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                  TrenzoImage(source = p.image, contentDescription = p.title, modifier = Modifier.size(width = 58.dp, height = 76.dp).clip(RoundedCornerShape(10.dp)))
                  Column(modifier = Modifier.weight(1f)) {
                    Text(p.title, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 2)
                    Text("${p.code} · Size ${item.size}", fontSize = 11.sp, color = TrenzoColors.InkSecondary)
                    Text(TrenzoDefaults.formatInr(p.price * item.qty), fontSize = 13.5.sp, fontWeight = FontWeight.ExtraBold, color = TrenzoColors.Maroon)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                      IconButton(onClick = { onUpdateQty(idx, -1) }) {
                        Icon(Icons.Default.Remove, contentDescription = "Decrease quantity", tint = TrenzoColors.Maroon)
                      }
                      Text("${item.qty}", fontWeight = FontWeight.ExtraBold, fontSize = 13.5.sp)
                      IconButton(onClick = { onUpdateQty(idx, 1) }) {
                        Icon(Icons.Default.Add, contentDescription = "Increase quantity", tint = TrenzoColors.Maroon)
                      }
                      Spacer(Modifier.weight(1f))
                      IconButton(onClick = { onRemoveItem(idx) }) {
                        Icon(Icons.Default.DeleteOutline, contentDescription = "Remove item", tint = TrenzoColors.Danger)
                      }
                    }
                  }
                }
              }
            }
          }
          HorizontalDivider(color = TrenzoColors.Border)
          Column(modifier = Modifier.fillMaxWidth().background(Color.White).padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
              Text("Bag Total", fontWeight = FontWeight.Bold, color = TrenzoColors.InkSecondary)
              Text(TrenzoDefaults.formatInr(total), fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = TrenzoColors.Maroon)
            }
            val first = enriched.first()
            Button(
              onClick = { onCheckoutFirst(first.third, first.second.size) },
              modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("bag_checkout_button"),
              shape = RoundedCornerShape(12.dp),
              colors = ButtonDefaults.buttonColors(containerColor = TrenzoColors.Maroon)
            ) {
              Text("Proceed to Prepaid Checkout (${first.third.code})", fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
            }
          }
        }
      }
    }
  }
}

@Composable
fun RejectOrderDialog(
  orderId: String,
  onConfirm: (String) -> Unit,
  onDismiss: () -> Unit
) {
  var reason by remember { mutableStateOf("Payment entry could not be matched") }
  Dialog(onDismissRequest = onDismiss) {
    Surface(shape = RoundedCornerShape(20.dp), color = Color.White, border = BorderStroke(1.dp, TrenzoColors.Border)) {
      Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Reject Order $orderId", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = TrenzoColors.Danger)
        Text("Provide a brief reason shown to the customer in My Orders.", fontSize = 12.sp, color = TrenzoColors.InkSecondary)
        OutlinedTextField(
          value = reason,
          onValueChange = { reason = it },
          label = { Text("Rejection Reason") },
          modifier = Modifier.fillMaxWidth().testTag("reject_reason_input"),
          minLines = 2
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
          OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f).heightIn(min = 48.dp), shape = RoundedCornerShape(10.dp)) {
            Text("Cancel", color = TrenzoColors.Ink, fontWeight = FontWeight.Bold)
          }
          Button(
            onClick = { onConfirm(reason.trim().ifBlank { "Payment entry could not be matched" }) },
            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("confirm_reject_button"),
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(containerColor = TrenzoColors.Danger)
          ) {
            Text("Reject", fontWeight = FontWeight.Bold)
          }
        }
      }
    }
  }
}
