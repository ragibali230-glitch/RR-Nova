package com.example.trenzo

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.URL

private object TrenzoBitmapCache {
  private val cache = LruCache<String, Bitmap>(24)
  fun get(key: String): Bitmap? = cache.get(key)
  fun put(key: String, bmp: Bitmap) {
    cache.put(key, bmp)
  }
}

private suspend fun loadTrenzoBitmap(context: Context, rawSource: String): Bitmap? {
  val source = formatImageUrl(rawSource).ifBlank { rawSource.trim() }
  if (source.isBlank()) return null
  TrenzoBitmapCache.get(source)?.let { return it }
  return withContext(Dispatchers.IO) {
    val bmp = runCatching {
      when {
        source.startsWith("data:image/") -> decodeBase64Bitmap(source)
        source.startsWith("./assets/") -> {
          val path = "pwa/assets/" + source.removePrefix("./assets/")
          context.assets.open(path).use { BitmapFactory.decodeStream(it) }
        }
        source.startsWith("https://") || source.startsWith("http://") -> {
          URL(source).openStream().use { BitmapFactory.decodeStream(it) }
        }
        else -> null
      }
    }.getOrNull()
    if (bmp != null) TrenzoBitmapCache.put(source, bmp)
    bmp
  }
}

@Composable
fun BrandLogo(
  settings: StoreSettings,
  modifier: Modifier = Modifier
) {
  val customBmp = androidx.compose.runtime.remember(settings.logoBase64) {
    if (settings.logoBase64.isNotBlank()) decodeBase64Bitmap(settings.logoBase64)?.asImageBitmap() else null
  }
  val resolvedLogoUrl = androidx.compose.runtime.remember(settings.logoUrl) { formatImageUrl(settings.logoUrl) }
  when {
    customBmp != null -> Image(
      bitmap = customBmp,
      contentDescription = "${settings.storeName} logo",
      modifier = modifier,
      contentScale = ContentScale.Fit
    )
    resolvedLogoUrl.startsWith("https://") || resolvedLogoUrl.startsWith("http://") || resolvedLogoUrl.startsWith("data:image/") -> TrenzoImage(
      source = resolvedLogoUrl,
      contentDescription = "${settings.storeName} logo",
      modifier = modifier,
      contentScale = ContentScale.Fit
    )
    else -> Image(
      painter = androidx.compose.ui.res.painterResource(id = com.example.R.drawable.img_rrnova_icon_clean),
      contentDescription = "${settings.storeName} logo",
      modifier = modifier,
      contentScale = ContentScale.Fit
    )
  }
}

@Composable
fun SplashScreenOverlay(settings: StoreSettings) {
  val pulse = rememberInfiniteTransition(label = "novaGlow")
  val glowScale by pulse.animateFloat(
    initialValue = 0.94f,
    targetValue = 1.12f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 1000, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse
    ),
    label = "glowScale"
  )
  val glowAlpha by pulse.animateFloat(
    initialValue = 0.35f,
    targetValue = 0.78f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 1000, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse
    ),
    label = "glowAlpha"
  )

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(
        Brush.radialGradient(
          colors = listOf(Color(0xFF4E0E23), Color(0xFF3B0A1A), Color(0xFF16040A))
        )
      ),
    contentAlignment = Alignment.Center
  ) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
      Box(contentAlignment = Alignment.Center) {
        Box(
          modifier = Modifier
            .size(164.dp)
            .scale(glowScale)
            .clip(CircleShape)
            .background(
              Brush.radialGradient(
                colors = listOf(
                  Color(0xFFF5D76E).copy(alpha = glowAlpha),
                  TrenzoColors.Gold.copy(alpha = glowAlpha * 0.3f),
                  Color.Transparent
                )
              )
            )
        )
        Surface(
          shape = RoundedCornerShape(28.dp),
          color = Color(0xFF3B0A1A),
          border = BorderStroke(1.5.dp, Color(0xFFF5D76E).copy(alpha = 0.78f)),
          shadowElevation = 16.dp,
          modifier = Modifier.size(104.dp)
        ) {
          BrandLogo(
            settings = settings,
            modifier = Modifier
              .fillMaxSize()
              .padding(8.dp)
              .clip(RoundedCornerShape(22.dp))
          )
        }
      }
      Spacer(Modifier.height(22.dp))
      Text(
        text = settings.storeName,
        fontSize = 30.sp,
        fontWeight = FontWeight.ExtraBold,
        fontFamily = FontFamily.Serif,
        color = Color(0xFFFFF8EC),
        letterSpacing = 3.sp
      )
      Spacer(Modifier.height(4.dp))
      Text(
        text = settings.tagline.uppercase(),
        fontSize = 11.5.sp,
        fontWeight = FontWeight.Bold,
        color = TrenzoColors.GoldLight,
        letterSpacing = 2.4.sp
      )
      Spacer(Modifier.height(26.dp))
      Box(
        modifier = Modifier
          .width(84.dp)
          .height(2.5.dp)
          .clip(RoundedCornerShape(50))
          .background(TrenzoColors.GoldLight.copy(alpha = glowAlpha))
      )
    }
  }
}

