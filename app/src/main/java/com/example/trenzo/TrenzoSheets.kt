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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.UploadFile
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
  onDismiss: () -> Unit,
  onWatchVideo: () -> Unit,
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
          Text("${product.code} · ${product.category}", fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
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
        Box(modifier = Modifier.fillMaxWidth().background(Color.White).padding(14.dp)) {
          Button(
            onClick = { onOrderNow(selectedSize) },
            enabled = product.inStock,
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("order_now_button"),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = TrenzoColors.Maroon)
          ) { Text(if (product.inStock) "Order Now · ${TrenzoDefaults.formatInr(product.price)}" else "Currently Out of Stock", fontWeight = FontWeight.ExtraBold, fontSize = 14.5.sp) }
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
  onCopyUpi: (String) -> Unit,
  onDismiss: () -> Unit,
  onSubmitOrder: (String, String, String, String, String) -> Unit
) {
  val context = LocalContext.current
  var customerName by remember { mutableStateOf(userProfile?.fullName ?: "") }
  var mobile by remember { mutableStateOf(userProfile?.mobile ?: "") }
  var address by remember { mutableStateOf(userProfile?.address ?: "") }
  var utr by remember { mutableStateOf("") }
  var proofBase64 by remember { mutableStateOf("") }
  var policyChecked by remember { mutableStateOf(false) }
  var errorText by remember { mutableStateOf<String?>(null) }

  val proofBitmap = remember(proofBase64) { decodeBase64Bitmap(proofBase64)?.asImageBitmap() }
  val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
    if (uri != null) encodeUriToBase64Jpeg(context, uri)?.let { proofBase64 = it }
  }

  Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
    Surface(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 20.dp), shape = RoundedCornerShape(22.dp), color = TrenzoColors.Bg) {
      Column {
        Row(modifier = Modifier.fillMaxWidth().background(Color.White).padding(start = 16.dp, end = 6.dp, top = 8.dp, bottom = 8.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
          Text("In-App Prepaid Checkout", fontWeight = FontWeight.ExtraBold, fontSize = 15.5.sp)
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
              TrenzoQrPlaceholder(modifier = Modifier.size(164.dp))
              Spacer(Modifier.height(10.dp))
              Text("Scan with GPay / PhonePe / Paytm or pay to:", fontSize = 11.5.sp, color = TrenzoColors.InkSecondary)
              Spacer(Modifier.height(6.dp))
              Surface(shape = RoundedCornerShape(50), color = Color.White, border = BorderStroke(1.dp, TrenzoColors.BorderStrong)) {
                Row(modifier = Modifier.padding(start = 14.dp, end = 6.dp, top = 4.dp, bottom = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                  Text(settings.upiId, fontWeight = FontWeight.ExtraBold, fontSize = 12.5.sp)
                  Spacer(Modifier.width(8.dp))
                  Button(onClick = { onCopyUpi(settings.upiId) }, shape = RoundedCornerShape(50), colors = ButtonDefaults.buttonColors(containerColor = TrenzoColors.Maroon), contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)) {
                    Text("Copy", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                  }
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

          Text("STEP 3 · PAYMENT PROOF", fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold, color = TrenzoColors.Maroon)
          OutlinedTextField(value = utr, onValueChange = { utr = it.filter(Char::isDigit).take(12) }, label = { Text("12-Digit UTR / Transaction ID *") }, supportingText = { Text("${utr.length}/12 digits") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth(), singleLine = true)

          if (proofBitmap == null) {
            Surface(
              modifier = Modifier.fillMaxWidth().clickable { photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
              shape = RoundedCornerShape(14.dp),
              color = TrenzoColors.MaroonSoft,
              border = BorderStroke(1.5.dp, TrenzoColors.MaroonBorder)
            ) {
              Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.UploadFile, contentDescription = null, tint = TrenzoColors.Maroon, modifier = Modifier.size(28.dp))
                Spacer(Modifier.height(4.dp))
                Text("Upload Payment Proof Screenshot *", color = TrenzoColors.Maroon, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Text("JPG or PNG showing Amount & 12-digit UTR", color = TrenzoColors.InkMuted, fontSize = 11.sp)
              }
            }
          } else {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
              Image(bitmap = proofBitmap, contentDescription = "Payment screenshot preview", modifier = Modifier.heightIn(max = 170.dp).clip(RoundedCornerShape(12.dp)).border(1.dp, TrenzoColors.BorderStrong, RoundedCornerShape(12.dp)))
              IconButton(onClick = { proofBase64 = "" }, modifier = Modifier.align(Alignment.TopEnd).background(TrenzoColors.Danger, CircleShape)) {
                Icon(Icons.Default.Close, contentDescription = "Remove screenshot", tint = Color.White)
              }
            }
          }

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
                utr.length != 12 -> "Please enter exact 12-digit UTR / Transaction ID."
                proofBase64.isBlank() -> "Please upload your payment proof screenshot."
                else -> null
              }
              if (errorText == null) onSubmitOrder(customerName, mobile, address, utr, proofBase64)
            },
            enabled = policyChecked,
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("submit_order_button"),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = TrenzoColors.Maroon)
          ) { Text("Place Prepaid Order · ${TrenzoDefaults.formatInr(product.price)}", fontWeight = FontWeight.ExtraBold) }
        }
      }
    }
  }
}

@Composable
fun OrderSuccessDialog(order: TrenzoOrder, onViewOrders: () -> Unit, onDismiss: () -> Unit) {
  Dialog(onDismissRequest = onDismiss) {
    Surface(shape = RoundedCornerShape(22.dp), color = Color.White) {
      Column(modifier = Modifier.padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = TrenzoColors.Success, modifier = Modifier.size(56.dp))
        Spacer(Modifier.height(10.dp))
        Text("ORDER ID", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TrenzoColors.InkMuted, letterSpacing = 1.sp)
        Text(order.orderId, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = TrenzoColors.Maroon)
        Spacer(Modifier.height(6.dp))
        StatusBadge(order.status)
        Spacer(Modifier.height(12.dp))
        Text("We received your UTR ${order.utr} and payment screenshot. Live verification & courier tracking will appear in your Orders tab.", fontSize = 12.5.sp, color = TrenzoColors.InkSecondary, textAlign = TextAlign.Center)
        Spacer(Modifier.height(18.dp))
        Button(onClick = onViewOrders, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp), shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = TrenzoColors.Maroon)) {
          Text("View My Orders", fontWeight = FontWeight.Bold)
        }
      }
    }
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
          OutlinedTextField(value = image, onValueChange = { image = it }, label = { Text("Image URL or upload below") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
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
                image = image.trim().ifBlank { "./assets/product-kurti.jpg" }, videoUrl = videoUrl.trim()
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