@Composable
fun TrenzoImage(
  source: String,
  contentDescription: String,
  modifier: Modifier = Modifier,
  contentScale: ContentScale = ContentScale.Crop,
  alignment: Alignment = Alignment.TopCenter
) {
  val context = LocalContext.current
  val bitmap: ImageBitmap? by produceState<ImageBitmap?>(initialValue = null, source) {
    value = loadTrenzoBitmap(context, source)?.asImageBitmap()
  }

  val img = bitmap
  if (img != null) {
    Image(
      bitmap = img,
      contentDescription = contentDescription,
      modifier = modifier,
      contentScale = contentScale,
      alignment = alignment
    )
  } else {
    Box(
      modifier = modifier.background(
        Brush.linearGradient(listOf(Color(0xFF3B0A1A), Color(0xFF240610)))
      ),
      contentAlignment = Alignment.Center
    ) {
      Text(
        text = "RR",
        color = Color(0xFFF5D76E).copy(alpha = 0.78f),
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 18.sp,
        letterSpacing = 2.sp
      )
    }
  }
}

@Composable
fun TrenzoQrPlaceholder(modifier: Modifier = Modifier) {
  Box(
    modifier = modifier
      .clip(RoundedCornerShape(14.dp))
      .background(Color.White)
      .border(1.dp, TrenzoColors.BorderStrong, RoundedCornerShape(14.dp))
      .padding(10.dp),
    contentAlignment = Alignment.Center
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val s = size.minDimension
      val unit = s / 15f

      fun finder(ox: Float, oy: Float) {
        drawRoundRect(
          color = TrenzoColors.Maroon,
          topLeft = Offset(ox, oy),
          size = Size(unit * 4f, unit * 4f),
          cornerRadius = CornerRadius(unit * 0.45f)
        )
        drawRoundRect(
          color = Color.White,
          topLeft = Offset(ox + unit * 0.6f, oy + unit * 0.6f),
          size = Size(unit * 2.8f, unit * 2.8f),
          cornerRadius = CornerRadius(unit * 0.2f)
        )
        drawRoundRect(
          color = TrenzoColors.Ink,
          topLeft = Offset(ox + unit * 1.15f, oy + unit * 1.15f),
          size = Size(unit * 1.7f, unit * 1.7f),
          cornerRadius = CornerRadius(unit * 0.15f)
        )
      }

      finder(0f, 0f)
      finder(s - unit * 4f, 0f)
      finder(0f, s - unit * 4f)

      val dots = listOf(
        5 to 0, 7 to 0, 9 to 1, 5 to 2, 8 to 3, 6 to 4, 0 to 5, 2 to 5, 4 to 6,
        1 to 8, 3 to 9, 10 to 5, 12 to 5, 14 to 6, 11 to 8, 13 to 9, 5 to 10,
        7 to 11, 9 to 10, 11 to 12, 13 to 12, 6 to 13, 8 to 14, 10 to 13, 12 to 14, 14 to 13
      )
      dots.forEach { (cx, cy) ->
        drawRoundRect(
          color = TrenzoColors.Ink,
          topLeft = Offset(cx * unit, cy * unit),
          size = Size(unit * 0.78f, unit * 0.78f),
          cornerRadius = CornerRadius(unit * 0.15f)
        )
      }
      drawRoundRect(
        color = TrenzoColors.GoldLight,
        topLeft = Offset(s * 0.34f, s * 0.34f),
        size = Size(s * 0.32f, s * 0.32f),
        cornerRadius = CornerRadius(unit * 0.8f),
        style = Stroke(width = unit * 0.25f)
      )
    }

    Box(
      modifier = Modifier
        .size(48.dp)
        .clip(RoundedCornerShape(10.dp))
        .background(TrenzoColors.Maroon),
      contentAlignment = Alignment.Center
    ) {
      Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text("RR", color = TrenzoColors.GoldLight, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp, letterSpacing = 1.sp)
        Text("NOVA UPI", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 6.5.sp, letterSpacing = 0.6.sp)
      }
    }
  }
}

@Composable
fun ProductCard(
  product: TrenzoProduct,
  onClick: () -> Unit,
  onWatchVideo: () -> Unit,
  isWishlisted: Boolean = false,
  onToggleWishlist: (() -> Unit)? = null,
  modifier: Modifier = Modifier
) {
  val pct = TrenzoDefaults.discountPercent(product.price, product.mrp)
  Card(
    modifier = modifier
      .fillMaxWidth()
      .testTag("product_card_${product.code}")
      .clickable(onClick = onClick),
    shape = RoundedCornerShape(14.dp),
    colors = CardDefaults.cardColors(containerColor = TrenzoColors.Surface),
    border = BorderStroke(1.dp, TrenzoColors.Border),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
  ) {
    Column {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .aspectRatio(3f / 4f)
          .background(TrenzoColors.SurfaceAlt)
      ) {
        TrenzoImage(
          source = product.image,
          contentDescription = product.title,
          modifier = Modifier.fillMaxSize(),
          alignment = Alignment.TopCenter
        )
        Surface(
          modifier = Modifier
            .align(Alignment.TopStart)
            .padding(8.dp),
          shape = RoundedCornerShape(6.dp),
          color = TrenzoColors.Ink.copy(alpha = 0.82f)
        ) {
          Text(
            text = product.code,
            color = Color.White,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
          )
        }
        if (onToggleWishlist != null) {
          IconButton(
            onClick = onToggleWishlist,
            modifier = Modifier
              .align(Alignment.TopEnd)
              .padding(2.dp)
              .testTag("wishlist_btn_${product.code}")
          ) {
            Surface(
              shape = CircleShape,
              color = Color.White.copy(alpha = 0.92f),
              shadowElevation = 2.dp,
              modifier = Modifier.size(32.dp)
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(
                  imageVector = if (isWishlisted) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                  contentDescription = if (isWishlisted) "Remove from Wishlist" else "Add to Wishlist",
                  tint = if (isWishlisted) TrenzoColors.Maroon else TrenzoColors.Ink,
                  modifier = Modifier.size(17.dp)
                )
              }
            }
          }
        }
        if (pct > 0 && product.inStock) {
          Surface(
            modifier = Modifier
              .align(Alignment.BottomEnd)
              .padding(8.dp),
            shape = RoundedCornerShape(6.dp),
            color = TrenzoColors.Gold
          ) {
            Text(
              text = "$pct% OFF",
              color = Color(0xFF1A1205),
              fontSize = 10.sp,
              fontWeight = FontWeight.ExtraBold,
              modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
            )
          }
        }
        if (product.videoUrl.isNotBlank()) {
          Surface(
            modifier = Modifier
              .align(Alignment.BottomStart)
              .padding(8.dp)
              .clickable(onClick = onWatchVideo),
            shape = RoundedCornerShape(50),
            color = Color.White.copy(alpha = 0.94f),
            border = BorderStroke(1.dp, TrenzoColors.MaroonBorder)
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Icon(
                imageVector = Icons.Default.PlayArrow,
                contentDescription = "Watch video",
                tint = TrenzoColors.Maroon,
                modifier = Modifier.size(14.dp)
              )
              Text("Video", color = TrenzoColors.Maroon, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
          }
        }
        if (!product.inStock) {
          Box(
            modifier = Modifier
              .align(Alignment.BottomCenter)
              .fillMaxWidth()
              .background(TrenzoColors.Ink.copy(alpha = 0.78f))
              .padding(vertical = 5.dp),
            contentAlignment = Alignment.Center
          ) {
            Text(
              "OUT OF STOCK",
              color = Color.White,
              fontSize = 10.sp,
              fontWeight = FontWeight.Bold,
              letterSpacing = 0.8.sp
            )
          }
        }
      }

      Column(modifier = Modifier.padding(10.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = product.category.uppercase(),
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = TrenzoColors.InkMuted
          )
          Text(
            text = if (product.inStock) "IN STOCK" else "SOLD OUT",
            fontSize = 9.sp,
            fontWeight = FontWeight.ExtraBold,
            color = if (product.inStock) TrenzoColors.Success else TrenzoColors.Danger
          )
        }
        Spacer(Modifier.height(4.dp))
        Text(
          text = product.title,
          fontSize = 13.sp,
          fontWeight = FontWeight.Bold,
          color = TrenzoColors.Ink,
          maxLines = 2,
          minLines = 2,
          overflow = TextOverflow.Ellipsis,
          lineHeight = 16.sp
        )
        Spacer(Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          Text(
            text = TrenzoDefaults.formatInr(product.price),
            fontSize = 15.sp,
            fontWeight = FontWeight.ExtraBold,
            color = TrenzoColors.Maroon
          )
          if (product.mrp > product.price) {
            Text(
              text = TrenzoDefaults.formatInr(product.mrp),
              fontSize = 11.sp,
              color = TrenzoColors.InkMuted,
              textDecoration = TextDecoration.LineThrough
            )
          }
        }
        Spacer(Modifier.height(3.dp))
        Text(
          text = "Sizes: ${product.sizes.joinToString(", ")}",
          fontSize = 10.5.sp,
          color = TrenzoColors.InkSecondary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(8.dp))
        Button(
          onClick = onClick,
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 38.dp),
          shape = RoundedCornerShape(10.dp),
          contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
          colors = ButtonDefaults.buttonColors(
            containerColor = TrenzoColors.MaroonSoft,
            contentColor = TrenzoColors.Maroon
          ),
          border = BorderStroke(1.dp, TrenzoColors.MaroonBorder),
          elevation = null
        ) {
          Text(
            text = if (product.inStock) "Select Size & Order" else "View Details",
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1
          )
        }
      }
    }
  }
}

@Composable
fun StatusBadge(status: String) {
  val (bg, fg) = when (status) {
    "Awaiting Bank Match", "Pending Verification" -> Color(0xFFE6F4EA) to Color(0xFF137333)
    "Confirmed" -> TrenzoColors.InfoBg to TrenzoColors.Info
    "Packed" -> TrenzoColors.GoldSoft to TrenzoColors.GoldDeep
    "Dispatched" -> TrenzoColors.MaroonSoft to TrenzoColors.Maroon
    "Delivered" -> TrenzoColors.SuccessBg to TrenzoColors.Success
    "In Stock" -> TrenzoColors.SuccessBg to TrenzoColors.Success
    "Rejected", "Out of Stock" -> TrenzoColors.DangerBg to TrenzoColors.Danger
    else -> Color(0xFFE6F4EA) to Color(0xFF137333)
  }
  Surface(shape = RoundedCornerShape(50), color = bg) {
    Text(
      text = status,
      color = fg,
      fontSize = 10.5.sp,
      fontWeight = FontWeight.Bold,
      modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
    )
  }
}

@Composable
fun OrderStepper(status: String) {
  if (status == "Rejected") {
    Surface(
      shape = RoundedCornerShape(8.dp),
      color = TrenzoColors.DangerBg,
      modifier = Modifier.fillMaxWidth()
    ) {
      Text(
        "Order could not be verified / was rejected by store admin.",
        color = TrenzoColors.Danger,
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
      )
    }
    return
  }

  val activeIdx = TrenzoDefaults.ORDER_FLOW.indexOf(status).coerceAtLeast(0)
  val shortLabels = listOf("Received", "Confirmed", "Packed", "Dispatched", "Delivered")
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(vertical = 8.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.Top
  ) {
    shortLabels.forEachIndexed { idx, label ->
      val done = idx < activeIdx
      val current = idx == activeIdx
      Column(
        modifier = Modifier.weight(1f),
        horizontalAlignment = Alignment.CenterHorizontally
      ) {
        Box(
          modifier = Modifier
            .size(22.dp)
            .clip(CircleShape)
            .background(
              when {
                done -> TrenzoColors.Maroon
                current -> TrenzoColors.Gold
                else -> Color.White
              }
            )
            .border(
              2.dp,
              if (done || current) TrenzoColors.Maroon else TrenzoColors.BorderStrong,
              CircleShape
            ),
          contentAlignment = Alignment.Center
        ) {
          if (done || current) {
            Icon(
              imageVector = Icons.Default.Check,
              contentDescription = null,
              tint = if (done) Color.White else Color(0xFF1A1205),
              modifier = Modifier.size(13.dp)
            )
          }
        }
        Spacer(Modifier.height(4.dp))
        Text(
          text = label,
          fontSize = 9.5.sp,
          fontWeight = if (done || current) FontWeight.Bold else FontWeight.Medium,
          color = if (done || current) TrenzoColors.Ink else TrenzoColors.InkMuted,
          maxLines = 1
        )
      }
    }
  }
}

@Composable
fun SizeChartDialog(
  selectedSize: String,
  onSelectSize: ((String) -> Unit)? = null,
  onDismiss: () -> Unit
) {
  Dialog(onDismissRequest = onDismiss) {
    Surface(
      shape = RoundedCornerShape(20.dp),
      color = TrenzoColors.Bg,
      border = BorderStroke(1.dp, TrenzoColors.Border)
    ) {
      Column(modifier = Modifier.padding(16.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text("Size Chart (Inches)", fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, color = TrenzoColors.Ink)
          IconButton(onClick = onDismiss) {
            Icon(Icons.Default.Close, contentDescription = "Close")
          }
        }
        Text(
          "Measure a comfortable kurti flat across the chest and double it.${if (onSelectSize != null) " Tap a row to choose your size." else ""}",
          fontSize = 12.sp,
          color = TrenzoColors.InkSecondary
        )
        Spacer(Modifier.height(12.dp))

        Surface(
          shape = RoundedCornerShape(12.dp),
          color = TrenzoColors.Surface,
          border = BorderStroke(1.dp, TrenzoColors.Border)
        ) {
          Column {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .background(TrenzoColors.Maroon)
                .padding(horizontal = 10.dp, vertical = 10.dp)
            ) {
              Text("Size", color = Color.White, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.9f))
              Text("Chest", color = Color.White, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
              Text("Waist", color = Color.White, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
              Text("Length", color = Color.White, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
              Text("Bottom", color = Color.White, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            }
            TrenzoDefaults.SIZE_CHART.forEach { row ->
              val isSel = row.size == selectedSize
              HorizontalDivider(color = TrenzoColors.Border)
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .background(if (isSel) TrenzoColors.GoldSoft else Color.Transparent)
                  .clickable(enabled = onSelectSize != null) {
                    onSelectSize?.invoke(row.size)
                    onDismiss()
                  }
                  .padding(horizontal = 10.dp, vertical = 12.dp)
              ) {
                Text(row.size, fontSize = 12.5.sp, fontWeight = FontWeight.ExtraBold, color = if (isSel) TrenzoColors.Maroon else TrenzoColors.Ink, modifier = Modifier.weight(0.9f))
                Text(row.chest, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TrenzoColors.Ink, modifier = Modifier.weight(1f))
                Text(row.waist, fontSize = 12.sp, color = TrenzoColors.InkSecondary, modifier = Modifier.weight(1f))
                Text(row.kurtiLen, fontSize = 12.sp, color = TrenzoColors.InkSecondary, modifier = Modifier.weight(1f))
                Text(row.bottomLen, fontSize = 12.sp, color = TrenzoColors.InkSecondary, modifier = Modifier.weight(1f))
              }
            }
          }
        }
        Spacer(Modifier.height(12.dp))
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = TrenzoColors.GoldSoft,
          border = BorderStroke(1.dp, TrenzoColors.GoldLight)
        ) {
          Text(
            "Tip: Between two sizes? Pick the larger size for a relaxed drape. Size exchange requires an unboxing video.",
            fontSize = 11.5.sp,
            color = Color(0xFF3B2D0F),
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(10.dp)
          )
        }
      }
    }
  }
}

@Composable
fun FullscreenProofDialog(title: String, base64: String, onDismiss: () -> Unit) {
  val bitmap = androidx.compose.runtime.remember(base64) { decodeBase64Bitmap(base64)?.asImageBitmap() }
  Dialog(onDismissRequest = onDismiss) {
    Surface(shape = RoundedCornerShape(18.dp), color = TrenzoColors.Surface) {
      Column(modifier = Modifier.padding(14.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(title, fontWeight = FontWeight.Bold, fontSize = 15.sp)
          IconButton(onClick = onDismiss) { Icon(Icons.Default.Close, contentDescription = "Close") }
        }
        if (bitmap != null) {
          Image(
            bitmap = bitmap,
            contentDescription = title,
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(max = 420.dp)
              .clip(RoundedCornerShape(12.dp))
              .background(Color(0xFF141210)),
            contentScale = ContentScale.Fit
          )
        } else {
          Text("No payment screenshot attached.", color = TrenzoColors.InkMuted, modifier = Modifier.padding(24.dp))
        }
      }
    }
  }
}
